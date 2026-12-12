package com.codearena.ui.views;

import com.codearena.exception.CompilerNotFoundException;
import com.codearena.exception.DataPersistenceException;
import com.codearena.exception.InvalidSubmissionException;
import com.codearena.model.Challenge;
import com.codearena.model.ContestMatch;
import com.codearena.model.EvaluationResult;
import com.codearena.model.TestCase;
import com.codearena.model.TestCaseResult;
import com.codearena.service.ArenaManager;
import com.codearena.ui.SceneRouter;
import com.codearena.ui.ThemePalette;
import com.codearena.ui.components.CodeEditorPane;
import com.codearena.ui.components.UiFactory;
import com.codearena.util.Constants;
import com.codearena.util.FormatUtils;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Timed Contest Mode view replicating Contest-Mode.png and Contest-Time-Up.png (Chapters 14, 15).
 */
public class ContestView extends VBox {

    private final ArenaManager manager;
    private final SceneRouter router;

    private final Label solvedProgressLbl;
    private final Label clockLbl;
    private final Region timerBarFill;
    private final StackPane timerBarTrack;
    private final HBox timeUpBanner;

    private final VBox problemSidebarList;
    private final HBox headerBadgesRow;
    private final Label headerTitleLbl;
    private final Label headerPromptLbl;
    private final Button togglePromptBtn;
    private boolean showPromptDetails = false;

    private final Button pyBtn;
    private final Button javaBtn;
    private final Button cppBtn;
    private final Button runBtn;
    private final Button submitBtn;
    private final CodeEditorPane editorPane;
    private final HBox inlineResultStrip;
    private final Label inlineResultLbl;

    private Timeline uiSyncTimeline;

    public ContestView(ArenaManager manager, SceneRouter router) {
        this.manager = manager;
        this.router = router;

        setStyle("-fx-background-color: " + Constants.COLOR_PAPER + ";");
        VBox.setVgrow(this, Priority.ALWAYS);

        // 1. Dark Header Bar (#14182B)
        Label modeTitle = new Label("Contest mode");
        modeTitle.setFont(ThemePalette.headingFont(24));
        modeTitle.setTextFill(javafx.scene.paint.Color.WHITE);

        solvedProgressLbl = new Label("2 of 5 solved");
        solvedProgressLbl.setFont(ThemePalette.bodyBold(16));
        solvedProgressLbl.setTextFill(ThemePalette.LIME);

        HBox leftGroup = new HBox(20, modeTitle, solvedProgressLbl);
        leftGroup.setAlignment(Pos.CENTER_LEFT);

        clockLbl = new Label("30:00");
        clockLbl.setFont(ThemePalette.monoBold(36));
        clockLbl.setTextFill(ThemePalette.LIME);
        clockLbl.setStyle("-fx-cursor: hand;");
        clockLbl.setOnMouseClicked(e -> {
            if (e.isShiftDown()) {
                manager.simulateContestTimeUpForPreview();
                refresh();
            }
        });

        Button endBtn = UiFactory.secondaryButton("End contest");
        endBtn.setMinHeight(42);
        endBtn.setPadding(new Insets(8, 22, 8, 22));
        endBtn.setOnAction(e -> {
            stopSync();
            manager.endContest();
            router.navigateTo(SceneRouter.Route.HOME);
        });

        HBox rightGroup = new HBox(endBtn);
        rightGroup.setAlignment(Pos.CENTER_RIGHT);

        StackPane darkHeader = new StackPane();
        darkHeader.getStyleClass().add("contest-topbar");
        darkHeader.setPadding(new Insets(16, 44, 16, 44));
        darkHeader.setMinHeight(78);
        StackPane.setAlignment(leftGroup, Pos.CENTER_LEFT);
        StackPane.setAlignment(clockLbl, Pos.CENTER);
        StackPane.setAlignment(rightGroup, Pos.CENTER_RIGHT);
        darkHeader.getChildren().addAll(leftGroup, clockLbl, rightGroup);

        // 2. Thin Timer Progress Bar
        timerBarTrack = new StackPane();
        timerBarTrack.setAlignment(Pos.CENTER_LEFT);
        timerBarTrack.setMinHeight(5);
        timerBarTrack.setPrefHeight(5);
        timerBarTrack.setMaxHeight(5);
        timerBarTrack.setStyle("-fx-background-color: " + Constants.COLOR_LINE + ";");

        timerBarFill = new Region();
        timerBarFill.setMinHeight(5);
        timerBarFill.setPrefHeight(5);
        timerBarFill.setMaxHeight(5);
        timerBarFill.setStyle("-fx-background-color: " + Constants.COLOR_VIOLET + ";");
        timerBarTrack.getChildren().add(timerBarFill);

        // 3. Time-Up Amber Banner (Contest-Time-Up.png)
        Label timeUpText = new Label("Time is up. Submit is disabled until you start the timer again.");
        timeUpText.setFont(ThemePalette.bodyBold(15));
        timeUpText.setTextFill(ThemePalette.AMBER_FG);

        Button restartContestBtn = new Button("Start 30-min contest");
        restartContestBtn.setFont(ThemePalette.bodyBold(15));
        restartContestBtn.setPadding(Insets.EMPTY);
        restartContestBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + Constants.COLOR_VIOLET + "; -fx-underline: true; -fx-cursor: hand;");
        restartContestBtn.setOnAction(e -> {
            manager.restartContestTimer();
            refresh();
        });

        timeUpBanner = new HBox(18, timeUpText, restartContestBtn);
        timeUpBanner.setAlignment(Pos.CENTER_LEFT);
        timeUpBanner.setPadding(new Insets(14, 48, 14, 48));
        timeUpBanner.setStyle("-fx-background-color: " + Constants.COLOR_AMBER_BG + ";");
        timeUpBanner.setVisible(false);
        timeUpBanner.setManaged(false);

        // 4. Main Workspace Grid (25% Left Problem Sidebar / 75% Right Problem + Editor)
        VBox bodyWrap = new VBox();
        bodyWrap.setAlignment(Pos.TOP_CENTER);
        bodyWrap.setPadding(new Insets(28, 48, 32, 48));
        VBox.setVgrow(bodyWrap, Priority.ALWAYS);

        GridPane workspace = new GridPane();
        workspace.setMaxWidth(1680);
        workspace.setPrefWidth(1680);
        workspace.setHgap(24);
        VBox.setVgrow(workspace, Priority.ALWAYS);

        ColumnConstraints colLeft = new ColumnConstraints();
        colLeft.setPercentWidth(24);
        ColumnConstraints colRight = new ColumnConstraints();
        colRight.setPercentWidth(76);
        workspace.getColumnConstraints().addAll(colLeft, colRight);

        // Left Sidebar Card
        VBox sidebarCard = UiFactory.createCard(24);
        sidebarCard.setSpacing(16);
        GridPane.setVgrow(sidebarCard, Priority.ALWAYS);
        Label sidebarCaps = UiFactory.sectionCaps("CONTEST PROBLEMS");
        problemSidebarList = new VBox(8);
        ScrollPane sidebarScroll = new ScrollPane(problemSidebarList);
        sidebarScroll.getStyleClass().add("clean-scroll");
        sidebarScroll.setFitToWidth(true);
        VBox.setVgrow(sidebarScroll, Priority.ALWAYS);
        sidebarCard.getChildren().addAll(sidebarCaps, sidebarScroll);

        // Right Column
        VBox rightCol = new VBox(20);
        GridPane.setVgrow(rightCol, Priority.ALWAYS);

        // Top Problem Header Card
        VBox problemHeaderCard = UiFactory.createCard(28);
        problemHeaderCard.setSpacing(10);

        headerBadgesRow = new HBox(10);
        headerBadgesRow.setAlignment(Pos.CENTER_LEFT);
        Region badgeSpacer = new Region();
        HBox.setHgrow(badgeSpacer, Priority.ALWAYS);

        headerTitleLbl = new Label("Reverse a String");
        headerTitleLbl.setFont(ThemePalette.headingFont(32));
        headerTitleLbl.setTextFill(ThemePalette.INK);

        headerPromptLbl = new Label();
        headerPromptLbl.setFont(ThemePalette.bodyFont(15));
        headerPromptLbl.setTextFill(ThemePalette.MUTED);
        headerPromptLbl.setWrapText(true);
        headerPromptLbl.setVisible(false);
        headerPromptLbl.setManaged(false);

        togglePromptBtn = new Button("Show prompt & sample");
        togglePromptBtn.setFont(ThemePalette.bodyMedium(13));
        togglePromptBtn.setStyle("-fx-background-color: " + Constants.COLOR_PAPER + "; -fx-background-radius: 999; -fx-text-fill: " + Constants.COLOR_MUTED + "; -fx-padding: 5 12 5 12; -fx-cursor: hand;");
        togglePromptBtn.setOnAction(e -> {
            showPromptDetails = !showPromptDetails;
            togglePromptBtn.setText(showPromptDetails ? "Hide prompt" : "Show prompt & sample");
            headerPromptLbl.setVisible(showPromptDetails);
            headerPromptLbl.setManaged(showPromptDetails);
        });

        HBox topRow = new HBox(10, headerBadgesRow, badgeSpacer, togglePromptBtn);
        topRow.setAlignment(Pos.CENTER_LEFT);

        problemHeaderCard.getChildren().addAll(topRow, headerTitleLbl, headerPromptLbl);

        // Bottom Editor Card
        VBox editorCard = UiFactory.createCard(0);
        VBox.setVgrow(editorCard, Priority.ALWAYS);

        pyBtn = new Button("Python");
        javaBtn = new Button("Java");
        cppBtn = new Button("C++");
        pyBtn.setOnAction(e -> switchLanguage("Python"));
        javaBtn.setOnAction(e -> switchLanguage("Java"));
        cppBtn.setOnAction(e -> switchLanguage("C++"));

        HBox langTrack = new HBox(4, pyBtn, javaBtn, cppBtn);
        langTrack.getStyleClass().add("segmented-track");

        Region toolbarSpacer = new Region();
        HBox.setHgrow(toolbarSpacer, Priority.ALWAYS);

        runBtn = UiFactory.secondaryButton("Run");
        runBtn.setMinHeight(42);
        runBtn.setPadding(new Insets(8, 24, 8, 24));
        runBtn.setOnAction(e -> handleContestRun());

        submitBtn = UiFactory.primaryButton("Submit");
        submitBtn.setMinHeight(42);
        submitBtn.setPadding(new Insets(8, 26, 8, 26));
        submitBtn.setOnAction(e -> handleContestSubmit());

        HBox editorToolbar = new HBox(12, langTrack, toolbarSpacer, runBtn, submitBtn);
        editorToolbar.setAlignment(Pos.CENTER_LEFT);
        editorToolbar.setPadding(new Insets(16, 24, 16, 24));
        editorToolbar.setStyle("-fx-border-color: transparent transparent " + Constants.COLOR_LINE + " transparent; -fx-border-width: 0 0 1 0;");

        editorPane = new CodeEditorPane();
        editorPane.showLineNumbersProperty().bind(manager.showLineNumbersProperty());
        VBox.setVgrow(editorPane, Priority.ALWAYS);
        editorPane.setOnRunShortcut(this::handleContestRun);
        editorPane.setOnCodeChanged(() -> {
            ContestMatch match = manager.getActiveContestMatch();
            if (match != null && match.getActiveProblem() != null) {
                manager.saveCodeDraft(match.getActiveProblem(), manager.getActiveLanguage(), editorPane.getText());
            }
            updateRunSubmitControls();
        });

        inlineResultLbl = new Label();
        inlineResultLbl.setFont(ThemePalette.monoFont(14));
        inlineResultLbl.setWrapText(true);
        inlineResultStrip = new HBox(12, inlineResultLbl);
        inlineResultStrip.setAlignment(Pos.CENTER_LEFT);
        inlineResultStrip.setPadding(new Insets(12, 22, 12, 22));
        inlineResultStrip.setVisible(false);
        inlineResultStrip.setManaged(false);

        editorCard.getChildren().addAll(editorToolbar, editorPane, inlineResultStrip);

        rightCol.getChildren().addAll(problemHeaderCard, editorCard);
        workspace.add(sidebarCard, 0, 0);
        workspace.add(rightCol, 1, 0);

        bodyWrap.getChildren().add(workspace);
        getChildren().addAll(darkHeader, timerBarTrack, timeUpBanner, bodyWrap);

        // Instant reactive synchronization with ArenaManager timer & time-up properties (Chapter 15)
        manager.clockTextProperty().addListener((obs, oldV, newV) -> syncClockDisplay());
        manager.contestTimeUpProperty().addListener((obs, oldV, newV) -> syncClockDisplay());

        // Keyboard shortcut Ctrl+Shift+T lets instructor/reviewer preview Time-Up state immediately
        addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.T && e.isControlDown() && e.isShiftDown()) {
                manager.simulateContestTimeUpForPreview();
                refresh();
            }
        });
    }

    public void startSync() {
        refresh();
        if (uiSyncTimeline != null) {
            uiSyncTimeline.stop();
        }
        uiSyncTimeline = new Timeline(new KeyFrame(Duration.millis(500), e -> syncClockDisplay()));
        uiSyncTimeline.setCycleCount(Timeline.INDEFINITE);
        uiSyncTimeline.play();
    }

    public void stopSync() {
        if (uiSyncTimeline != null) {
            uiSyncTimeline.stop();
        }
    }

    public void refresh() {
        hideInlineResult();
        ContestMatch match = manager.startOrResumeContest();
        solvedProgressLbl.setText(match.getSolvedCount() + " of " + match.getProblemCount() + " solved");
        syncClockDisplay();

        // Sidebar problems
        problemSidebarList.getChildren().clear();
        Challenge[] items = match.getContestProblems();
        for (int i = 0; i < items.length; i++) {
            final int idx = i;
            Challenge ch = items[i];
            ContestMatch.ProblemStatus status = match.getStatusAt(i);
            boolean selected = i == match.getActiveIndex();

            Label numLbl = new Label(String.valueOf(i + 1));
            numLbl.setFont(ThemePalette.bodyBold(14));
            numLbl.setTextFill(ThemePalette.MUTED);
            numLbl.setMinWidth(20);

            Label titleLbl = new Label(ch.getTitle());
            titleLbl.setFont(selected ? ThemePalette.bodyBold(15) : ThemePalette.bodyMedium(15));
            titleLbl.setTextFill(ThemePalette.INK);
            titleLbl.setWrapText(true);
            HBox.setHgrow(titleLbl, Priority.ALWAYS);
            titleLbl.setMaxWidth(Double.MAX_VALUE);

            UiFactory.BadgeTone tone = status == ContestMatch.ProblemStatus.SOLVED
                    ? UiFactory.BadgeTone.GREEN
                    : (status == ContestMatch.ProblemStatus.WORKING
                    ? UiFactory.BadgeTone.BLUE
                    : UiFactory.BadgeTone.NEUTRAL);
            Label statusPill = UiFactory.badge(status.getLabel(), tone);
            statusPill.setMinWidth(Region.USE_PREF_SIZE);

            HBox row = new HBox(12, numLbl, titleLbl, statusPill);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(14, 16, 14, 16));
            row.setStyle(selected
                    ? "-fx-background-color: " + Constants.COLOR_VIOLET_TINT + "; -fx-background-radius: 12; -fx-cursor: hand;"
                    : "-fx-background-color: transparent; -fx-background-radius: 12; -fx-cursor: hand;");
            row.setOnMouseClicked(e -> {
                saveActiveDraft();
                match.selectProblem(idx);
                hideInlineResult();
                refresh();
            });
            problemSidebarList.getChildren().add(row);
        }

        // Problem Header + Editor
        Challenge active = match.getActiveProblem();
        headerBadgesRow.getChildren().clear();
        if (active != null) {
            headerBadgesRow.getChildren().addAll(
                    UiFactory.badge(active.getDifficulty(), UiFactory.toneForDifficulty(active.getDifficulty())),
                    UiFactory.badge(active.getMaxPoints() + " pts", UiFactory.BadgeTone.BLUE)
            );
            headerTitleLbl.setText(active.getTitle());

            TestCase sample = active.getSampleTestCase();
            String sampleStr = sample == null ? "" : "   |   Sample: " + sample.getInput().replace("\n", " ") + " -> " + sample.getExpectedOutput();
            headerPromptLbl.setText(active.getDescription() + sampleStr);
            editorPane.setText(manager.getCodeDraft(active, manager.getActiveLanguage()));
        }

        refreshLanguageButtons();
        updateRunSubmitControls();
    }

    private void updateContestCasePrompt() {
        ContestMatch match = manager.getActiveContestMatch();
        Challenge active = match == null ? null : match.getActiveProblem();
        if (active == null) {
            return;
        }
        TestCase test = active.getSingleTestCase();
        String caseStr = test == null ? ""
                : "   |   Sample: " + test.getInput().replace("\n", " ") + " -> " + test.getExpectedOutput();
        headerPromptLbl.setText(active.getDescription() + caseStr);
    }

    private void updateRunSubmitControls() {
        ContestMatch match = manager.getActiveContestMatch();
        boolean timeUp = match != null && match.isTimeUp();
        Challenge active = match == null ? null : match.getActiveProblem();
        String lang = manager.getActiveLanguage();
        String code = editorPane.getText();
        boolean canSubmit = !timeUp && manager.canSubmitCode(active, lang, code);
        submitBtn.setDisable(!canSubmit);
        runBtn.setText("Run");
        updateContestCasePrompt();
    }

    private void hideInlineResult() {
        inlineResultStrip.setVisible(false);
        inlineResultStrip.setManaged(false);
    }

    private void syncClockDisplay() {
        ContestMatch match = manager.getActiveContestMatch();
        if (match == null) {
            return;
        }
        clockLbl.setText(FormatUtils.formatClock(match.getRemainingSeconds()));
        boolean timeUp = match.isTimeUp();
        clockLbl.setTextFill(timeUp ? javafx.scene.paint.Color.web("#FFB4AB") : ThemePalette.LIME);

        timeUpBanner.setVisible(timeUp);
        timeUpBanner.setManaged(timeUp);
        updateRunSubmitControls();

        double ratio = match.getRemainingFraction();
        timerBarFill.setPrefWidth(Math.max(0, timerBarTrack.getWidth() * ratio));
    }

    private void switchLanguage(String lang) {
        saveActiveDraft();
        manager.setActiveLanguage(lang);
        hideInlineResult();
        refreshLanguageButtons();
        ContestMatch match = manager.getActiveContestMatch();
        if (match != null && match.getActiveProblem() != null) {
            editorPane.setText(manager.getCodeDraft(match.getActiveProblem(), lang));
        }
        updateRunSubmitControls();
    }

    private void refreshLanguageButtons() {
        String lang = manager.getActiveLanguage();
        setSeg(pyBtn, "Python".equalsIgnoreCase(lang));
        setSeg(javaBtn, "Java".equalsIgnoreCase(lang));
        setSeg(cppBtn, "C++".equalsIgnoreCase(lang));
    }

    private void setSeg(Button b, boolean active) {
        b.getStyleClass().removeAll("segmented-item", "segmented-item-active");
        b.getStyleClass().add(active ? "segmented-item-active" : "segmented-item");
    }

    private void saveActiveDraft() {
        ContestMatch match = manager.getActiveContestMatch();
        if (match != null && match.getActiveProblem() != null) {
            manager.saveCodeDraft(match.getActiveProblem(), manager.getActiveLanguage(), editorPane.getText());
        }
    }

    private void handleContestRun() {
        ContestMatch match = manager.getActiveContestMatch();
        if (match == null || match.getActiveProblem() == null) {
            return;
        }
        Challenge active = match.getActiveProblem();
        String lang = manager.getActiveLanguage();
        String code = editorPane.getText();
        manager.saveCodeDraft(active, lang, code);

        try {
            EvaluationResult res = manager.runSample(active, lang, code);
            updateRunSubmitControls();
            showInlineResult(res);
        } catch (InvalidSubmissionException ex) {
            updateRunSubmitControls();
            showInlineMessage(ex.getMessage(), false);
        } catch (CompilerNotFoundException ex) {
            stopSync();
            router.showCompilerMissing(ex, () -> router.navigateTo(SceneRouter.Route.CONTEST));
        }
    }

    private void handleContestSubmit() {
        ContestMatch match = manager.getActiveContestMatch();
        if (match == null || match.getActiveProblem() == null) {
            return;
        }
        Challenge active = match.getActiveProblem();
        String lang = manager.getActiveLanguage();
        String code = editorPane.getText();
        manager.saveCodeDraft(active, lang, code);

        try {
            EvaluationResult res = manager.submitSolution(active, lang, code, true);
            if (res.getVerdict() == EvaluationResult.Verdict.ACCEPTED) {
                refresh();
                showInlineMessage("ACCEPTED! +" + res.getEarnedPoints() + " EXP", true);
            } else {
                showInlineResult(res);
            }
        } catch (InvalidSubmissionException | DataPersistenceException ex) {
            showInlineMessage(ex.getMessage(), false);
        } catch (CompilerNotFoundException ex) {
            stopSync();
            router.showCompilerMissing(ex, () -> router.navigateTo(SceneRouter.Route.CONTEST));
        }
    }

    private void showInlineResult(EvaluationResult res) {
        ContestMatch match = manager.getActiveContestMatch();
        Challenge active = match == null ? null : match.getActiveProblem();
        boolean ready = manager.canSubmitCode(active, manager.getActiveLanguage(), editorPane.getText());
        if (res.getVerdict() == EvaluationResult.Verdict.PASSED) {
            showInlineMessage("TEST PASSED (" + res.getTotalElapsedMs() + " ms)"
                    + (ready ? " — Submit unlocked!" : ""), true);
        } else if (res.getVerdict() == EvaluationResult.Verdict.ACCEPTED) {
            showInlineMessage(res.getVerdict().getDisplayLabel() + " (" + res.getTotalElapsedMs() + " ms)", true);
        } else if (res.getTestResults().length > 0) {
            TestCaseResult failed = null;
            for (TestCaseResult tr : res.getTestResults()) {
                if (!tr.isPassed()) {
                    failed = tr;
                    break;
                }
            }
            if (failed != null) {
                showInlineMessage("FAILED | Input: " + failed.getInput().replace("\n", " ")
                        + " | Expected: " + failed.getExpectedOutput()
                        + " | Got: " + failed.getActualOutput(), false);
            } else {
                showInlineMessage(res.getVerdict().getDisplayLabel() + ": " + res.getDiagnosticMessage(), false);
            }
        } else {
            showInlineMessage(res.getVerdict().getDisplayLabel() + ": " + res.getDiagnosticMessage(), false);
        }
    }

    private void showInlineMessage(String text, boolean ok) {
        inlineResultLbl.setText(text);
        inlineResultLbl.setTextFill(ok ? ThemePalette.GREEN_FG : ThemePalette.RED_FG);
        inlineResultStrip.setStyle("-fx-background-color: "
                + (ok ? Constants.COLOR_GREEN_BG : Constants.COLOR_FAILED_BOX_BG)
                + "; -fx-background-radius: 0 0 16 16;");
        inlineResultStrip.setVisible(true);
        inlineResultStrip.setManaged(true);
    }
}
