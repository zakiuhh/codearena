package com.codearena.service;

import com.codearena.exception.CompilerNotFoundException;
import com.codearena.exception.DataPersistenceException;
import com.codearena.exception.InvalidSubmissionException;
import com.codearena.model.Admin;
import com.codearena.model.AlgorithmChallenge;
import com.codearena.model.Challenge;
import com.codearena.model.Competitor;
import com.codearena.model.ContestMatch;
import com.codearena.model.DebugChallenge;
import com.codearena.model.DraftEntry;
import com.codearena.model.EvaluationResult;
import com.codearena.model.FeedbackEntry;
import com.codearena.model.HintCounter;
import com.codearena.model.Submission;
import com.codearena.model.TestCase;
import com.codearena.model.UserAccount;
import com.codearena.util.Constants;
import com.codearena.util.FormatUtils;
import com.codearena.util.SecurityUtils;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Central Arena manager demonstrating Aggregation of independent Users and Challenges,
 * polymorphic UserAccount/Challenge collections, JavaFX property bindings, and contest timer state.
 */
public class ArenaManager {

    private final PersistenceService persistenceService;
    private final CodeRunnerService codeRunnerService;

    private final List<UserAccount> users;
    private final List<Challenge> challenges;
    private final List<Submission> submissions;
    private final List<FeedbackEntry> feedbackEntries;

    private UserAccount currentUser;
    private Challenge activeChallenge;
    private String activeLanguage = "Python";
    private ContestMatch activeContestMatch;
    private Timeline contestTimer;

    // Draft code entries stored in an ArrayList instead of a Map (Chapter 7 linear search)
    private final List<DraftEntry> editorDrafts = new ArrayList<>();
    // Revealed hint counters stored in an ArrayList instead of a Map (Chapter 7 linear search)
    private final List<HintCounter> revealedHintCounters = new ArrayList<>();
    // Tracks the single verification check per (challenge, language)
    private final List<SingleCheckState> singleCheckStates = new ArrayList<>();

    // JavaFX Observable Properties for UI Bindings (Chapter 14)
    private final StringProperty scoreTextProperty = new SimpleStringProperty("0 pts");
    private final StringProperty rawScoreProperty = new SimpleStringProperty("0");
    private final StringProperty levelBadgeProperty = new SimpleStringProperty("Level 1");
    private final StringProperty initialsProperty = new SimpleStringProperty("CA");
    private final StringProperty clockTextProperty = new SimpleStringProperty(FormatUtils.formatClock(Constants.CONTEST_DURATION_SECONDS));
    private final IntegerProperty levelProperty = new SimpleIntegerProperty(1);
    private final IntegerProperty streakProperty = new SimpleIntegerProperty(0);
    private final BooleanProperty contestTimeUpProperty = new SimpleBooleanProperty(false);
    private final BooleanProperty showLineNumbersProperty = new SimpleBooleanProperty(true);

    private int displayClockSeconds = Constants.CONTEST_DURATION_SECONDS;

    public ArenaManager() throws DataPersistenceException {
        this.persistenceService = new PersistenceService();
        this.codeRunnerService = new CodeRunnerService();
        this.users = persistenceService.loadOrSeedUsers();
        this.challenges = persistenceService.loadOrSeedChallenges();
        this.submissions = persistenceService.loadOrSeedSubmissions();
        this.feedbackEntries = persistenceService.loadOrSeedFeedback();

        if (!challenges.isEmpty()) {
            this.activeChallenge = challenges.get(0);
        }
        startBackgroundClock();
    }

    private void startBackgroundClock() {
        contestTimer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (activeContestMatch != null && activeContestMatch.isActive()) {
                activeContestMatch.decrementSecond();
                clockTextProperty.set(FormatUtils.formatClock(activeContestMatch.getRemainingSeconds()));
                if (activeContestMatch.isTimeUp()) {
                    contestTimeUpProperty.set(true);
                }
            } else {
                if (displayClockSeconds > 0) {
                    displayClockSeconds--;
                }
                clockTextProperty.set(FormatUtils.formatClock(displayClockSeconds));
            }
        }));
        contestTimer.setCycleCount(Timeline.INDEFINITE);
        contestTimer.play();
    }

    public UserAccount authenticate(String username, String password) throws InvalidSubmissionException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new InvalidSubmissionException("EMPTY_AUTH", "Enter both username and password.");
        }
        String candidate = username.trim();
        String hash = SecurityUtils.sha256(password);
        for (UserAccount account : users) {
            if (account.getUsername().equalsIgnoreCase(candidate) && account.getPasswordHash().equals(hash)) {
                setCurrentUser(account);
                return account;
            }
        }
        throw new InvalidSubmissionException("BAD_CREDENTIALS", "Wrong username or password.");
    }

    /**
     * True when this profile has no administrator yet. A fresh installation
     * therefore opens the administrator setup form instead of the login form.
     */
    public boolean needsAdminSetup() {
        return !hasAdmin();
    }

    public boolean hasAdmin() {
        for (UserAccount account : users) {
            if (account instanceof Admin) {
                return true;
            }
        }
        return false;
    }

    /**
     * Creates the first administrator for this Windows user profile.
     * The method refuses to run once an administrator exists, so it cannot be
     * used to grant administrator privileges to ordinary registrations.
     */
    public Admin createInitialAdmin(String username, String password, String confirmation)
            throws InvalidSubmissionException, DataPersistenceException {
        if (hasAdmin()) {
            throw new InvalidSubmissionException(
                    "ADMIN_EXISTS",
                    "An administrator account already exists. Log in instead."
            );
        }

        String cleanUser = username == null ? "" : username.trim();
        SubmissionValidator.validateAdministratorCredentials(cleanUser, password, confirmation);

        for (UserAccount existing : users) {
            if (existing.getUsername().equalsIgnoreCase(cleanUser)) {
                throw new InvalidSubmissionException(
                        "DUPLICATE_USER",
                        "That username is already registered."
                );
            }
        }

        Admin admin = new Admin(cleanUser, SecurityUtils.sha256(password));
        users.add(admin);
        persistenceService.saveUsers(users);
        setCurrentUser(admin);
        return admin;
    }

    public Competitor registerStudent(String username, String password)
            throws InvalidSubmissionException, DataPersistenceException {
        String cleanUser = username == null ? "" : username.trim();
        SubmissionValidator.validateCredentialsForRegister(cleanUser, password);

        for (UserAccount existing : users) {
            if (existing.getUsername().equalsIgnoreCase(cleanUser)) {
                throw new InvalidSubmissionException("DUPLICATE_USER", "That username is already registered.");
            }
        }
        Competitor student = new Competitor(cleanUser, SecurityUtils.sha256(password));
        users.add(student);
        persistenceService.saveUsers(users);
        setCurrentUser(student);
        return student;
    }

    public void logout() {
        this.currentUser = null;
        this.activeContestMatch = null;
        this.contestTimeUpProperty.set(false);
    }

    public void setCurrentUser(UserAccount user) {
        this.currentUser = user;
        refreshObservableStats();
    }

    public UserAccount getCurrentUser() {
        return currentUser;
    }

    public void refreshObservableStats() {
        if (currentUser == null) {
            scoreTextProperty.set("0 pts");
            rawScoreProperty.set("0");
            levelBadgeProperty.set("Level 1");
            initialsProperty.set("CA");
            levelProperty.set(1);
            streakProperty.set(0);
            return;
        }
        initialsProperty.set(currentUser.getInitials());
        if (currentUser instanceof Competitor) {
            Competitor comp = (Competitor) currentUser;
            String formatted = FormatUtils.formatScore(comp.getScore());
            rawScoreProperty.set(formatted);
            scoreTextProperty.set(formatted + " pts");
            levelProperty.set(comp.getLevel());
            streakProperty.set(comp.getStreak());
            levelBadgeProperty.set("Level " + comp.getLevel());
        } else if (currentUser instanceof Admin) {
            rawScoreProperty.set("Admin");
            scoreTextProperty.set("Admin");
            levelBadgeProperty.set("Admin");
            levelProperty.set(99);
            streakProperty.set(0);
        }
    }

    public List<Challenge> getChallenges() {
        return new ArrayList<>(challenges);
    }

    public Challenge getActiveChallenge() {
        if (activeChallenge == null && !challenges.isEmpty()) {
            activeChallenge = challenges.get(0);
        }
        return activeChallenge;
    }

    public void setActiveChallenge(Challenge challenge) {
        this.activeChallenge = challenge;
    }

    public String getActiveLanguage() {
        return activeLanguage;
    }

    public void setActiveLanguage(String language) {
        if (SubmissionValidator.isSupportedLanguage(language)) {
            this.activeLanguage = language;
        }
    }

    public String getCodeDraft(Challenge challenge, String language) {
        if (challenge == null) {
            return "";
        }
        DraftEntry entry = findDraft(challenge.getId(), language);
        if (entry == null) {
            entry = new DraftEntry(challenge.getId(), language, challenge.getTemplate(language));
            editorDrafts.add(entry);
        }
        return entry.getCode();
    }

    public void saveCodeDraft(Challenge challenge, String language, String code) {
        if (challenge == null) {
            return;
        }
        DraftEntry entry = findDraft(challenge.getId(), language);
        if (entry == null) {
            editorDrafts.add(new DraftEntry(challenge.getId(), language, code));
        } else {
            entry.setCode(code);
        }
    }

    private DraftEntry findDraft(int challengeId, String language) {
        for (int i = 0; i < editorDrafts.size(); i++) {
            DraftEntry entry = editorDrafts.get(i);
            if (entry.matches(challengeId, language)) {
                return entry;
            }
        }
        return null;
    }

    public int getRevealedHintCount(Challenge challenge) {
        if (challenge == null) {
            return 0;
        }
        HintCounter counter = findHintCounter(challenge.getId());
        return counter == null ? 0 : counter.getCount();
    }

    public void unlockNextHint(Challenge challenge) {
        if (challenge == null) {
            return;
        }
        HintCounter counter = findHintCounter(challenge.getId());
        if (counter == null) {
            counter = new HintCounter(challenge.getId());
            revealedHintCounters.add(counter);
        }
        if (counter.getCount() < Constants.MAX_HINTS) {
            counter.increment();
        }
    }

    private HintCounter findHintCounter(int challengeId) {
        for (int i = 0; i < revealedHintCounters.size(); i++) {
            HintCounter counter = revealedHintCounters.get(i);
            if (counter.getChallengeId() == challengeId) {
                return counter;
            }
        }
        return null;
    }

    public Challenge getRecommendedChallenge() {
        Competitor comp = currentUser instanceof Competitor ? (Competitor) currentUser : null;
        if (comp != null) {
            if (comp.getLevel() >= 2) {
                for (Challenge ch : challenges) {
                    if ("Balanced Brackets".equalsIgnoreCase(ch.getTitle()) && !comp.hasSolvedProblem(ch.getId())) {
                        return ch;
                    }
                }
            }
            for (Challenge ch : challenges) {
                if (!comp.hasSolvedProblem(ch.getId()) && "Medium".equals(ch.getDifficulty()) && comp.getLevel() >= 2) {
                    return ch;
                }
            }
            for (Challenge ch : challenges) {
                if (!comp.hasSolvedProblem(ch.getId())) {
                    return ch;
                }
            }
        }
        return challenges.isEmpty() ? null : challenges.get(0);
    }

    public EvaluationResult runSample(Challenge challenge, String language, String code)
            throws InvalidSubmissionException, CompilerNotFoundException {
        SubmissionValidator.validateCodeSubmission(challenge, language, code, false, false);
        int hintsUsed = getRevealedHintCount(challenge);

        SingleCheckState state = getOrCreateCheckState(challenge.getId(), language);
        if (!code.equals(state.lastCheckedCode)) {
            state.lastCheckedCode = code;
            state.passed = false;
        }

        EvaluationResult result = codeRunnerService.execute(challenge, language, code, true, 0, hintsUsed);
        state.passed = result.getVerdict() == EvaluationResult.Verdict.PASSED;
        return result;
    }

    public boolean canSubmitCode(Challenge challenge, String language, String code) {
        if (challenge == null || code == null || code.trim().isEmpty()) {
            return false;
        }
        if (challenge.getTestCases().isEmpty()) {
            return false;
        }
        SingleCheckState state = findCheckState(challenge.getId(), language);
        return state != null && code.equals(state.lastCheckedCode) && state.passed;
    }

    private SingleCheckState findCheckState(int challengeId, String language) {
        for (int i = 0; i < singleCheckStates.size(); i++) {
            SingleCheckState st = singleCheckStates.get(i);
            if (st.challengeId == challengeId && st.language.equalsIgnoreCase(language)) {
                return st;
            }
        }
        return null;
    }

    private SingleCheckState getOrCreateCheckState(int challengeId, String language) {
        SingleCheckState existing = findCheckState(challengeId, language);
        if (existing != null) {
            return existing;
        }
        SingleCheckState created = new SingleCheckState(challengeId, language);
        singleCheckStates.add(created);
        return created;
    }

    /**
     * Pass/fail state for the single verification case of one challenge/language.
     */
    private static class SingleCheckState {
        final int challengeId;
        final String language;
        String lastCheckedCode = "";
        boolean passed = false;

        SingleCheckState(int challengeId, String language) {
            this.challengeId = challengeId;
            this.language = language;
        }
    }

    public EvaluationResult submitSolution(Challenge challenge, String language, String code, boolean inContest)
            throws InvalidSubmissionException, CompilerNotFoundException, DataPersistenceException {
        boolean timeUp = inContest && activeContestMatch != null && activeContestMatch.isTimeUp();
        SubmissionValidator.validateCodeSubmission(challenge, language, code, timeUp, true);

        int hintsUsed = getRevealedHintCount(challenge);
        EvaluationResult raw = codeRunnerService.execute(challenge, language, code, false, hintsUsed);

        boolean isAccepted = raw.getVerdict() == EvaluationResult.Verdict.ACCEPTED;
        boolean leveledUp = false;
        int newLevel = currentUser instanceof Competitor ? ((Competitor) currentUser).getLevel() : 1;

        if (currentUser instanceof Competitor) {
            Competitor comp = (Competitor) currentUser;
            int awarded = isAccepted ? raw.getEarnedPoints() : 0;
            comp.recordAttempt(isAccepted, challenge.getId(), language, awarded);
            if (isAccepted) {
                leveledUp = comp.checkAndApplyLevelUp();
            }
            newLevel = comp.getLevel();
            refreshObservableStats();
        }

        if (isAccepted && inContest && activeContestMatch != null) {
            activeContestMatch.markSolvedById(challenge.getId());
        }

        if (currentUser != null) {
            Submission sub = new Submission(
                    currentUser.getUsername(),
                    challenge,
                    language,
                    raw.getVerdict(),
                    isAccepted ? raw.getEarnedPoints() : 0,
                    raw.getTotalElapsedMs()
            );
            submissions.add(0, sub);
            persistenceService.saveSubmissions(submissions);
            persistenceService.saveUsers(users);
        }

        return new EvaluationResult(
                raw.getVerdict(),
                raw.getTestResults(),
                raw.getDiagnosticMessage(),
                raw.getTotalElapsedMs(),
                raw.getBasePoints(),
                hintsUsed,
                raw.getHintPenalty(),
                raw.getEarnedPoints(),
                leveledUp,
                newLevel,
                false
        );
    }

    public Challenge getNextChallengeAfter(Challenge current) {
        if (challenges.isEmpty()) {
            return null;
        }
        Competitor comp = currentUser instanceof Competitor ? (Competitor) currentUser : null;
        int idx = challenges.indexOf(current);
        for (int offset = 1; offset <= challenges.size(); offset++) {
            Challenge candidate = challenges.get((idx + offset) % challenges.size());
            if (comp == null || !comp.hasSolvedProblem(candidate.getId())) {
                return candidate;
            }
        }
        return challenges.get((idx + 1) % challenges.size());
    }

    public Challenge addChallenge(String type, String title, String difficulty, String description,
                                  String[] hints, String testCasesBlock)
            throws InvalidSubmissionException, DataPersistenceException {
        if (title == null || title.trim().isEmpty()) {
            throw new InvalidSubmissionException("EMPTY_TITLE", "Problem title is required.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new InvalidSubmissionException("EMPTY_DESC", "Problem description is required.");
        }
        List<TestCase> parsedTests = SubmissionValidator.parseTestCasesBlock(testCasesBlock);
        int id = Challenge.peekNextId();
        Challenge created = "Debug".equalsIgnoreCase(type)
                ? new DebugChallenge(id, title.trim(), difficulty, description.trim(), hints, parsedTests)
                : new AlgorithmChallenge(id, title.trim(), difficulty, description.trim(), hints, parsedTests);

        challenges.add(created);
        persistenceService.saveChallenges(challenges);
        return created;
    }

    public void deleteChallenge(Challenge challenge) throws DataPersistenceException {
        if (challenge != null && challenges.remove(challenge)) {
            if (challenge.equals(activeChallenge)) {
                activeChallenge = challenges.isEmpty() ? null : challenges.get(0);
            }
            persistenceService.saveChallenges(challenges);
        }
    }

    public List<Competitor> getSortedCompetitors(Competitor.SortCriteria criteria) {
        List<Competitor> list = new ArrayList<>();
        for (UserAccount u : users) {
            if (u instanceof Competitor) { // Chapter 11: instanceof & safe downcasting
                Competitor c = (Competitor) u;
                if (c.getScore() > 0 || c.getAccepted() > 0) {
                    list.add(c);
                }
            }
        }
        for (int i = 0; i < list.size() - 1; i++) {
            int best = i;
            for (int j = i + 1; j < list.size(); j++) {
                if (list.get(j).compareBy(list.get(best), criteria) < 0) {
                    best = j;
                }
            }
            if (best != i) {
                Competitor temp = list.get(i);
                list.set(i, list.get(best));
                list.set(best, temp);
            }
        }
        return list;
    }

    public List<Competitor> getAllStudents() {
        List<Competitor> list = new ArrayList<>();
        for (UserAccount u : users) {
            if (u instanceof Competitor) {
                list.add((Competitor) u);
            }
        }
        return list;
    }

    public void removeStudent(Competitor student) throws DataPersistenceException {
        if (student == null) {
            return;
        }
        boolean removed = false;
        for (int i = users.size() - 1; i >= 0; i--) {
            UserAccount u = users.get(i);
            if (u instanceof Competitor
                    && u.getUsername().equalsIgnoreCase(student.getUsername())) {
                users.remove(i);
                removed = true;
            }
        }
        if (removed) {
            for (int i = submissions.size() - 1; i >= 0; i--) {
                Submission s = submissions.get(i);
                if (s.getUsername().equalsIgnoreCase(student.getUsername())) {
                    submissions.remove(i);
                }
            }
            persistenceService.saveUsers(users);
            persistenceService.saveSubmissions(submissions);
        }
    }

    public int getTotalSubmissionCount() {
        return submissions.size();
    }

    public List<Submission> getSubmissionsForUser(String username) {
        if (username == null || username.isEmpty()) {
            return new ArrayList<>();
        }
        List<Submission> out = new ArrayList<>();
        for (Submission s : submissions) {
            if (s.getUsername().equalsIgnoreCase(username)) {
                out.add(s);
            }
        }
        return out;
    }

    public List<Submission> getSubmissionsForCurrentUser() {
        if (currentUser == null) {
            return new ArrayList<>();
        }
        List<Submission> out = new ArrayList<>();
        for (Submission s : submissions) {
            if (s.getUsername().equalsIgnoreCase(currentUser.getUsername())) {
                out.add(s);
            }
        }
        return out;
    }

    public void submitFeedback(int rating, String comment)
            throws InvalidSubmissionException, DataPersistenceException {
        if (comment == null || comment.trim().isEmpty()) {
            throw new InvalidSubmissionException("EMPTY_FEEDBACK", "Please write what we should improve before sending.");
        }
        String user = currentUser == null ? "guest" : currentUser.getUsername();
        feedbackEntries.add(0, new FeedbackEntry(user, rating, comment.trim()));
        persistenceService.saveFeedback(feedbackEntries);
    }

    public List<FeedbackEntry> getFeedbackEntries() {
        return new ArrayList<>(feedbackEntries);
    }

    public String exportCurrentUserReport() throws DataPersistenceException {
        UserAccount target = currentUser != null ? currentUser : new Competitor("guest", "");
        return persistenceService.exportProgressReport(target, getSubmissionsForCurrentUser());
    }

    public ContestMatch startOrResumeContest() {
        if (activeContestMatch == null || !activeContestMatch.isActive()) {
            int count = Math.min(5, challenges.size());
            Challenge[] picked = new Challenge[count];
            for (int i = 0; i < count; i++) {
                picked[i] = challenges.get(i);
            }
            activeContestMatch = new ContestMatch(currentUser, picked);
            // Preserve current display clock if already counting down, else full 30:00
            activeContestMatch.setRemainingSeconds(displayClockSeconds > 0 ? displayClockSeconds : Constants.CONTEST_DURATION_SECONDS);
        }
        activeContestMatch.setActive(true);
        contestTimeUpProperty.set(activeContestMatch.isTimeUp());
        clockTextProperty.set(FormatUtils.formatClock(activeContestMatch.getRemainingSeconds()));
        return activeContestMatch;
    }

    public ContestMatch getActiveContestMatch() {
        return activeContestMatch;
    }

    public void endContest() {
        if (activeContestMatch != null) {
            int rem = activeContestMatch.getRemainingSeconds();
            displayClockSeconds = rem > 0 ? rem : Constants.CONTEST_DURATION_SECONDS;
            activeContestMatch.setActive(false);
        }
        contestTimeUpProperty.set(false);
        clockTextProperty.set(FormatUtils.formatClock(displayClockSeconds));
    }

    public void restartContestTimer() {
        if (activeContestMatch != null) {
            activeContestMatch.restartTimer();
            displayClockSeconds = Constants.CONTEST_DURATION_SECONDS;
            contestTimeUpProperty.set(false);
            clockTextProperty.set(FormatUtils.formatClock(Constants.CONTEST_DURATION_SECONDS));
        }
    }

    public void simulateContestTimeUpForPreview() {
        if (activeContestMatch != null) {
            activeContestMatch.setRemainingSeconds(0);
            contestTimeUpProperty.set(true);
            clockTextProperty.set("00:00");
        }
    }

    public int countSolvedInPracticeBank() {
        if (!(currentUser instanceof Competitor)) {
            return 0;
        }
        Competitor comp = (Competitor) currentUser;
        int count = 0;
        for (Challenge ch : challenges) {
            if (comp.hasSolvedProblem(ch.getId())) {
                count++;
            }
        }
        return count;
    }

    public StringProperty scoreTextProperty() {
        return scoreTextProperty;
    }

    public StringProperty rawScoreProperty() {
        return rawScoreProperty;
    }

    public StringProperty levelBadgeProperty() {
        return levelBadgeProperty;
    }

    public StringProperty initialsProperty() {
        return initialsProperty;
    }

    public StringProperty clockTextProperty() {
        return clockTextProperty;
    }

    public IntegerProperty levelProperty() {
        return levelProperty;
    }

    public IntegerProperty streakProperty() {
        return streakProperty;
    }

    public BooleanProperty contestTimeUpProperty() {
        return contestTimeUpProperty;
    }

    public BooleanProperty showLineNumbersProperty() {
        return showLineNumbersProperty;
    }

    public void shutdown() {
        if (contestTimer != null) {
            contestTimer.stop();
        }
    }
}
