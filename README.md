<p align="center">
  <img src="packaging/codearena.ico" alt="CodeArena Logo" width="100">
</p>

<h1 align="center"> CodeArena </h1>

<h3 align="center"><b>An offline desktop coding-practice and contest arena built with Java and JavaFX.</b></h3>

<p align="center">Write a solution in <b>Python, Java, or C++</b>, run it against a sample test, submit it for points, climb levels, and compete on a leaderboard, all on your own machine with no internet and no database.</p>

<p align="center">
    <img src="https://img.shields.io/badge/Java-JDK-orange?logo=openjdk&logoColor=white">
    <img src="https://img.shields.io/badge/UI-JavaFX-blue">
    <img src="https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white">
    <img src="https://img.shields.io/badge/Platform-Windows-0078D6?logo=windows&logoColor=white">
    <img src="https://img.shields.io/badge/Storage-Local%20CSV%20files-lightgrey">
    <img src="https://img.shields.io/badge/Status-Semester%20Project-success">
</p>

---

## Table of Contents

- [1. Overview](#1-overview)
- [2. Key Features](#2-key-features)
- [3. Screens at a Glance](#3-screens-at-a-glance)
- [4. Tech Stack](#4-tech-stack)
- [5. Getting Started](#5-getting-started)
  - [5.1 Prerequisites](#51-prerequisites)
  - [5.2 Downloads](#52-downloads)
  - [5.3 Clone and run](#52-clone-and-run)
  - [5.4 First launch: create the administrator](#53-first-launch-create-the-administrator)
  - [5.5 Build a Windows installer](#54-build-a-windows-installer)
  - [5.6 Bundled tools folder (optional)](#55-bundled-tools-folder-optional)
- [6. How to Use CodeArena](#6-how-to-use-codearena)
  - [6.1 Student guide](#61-student-guide)
  - [6.2 Administrator guide](#62-administrator-guide)
  - [6.3 Keyboard shortcuts](#63-keyboard-shortcuts)
- [7. Game Rules and Scoring](#7-game-rules-and-scoring)
- [8. Contest Mode](#8-contest-mode)
- [9. The Seeded Problem Bank](#9-the-seeded-problem-bank)
- [10. Architecture](#10-architecture)
  - [10.1 Six layers](#101-six-layers)
  - [10.2 Dependency rules](#102-dependency-rules)
  - [10.3 What happens when you click Submit](#103-what-happens-when-you-click-submit)
  - [10.4 Class overview](#104-class-overview)
- [11. How Code Is Judged](#11-how-code-is-judged)
- [12. Data Storage and File Formats](#12-data-storage-and-file-formats)
- [13. Project Structure](#13-project-structure)
- [14. Object-Oriented and Data-Structure Concepts Demonstrated](#14-object-oriented-and-data-structure-concepts-demonstrated)
- [15. Security Notes](#15-security-notes)
- [16. Known Limitations and Honest Caveats](#16-known-limitations-and-honest-caveats)
- [17. Troubleshooting](#17-troubleshooting)
- [18. Customising the App](#18-customising-the-app)
- [19. Live Links](#19-live-links)
- [20. Team](#19-team)
- [21. License](#20-license)

---

## 1. Overview

CodeArena is a single-window desktop application for learning to solve programming problems the way competitive programmers do. A student registers, picks a problem, writes code in an in-app editor, presses **Run** to test it against a sample, and then **Submit** to earn points. Points build up into levels, levels into a ranking, and a timed **Contest Mode** adds pressure.

An administrator manages the problem bank and the student roster.

Everything runs locally:

- **No server, no account on the internet, no database.** All data lives in four plain `|`-separated text files you can open in Notepad.
- **Real compilers.** The app compiles and runs your code using the Python, JDK, and `g++` tools installed on your computer.
- **Offline by design.** Nothing is sent anywhere.

The project is organised into 52 Java files across six layers (app, exception, util, model, service, ui) with a strict one-way dependency flow, so the codebase stays readable and each class has one clear job.

---

## 2. Key Features

### For students

- **Three languages**: write solutions in Python, Java, or C++. Each problem remembers a separate draft per language, so switching languages never loses work.
- **Run before you Submit**: the Run button tests your code against the sample case and never awards points. Submit stays locked until *this exact code* has passed Run.
- **Hint system**: three hints per problem. Each revealed hint costs points, but you can never drop below 50% of the base score.
- **Levels and streaks**: solve three distinct new problems to level up. Re-solving an old problem cannot farm levels.
- **Leaderboard** with a podium for the top three and a sortable table (score, accuracy, problems solved).
- **Timed Contest Mode**: five problems, a 30-minute countdown, a live sidebar, and a time-up state.
- **Profile dialog**: stats, submission history with language filter, default language, line-number toggle, and log out.
- **Progress report**: export a plain-text report of your progress.
- **Friendly errors**: a compiler-missing screen with step-by-step install help, plus a diagnostic page that explains the difference between compile errors, runtime errors, and time limits.
- **Feedback form**: send a 1 to 5 rating and a comment.

### For administrators

- **First-run administrator setup**: no default admin password exists anywhere in the project.
- **Problem bank manager**: add Algorithm or Debug problems (Debug pays 25% more), choose difficulty, write hints, and define the test case. Delete problems at any time.
- **Student management**: search, sort (name, score, level), view per-student details and recent submissions, and remove a student account.
- **Overview tiles**: registered students, ranked scorers, total submissions, and average score.
- **Feedback summary**: average rating and every comment, newest first.

### Engineering highlights

- Responsive 1920x1080 design that scales down to smaller screens (never scales above 100%).
- Observable JavaFX properties bind the top bar (clock, score, level, avatar) to live state.
- Temp-folder code execution with a 5-second run limit, a 15-second compile limit, and automatic cleanup.
- Automatic discovery of Python, Java, and C++ toolchains, including local `tools/` folders and common Windows install paths.
- Strict loading for accounts and problems (never silently drops them) and forgiving loading for history and feedback.

---

## 3. Screens at a Glance

CodeArena has **11 screens**. All are created once at startup and swapped in and out by a central router, so unsaved editor text survives navigation.

| Screen | Who sees it | Purpose |
|---|---|---|
| **Auth** | Everyone | Login, student registration, and first-run administrator setup |
| **Home** | Logged in | Recommended problem, score, streak ring, top-5 leaderboard preview, language bars, recent submissions |
| **Practice** | Logged in | Problem carousel, statement, hints, code editor, Run/Submit, output cards |
| **Contest** | Logged in | Timed arena with problem sidebar, countdown, inline results |
| **Leaderboard** | Logged in | Podium (top 3) and sortable ranking table |
| **Admin** | Admin only | Add/delete problems, feedback summary |
| **Student Management** | Admin only | Roster, search, sort, detail card, remove student |
| **Report & Feedback** | Students | Progress tiles, save report, send feedback |
| **Accepted** | After an accepted submit | Celebration card with points breakdown and level-up banner |
| **Compiler Missing** | On missing tool | Install instructions and fallback language button |
| **Feedback States** | Help page | Examples of compile error, runtime error, time limit, and empty code |

> **Add your own screenshots here.** Create a `docs/screenshots/` folder, then reference images like:
>
> `![Practice screen](docs/screenshots/practice.png)`

---

## 4. Tech Stack

| Area | Technology |
|---|---|
| Language | Java |
| UI toolkit | JavaFX (plain layout code, one CSS file, no FXML) |
| Build tool | Maven (`mvn javafx:run`) |
| Packaging | `jpackage` (WiX on Windows), producing `dist\CodeArena-Setup.exe` |
| Storage | Plain-text, pipe-separated files (no database) |
| Password hashing | SHA-256 (`MessageDigest`), unsalted (see [Security Notes](#15-security-notes)) |
| Fonts | Space Grotesk (headings), Inter (body), JetBrains Mono (code) |
| Judged languages | Python 3, Java, C++17 (`g++`) |

The project is deliberately **dependency-light**: apart from JavaFX there are no third-party libraries.

---

## 5. Getting Started

### 5.1 Prerequisites

To run the app and judge all three languages you need:

| Requirement | Why | Verify with |
|---|---|---|
| **JDK** (with JavaFX available through Maven) | Build and run the app, and judge Java solutions | `javac -version` |
| **Apache Maven** | Build and run during development | `mvn -version` |
| **Python 3** (optional, for Python solutions) | Judge Python code | `python --version` |
| **g++ / MinGW-w64 / MSYS2** (optional, for C++ solutions) | Judge C++ code | `g++ --version` |
| **WiX Toolset** (optional, only to build the installer) | Required by `jpackage` on Windows | see [5.4](#54-build-a-windows-installer) |

You only need the toolchains for the languages you want to use. If one is missing, the app shows a helpful screen instead of crashing.

> The in-app help screen mentions installing a full JDK 27 if the bundled one is not enough. Check the project's `pom.xml` for the exact Java and JavaFX versions the project is configured for.

### 5.2 Downloads

Download the Windows Installer Directly by two Ways:
- Download it from [Releases](https://github.com/zakiuhh/codearena/releases/)
- Download it directly from [here](https://github.com/zakiuhh/codearena/releases/download/v1.0.0/CodeArena-Win-x86_x64-Setup.exe)

### 5.3 Clone and run

```bash
git clone https://github.com/zakiuhh/codearena.git
cd codearena
mvn javafx:run
```

In development mode the app stores everything next to the project:

```
data/        users.csv, problems.csv, submissions.csv, feedback.csv
data/runs/   temporary compile-and-run folders (auto-cleaned)
tools/       optional bundled compilers
```

On the first run, `problems.csv`, `submissions.csv`, and `feedback.csv` are created automatically. The challenge bank (22 problems) is generated by the code.

> **Why is there a `CodeArenaLauncher` class?** Some JDK and JavaFX combinations complain about "missing JavaFX runtime components" when the class that extends `Application` is also the class named on the command line. `CodeArenaLauncher` is a tiny non-JavaFX class whose only job is to call `CodeArenaApp.main(args)`.

### 5.4 First launch: create the administrator

A fresh install has **no admin account and no default password**. The first screen you see is **"Create the administrator account"**, and you cannot switch to Login or Register until it is done.

| Field | Rule |
|---|---|
| Username | 3 to 20 characters: letters, digits, underscore |
| Password | At least **8** characters |
| Confirm password | Must match |

After that, students can register themselves from the login screen (username rules above, password of at least **4** characters).

To reset the app to first-run state, **delete `users.csv`**. Do **not** create an empty one: an existing file with no valid users is treated as corruption and the app refuses to start (see [Troubleshooting](#17-troubleshooting)).

### 5.5 Build a Windows installer

The packaged build uses `jpackage` (with the WiX Toolset on Windows) and produces:

```
dist\CodeArena-Setup.exe
```

The packaged launcher passes `-Dcodearena.packaged=true`. That one property switches every path to a per-user writable location:

```
%APPDATA%\CodeArena\data\users.csv
%APPDATA%\CodeArena\data\problems.csv
%APPDATA%\CodeArena\data\submissions.csv
%APPDATA%\CodeArena\data\feedback.csv
%APPDATA%\CodeArena\data\runs\
%APPDATA%\CodeArena\tools\
```

On the first packaged launch the default problem bank is copied from the bundled resource `/default-data/problems.csv`. Users, submissions, and feedback always start empty. Two Windows users on the same PC get separate progress.

### 5.6 Bundled tools folder (optional)

If compilers are not on the system `PATH`, you can drop them into a local tools folder and the app will find them:

- Searched local roots: `tools/`, `compilers/`, `runtime/` (searched up to four folders deep)
- Windows fallbacks tried automatically: `C:\Program Files\Python313\`, `Python312`, `Python311`, `C:\msys64\ucrt64\bin`, `C:\msys64\mingw64\bin`
- Finally the bare commands: `python`, `python3`, `py`, `g++`, `clang++`, `javac`, `java`

Every candidate is **verified by actually running it** (for example `python -c "print(1)"` or `g++ --version`) with a 2-second timeout before it is trusted.

---

## 6. How to Use CodeArena

### 6.1 Student guide

1. **Register** with a username and a password (4 or more characters), then you land on Home.
2. **Pick a problem**: press **Start problem** on the recommended card, or click any pill in the Practice carousel.
3. **Choose a language** (Python, Java, or C++). A starter template is loaded the first time.
4. **Write your solution** in the editor. Each language keeps its own draft per problem.
5. **Press Run** (or `Ctrl+Enter`). The sample test runs. A green **PASSED** card unlocks Submit; a red card shows `Input`, `Expected`, and `Got` so you can see the difference.
6. **Press Submit** to be judged for points. On success you get the **Accepted** celebration card with a full points breakdown.
7. **Use hints if stuck**: click a locked hint row. It reveals the next hint and reduces the points you can earn on that problem.
8. **Level up** by solving three different new problems in a row of progress (the streak ring on Home shows `n/3`).
9. **Check the leaderboard**, open your **profile** (avatar button) for history and settings, or send **feedback**.

**Practice tips**

- Java solutions must contain a class named `Main` (for example `public class Main`). The starter template already does this.
- Input comes through standard input and answers go to standard output.
- If you edit even one character after a passing Run, Submit locks again until you Run once more.

### 6.2 Administrator guide

**Adding a problem** (Admin screen):

1. Choose a difficulty: Easy, Medium, or Hard.
2. Tick **Debug challenge (1.25x pts)** if it is a debug-style problem.
3. Enter a title, a description, and up to three hints.
4. Write the test case in this exact shape:

   ```
   3 5
   ===
   8
   ```

   Input goes **before** the `===` line and the expected output goes **after** it. Multi-line input is fine.
5. Press **Add problem**. The bank is saved immediately.

**Other admin tools**

- **Delete** any problem from the problem-bank list. Past submissions keep a title snapshot, so history stays readable.
- **Show feedback summary** displays the average rating and every comment.
- **Student Management**: type to search by username, sort by Name, Score, or Level, select a student for a detail card with metrics and recent submissions, and **Remove student account** (this also clears that student's submissions).

> Each problem has **exactly one** test case in this build. The admin form still parses extra blocks separated by `---`, but only the first block is kept.

### 6.3 Keyboard shortcuts

| Shortcut | Where | Action |
|---|---|---|
| `Ctrl` + `Enter` | Code editor | Run the sample test |
| `Tab` | Code editor | Insert four spaces (does not move focus) |
| Click the timer pill | Top bar | Enter Contest Mode |
| `Shift` + click the contest clock | Contest | Preview the time-up state (reviewer shortcut) |
| `Ctrl` + `Shift` + `T` | Contest | Preview the time-up state (reviewer shortcut) |

---

## 7. Game Rules and Scoring

### Base points

| Difficulty | Base points | Debug challenge (x1.25) |
|---|---:|---:|
| Easy | 100 | 125 |
| Medium | 200 | 250 |
| Hard | 300 | 375 |

### Hint penalties

- Hint 1 costs `floor(base x 0.16)`.
- Each extra hint costs `ceil(base x 0.17)`.
- You always keep **at least 50%** of the base.
- A maximum of **3 hints** can be revealed.
- Hints belong to the **problem**, not the language: revealing one in Python also costs you in Java.
- A **failed** submit earns 0, so hints only cost you when you actually earn points.

Points you **keep**:

| Base | 0 hints | 1 hint | 2 hints | 3 hints (floor) |
|---:|---:|---:|---:|---:|
| 100 | 100 | 84 | 67 | 50 |
| 200 | 200 | 168 | 134 | 100 |
| 300 | 300 | 252 | 201 | 150 |

Debug challenges compute the penalty on the boosted base. For example, a Debug Easy with one hint keeps `125 - floor(20.0) = 105`.

### Run versus Submit

| | Run | Submit |
|---|---|---|
| Tests | Sample case only | Full judging |
| Verdict on success | `PASSED` | `ACCEPTED` |
| Awards points | No | Yes |
| Counts as an attempt | No | Yes (accepted or not) |
| Saved to history | No | Yes |
| Allowed after contest time-up | Yes | No |

### Levels and streaks

- Each accepted **new** problem adds 1 to your streak.
- At a streak of **3** you level up and the streak resets to 0.
- Re-solving an already-solved problem still adds points but does **not** move the streak, so levels cannot be farmed.
- Failed attempts do not reset the streak.

### Accuracy

`accuracy = round(accepted x 100 / attempts)` (0% when there are no attempts).

### Rank tiers

| Tier | Condition (level **or** score) |
|---|---|
| Grandmaster | level 4 or more, or score 3000 or more |
| Gold Challenger | level 3, or score 1800 or more |
| Silver Coder | level 2, or score 900 or more |
| Bronze Novice | otherwise |

### Leaderboard ordering

Sort by the chosen metric (descending), then by score (descending), then by username (A to Z, case-insensitive). Students with **zero score and zero accepted solutions** are not ranked (they still appear in Student Management).

---

## 8. Contest Mode

Contest Mode is a focused, full-screen arena (the navigation bar is hidden).

- **Problems**: the first five challenges in the problem list, in file order (this is not random; with the seeded bank these are IDs 1 to 5).
- **Clock**: 30 minutes (1800 seconds). A 1-second background timeline owns the time; the screen repaints twice per second.
- **Sidebar**: each problem shows a status pill: **Solved** (green), **Working** (blue), or **Open** (grey).
- **Run and Submit**: same gate as practice (the exact code must pass Run first), with results shown in a thin inline strip.
- **Accepted in a contest** shows `ACCEPTED! +N EXP` inline rather than the full celebration screen.
- **Time up**: the clock turns red, a banner appears, and **Submit is disabled**. Run still works. **Start 30-min contest** restarts the timer.
- **End contest** pauses the match, stores the remaining time on the top-bar clock, and returns Home.

> **Heads-up:** the contest clock is seeded from the top-bar "display clock", which starts counting down as soon as the app launches. If you enter Contest Mode 4 minutes 30 seconds after launch, the contest starts at 25:30 rather than 30:00. If the display clock has already reached 0, the contest starts at a full 30:00.

---

## 9. The Seeded Problem Bank

The default bank contains **22 problems** (the file order places all Easy problems first, then Medium, then Hard):

| ID | Title | Difficulty | Points |
|---:|---|---|---:|
| 1 | Sum of Two Numbers | Easy | 100 |
| 2 | Even or Odd | Easy | 100 |
| 3 | Reverse a String | Easy | 100 |
| 4 | Palindrome | Easy | 100 |
| 5 | Maximum of Three | Easy | 100 |
| 6 | Factorial | Easy | 100 |
| 7 | Prime Number | Medium | 200 |
| 8 | Nth Fibonacci | Medium | 200 |
| 9 | Balanced Brackets | Medium | 200 |
| 10 | Longest Increasing Subsequence | Hard | 300 |
| 11 | Difference of Two Numbers | Easy | 100 |
| 12 | Multiply Two Numbers | Easy | 100 |
| 13 | Square of a Number | Easy | 100 |
| 14 | Positive, Negative, or Zero | Easy | 100 |
| 15 | Absolute Value | Easy | 100 |
| 16 | Sum from 1 to N | Easy | 100 |
| 17 | Count Vowels | Easy | 100 |
| 18 | String Length | Easy | 100 |
| 19 | Swap Two Numbers | Easy | 100 |
| 20 | Celsius to Fahrenheit | Easy | 100 |
| 21 | Sum of Array | Easy | 100 |
| 22 | Count Digits | Easy | 100 |

Every problem ships with a description, three hints, a test case, and starter templates for Python, Java, and C++.

---

## 10. Architecture

### 10.1 Six layers

```
┌─────────────────────────────────────────────────────────────┐
│  app        CodeArenaApp, CodeArenaLauncher                 │  starts the show
├─────────────────────────────────────────────────────────────┤
│  ui.views   Auth, Home, Practice, Contest, Leaderboard,     │  what you see
│             Admin, StudentManagement, ReportFeedback,       │
│             Accepted, CompilerMissing, FeedbackStates       │
├─────────────────────────────────────────────────────────────┤
│  ui         SceneRouter, ThemePalette                       │  navigation + colours
│  ui.components  TopNavBar, UiFactory, CodeEditorPane,       │  reusable widgets
│                 DonutProgressRing, ProfileHistoryDialog     │
├─────────────────────────────────────────────────────────────┤
│  service    ArenaManager, CodeRunnerService,                │  rules + work
│             PersistenceService, SubmissionValidator,        │
│             ScoreCalculator, CompileOutcome, ProcessRunOutcome│
├─────────────────────────────────────────────────────────────┤
│  model      UserAccount, Competitor, Admin, Challenge,      │  data shapes
│             AlgorithmChallenge, DebugChallenge, TestCase,   │
│             TestCaseResult, EvaluationResult, Submission,   │
│             ContestMatch, FeedbackEntry, DraftEntry,        │
│             HintCounter, EvaluatableTask, Scorable, Exportable│
├─────────────────────────────────────────────────────────────┤
│  util / exception                                           │  helpers + typed errors
└─────────────────────────────────────────────────────────────┘
```

### 10.2 Dependency rules

- A **view** may call `ArenaManager`. Views never read CSV files and never start processes.
- **`ArenaManager`** may call `PersistenceService`, `CodeRunnerService`, and the model classes.
- **Model** classes may call `util` helpers. A model never calls a view.
- **`SceneRouter`** creates the views, calls their `refresh()`, and enforces access guards (students cannot reach admin screens; admins see Student Management instead of Feedback).

### 10.3 What happens when you click Submit

```
click Submit
  -> PracticeView.handleSubmit()
      -> ArenaManager.saveCodeDraft(...)            state
      -> ArenaManager.submitSolution(...)           rules + scoring
          -> SubmissionValidator.validate...        input rules
          -> CodeRunnerService.execute(...)         compile / run / judge
          -> Competitor.recordAttempt(...)          progress
          -> Competitor.checkAndApplyLevelUp()      level
          -> PersistenceService.saveSubmissions()   disk
          -> PersistenceService.saveUsers()         disk
      -> SceneRouter.showAcceptedCelebration(...)   UI
```

Every feature follows the same shape: a view collects input, the manager applies rules and changes state, a service does the heavy work or disk write, and the view refreshes from the manager.

### 10.4 Class overview

| Class | Package | Responsibility |
|---|---|---|
| `CodeArenaApp` | app | JavaFX entry point: loads fonts, builds the manager and router, sizes the window, applies the scale wrapper |
| `ArenaManager` | service | The brain: accounts, challenges, submissions, feedback, drafts, hints, check states, contest, clock |
| `CodeRunnerService` | service | Writes code to a temp folder, compiles, runs, compares output |
| `PersistenceService` | service | Reads and writes the four data files, seeds the bank, exports reports |
| `SubmissionValidator` | service | Validates code, credentials, and the admin test-block format |
| `ScoreCalculator` | service | Static scoring and rank-tier helpers |
| `Challenge` (+ `AlgorithmChallenge`, `DebugChallenge`) | model | A problem: hints, test case, templates, scoring |
| `UserAccount` (+ `Competitor`, `Admin`) | model | People who can log in; students carry all the game stats |
| `ContestMatch` | model | One timed contest session |
| `EvaluationResult` | model | The full result of a Run or Submit |
| `SceneRouter` | ui | Owns every view, swaps screens, enforces role guards |
| `ThemePalette`, `UiFactory` | ui | Colours, fonts, and reusable builders (cards, badges, buttons) |
| `TopNavBar`, `CodeEditorPane`, `DonutProgressRing`, `ProfileHistoryDialog` | ui.components | Reusable widgets |

---

## 11. How Code Is Judged

`CodeRunnerService` is the real engine.

1. **Empty code** returns `CODE_EMPTY` immediately.
2. A **temp folder** is created under `data/runs/`.
3. The source file is written: `solution.py` (Python), `Main.java` (Java), or `main.cpp` (C++).
4. **Compile** (Java: `javac`; C++: `g++ -std=c++17 -O2`) with a 15-second limit. Failures return `COMPILATION_ERROR` with the compiler's message.
5. **Run** with the test input on standard input, with a **5-second** limit. Output and error streams are drained on separate threads so a chatty program cannot deadlock.
6. **Compare** the normalised output with the expected output.
7. The temp folder is **always deleted** in a `finally` block.

### Output comparison

Ignored: Windows versus Unix line endings, trailing blank lines, and trailing spaces at the end of each line.
**Not** ignored: leading spaces, blank lines in the middle, letter case, extra words. For example, `Yes` does not match `YES`.

### Verdicts

| Verdict | Meaning |
|---|---|
| `ACCEPTED` | Submit passed the test |
| `PASSED` | Run passed the sample (no points) |
| `FAILED` | Ran, but the output did not match |
| `COMPILATION_ERROR` | The compiler rejected the code |
| `RUNTIME_ERROR` | The program crashed or exited with a non-zero code |
| `TIME_LIMIT_EXCEEDED` | Took longer than 5 seconds |
| `CODE_EMPTY` | The editor was blank |

---

## 12. Data Storage and File Formats

Four plain-text files hold everything. Fields are separated by `|`. Lines starting with `#` are comments, and blank lines are skipped. Text containing `|`, backslashes, or newlines is escaped (`|` becomes `\p`, newline becomes `\n`, backslash becomes `\\`).

| File | Holds | Load policy |
|---|---|---|
| `users.csv` | Accounts and student stats | **Strict**: a bad row stops startup |
| `problems.csv` | The challenge bank | **Strict**: a bad row stops startup |
| `submissions.csv` | Every Submit result | Forgiving: bad rows are skipped |
| `feedback.csv` | Ratings and comments | Forgiving: bad rows are skipped |

### `users.csv`

```
# id|role|username|passwordHash|createdDate|...
1|Admin|zaki|<64-char SHA-256 hex>|2026-12-11|Platform Administration
2|Competitor|student1|<64-char SHA-256 hex>|2026-12-11|1240|2|2|84|8|6|4,1,1|1,3,7,9|100,84,200
```

Competitor columns after the first five: `score | level | streak | lastAcceptedPoints | attempts | accepted | python,java,cpp | solvedProblemIds | recentMatchScores`.

### `problems.csv`

```
# id|type|title|difficulty|description|h1|h2|h3|testCases|py|java|cpp
```

`type` is `Algorithm` or `Debug`. The test block uses `===` between input and expected output (and `---` between multiple blocks; only the first is kept).

### `submissions.csv`

```
# submissionId|username|challengeId|title|language|verdict|points|ms|timestamp
```

The challenge **title is stored as a snapshot** so history stays readable even if the problem is later deleted. Verdicts are stored as enum names, so renaming an enum constant would silently drop old rows.

### `feedback.csv`

```
# username|rating|comment|timestamp
```

Ratings are clamped to 1 to 5.

### Progress report

"Save report" writes `report_<username>.txt` into the data folder. Unsafe characters in the username are replaced with `_`, so a name like `../evil` cannot escape the folder.

---

## 13. Project Structure

```
src/main/java/com/codearena/
├── app/                     2 files
│   ├── CodeArenaApp.java
│   └── CodeArenaLauncher.java
├── exception/               3 files
│   ├── CompilerNotFoundException.java
│   ├── DataPersistenceException.java
│   └── InvalidSubmissionException.java
├── util/                    5 files
│   ├── AppPaths.java
│   ├── ArrayAlgorithms.java
│   ├── Constants.java
│   ├── FormatUtils.java
│   └── SecurityUtils.java
├── model/                  17 files
│   ├── Admin.java
│   ├── AlgorithmChallenge.java
│   ├── Challenge.java
│   ├── Competitor.java
│   ├── ContestMatch.java
│   ├── DebugChallenge.java
│   ├── DraftEntry.java
│   ├── EvaluatableTask.java
│   ├── EvaluationResult.java
│   ├── Exportable.java
│   ├── FeedbackEntry.java
│   ├── HintCounter.java
│   ├── Scorable.java
│   ├── Submission.java
│   ├── TestCase.java
│   ├── TestCaseResult.java
│   └── UserAccount.java
├── service/                 7 files
│   ├── ArenaManager.java
│   ├── CodeRunnerService.java
│   ├── CompileOutcome.java
│   ├── PersistenceService.java
│   ├── ProcessRunOutcome.java
│   ├── ScoreCalculator.java
│   └── SubmissionValidator.java
└── ui/                      18 files
    ├── SceneRouter.java
    ├── ThemePalette.java
    ├── components/
    │   ├── CodeEditorPane.java
    │   ├── DonutProgressRing.java
    │   ├── ProfileHistoryDialog.java
    │   ├── TopNavBar.java
    │   └── UiFactory.java
    └── views/
        ├── AcceptedView.java
        ├── AdminView.java
        ├── AuthView.java
        ├── CompilerMissingView.java
        ├── ContestView.java
        ├── FeedbackStatesView.java
        ├── HomeView.java
        ├── LeaderboardView.java
        ├── PracticeView.java
        ├── ReportFeedbackView.java
        └── StudentManagementView.java

src/main/resources/
├── css/codearena.css         single stylesheet
├── fonts/                    Space Grotesk, Inter, JetBrains Mono (TTF)
└── default-data/problems.csv seed bank used by the packaged build

data/      (created at runtime in development)
tools/     (optional bundled compilers)
```

**Size:** 52 Java files, roughly 9,900 physical lines.

---

## 14. Object-Oriented and Data-Structure Concepts Demonstrated

This project doubles as a practical showcase of core course concepts:

| Concept | Where it appears |
|---|---|
| **Inheritance** | `UserAccount` to `Competitor` / `Admin`; `EvaluatableTask` to `Challenge` to `AlgorithmChallenge` / `DebugChallenge` |
| **Polymorphism** | `canManageProblems()` drives role checks; `getMaxPoints()` is overridden by `DebugChallenge` for the 1.25x bonus |
| **Interfaces** | `Exportable` (CSV row and report), `Scorable` (max points and score calculation), `Comparable` on `Competitor` and `Challenge` |
| **Abstract classes** | `EvaluatableTask`, `Challenge` |
| **Encapsulation and defensive copying** | Getters return copies of hints, test cases, and arrays |
| **Method overloading** | `UiFactory.badge(text, tone)` and `badge(text, bgHex, fgHex)`; multiple `EvaluationResult` constructors |
| **Custom checked exceptions** | `InvalidSubmissionException` (with error codes), `DataPersistenceException`, `CompilerNotFoundException` |
| **Static counters** | Auto-increment ids for users, challenges, and submissions with a restart-safe "bump to max+1" pattern |
| **`equals` / `hashCode` / `clone`** | `UserAccount`, `Challenge`, `Competitor`, `TestCase` |
| **Enums** | `Verdict`, `ProblemStatus`, `Route`, `BadgeTone`, `SortCriteria` |
| **Observer pattern** | JavaFX `Property` bindings feed the top bar |
| **Arrays and searching/sorting** | `ArrayAlgorithms` (linear search, binary search, selection sort, insertion sort); selection sort ranks competitors |
| **ArrayList linear search** | Drafts, hint counters, and check states are lists of small objects |
| **File I/O** | `Scanner` and `PrintWriter` over UTF-8 text files |
| **Process control** | `ProcessBuilder`, reader threads, and timeouts |
| **Aggregation vs composition** | `ArenaManager` aggregates users; a `Challenge` owns its `TestCase` |

---

## 15. Security Notes

- Passwords are stored as **unsalted SHA-256** hashes, never as plain text. This is fine for a local classroom tool and stops casual reading of `users.csv`, but it is **not** production-grade. A real system should use a salted, slow hash such as bcrypt, scrypt, or Argon2.
- Login returns the same message ("Wrong username or password.") for an unknown user and a bad password, so usernames cannot be enumerated.
- There is **no default administrator**. The setup form refuses to run once an admin exists, so a student cannot grant themselves admin rights.
- Administrator passwords must be at least 8 characters; student passwords at least 4.
- Report filenames are sanitised to prevent writing outside the data folder.
- **Submitted code runs on your machine with your permissions.** CodeArena does not sandbox it. Only run code you trust.
- Drafts and hint counters are not cleared on log out, so on a shared Windows account the next user could see them. The packaged build stores data per Windows user to avoid this.

---

## 16. Known Limitations and Honest Caveats

Everything below is documented behaviour, not a hidden bug:

1. **Only the first test case is used.** The parser and admin form accept several, but each problem keeps one, so judging is a single check rather than a full suite.
2. **The contest clock is seeded from the launch clock**, so a contest can start below 30:00.
3. **The practice hint label** shows `ceil(base x 0.17)` for every hint, while the first hint actually costs `floor(base x 0.16)` (one point off on a 100-point problem). The real scoring is in `Challenge`.
4. **Zero-activity students are hidden from the leaderboard** (they still appear in Student Management).
5. **Saves rewrite whole files with no lock.** A crash mid-write could truncate a file. Back up `users.csv` and `problems.csv` before experimenting.
6. **In-memory stats change before saving.** If a save fails during Submit, the running session can be ahead of the file until the next successful save.
7. **`endContest` leaves the old match referenced** as inactive; the next start builds a fresh match.
8. **The Accepted screen mentions Hard problems at level 3**, but Hard problems are not actually blocked at lower levels.
9. **The Feedback States page is a static demo**; its cards never reflect real results.
10. **Register mode has no password confirmation** (a deliberate simplification for student accounts). The admin setup does require it.
11. **`AlgorithmChallenge.evaluate()` and `DebugChallenge.evaluate()` do not run code.** They satisfy the abstract contract; real judging is `CodeRunnerService.execute`.
12. **Java solutions must use a class named `Main`.**
13. **Windows-first.** The tool discovery and packaging are written for Windows, though development mode may work elsewhere if the toolchains are on `PATH`.

---

## 17. Troubleshooting

| Problem | Likely cause and fix |
|---|---|
| **"CodeArena Initialization Error" and the app exits** | A data file is corrupt. `users.csv` and `problems.csv` are loaded strictly. Fix or restore the file, or delete `users.csv` to return to first-run. |
| **Reset to first run** | Delete `users.csv`. Do **not** leave an empty file in its place. |
| **"X was not found" screen** | The compiler is missing or not on `PATH`. Install it (Python 3 with "Add to PATH", a JDK, or MinGW-w64 / MSYS2), verify with `python --version`, `javac -version`, or `g++ --version`, or drop the tools into the `tools/` folder. Then press **Try again**. |
| **Submit is greyed out** | Press **Run** first. The sample must pass for *exactly* the code now in the editor and the selected language. |
| **"Missing JavaFX runtime components" on launch** | Start through `CodeArenaLauncher` or use `mvn javafx:run`. |
| **Java error: "Java solutions need a class"** | Use `public class Main` in the Java tab. |
| **Output is `FAILED` but looks correct** | Check capitalisation, leading spaces, and blank lines in the middle of the output. Trailing spaces and trailing blank lines are ignored. |
| **`TIME LIMIT EXCEEDED`** | The program ran longer than 5 seconds, often an endless loop or a very slow method. |
| **Fonts look plain** | Font files in `resources/fonts/` are missing or failed to load. The app falls back to a system font and still works. |
| **Window looks too big or too small** | The UI is designed at 1920x1080 and scales down on smaller screens; it never scales above 100%. |
| **Leftover folders in `data/runs/`** | A file may have been locked by a just-killed process on Windows. They are harmless and can be deleted. |
| **A student is missing from the leaderboard** | They have no score and no accepted solutions yet. Check Student Management. |

---

## 18. Customising the App

| Goal | Where to look |
|---|---|
| Window size, scoring, hint rules, timeouts, contest length, colours | `util/Constants.java` and `ui/ThemePalette.java` |
| Hint penalty formula or Debug bonus | `model/Challenge.java`, `model/DebugChallenge.java` |
| Password hashing | `util/SecurityUtils.java` |
| Validation rules or the test-block format | `service/SubmissionValidator.java` |
| Compile and run behaviour, compiler discovery | `service/CodeRunnerService.java` |
| What gets saved, or the file columns | `service/PersistenceService.java` and each model's `toCsvRow` |
| Login, register, admin setup | `service/ArenaManager.java`, `ui/views/AuthView.java` |
| Practice or contest flow | `ui/views/PracticeView.java`, `ui/views/ContestView.java`, `model/ContestMatch.java` |
| Leaderboard columns and sorting | `ui/views/LeaderboardView.java`, `Competitor.compareBy` |
| Which screen appears when, and role guards | `ui/SceneRouter.java` |
| The seed problem bank | `PersistenceService.createDefaultChallenges()` (development) or `src/main/resources/default-data/problems.csv` (packaged) |

---

## 19. Live Links

Here are the Live Links of this Project:
[Documentation](https://zakiuhh.github.io/codearena) // [GitHub Repository](https://github.com/zakiuhh/codearena)

---

## 20. Team

This project was designed and built by our group:

| Name | Roll Number |
|---|---|
|[**Eishaal Masood**](https://github.com/eishaalmasood) | SP26-BCS-034 |
| [**Faiza Alam**](https://github.com/faeizah149) | SP26-BCS-103 |
| [**Zaki Ul Hassan**](https://github.com/zakiuhh) | SP26-BCS-048 |

---

## 21. License

MIT. See [`LICENSE`](LICENSE).

---

<p align="center"><b>CodeArena</b>: one problem, three languages, no internet.</p>
