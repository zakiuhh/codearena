package com.codearena.service;

import com.codearena.util.AppPaths;
import com.codearena.exception.DataPersistenceException;
import com.codearena.exception.InvalidSubmissionException;
import com.codearena.model.Admin;
import com.codearena.model.AlgorithmChallenge;
import com.codearena.model.Challenge;
import com.codearena.model.Competitor;
import com.codearena.model.DebugChallenge;
import com.codearena.model.EvaluationResult;
import com.codearena.model.FeedbackEntry;
import com.codearena.model.Submission;
import com.codearena.model.TestCase;
import com.codearena.model.UserAccount;
import com.codearena.util.Constants;
import com.codearena.util.FormatUtils;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Text and CSV file persistence using java.io.File, PrintWriter, and Scanner (Chapter 12).
 */
public class PersistenceService {

    public PersistenceService() {
        ensureDataDirectory();

        if (AppPaths.isPackaged()) {
            seedDefaultProblemsFile();
        }
    }

    private void ensureDataDirectory() {
        File dir = new File(Constants.DATA_DIR);

        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException(
                "Could not create application data directory: "
                    + dir.getAbsolutePath()
            );
        }

        if (!dir.isDirectory()) {
            throw new IllegalStateException(
                "Application data path is not a directory: "
                    + dir.getAbsolutePath()
            );
        }
    }


    private void seedDefaultProblemsFile() {
        File problemsFile = new File(Constants.PROBLEMS_FILE);

        // Never overwrite an existing challenge bank.
        if (problemsFile.exists()) {
            return;
        }

        try (InputStream input = PersistenceService.class
                .getResourceAsStream("/default-data/problems.csv")) {

            if (input == null) {
                throw new IllegalStateException(
                    "Bundled default problems.csv was not found."
                );
            }

            Files.copy(input, problemsFile.toPath());

        } catch (Exception e) {
            throw new IllegalStateException(
                "Could not initialize the default challenge bank.",
                e
            );
        }
    }



    public List<UserAccount> loadOrSeedUsers() throws DataPersistenceException {
        File file = new File(Constants.USERS_FILE);

        // A missing users file is a valid first-run state. No shared default
        // administrator is created; the UI asks the first user to create one.
        if (!file.exists()) {
            return new ArrayList<>();
        }

        List<UserAccount> users = new ArrayList<>();
        boolean invalidRowFound = false;

        try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                UserAccount parsed = parseUserLine(line);

                if (parsed != null) {
                    users.add(parsed);
                } else {
                    invalidRowFound = true;
                }
            }
        } catch (IOException ex) {
            throw new DataPersistenceException(
                file.getPath(), "Failed to read users file.", ex
            );
        }

        // Never silently discard existing account records.
        if (invalidRowFound || users.isEmpty()) {
            throw new DataPersistenceException(
                file.getPath(),
                "The users file is empty or contains invalid records. "
                    + "It has been left unchanged to protect existing accounts.",
                new IOException("Users file validation failed.")
            );
        }

        return users;
    }


    private UserAccount parseUserLine(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 5) {
            return null;
        }
        try {
            int id = Integer.parseInt(parts[0].trim());
            String role = parts[1].trim();
            String username = FormatUtils.unescapeCsv(parts[2]);
            String hash = FormatUtils.unescapeCsv(parts[3]);
            String createdDate = FormatUtils.unescapeCsv(parts[4]);

            if ("Admin".equalsIgnoreCase(role)) {
                String dept = parts.length > 5 ? FormatUtils.unescapeCsv(parts[5]) : "Platform Administration";
                return new Admin(id, username, hash, createdDate, dept);
            }

            int score = parts.length > 5 ? Integer.parseInt(parts[5].trim()) : 0;
            int level = parts.length > 6 ? Integer.parseInt(parts[6].trim()) : 1;
            int streak = parts.length > 7 ? Integer.parseInt(parts[7].trim()) : 0;
            int lastAcc = parts.length > 8 ? Integer.parseInt(parts[8].trim()) : 0;
            int attempts = parts.length > 9 ? Integer.parseInt(parts[9].trim()) : 0;
            int accepted = parts.length > 10 ? Integer.parseInt(parts[10].trim()) : 0;
            int[] langCounts = parseIntTuple(parts.length > 11 ? parts[11] : "0,0,0", 3);
            List<Integer> solvedIds = parseIntList(parts.length > 12 ? parts[12] : "");
            int[] recentScores = parseIntArray(parts.length > 13 ? parts[13] : "");

            return new Competitor(id, username, hash, createdDate,
                    score, level, streak, lastAcc, attempts, accepted,
                    langCounts, solvedIds, recentScores);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public void saveUsers(List<UserAccount> users) throws DataPersistenceException {
        ensureDataDirectory();
        File file = new File(Constants.USERS_FILE);
        PrintWriter writer = null;
        try {
            writer = new PrintWriter(file, StandardCharsets.UTF_8);
            writer.println("# id|role|username|passwordHash|createdDate|...");
            for (UserAccount account : users) {
                writer.println(account.toCsvRow());
            }
        } catch (IOException ex) {
            throw new DataPersistenceException(file.getPath(), "Unable to save users.", ex);
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }


    public List<Challenge> loadOrSeedChallenges() throws DataPersistenceException {
        File file = new File(Constants.PROBLEMS_FILE);

        // Create default challenges only when the file does not exist.
        if (!file.exists()) {
            List<Challenge> seeded = createDefaultChallenges();
            saveChallenges(seeded);
            return seeded;
        }

        List<Challenge> challenges = new ArrayList<>();
        boolean invalidRowFound = false;

        try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                Challenge challenge = parseChallengeLine(line);

                if (challenge != null) {
                    challenges.add(challenge);
                } else {
                    invalidRowFound = true;
                }
            }
        } catch (IOException ex) {
            throw new DataPersistenceException(
                file.getPath(), "Failed to read problems file.", ex
            );
        }

        // Never silently replace an existing challenge bank.
        if (invalidRowFound || challenges.isEmpty()) {
            throw new DataPersistenceException(
                file.getPath(),
                "The problems file is empty or contains invalid records. "
                    + "It has been left unchanged to protect existing challenges.",
                new IOException("Problems file validation failed.")
            );
        }

        return challenges;
    }


    private Challenge parseChallengeLine(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 9) {
            return null;
        }
        try {
            int id = Integer.parseInt(parts[0].trim());
            String type = FormatUtils.unescapeCsv(parts[1]);
            String title = FormatUtils.unescapeCsv(parts[2]);
            String diff = FormatUtils.unescapeCsv(parts[3]);
            String desc = FormatUtils.unescapeCsv(parts[4]);
            String[] hints = new String[]{
                    FormatUtils.unescapeCsv(parts[5]),
                    FormatUtils.unescapeCsv(parts[6]),
                    FormatUtils.unescapeCsv(parts[7])
            };
            String testBlock = FormatUtils.unescapeCsv(parts[8]);
            List<TestCase> tests;
            try {
                tests = SubmissionValidator.parseTestCasesBlock(testBlock);
            } catch (InvalidSubmissionException ex) {
                tests = new ArrayList<>();
            }

            Challenge challenge = "Debug".equalsIgnoreCase(type)
                    ? new DebugChallenge(id, title, diff, desc, hints, tests)
                    : new AlgorithmChallenge(id, title, diff, desc, hints, tests);

            if (parts.length >= 12) {
                challenge.setTemplates(
                        FormatUtils.unescapeCsv(parts[9]),
                        FormatUtils.unescapeCsv(parts[10]),
                        FormatUtils.unescapeCsv(parts[11])
                );
            }
            return challenge;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public void saveChallenges(List<Challenge> challenges) throws DataPersistenceException {
        ensureDataDirectory();
        File file = new File(Constants.PROBLEMS_FILE);
        PrintWriter writer = null;
        try {
            writer = new PrintWriter(file, StandardCharsets.UTF_8);
            writer.println("# id|type|title|difficulty|description|h1|h2|h3|testCases|py|java|cpp");
            for (Challenge ch : challenges) {
                writer.println(ch.toCsvRow());
            }
        } catch (IOException ex) {
            throw new DataPersistenceException(file.getPath(), "Unable to save challenges.", ex);
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    public List<Submission> loadOrSeedSubmissions() throws DataPersistenceException {
        File file = new File(Constants.SUBMISSIONS_FILE);
        if (!file.exists()) {
            List<Submission> seeded = createDefaultSubmissions();
            saveSubmissions(seeded);
            return seeded;
        }
        List<Submission> list = new ArrayList<>();
        Scanner scanner = null;
        try {
            scanner = new Scanner(file, StandardCharsets.UTF_8);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length < 9) {
                    continue;
                }
                try {
                    int id = Integer.parseInt(parts[0].trim());
                    String username = FormatUtils.unescapeCsv(parts[1]);
                    int challengeId = Integer.parseInt(parts[2].trim());
                    String title = FormatUtils.unescapeCsv(parts[3]);
                    String lang = FormatUtils.unescapeCsv(parts[4]);
                    EvaluationResult.Verdict verdict = EvaluationResult.Verdict.valueOf(parts[5].trim());
                    int pts = Integer.parseInt(parts[6].trim());
                    long ms = Long.parseLong(parts[7].trim());
                    String ts = FormatUtils.unescapeCsv(parts[8]);
                    list.add(new Submission(id, username, challengeId, title, lang, verdict, pts, ms, ts));
                } catch (IllegalArgumentException ignored) {
                    // Skip malformed row
                }
            }
        } catch (IOException ex) {
            throw new DataPersistenceException(file.getPath(), "Failed to read submissions.", ex);
        } finally {
            if (scanner != null) {
                scanner.close();
            }
        }
        return list;
    }

    public void saveSubmissions(List<Submission> submissions) throws DataPersistenceException {
        ensureDataDirectory();
        File file = new File(Constants.SUBMISSIONS_FILE);
        PrintWriter writer = null;
        try {
            writer = new PrintWriter(file, StandardCharsets.UTF_8);
            writer.println("# submissionId|username|challengeId|title|language|verdict|points|ms|timestamp");
            for (Submission s : submissions) {
                writer.println(s.toCsvRow());
            }
        } catch (IOException ex) {
            throw new DataPersistenceException(file.getPath(), "Unable to save submissions.", ex);
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    public List<FeedbackEntry> loadOrSeedFeedback() throws DataPersistenceException {
        File file = new File(Constants.FEEDBACK_FILE);
        if (!file.exists()) {
            List<FeedbackEntry> empty = new ArrayList<>();
            saveFeedback(empty);
            return empty;
        }
        List<FeedbackEntry> list = new ArrayList<>();
        Scanner scanner = null;
        try {
            scanner = new Scanner(file, StandardCharsets.UTF_8);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length < 4) {
                    continue;
                }
                try {
                    String username = FormatUtils.unescapeCsv(parts[0]);
                    int rating = Integer.parseInt(parts[1].trim());
                    String comment = FormatUtils.unescapeCsv(parts[2]);
                    String ts = FormatUtils.unescapeCsv(parts[3]);
                    list.add(new FeedbackEntry(username, rating, comment, ts));
                } catch (NumberFormatException ignored) {
                    // Skip malformed row
                }
            }
        } catch (IOException ex) {
            throw new DataPersistenceException(file.getPath(), "Failed to read feedback file.", ex);
        } finally {
            if (scanner != null) {
                scanner.close();
            }
        }
        return list;
    }

    public void saveFeedback(List<FeedbackEntry> entries) throws DataPersistenceException {
        ensureDataDirectory();
        File file = new File(Constants.FEEDBACK_FILE);
        PrintWriter writer = null;
        try {
            writer = new PrintWriter(file, StandardCharsets.UTF_8);
            writer.println("# username|rating|comment|timestamp");
            for (FeedbackEntry entry : entries) {
                writer.println(entry.toCsvRow());
            }
        } catch (IOException ex) {
            throw new DataPersistenceException(file.getPath(), "Unable to save feedback.", ex);
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    public String exportProgressReport(UserAccount user, List<Submission> userSubmissions) throws DataPersistenceException {
        ensureDataDirectory();
        String safeName = user.getUsername().replaceAll("[^a-zA-Z0-9_.-]", "_");
        File outFile = new File(Constants.DATA_DIR, "report_" + safeName + ".txt");
        PrintWriter writer = null;
        try {
            writer = new PrintWriter(outFile, StandardCharsets.UTF_8);
            writer.print(user.toFormattedReport());
            writer.println();
            writer.println("RECENT SUBMISSIONS:");
            if (userSubmissions == null || userSubmissions.isEmpty()) {
                writer.println("  No submissions recorded yet.");
            } else {
                for (Submission s : userSubmissions) {
                    writer.println("  - " + s.toFormattedReport() + " [" + s.getTimestamp() + "]");
                }
            }
            return outFile.getAbsolutePath();
        } catch (FileNotFoundException ex) {
            throw new DataPersistenceException(outFile.getPath(), "Failed to export progress report.", ex);
        } catch (IOException ex) {
            throw new DataPersistenceException(outFile.getPath(), "Failed to export progress report.", ex);
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    private List<Challenge> createDefaultChallenges() {
        List<Challenge> list = new ArrayList<>();

        AlgorithmChallenge p1 = new AlgorithmChallenge(
                1,
                "Sum of Two Numbers",
                "Easy",
                "Read two integers on one line and print their sum. Print only the answer, no prompts.",
                new String[]{
                        "Split the line on spaces, then add.",
                        "Convert both tokens to integers with int() or Integer.parseInt().",
                        "Print only a + b with no extra prompt."
                },
                testCases(new TestCase[]{
                        new TestCase("3 5", "8", true),
                        new TestCase("4 -1", "3", false),
                        new TestCase("-4 10", "6", false),
                        new TestCase("100 250", "350", false)
                })
        );
        p1.setTemplates(
                "# Sum of Two Numbers\n# Read two space-separated integers and print their sum\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        // Read two integers and print their sum\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    // Read two integers and print their sum\n    return 0;\n}\n"
        );
        list.add(p1);

        AlgorithmChallenge p2 = new AlgorithmChallenge(
                2,
                "Even or Odd",
                "Easy",
                "Read a single integer n and print Even if it is divisible by 2, otherwise print Odd.",
                new String[]{
                        "Use the modulo operator % 2.",
                        "Watch out for 0 and negative numbers: 0 % 2 == 0 is Even.",
                        "Print exact capitalization: Even or Odd."
                },
                testCases(new TestCase[]{
                        new TestCase("7", "Odd", true),
                        new TestCase("4", "Even", false),
                        new TestCase("0", "Even", false),
                        new TestCase("-11", "Odd", false)
                })
        );
        p2.setTemplates(
                "# Even or Odd\nn = int(input())\n# Print Even or Odd\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        // Print Even or Odd\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    int n;\n    cin >> n;\n    return 0;\n}\n"
        );
        list.add(p2);

        AlgorithmChallenge p3 = new AlgorithmChallenge(
                3,
                "Reverse a String",
                "Easy",
                "Read one line of text and print the characters in reverse order.",
                new String[]{
                        "In Python, slice syntax s[::-1] reverses a string.",
                        "In Java, StringBuilder(s).reverse().toString() works cleanly.",
                        "Preserve exact letter casing and characters."
                },
                testCases(new TestCase[]{
                        new TestCase("hello", "olleh", true),
                        new TestCase("CodeArena", "anerAedoC", false),
                        new TestCase("race", "ecar", false),
                        new TestCase("a", "a", false)
                })
        );
        p3.setTemplates(
                "# Reverse a String\ns = input()\n# Print reversed string\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String s = sc.nextLine();\n        // Print reversed string\n    }\n}\n",
                "#include <iostream>\n#include <string>\nusing namespace std;\n\nint main() {\n    string s;\n    getline(cin, s);\n    return 0;\n}\n"
        );
        list.add(p3);

        AlgorithmChallenge p4 = new AlgorithmChallenge(
                4,
                "Palindrome",
                "Easy",
                "Read a single word and print YES if it reads the same forwards and backwards, otherwise NO.",
                new String[]{
                        "Compare the string against its reverse.",
                        "Use a two-pointer loop from left=0 and right=n-1.",
                        "Print uppercase YES or NO."
                },
                testCases(new TestCase[]{
                        new TestCase("racecar", "YES", true),
                        new TestCase("hello", "NO", false),
                        new TestCase("madam", "YES", false),
                        new TestCase("code", "NO", false)
                })
        );
        p4.setTemplates(
                "# Palindrome\ns = input().strip()\n# Print YES or NO\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String s = sc.next();\n        // Print YES or NO\n    }\n}\n",
                "#include <iostream>\n#include <string>\nusing namespace std;\n\nint main() {\n    string s;\n    cin >> s;\n    return 0;\n}\n"
        );
        list.add(p4);

        AlgorithmChallenge p5 = new AlgorithmChallenge(
                5,
                "Maximum of Three",
                "Easy",
                "Read three space-separated integers and print the largest value.",
                new String[]{
                        "Track the running max starting with the first integer.",
                        "Compare against negative numbers carefully—don't initialize max to 0.",
                        "You can also use Math.max or Python max()."
                },
                testCases(new TestCase[]{
                        new TestCase("3 9 5", "9", true),
                        new TestCase("-2 -8 -1", "-1", false),
                        new TestCase("10 10 4", "10", false),
                        new TestCase("0 1 2", "2", false)
                })
        );
        p5.setTemplates(
                "# Maximum of Three\na, b, c = map(int, input().split())\n# Print the maximum\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int a = sc.nextInt(), b = sc.nextInt(), c = sc.nextInt();\n        // Print the maximum\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    int a, b, c;\n    cin >> a >> b >> c;\n    return 0;\n}\n"
        );
        list.add(p5);

        AlgorithmChallenge p6 = new AlgorithmChallenge(
                6,
                "Factorial",
                "Easy",
                "Read a non-negative integer n (0 <= n <= 15) and print n!.",
                new String[]{
                        "Remember that 0! equals 1.",
                        "Multiply an accumulator from 1 up to n using long/int.",
                        "Avoid recursion depth issues for simple loops."
                },
                testCases(new TestCase[]{
                        new TestCase("5", "120", true),
                        new TestCase("0", "1", false),
                        new TestCase("1", "1", false),
                        new TestCase("7", "5040", false)
                })
        );
        p6.setTemplates(
                "# Factorial\nn = int(input())\n# Print n!\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        // Print n!\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    int n;\n    cin >> n;\n    return 0;\n}\n"
        );
        list.add(p6);

        AlgorithmChallenge p7 = new AlgorithmChallenge(
                7,
                "Prime Number",
                "Medium",
                "Read an integer n and print PRIME if it is a prime number, otherwise print NOT PRIME.",
                new String[]{
                        "Numbers less than 2 are not prime.",
                        "Check divisors only up to sqrt(n).",
                        "Output must be exactly PRIME or NOT PRIME."
                },
                testCases(new TestCase[]{
                        new TestCase("17", "PRIME", true),
                        new TestCase("1", "NOT PRIME", false),
                        new TestCase("2", "PRIME", false),
                        new TestCase("24", "NOT PRIME", false)
                })
        );
        p7.setTemplates(
                "# Prime Number\nn = int(input())\n# Print PRIME or NOT PRIME\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        // Print PRIME or NOT PRIME\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    int n;\n    cin >> n;\n    return 0;\n}\n"
        );
        list.add(p7);

        AlgorithmChallenge p8 = new AlgorithmChallenge(
                8,
                "Nth Fibonacci",
                "Medium",
                "Read an integer n (0 <= n <= 35) and print the n-th Fibonacci number where F(0) = 0 and F(1) = 1.",
                new String[]{
                        "Use an iterative O(n) loop instead of naive exponential recursion.",
                        "Handle n = 0 -> 0 and n = 1 -> 1 explicitly.",
                        "Update two variables a, b = b, a + b on each step."
                },
                testCases(new TestCase[]{
                        new TestCase("6", "8", true),
                        new TestCase("0", "0", false),
                        new TestCase("1", "1", false),
                        new TestCase("10", "55", false)
                })
        );
        p8.setTemplates(
                "# Nth Fibonacci\nn = int(input())\n# Print F(n)\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        // Print F(n)\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    int n;\n    cin >> n;\n    return 0;\n}\n"
        );
        list.add(p8);

        AlgorithmChallenge p9 = new AlgorithmChallenge(
                9,
                "Balanced Brackets",
                "Medium",
                "Read a string containing (), {}, and [] characters. Print YES if every bracket closes in the proper order, otherwise print NO.",
                new String[]{
                        "Push opening brackets onto a stack.",
                        "When seeing a closing bracket, check that the stack is non-empty and the top matches.",
                        "At the end, the stack must be completely empty."
                },
                testCases(new TestCase[]{
                        new TestCase("({[]})", "YES", true),
                        new TestCase("([)]", "NO", false),
                        new TestCase("()[]{}", "YES", false),
                        new TestCase("((()", "NO", false)
                })
        );
        p9.setTemplates(
                "# Balanced Brackets\ns = input().strip()\n# Use a stack list and print YES or NO\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String s = sc.next();\n        // Check balanced brackets and print YES or NO\n    }\n}\n",
                "#include <iostream>\n#include <stack>\n#include <string>\nusing namespace std;\n\nint main() {\n    string s;\n    cin >> s;\n    return 0;\n}\n"
        );
        list.add(p9);

        AlgorithmChallenge p10 = new AlgorithmChallenge(
                10,
                "Longest Increasing Subsequence",
                "Hard",
                "Read an integer n on the first line, followed by n space-separated integers on the second line. Print the length of the longest strictly increasing subsequence.",
                new String[]{
                        "Let dp[i] be the LIS ending at index i, initialized to 1.",
                        "For each i, inspect all j < i where nums[j] < nums[i].",
                        "Answer is the maximum value in dp[]."
                },
                testCases(new TestCase[]{
                        new TestCase("6\n10 9 2 5 3 7", "3", true),
                        new TestCase("5\n1 2 3 4 5", "5", false),
                        new TestCase("4\n5 4 3 2", "1", false),
                        new TestCase("7\n0 8 4 12 2 10 6", "4", false)
                })
        );
        p10.setTemplates(
                "# Longest Increasing Subsequence\nn = int(input())\narr = list(map(int, input().split()))\n# Print LIS length\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        int[] arr = new int[n];\n        for (int i = 0; i < n; i++) arr[i] = sc.nextInt();\n        // Print LIS length\n    }\n}\n",
                "#include <iostream>\n#include <vector>\nusing namespace std;\n\nint main() {\n    int n;\n    cin >> n;\n    vector<int> arr(n);\n    for (int i = 0; i < n; i++) cin >> arr[i];\n    return 0;\n}\n"
        );
        list.add(p10);

        // Additional simple beginner-friendly Easy problems (IDs 11..22)
        list.add(createSimpleChallenge(11, "Difference of Two Numbers",
                "Read two integers on one line and print the first minus the second (a - b).",
                new String[]{"Read a and b.", "Subtract b from a.", "Print only the result."},
                new TestCase[]{
                        new TestCase("10 4", "6", true),
                        new TestCase("3 9", "-6", false),
                        new TestCase("0 0", "0", false)
                },
                "# Difference of Two Numbers\na, b = map(int, input().split())\n# Print a - b\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int a = sc.nextInt(), b = sc.nextInt();\n        // Print a - b\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    int a, b;\n    cin >> a >> b;\n    return 0;\n}\n"));

        list.add(createSimpleChallenge(12, "Multiply Two Numbers",
                "Read two integers on one line and print their product (a * b).",
                new String[]{"Read a and b.", "Multiply them using *.", "Use long in Java/C++ for larger values."},
                new TestCase[]{
                        new TestCase("6 7", "42", true),
                        new TestCase("-3 5", "-15", false),
                        new TestCase("0 99", "0", false)
                },
                "# Multiply Two Numbers\na, b = map(int, input().split())\n# Print a * b\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        long a = sc.nextLong(), b = sc.nextLong();\n        // Print a * b\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    long long a, b;\n    cin >> a >> b;\n    return 0;\n}\n"));

        list.add(createSimpleChallenge(13, "Square of a Number",
                "Read one integer n and print n squared (n * n).",
                new String[]{"Read n as an integer.", "Multiply n by itself.", "Negative numbers squared are positive."},
                new TestCase[]{
                        new TestCase("5", "25", true),
                        new TestCase("-4", "16", false),
                        new TestCase("0", "0", false)
                },
                "# Square of a Number\nn = int(input())\n# Print n * n\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        long n = sc.nextLong();\n        // Print n * n\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    long long n;\n    cin >> n;\n    return 0;\n}\n"));

        list.add(createSimpleChallenge(14, "Positive, Negative, or Zero",
                "Read an integer n and print POSITIVE if n > 0, NEGATIVE if n < 0, or ZERO if n == 0.",
                new String[]{"Check n > 0 first.", "Then check n < 0.", "Otherwise print ZERO."},
                new TestCase[]{
                        new TestCase("12", "POSITIVE", true),
                        new TestCase("-5", "NEGATIVE", false),
                        new TestCase("0", "ZERO", false)
                },
                "# Positive, Negative, or Zero\nn = int(input())\n# Print POSITIVE, NEGATIVE, or ZERO\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        // Print POSITIVE, NEGATIVE, or ZERO\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    int n;\n    cin >> n;\n    return 0;\n}\n"));

        list.add(createSimpleChallenge(15, "Absolute Value",
                "Read a single integer n and print its absolute value |n|.",
                new String[]{"If n < 0, print -n.", "Otherwise print n.", "Or use abs(n) / Math.abs(n)."},
                new TestCase[]{
                        new TestCase("-9", "9", true),
                        new TestCase("14", "14", false),
                        new TestCase("0", "0", false)
                },
                "# Absolute Value\nn = int(input())\n# Print |n|\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        // Print absolute value\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    int n;\n    cin >> n;\n    return 0;\n}\n"));

        list.add(createSimpleChallenge(16, "Sum from 1 to N",
                "Read a positive integer n and print the sum 1 + 2 + ... + n.",
                new String[]{"Use a for loop from 1 to n.", "Or use the formula n * (n + 1) / 2.", "Watch integer overflow for large n."},
                new TestCase[]{
                        new TestCase("5", "15", true),
                        new TestCase("1", "1", false),
                        new TestCase("10", "55", false)
                },
                "# Sum from 1 to N\nn = int(input())\n# Print 1 + 2 + ... + n\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        long n = sc.nextLong();\n        // Print sum from 1 to n\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    long long n;\n    cin >> n;\n    return 0;\n}\n"));

        list.add(createSimpleChallenge(17, "Count Vowels",
                "Read a single lowercase word and print the count of vowels (a, e, i, o, u).",
                new String[]{"Loop through each character in the word.", "Check if the character is one of a, e, i, o, u.", "Increment a counter and print it."},
                new TestCase[]{
                        new TestCase("codearena", "5", true),
                        new TestCase("sky", "0", false),
                        new TestCase("aeiou", "5", false)
                },
                "# Count Vowels\ns = input().strip()\n# Count vowels and print\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String s = sc.next();\n        // Count vowels and print\n    }\n}\n",
                "#include <iostream>\n#include <string>\nusing namespace std;\n\nint main() {\n    string s;\n    cin >> s;\n    return 0;\n}\n"));

        list.add(createSimpleChallenge(18, "String Length",
                "Read one line of text and print the total number of characters in it.",
                new String[]{"Read the full line without stripping internal spaces.", "Use len(s) in Python or s.length() in Java/C++.", "Print only the integer length."},
                new TestCase[]{
                        new TestCase("hello", "5", true),
                        new TestCase("hi there", "8", false),
                        new TestCase("a", "1", false)
                },
                "# String Length\ns = input()\n# Print len(s)\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String s = sc.nextLine();\n        // Print s.length()\n    }\n}\n",
                "#include <iostream>\n#include <string>\nusing namespace std;\n\nint main() {\n    string s;\n    getline(cin, s);\n    return 0;\n}\n"));

        list.add(createSimpleChallenge(19, "Swap Two Numbers",
                "Read two integers a and b on one line and print them swapped as 'b a' separated by a space.",
                new String[]{"Read a and b.", "Print b followed by a space and a.", "Do not add extra spaces at the end."},
                new TestCase[]{
                        new TestCase("3 8", "8 3", true),
                        new TestCase("-1 4", "4 -1", false),
                        new TestCase("5 5", "5 5", false)
                },
                "# Swap Two Numbers\na, b = map(int, input().split())\n# Print b a\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int a = sc.nextInt(), b = sc.nextInt();\n        // Print b + \" \" + a\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    int a, b;\n    cin >> a >> b;\n    return 0;\n}\n"));

        list.add(createSimpleChallenge(20, "Celsius to Fahrenheit",
                "Read an integer temperature in Celsius and print the integer Fahrenheit value using (c * 9 / 5) + 32.",
                new String[]{"Multiply c by 9 first, then integer-divide by 5.", "Add 32 to the result.", "Print the integer answer."},
                new TestCase[]{
                        new TestCase("0", "32", true),
                        new TestCase("100", "212", false),
                        new TestCase("25", "77", false)
                },
                "# Celsius to Fahrenheit\nc = int(input())\n# Print (c * 9 // 5) + 32\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int c = sc.nextInt();\n        // Print (c * 9 / 5) + 32\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    int c;\n    cin >> c;\n    return 0;\n}\n"));

        list.add(createSimpleChallenge(21, "Sum of Array",
                "Read integer n on line 1 and n space-separated integers on line 2. Print their sum.",
                new String[]{"Read n first.", "Loop n times adding each integer to total.", "Print total."},
                new TestCase[]{
                        new TestCase("4\n2 5 1 7", "15", true),
                        new TestCase("3\n-2 4 6", "8", false),
                        new TestCase("1\n42", "42", false)
                },
                "# Sum of Array\nn = int(input())\narr = list(map(int, input().split()))\n# Print sum\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        // Loop n times and print sum\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    int n;\n    cin >> n;\n    return 0;\n}\n"));

        list.add(createSimpleChallenge(22, "Count Digits",
                "Read a non-negative integer n and print how many digits it has.",
                new String[]{"Handle n = 0 carefully (it has 1 digit).", "Repeatedly divide n by 10 in a loop or check string length.", "Print only the digit count."},
                new TestCase[]{
                        new TestCase("12345", "5", true),
                        new TestCase("0", "1", false),
                        new TestCase("908", "3", false)
                },
                "# Count Digits\nn = input().strip()\n# Print digit count\n",
                "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        long n = sc.nextLong();\n        // Count digits and print\n    }\n}\n",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    long long n;\n    cin >> n;\n    return 0;\n}\n"));

        java.util.Collections.sort(list);
        return list;
    }

    private AlgorithmChallenge createSimpleChallenge(int id, String title, String description,
                                                     String[] hints, TestCase[] cases,
                                                     String pyTemplate, String javaTemplate, String cppTemplate) {
        AlgorithmChallenge ch = new AlgorithmChallenge(id, title, "Easy", description, hints, testCases(cases));
        ch.setTemplates(pyTemplate, javaTemplate, cppTemplate);
        return ch;
    }

    private List<TestCase> testCases(TestCase[] items) {
        List<TestCase> list = new ArrayList<>();
        for (int i = 0; i < items.length; i++) {
            list.add(items[i]);
        }
        return list;
    }

    private List<Submission> createDefaultSubmissions() {
        return new ArrayList<>();
    }

    private int[] parseIntTuple(String text, int size) {
        int[] out = new int[size];
        if (text == null || text.trim().isEmpty()) {
            return out;
        }
        String[] parts = text.split(",");
        for (int i = 0; i < Math.min(size, parts.length); i++) {
            try {
                out[i] = Integer.parseInt(parts[i].trim());
            } catch (NumberFormatException ignored) {
                out[i] = 0;
            }
        }
        return out;
    }

    private List<Integer> parseIntList(String text) {
        List<Integer> out = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            return out;
        }
        String[] parts = text.split(",");
        for (String p : parts) {
            try {
                if (!p.trim().isEmpty()) {
                    out.add(Integer.valueOf(Integer.parseInt(p.trim())));
                }
            } catch (NumberFormatException ignored) {
                // Skip invalid id
            }
        }
        return out;
    }

    private int[] parseIntArray(String text) {
        List<Integer> list = parseIntList(text);
        int[] out = new int[list.size()];
        for (int i = 0; i < list.size(); i++) {
            out[i] = list.get(i);
        }
        return out;
    }
}
