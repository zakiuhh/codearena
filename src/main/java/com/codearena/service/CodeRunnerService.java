package com.codearena.service;

import com.codearena.exception.CompilerNotFoundException;
import com.codearena.model.Challenge;
import com.codearena.model.EvaluationResult;
import com.codearena.model.TestCase;
import com.codearena.model.TestCaseResult;
import com.codearena.util.Constants;

import com.codearena.util.AppPaths;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Real local code compiler and runner for Python, Java, and C++ (Chapters 5, 10, 12).
 * Automatically discovers compilers/interpreters in project-local folders (compilers/, tools/)
 * as well as system PATH and standard install directories, injecting portable bin/ folders
 * into ProcessBuilder PATH so project-local toolchains work without global PATH changes.
 */
public class CodeRunnerService {

    private static final String[] LOCAL_TOOL_ROOTS = {"compilers", "tools", "runtime"};

    public EvaluationResult execute(Challenge challenge, String language, String code,
                                    boolean sampleOnly, int hintsUsed) throws CompilerNotFoundException {
        return execute(challenge, language, code, sampleOnly, 0, hintsUsed);
    }

    /**
     * Runs the challenge's single verification case. The {@code caseIndex}
     * parameter is kept for source compatibility and is ignored.
     */
    public EvaluationResult execute(Challenge challenge, String language, String code,
                                    boolean sampleOnly, int caseIndex, int hintsUsed) throws CompilerNotFoundException {
        if (code == null || code.trim().isEmpty()) {
            return new EvaluationResult(
                    EvaluationResult.Verdict.CODE_EMPTY,
                    new TestCaseResult[0],
                    "Type a solution before pressing Run or Submit.",
                    0,
                    challenge.getMaxPoints(),
                    0,
                    0,
                    false,
                    1,
                    sampleOnly
            );
        }

        List<TestCase> allCases = challenge.getTestCases();
        if (allCases.isEmpty()) {
            return new EvaluationResult(
                    EvaluationResult.Verdict.FAILED,
                    new TestCaseResult[0],
                    "This challenge has no test case configured.",
                    0,
                    challenge.getMaxPoints(),
                    0,
                    0,
                    false,
                    1,
                    sampleOnly
            );
        }

        // Every problem now has exactly one verification case.
        List<TestCase> targetCases = new ArrayList<>();
        targetCases.add(allCases.get(0));

        File tempDir = null;
        try {
            tempDir = createRunDirectory();
            return runInWorkspace(tempDir, challenge, language, code, targetCases, sampleOnly, 0, 1, hintsUsed);
        } catch (CompilerNotFoundException ex) {
            throw ex;
        } catch (IOException ex) {
            return new EvaluationResult(
                    EvaluationResult.Verdict.RUNTIME_ERROR,
                    new TestCaseResult[0],
                    "Workspace setup error: " + ex.getMessage(),
                    0,
                    challenge.getMaxPoints(),
                    0,
                    0,
                    false,
                    1,
                    sampleOnly
            );
        } finally {
            cleanupDirectory(tempDir);
        }
    }

    private EvaluationResult runInWorkspace(File tempDir, Challenge challenge, String language, String code,
                                            List<TestCase> targetCases, boolean sampleOnly,
                                            int startCaseIndex, int totalChallengeCases, int hintsUsed)
            throws CompilerNotFoundException, IOException {

        List<String> runCommand;
        String extraBinDir = null;

        if ("Python".equalsIgnoreCase(language)) {
            String pythonCmd = resolvePythonExecutable();
            if (pythonCmd == null) {
                throw new CompilerNotFoundException("python", "Python", "python --version", null);
            }
            extraBinDir = parentDirIfAbsolute(pythonCmd);
            File src = new File(tempDir, "solution.py");
            writeTextFile(src, code);
            runCommand = command(new String[]{pythonCmd, src.getAbsolutePath()});
        } else if ("Java".equalsIgnoreCase(language)) {
            String javacCmd = resolveJavaTool("javac");
            String javaCmd = resolveJavaTool("java");
            if (javacCmd == null || javaCmd == null) {
                throw new CompilerNotFoundException("javac", "Java", "javac -version", null);
            }
            extraBinDir = parentDirIfAbsolute(javacCmd);
            File src = new File(tempDir, "Main.java");
            writeTextFile(src, code);
            CompileOutcome compile = runCompile(tempDir, command(new String[]{javacCmd, src.getAbsolutePath()}), extraBinDir);
            if (!compile.isSuccess()) {
                return new EvaluationResult(
                        EvaluationResult.Verdict.COMPILATION_ERROR,
                        new TestCaseResult[0],
                        compile.getMessage(),
                        compile.getElapsedMs(),
                        challenge.getMaxPoints(),
                        0,
                        0,
                        false,
                        1,
                        sampleOnly
                );
            }
            runCommand = command(new String[]{javaCmd, "-cp", tempDir.getAbsolutePath(), "Main"});
        } else {
            String gppCmd = resolveCppCompiler();
            if (gppCmd == null) {
                throw new CompilerNotFoundException("g++", "C++", "g++ --version", null);
            }
            extraBinDir = parentDirIfAbsolute(gppCmd);
            File src = new File(tempDir, "main.cpp");
            File exe = new File(tempDir, isWindows() ? "main.exe" : "main.out");
            writeTextFile(src, code);
            CompileOutcome compile = runCompile(tempDir,
                    command(new String[]{
                        gppCmd, "-std=c++17", "-O2",
                        src.getAbsolutePath(), "-o", exe.getAbsolutePath()
                    }),
                    extraBinDir);
            if (!compile.isSuccess()) {
                return new EvaluationResult(
                        EvaluationResult.Verdict.COMPILATION_ERROR,
                        new TestCaseResult[0],
                        compile.getMessage(),
                        compile.getElapsedMs(),
                        challenge.getMaxPoints(),
                        0,
                        0,
                        false,
                        1,
                        sampleOnly
                );
            }
            runCommand = command(new String[]{exe.getAbsolutePath()});
        }

        TestCaseResult[] results = new TestCaseResult[targetCases.size()];
        long totalMs = 0;
        boolean allPassed = true;

        for (int i = 0; i < targetCases.size(); i++) {
            TestCase tc = targetCases.get(i);
            ProcessRunOutcome outcome = runSingleTest(tempDir, runCommand, tc.getInput(), extraBinDir);
            totalMs += outcome.getElapsedMs();

            if (outcome.isTimedOut()) {
                return new EvaluationResult(
                        EvaluationResult.Verdict.TIME_LIMIT_EXCEEDED,
                        trimResults(results, i),
                        "Stopped after " + Constants.EXECUTION_TIMEOUT_SECONDS + " seconds",
                        totalMs,
                        challenge.getMaxPoints(),
                        0,
                        0,
                        false,
                        1,
                        sampleOnly
                );
            }
            if (outcome.getExitCode() != 0) {
                String err = outcome.getStderr().isEmpty() ? "Process exited with code " + outcome.getExitCode() : outcome.getStderr();
                return new EvaluationResult(
                        EvaluationResult.Verdict.RUNTIME_ERROR,
                        trimResults(results, i),
                        err.trim(),
                        totalMs,
                        challenge.getMaxPoints(),
                        0,
                        0,
                        false,
                        1,
                        sampleOnly
                );
            }

            String expectedNorm = normalizeOutput(tc.getExpectedOutput());
            String actualNorm = normalizeOutput(outcome.getStdout());
            boolean passed = expectedNorm.equals(actualNorm);
            if (!passed) {
                allPassed = false;
            }
            results[i] = new TestCaseResult(
                    sampleOnly ? (startCaseIndex + 1) : (i + 1),
                    sampleOnly ? (startCaseIndex == 0) : tc.isSample(),
                    passed,
                    tc.getInput(),
                    expectedNorm,
                    actualNorm,
                    outcome.getElapsedMs()
            );
        }

        int basePoints = challenge.getMaxPoints();
        int hintPenalty = challenge.calculateHintPenalty(basePoints, hintsUsed);
        int earned = allPassed ? challenge.calculateScore(hintsUsed) : 0;

        EvaluationResult.Verdict verdict;
        if (allPassed) {
            verdict = sampleOnly ? EvaluationResult.Verdict.PASSED : EvaluationResult.Verdict.ACCEPTED;
        } else {
            verdict = EvaluationResult.Verdict.FAILED;
        }

        return new EvaluationResult(
                verdict,
                results,
                allPassed ? "All tests passed." : "One or more test cases failed.",
                totalMs,
                basePoints,
                hintsUsed,
                hintPenalty,
                earned,
                false,
                1,
                sampleOnly,
                startCaseIndex + 1,
                totalChallengeCases
        );
    }

    private CompileOutcome runCompile(File workingDir, List<String> command, String extraBinDir) throws IOException {
        long start = System.currentTimeMillis();
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(workingDir);
        prependToProcessPath(pb, extraBinDir);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        StringBuffer output = new StringBuffer();
        Thread reader = readStreamAsync(process.getInputStream(), output);
        try {
            boolean finished = process.waitFor(15, TimeUnit.SECONDS);
            reader.join(1000);
            long elapsed = System.currentTimeMillis() - start;
            if (!finished) {
                process.destroyForcibly();
                return new CompileOutcome(false, "Compilation timed out.", elapsed);
            }
            boolean ok = process.exitValue() == 0;
            return new CompileOutcome(ok, output.toString().trim(), elapsed);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
            return new CompileOutcome(false, "Compilation interrupted.", System.currentTimeMillis() - start);
        }
    }

    private ProcessRunOutcome runSingleTest(File workingDir, List<String> command, String stdin, String extraBinDir) throws IOException {
        long start = System.currentTimeMillis();
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(workingDir);
        prependToProcessPath(pb, extraBinDir);
        Process process = pb.start();

        StringBuffer stdoutBuf = new StringBuffer();
        StringBuffer stderrBuf = new StringBuffer();
        Thread outThread = readStreamAsync(process.getInputStream(), stdoutBuf);
        Thread errThread = readStreamAsync(process.getErrorStream(), stderrBuf);

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8))) {
            if (stdin != null && !stdin.isEmpty()) {
                writer.write(stdin);
                if (!stdin.endsWith("\n")) {
                    writer.newLine();
                }
            }
            writer.flush();
        } catch (IOException ignored) {
            // Process may exit early before reading stdin
        }

        try {
            boolean finished = process.waitFor(Constants.EXECUTION_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            long elapsed = Math.max(1, System.currentTimeMillis() - start);
            if (!finished) {
                process.destroyForcibly();
                return new ProcessRunOutcome(-1, "", "", true, elapsed);
            }
            outThread.join(1000);
            errThread.join(1000);
            return new ProcessRunOutcome(
                    process.exitValue(),
                    stdoutBuf.toString(),
                    stderrBuf.toString(),
                    false,
                    elapsed
            );
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
            return new ProcessRunOutcome(-1, "", "Execution interrupted.", false, System.currentTimeMillis() - start);
        }
    }

    private void prependToProcessPath(ProcessBuilder pb, String extraBinDir) {
        if (extraBinDir == null || extraBinDir.isEmpty()) {
            return;
        }
        Map<String, String> env = pb.environment();
        String pathKey = "PATH";
        for (String key : env.keySet()) {
            if ("PATH".equalsIgnoreCase(key)) {
                pathKey = key;
                break;
            }
        }
        String current = env.getOrDefault(pathKey, "");
        if (!current.contains(extraBinDir)) {
            env.put(pathKey, extraBinDir + File.pathSeparator + current);
        }
    }

    private String parentDirIfAbsolute(String exePath) {
        if (exePath == null) {
            return null;
        }
        File f = new File(exePath);
        if (f.isAbsolute() && f.getParentFile() != null) {
            return f.getParentFile().getAbsolutePath();
        }
        return null;
    }

    private Thread readStreamAsync(InputStream stream, StringBuffer target) {
        Thread thread = new Thread(() -> {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                boolean first = true;
                while ((line = br.readLine()) != null) {
                    if (!first) {
                        target.append('\n');
                    }
                    target.append(line);
                    first = false;
                }
            } catch (IOException ignored) {
                // Stream closed when process ends
            }
        });
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    private String resolveJavaTool(String toolName) {
        String exeName = isWindows() ? toolName + ".exe" : toolName;
        String local = findInLocalToolRoots(exeName);
        if (local != null && isCommandAvailable(local)) {
            return local;
        }
        String javaHome = System.getProperty("java.home");
        if (javaHome != null && !javaHome.isEmpty()) {
            File candidate = new File(javaHome + File.separator + "bin" + File.separator + exeName);
            if (candidate.exists() && candidate.isFile() && isCommandAvailable(candidate.getAbsolutePath())) {
                return candidate.getAbsolutePath();
            }
        }
        return resolveExecutable(new String[]{toolName});
    }

    private String resolvePythonExecutable() {
        String exeName = isWindows() ? "python.exe" : "python3";
        String local = findInLocalToolRoots(exeName);
        if (local != null && isPythonWorking(local)) {
            return local;
        }
        if (isWindows()) {
            String[] systemGuesses = {
                    "C:\\Program Files\\Python313\\python.exe",
                    "C:\\Program Files\\Python312\\python.exe",
                    "C:\\Program Files\\Python311\\python.exe",
                    "C:\\msys64\\ucrt64\\bin\\python.exe",
                    "C:\\msys64\\mingw64\\bin\\python.exe"
            };
            for (String path : systemGuesses) {
                if (new File(path).isFile() && isPythonWorking(path)) {
                    return path;
                }
            }
        }
        for (String cmd : new String[]{"python", "python3", "py"}) {
            if (isPythonWorking(cmd)) {
                return cmd;
            }
        }
        return null;
    }

    private String resolveCppCompiler() {
        String[] localNames = isWindows() ? new String[]{"g++.exe", "clang++.exe"} : new String[]{"g++", "clang++"};
        for (String name : localNames) {
            String local = findInLocalToolRoots(name);
            if (local != null && isCommandAvailable(local)) {
                return local;
            }
        }
        if (isWindows()) {
            String[] systemGuesses = {
                    "C:\\msys64\\ucrt64\\bin\\g++.exe",
                    "C:\\msys64\\mingw64\\bin\\g++.exe",
                    "C:\\msys64\\clang64\\bin\\clang++.exe",
                    "C:\\mingw64\\bin\\g++.exe"
            };
            for (String path : systemGuesses) {
                if (new File(path).isFile() && isCommandAvailable(path)) {
                    return path;
                }
            }
        }
        return resolveExecutable(new String[]{"g++", "clang++"});
    }

    private String findInLocalToolRoots(String targetFileName) {
        // Packaged installs use a writable per-user tools folder. Development
        // mode resolves the same API to the project's local tools directory.
        File userTools = AppPaths.getToolsDirectory();
        if (userTools.exists() && userTools.isDirectory()) {
            File found = searchFileDepth(userTools, targetFileName, 4);
            if (found != null) {
                return found.getAbsolutePath();
            }
        }

        for (String rootName : LOCAL_TOOL_ROOTS) {
            File root = new File(rootName);
            if (root.exists() && root.isDirectory()) {
                File found = searchFileDepth(root, targetFileName, 4);
                if (found != null) {
                    return found.getAbsolutePath();
                }
            }
        }
        return null;
    }

    private File searchFileDepth(File dir, String targetName, int maxDepth) {
        if (maxDepth < 0 || dir == null || !dir.isDirectory()) {
            return null;
        }
        File direct = new File(dir, targetName);
        if (direct.exists() && direct.isFile()) {
            return direct;
        }
        if (maxDepth == 0) {
            return null;
        }
        File[] children = dir.listFiles();
        if (children == null) {
            return null;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                File match = searchFileDepth(child, targetName, maxDepth - 1);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }

    private String resolveExecutable(String[] candidates) {
        for (int i = 0; i < candidates.length; i++) {
            String cmd = candidates[i];
            if (isCommandAvailable(cmd)) {
                return cmd;
            }
        }
        return null;
    }

    private boolean isPythonWorking(String cmd) {
        try {
            ProcessBuilder pb = new ProcessBuilder(cmd, "-c", "print(1)");
            prependToProcessPath(pb, parentDirIfAbsolute(cmd));
            pb.redirectErrorStream(true);
            Process p = pb.start();
            StringBuffer buf = new StringBuffer();
            Thread t = readStreamAsync(p.getInputStream(), buf);
            boolean ok = p.waitFor(2, TimeUnit.SECONDS);
            if (!ok) {
                p.destroyForcibly();
                return false;
            }
            t.join(500);
            return p.exitValue() == 0 && "1".equals(buf.toString().trim());
        } catch (IOException | InterruptedException ex) {
            return false;
        }
    }

    private boolean isCommandAvailable(String cmd) {
        try {
            ProcessBuilder pb = new ProcessBuilder(cmd, "--version");
            prependToProcessPath(pb, parentDirIfAbsolute(cmd));
            pb.redirectErrorStream(true);
            Process p = pb.start();
            boolean ok = p.waitFor(2, TimeUnit.SECONDS);
            if (!ok) {
                p.destroyForcibly();
                return false;
            }
            return p.exitValue() == 0;
        } catch (IOException | InterruptedException ex) {
            return false;
        }
    }

    private static String normalizeOutput(String raw) {
        if (raw == null) {
            return "";
        }
        String[] lines = raw.replace("\r\n", "\n").split("\n", -1);
        StringBuilder sb = new StringBuilder();
        int lastNonEmpty = lines.length - 1;
        while (lastNonEmpty >= 0 && lines[lastNonEmpty].trim().isEmpty()) {
            lastNonEmpty--;
        }
        for (int i = 0; i <= lastNonEmpty; i++) {
            if (i > 0) {
                sb.append('\n');
            }
            sb.append(lines[i].stripTrailing());
        }
        return sb.toString();
    }

    private static TestCaseResult[] trimResults(TestCaseResult[] arr, int count) {
        TestCaseResult[] out = new TestCaseResult[count];
        for (int i = 0; i < count; i++) {
            out[i] = arr[i];
        }
        return out;
    }

    private static boolean isWindows() {
        String os = System.getProperty("os.name", "");
        return os.toLowerCase().contains("win");
    }

    private File createRunDirectory() throws IOException {
    File base = AppPaths.getRunsDirectory();

    if (!base.exists() && !base.mkdirs()) {
        throw new IOException("Unable to create runs directory.");
    }

    if (!base.isDirectory()) {
        throw new IOException("Runs path is not a directory.");
    }

    return java.nio.file.Files
            .createTempDirectory(base.toPath(), "run_")
            .toFile();
}

    private void writeTextFile(File file, String text) throws IOException {
        PrintWriter writer = null;
        try {
            writer = new PrintWriter(file, "UTF-8");
            writer.print(text);
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    private List<String> command(String[] parts) {
        List<String> cmd = new ArrayList<>();
        for (int i = 0; i < parts.length; i++) {
            cmd.add(parts[i]);
        }
        return cmd;
    }

    private static void cleanupDirectory(File dir) {
        if (dir == null) {
            return;
        }
        File[] files = dir.listFiles();
        if (files != null) {
            for (int i = 0; i < files.length; i++) {
                files[i].delete();
            }
        }
        dir.delete();
    }
}
