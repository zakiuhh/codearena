package com.codearena.ui.views;

import com.codearena.exception.CompilerNotFoundException;
import com.codearena.exception.DataPersistenceException;
import com.codearena.exception.InvalidSubmissionException;
import com.codearena.model.Challenge;
import com.codearena.model.Competitor;
import com.codearena.model.EvaluationResult;
import com.codearena.model.TestCase;
import com.codearena.model.TestCaseResult;
import com.codearena.model.UserAccount;
import com.codearena.service.ArenaManager;
import com.codearena.service.ScoreCalculator;
import com.codearena.ui.SceneRouter;
import com.codearena.ui.ThemePalette;
import com.codearena.ui.components.CodeEditorPane;
import com.codearena.ui.components.UiFactory;
import com.codearena.util.Constants;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.List;

/**
 * Practice Workspace view replicating Practice.png at 1920x1080 (Chapters 14, 15).
 * Includes named inner class EventHandler and anonymous inner class MouseEvent listener.
 */
public class PracticeView extends VBox {

    private final ArenaManager manager;
    private final SceneRouter router;

    private final Label levelSubLbl;
    private final HBox streakDotsBox;
    private final Label streakLabel;
    private final Region progressFill;
    private final Label solvedCountLbl;
    private final Label reportFeedbackLbl;

    private final HBox problemPillsRow;

    private final HBox problemBadgesRow;
    private final Label problemTitleLbl;
    private final Label problemDescLbl;
    private final Label sampleIoLbl;
    private final VBox hintsBox;

    private final Button pyBtn;
    private final Button javaBtn;
    private final Button cppBtn;
    private final Button runBtn;
    private final Button submitBtn;
    private final CodeEditorPane editorPane;

    private final Label outputNoteLbl;
    private final VBox outputCardsBox;

    private EvaluationResult lastResult;
    private int lastResultChallengeId = -1;
    private String lastResultLanguage = "";

    public PracticeView(ArenaManager manager, SceneRouter router) {
        this.manager = manager;
        this.router = router;

        setStyle("-fx-background-color: " + Constants.COLOR_PAPER + ";");
        setAlignment(Pos.TOP_CENTER);
        setPadding(new Insets(22, 48, 28, 48));
        setSpacing(18);
        VBox.setVgrow(this, Priority.ALWAYS);

        VBox container = new VBox(18);
        container.setMaxWidth(1680);
        container.setPrefWidth(1680);
        VBox.setVgrow(container, Priority.ALWAYS);

        // 1. Subheader bar (Level, streak dots, progress bar, Recommend me one, Save report)
        levelSubLbl = new Label("Level 2");
        levelSubLbl.setFont(ThemePalette.bodyBold(16));
        levelSubLbl.setTextFill(ThemePalette.INK);

        streakDotsBox = new HBox(8);
        streakDotsBox.setAlignment(Pos.CENTER_LEFT);

        streakLabel = new Label("Streak 2 of 3");
        streakLabel.setFont(ThemePalette.bodyMedium(15));
        streakLabel.setTextFill(ThemePalette.MUTED);

        StackPane progressTrack = new StackPane();
        progressTrack.setAlignment(Pos.CENTER_LEFT);
        progressTrack.setMinWidth(260);
        progressTrack.setPrefWidth(260);
        progressTrack.setMaxWidth(260);
        progressTrack.setMinHeight(10);
        progressTrack.setMaxHeight(10);
        progressTrack.setStyle("-fx-background-color: " + Constants.COLOR_LINE + "; -fx-background-radius: 999;");

        progressFill = new Region();
        progressFill.setMinHeight(10);
        progressFill.setMaxHeight(10);
        progressFill.setMaxWidth(Region.USE_PREF_SIZE);
        progressFill.setPrefWidth(0);
        progressFill.setStyle("-fx-background-color: " + Constants.COLOR_VIOLET + "; -fx-background-radius: 999;");
        progressTrack.getChildren().add(progressFill);

        solvedCountLbl = new Label("6 of 10 solved");
        solvedCountLbl.setFont(ThemePalette.bodyMedium(15));
        solvedCountLbl.setTextFill(ThemePalette.MUTED);

        Region subSpacer = new Region();
        HBox.setHgrow(subSpacer, Priority.ALWAYS);

        reportFeedbackLbl = new Label();
        reportFeedbackLbl.setFont(ThemePalette.bodyMedium(14));
        reportFeedbackLbl.setTextFill(ThemePalette.GREEN_FG);
        reportFeedbackLbl.setVisible(false);
        reportFeedbackLbl.setManaged(false);

        Button recommendBtn = UiFactory.limeButton("Recommend me one");
        recommendBtn.setPadding(new Insets(10, 22, 10, 22));
        recommendBtn.setOnAction(e -> {
            Challenge next = manager.getRecommendedChallenge();
            if (next != null) {
                manager.setActiveChallenge(next);
                lastResult = null;
                refresh();
            }
        });

        Button saveReportBtn = UiFactory.secondaryButton("Save report");
        saveReportBtn.setPadding(new Insets(10, 22, 10, 22));
        saveReportBtn.setOnAction(e -> {
            try {
                String path = manager.exportCurrentUserReport();
                reportFeedbackLbl.setText("Saved " + path);
                reportFeedbackLbl.setTextFill(ThemePalette.GREEN_FG);
                reportFeedbackLbl.setVisible(true);
                reportFeedbackLbl.setManaged(true);
            } catch (DataPersistenceException ex) {
                reportFeedbackLbl.setText(ex.getMessage());
                reportFeedbackLbl.setTextFill(ThemePalette.RED_FG);
                reportFeedbackLbl.setVisible(true);
                reportFeedbackLbl.setManaged(true);
            }
        });

        HBox subHeader = new HBox(16, levelSubLbl, streakDotsBox, streakLabel, progressTrack, solvedCountLbl,
                subSpacer, reportFeedbackLbl, recommendBtn, saveReportBtn);
        subHeader.setAlignment(Pos.CENTER_LEFT);

        // 2. Problem Pill Carousel with quick prev/next scroll arrows
        problemPillsRow = new HBox(12);
        problemPillsRow.setAlignment(Pos.CENTER_LEFT);
        problemPillsRow.setPadding(new Insets(2, 2, 4, 2));

        ScrollPane pillsScroll = new ScrollPane(problemPillsRow);
        pillsScroll.getStyleClass().add("clean-scroll");
        pillsScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        pillsScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        pillsScroll.setFitToHeight(true);
        pillsScroll.setMinHeight(54);
        pillsScroll.setPrefHeight(54);
        pillsScroll.setOnScroll(e -> pillsScroll.setHvalue(pillsScroll.getHvalue() - e.getDeltaY() * 0.002));
        HBox.setHgrow(pillsScroll, Priority.ALWAYS);

        Button scrollLeftBtn = new Button("<");
        scrollLeftBtn.setFont(ThemePalette.bodyBold(16));
        scrollLeftBtn.setMinSize(38, 38);
        scrollLeftBtn.setPrefSize(38, 38);
        scrollLeftBtn.setMaxSize(38, 38);
        scrollLeftBtn.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 999; -fx-border-color: " + Constants.COLOR_LINE + "; -fx-border-radius: 999; -fx-text-fill: " + Constants.COLOR_INK + "; -fx-padding: 0; -fx-cursor: hand;");
        scrollLeftBtn.setOnAction(e -> pillsScroll.setHvalue(Math.max(0.0, pillsScroll.getHvalue() - 0.25)));

        Button scrollRightBtn = new Button(">");
        scrollRightBtn.setFont(ThemePalette.bodyBold(16));
        scrollRightBtn.setMinSize(38, 38);
        scrollRightBtn.setPrefSize(38, 38);
        scrollRightBtn.setMaxSize(38, 38);
        scrollRightBtn.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 999; -fx-border-color: " + Constants.COLOR_LINE + "; -fx-border-radius: 999; -fx-text-fill: " + Constants.COLOR_INK + "; -fx-padding: 0; -fx-cursor: hand;");
        scrollRightBtn.setOnAction(e -> pillsScroll.setHvalue(Math.min(1.0, pillsScroll.getHvalue() + 0.25)));

        HBox carouselBar = new HBox(10, scrollLeftBtn, pillsScroll, scrollRightBtn);
        carouselBar.setAlignment(Pos.CENTER_LEFT);

        // 3. Split Workspace (37% Left Card / 63% Right Column)
        GridPane workspace = new GridPane();
        workspace.setHgap(24);
        VBox.setVgrow(workspace, Priority.ALWAYS);

        ColumnConstraints leftColC = new ColumnConstraints();
        leftColC.setPercentWidth(37);
        ColumnConstraints rightColC = new ColumnConstraints();
        rightColC.setPercentWidth(63);
        workspace.getColumnConstraints().addAll(leftColC, rightColC);

        // Left Problem Statement Card
        VBox leftCardInner = new VBox(18);
        leftCardInner.setPadding(new Insets(28));

        problemBadgesRow = new HBox(10);
        problemBadgesRow.setAlignment(Pos.CENTER_LEFT);

        problemTitleLbl = new Label("Sum of Two Numbers");
        problemTitleLbl.setFont(ThemePalette.headingFont(32));
        problemTitleLbl.setTextFill(ThemePalette.INK);
        problemTitleLbl.setWrapText(true);

        problemDescLbl = new Label();
        problemDescLbl.setFont(ThemePalette.bodyFont(17));
        problemDescLbl.setTextFill(ThemePalette.INK);
        problemDescLbl.setWrapText(true);
        problemDescLbl.setStyle("-fx-line-spacing: 3px;");

        Label sampleCaps = UiFactory.sectionCaps("SAMPLE TEST");
        HBox sampleHeaderRow = new HBox(sampleCaps);
        sampleHeaderRow.setAlignment(Pos.CENTER_LEFT);

        VBox sampleBox = new VBox(10);
        sampleBox.getStyleClass().add("mono-box");
        sampleBox.setPadding(new Insets(16, 20, 18, 20));
        sampleIoLbl = new Label();
        sampleIoLbl.setFont(ThemePalette.monoFont(16));
        sampleIoLbl.setTextFill(ThemePalette.INK);
        sampleIoLbl.setWrapText(true);
        sampleBox.getChildren().addAll(sampleHeaderRow, sampleIoLbl);

        Label hintsCaps = UiFactory.sectionCaps("HINTS KEEP AT LEAST 50 PTS");
        hintsCaps.setPadding(new Insets(6, 0, 0, 0));

        hintsBox = new VBox(12);

        leftCardInner.getChildren().addAll(problemBadgesRow, problemTitleLbl, problemDescLbl, sampleBox, hintsCaps, hintsBox);

        ScrollPane leftScroll = new ScrollPane(leftCardInner);
        leftScroll.getStyleClass().add("clean-scroll");
        leftScroll.setFitToWidth(true);
        VBox leftCard = UiFactory.createCard(0);
        leftCard.getChildren().add(leftScroll);
        VBox.setVgrow(leftScroll, Priority.ALWAYS);
        GridPane.setVgrow(leftCard, Priority.ALWAYS);

        // Right Column: Editor Card + Output Card
        VBox rightCol = new VBox(20);
        GridPane.setVgrow(rightCol, Priority.ALWAYS);

        // Editor Card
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

        Label ctrlHint = new Label("Ctrl+Enter");
        ctrlHint.setFont(ThemePalette.bodyFont(14));
        ctrlHint.setTextFill(ThemePalette.MUTED);

        runBtn = UiFactory.secondaryButton("Run");
        runBtn.setMinHeight(42);
        runBtn.setPadding(new Insets(8, 22, 8, 22));
        runBtn.setOnAction(new RunCodeHandler()); // Named inner class handler (Chapter 15)

        submitBtn = UiFactory.primaryButton("Submit");
        submitBtn.setMinHeight(42);
        submitBtn.setPadding(new Insets(8, 24, 8, 24));
        submitBtn.setOnAction(e -> handleSubmit());

        HBox editorToolbar = new HBox(14, langTrack, toolbarSpacer, ctrlHint, runBtn, submitBtn);
        editorToolbar.setAlignment(Pos.CENTER_LEFT);
        editorToolbar.setPadding(new Insets(16, 22, 16, 22));
        editorToolbar.setStyle("-fx-border-color: transparent transparent " + Constants.COLOR_LINE + " transparent; -fx-border-width: 0 0 1 0;");

        editorPane = new CodeEditorPane();
        editorPane.showLineNumbersProperty().bind(manager.showLineNumbersProperty());
        VBox.setVgrow(editorPane, Priority.ALWAYS);
        editorPane.setOnRunShortcut(this::handleRun);
        editorPane.setOnCodeChanged(() -> {
            manager.saveCodeDraft(manager.getActiveChallenge(), manager.getActiveLanguage(), editorPane.getText());
            updateRunSubmitControls();
            markOutputStaleAfterEdit();
        });

        editorCard.getChildren().addAll(editorToolbar, editorPane);

        // Output Card
        VBox outputCard = UiFactory.createCard(22);
        outputCard.setSpacing(14);
        outputCard.setMinHeight(245);
        outputCard.setPrefHeight(270);

        Label outCaps = UiFactory.sectionCaps("OUTPUT");
        Region outSpacer = new Region();
        HBox.setHgrow(outSpacer, Priority.ALWAYS);

        Button viewStatesBtn = new Button("Feedback states");
        viewStatesBtn.setFont(ThemePalette.bodyMedium(13));
        viewStatesBtn.setPadding(new Insets(2, 8, 2, 8));
        viewStatesBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + Constants.COLOR_VIOLET + "; -fx-cursor: hand;");
        viewStatesBtn.setOnAction(e -> router.navigateTo(SceneRouter.Route.FEEDBACK_STATES));

        outputNoteLbl = new Label("Run uses the sample test only");
        outputNoteLbl.setFont(ThemePalette.bodyFont(14));
        outputNoteLbl.setTextFill(ThemePalette.MUTED);

        HBox outputHeader = new HBox(12, outCaps, outSpacer, viewStatesBtn, outputNoteLbl);
        outputHeader.setAlignment(Pos.CENTER_LEFT);

        outputCardsBox = new VBox(12);
        ScrollPane outputScroll = new ScrollPane(outputCardsBox);
        outputScroll.getStyleClass().add("clean-scroll");
        outputScroll.setFitToWidth(true);
        VBox.setVgrow(outputScroll, Priority.ALWAYS);

        outputCard.getChildren().addAll(outputHeader, outputScroll);

        rightCol.getChildren().addAll(editorCard, outputCard);

        workspace.add(leftCard, 0, 0);
        workspace.add(rightCol, 1, 0);

        container.getChildren().addAll(subHeader, carouselBar, workspace);
        getChildren().add(container);
    }

    /**
     * Named inner class EventHandler demonstrating Chapter 15 requirement.
     */
    private class RunCodeHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent event) {
            handleRun();
        }
    }

    public void refresh() {
        UserAccount current = manager.getCurrentUser();
        Challenge active = manager.getActiveChallenge();

        // Never show the previous problem's/language's run output on this problem.
        if (lastResult != null && (active == null
                || active.getId() != lastResultChallengeId
                || !manager.getActiveLanguage().equalsIgnoreCase(lastResultLanguage))) {
            lastResult = null;
        }

        // Update level & streak
        if (current instanceof Competitor) {
            Competitor comp = (Competitor) current;
            levelSubLbl.setText("Level " + comp.getLevel());
            streakLabel.setText("Streak " + comp.getStreak() + " of " + Constants.STREAK_FOR_LEVEL_UP);
            rebuildStreakDots(comp.getStreak());
        } else {
            levelSubLbl.setText("Admin");
            streakLabel.setText("Practice Sandbox");
            rebuildStreakDots(0);
        }

        List<Challenge> all = manager.getChallenges();
        int solved = manager.countSolvedInPracticeBank();
        solvedCountLbl.setText(solved + " of " + all.size() + " solved");
        double ratio = ScoreCalculator.computeSolvedProgress(solved, all.size());
        progressFill.setPrefWidth(Math.max(12, 260 * ratio));

        // Rebuild problem carousel pills
        problemPillsRow.getChildren().clear();
        for (Challenge ch : all) {
            boolean isActive = ch.equals(active);
            Button pill = new Button(ch.getTitle());
            pill.getStyleClass().add(isActive ? "problem-pill-active" : "problem-pill");
            pill.setOnAction(e -> {
                manager.setActiveChallenge(ch);
                lastResult = null;
                refresh();
            });
            problemPillsRow.getChildren().add(pill);
        }

        // Problem statement + hints
        problemBadgesRow.getChildren().clear();
        if (active != null) {
            problemBadgesRow.getChildren().addAll(
                    UiFactory.badge(active.getDifficulty(), UiFactory.toneForDifficulty(active.getDifficulty())),
                    UiFactory.badge(active.getMaxPoints() + " pts", UiFactory.BadgeTone.BLUE)
            );
            if (current instanceof Competitor && ((Competitor) current).hasSolvedProblem(active.getId())) {
                problemBadgesRow.getChildren().add(UiFactory.badge("Solved", UiFactory.BadgeTone.GREEN));
            }
            problemTitleLbl.setText(active.getTitle());
            problemDescLbl.setText(active.getDescription());

            rebuildHints(active);
            editorPane.setText(manager.getCodeDraft(active, manager.getActiveLanguage()));
        }

        refreshLanguageButtons();
        updateRunSubmitControls();
        renderOutput();
    }

    private void updateSingleCaseView() {
        Challenge ch = manager.getActiveChallenge();
        if (ch == null) {
            sampleIoLbl.setText("No problem selected.");
            return;
        }
        TestCase test = ch.getSingleTestCase();
        if (test == null) {
            sampleIoLbl.setText("No test case defined.");
            return;
        }
        sampleIoLbl.setText("Input  " + test.getInput().replace("\n", "\n       ")
                + "\nOutput " + test.getExpectedOutput());
    }

    private void updateRunSubmitControls() {
        Challenge ch = manager.getActiveChallenge();
        String lang = manager.getActiveLanguage();
        String code = editorPane.getText();
        boolean canSubmit = manager.canSubmitCode(ch, lang, code);
        submitBtn.setDisable(!canSubmit);
        runBtn.setText("Run");
        updateSingleCaseView();
    }

    private void markOutputStaleAfterEdit() {
        if (lastResult == null) {
            return;
        }
        if (lastResult.isSampleRun()) {
            outputNoteLbl.setText("Code changed — run the sample test again to unlock Submit");
        } else {
            outputNoteLbl.setText("Code changed — Submit will check the sample test again");
        }
    }

    private void rebuildStreakDots(int streak) {
        streakDotsBox.getChildren().clear();
        for (int i = 0; i < Constants.STREAK_FOR_LEVEL_UP; i++) {
            Circle dot = new Circle(9);
            dot.setFill(i < streak ? ThemePalette.LIME : Color.WHITE);
            dot.setStroke(ThemePalette.INK);
            dot.setStrokeWidth(1.8);
            streakDotsBox.getChildren().add(dot);
        }
    }

    private void rebuildHints(Challenge challenge) {
        hintsBox.getChildren().clear();
        int revealed = manager.getRevealedHintCount(challenge);
        String[] hints = challenge.getHints();
        int base = challenge.getMaxPoints();
        int perHintCost = (int) Math.ceil(base * 0.17);

        for (int i = 0; i < Constants.MAX_HINTS; i++) {
            boolean isUnlocked = i < revealed;
            String hintText = (hints[i] == null || hints[i].isEmpty())
                    ? "Review input parsing and edge cases carefully."
                    : hints[i];

            Label textLbl = new Label(isUnlocked ? "Hint " + (i + 1) + ": " + hintText : "Hint " + (i + 1) + ": Locked");
            textLbl.setFont(ThemePalette.bodyMedium(15));
            textLbl.setTextFill(isUnlocked ? ThemePalette.INK : ThemePalette.MUTED);
            textLbl.setWrapText(true);
            HBox.setHgrow(textLbl, Priority.ALWAYS);

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);

            Label costLbl = new Label("-" + perHintCost + " pts");
            costLbl.setFont(ThemePalette.bodyBold(14));
            costLbl.setTextFill(ThemePalette.AMBER_FG);

            HBox row = new HBox(10, textLbl, sp, costLbl);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(14, 16, 14, 16));
            row.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 12; -fx-border-color: "
                    + Constants.COLOR_LINE + "; -fx-border-radius: 12;" + (isUnlocked ? "" : " -fx-cursor: hand;"));

            if (!isUnlocked) {
                // Anonymous inner class MouseEvent handler (Chapter 15)
                row.setOnMouseClicked(new EventHandler<MouseEvent>() {
                    @Override
                    public void handle(MouseEvent event) {
                        manager.unlockNextHint(challenge);
                        rebuildHints(challenge);
                    }
                });
            }
            hintsBox.getChildren().add(row);
        }
    }

    private void switchLanguage(String lang) {
        manager.saveCodeDraft(manager.getActiveChallenge(), manager.getActiveLanguage(), editorPane.getText());
        manager.setActiveLanguage(lang);
        lastResult = null;
        refreshLanguageButtons();
        editorPane.setText(manager.getCodeDraft(manager.getActiveChallenge(), lang));
        updateRunSubmitControls();
        renderOutput();
    }

    private void refreshLanguageButtons() {
        String lang = manager.getActiveLanguage();
        setSegBtn(pyBtn, "Python".equalsIgnoreCase(lang));
        setSegBtn(javaBtn, "Java".equalsIgnoreCase(lang));
        setSegBtn(cppBtn, "C++".equalsIgnoreCase(lang));
    }

    private void setSegBtn(Button btn, boolean active) {
        btn.getStyleClass().removeAll("segmented-item", "segmented-item-active");
        btn.getStyleClass().add(active ? "segmented-item-active" : "segmented-item");
    }

    private void setLastResult(EvaluationResult result) {
        this.lastResult = result;
        Challenge ch = manager.getActiveChallenge();
        this.lastResultChallengeId = ch == null ? -1 : ch.getId();
        this.lastResultLanguage = manager.getActiveLanguage();
    }

    private void handleRun() {
        Challenge ch = manager.getActiveChallenge();
        String lang = manager.getActiveLanguage();
        String code = editorPane.getText();
        manager.saveCodeDraft(ch, lang, code);

        try {
            setLastResult(manager.runSample(ch, lang, code));
            updateRunSubmitControls();
            renderOutput();
        } catch (InvalidSubmissionException ex) {
            if ("CODE_EMPTY".equals(ex.getErrorCode())) {
                setLastResult(new EvaluationResult(EvaluationResult.Verdict.CODE_EMPTY,
                        new TestCaseResult[0], ex.getMessage(), 0,
                        ch == null ? 100 : ch.getMaxPoints(), 0, 0, false, 1, true));
            } else {
                setLastResult(new EvaluationResult(EvaluationResult.Verdict.FAILED,
                        new TestCaseResult[0], ex.getMessage(), 0,
                        ch == null ? 100 : ch.getMaxPoints(), 0, 0, false, 1, true));
            }
            updateRunSubmitControls();
            renderOutput();
        } catch (CompilerNotFoundException ex) {
            router.showCompilerMissing(ex, () -> router.navigateTo(SceneRouter.Route.PRACTICE));
        }
    }

    private void handleSubmit() {
        Challenge ch = manager.getActiveChallenge();
        String lang = manager.getActiveLanguage();
        String code = editorPane.getText();
        manager.saveCodeDraft(ch, lang, code);

        try {
            EvaluationResult res = manager.submitSolution(ch, lang, code, false);
            setLastResult(res);
            if (res.getVerdict() == EvaluationResult.Verdict.ACCEPTED) {
                router.showAcceptedCelebration(ch, lang, res);
            } else {
                renderOutput();
            }
        } catch (InvalidSubmissionException ex) {
            setLastResult(new EvaluationResult(
                    "CODE_EMPTY".equals(ex.getErrorCode()) ? EvaluationResult.Verdict.CODE_EMPTY : EvaluationResult.Verdict.FAILED,
                    new TestCaseResult[0], ex.getMessage(), 0,
                    ch == null ? 100 : ch.getMaxPoints(), 0, 0, false, 1, false));
            renderOutput();
        } catch (CompilerNotFoundException ex) {
            router.showCompilerMissing(ex, () -> router.navigateTo(SceneRouter.Route.PRACTICE));
        } catch (DataPersistenceException ex) {
            setLastResult(new EvaluationResult(EvaluationResult.Verdict.RUNTIME_ERROR,
                    new TestCaseResult[0], ex.getMessage(), 0, 0, 0, 0, false, 1, false));
            renderOutput();
        }
    }

    private void renderOutput() {
        outputCardsBox.getChildren().clear();
        if (lastResult == null) {
            outputNoteLbl.setText("Run the sample test to unlock Submit");
            Label idle = new Label("Press Run (Ctrl+Enter) to check the sample test. When it passes, Submit unlocks and awards EXP points.");
            idle.setFont(ThemePalette.bodyFont(15));
            idle.setTextFill(ThemePalette.MUTED);
            idle.setWrapText(true);
            idle.setPadding(new Insets(10, 4, 10, 4));
            outputCardsBox.getChildren().add(idle);
            return;
        }

        Challenge ch = manager.getActiveChallenge();
        boolean readyToSubmit = manager.canSubmitCode(ch, manager.getActiveLanguage(), editorPane.getText());
        boolean sampleRun = lastResult.isSampleRun();
        EvaluationResult.Verdict v = lastResult.getVerdict();
        boolean passed = v == EvaluationResult.Verdict.PASSED;
        boolean failed = v == EvaluationResult.Verdict.FAILED;

        if (sampleRun) {
            outputNoteLbl.setText(passed
                    ? (readyToSubmit ? "Sample test passed — Submit unlocked" : "Sample test passed")
                    : (failed ? "Sample test failed — compare your output with the expected output" : "Sample test result"));
        } else {
            outputNoteLbl.setText("Submission result — EXP points are awarded when the test passes");
        }

        if (v == EvaluationResult.Verdict.COMPILATION_ERROR
                || v == EvaluationResult.Verdict.RUNTIME_ERROR
                || v == EvaluationResult.Verdict.TIME_LIMIT_EXCEEDED
                || v == EvaluationResult.Verdict.CODE_EMPTY) {
            outputCardsBox.getChildren().add(buildDiagnosticCard(v, lastResult.getDiagnosticMessage()));
            return;
        }

        TestCaseResult[] tests = lastResult.getTestResults();
        if (tests.length == 0 && !lastResult.getDiagnosticMessage().isEmpty()) {
            outputCardsBox.getChildren().add(buildDiagnosticCard(v, lastResult.getDiagnosticMessage()));
            return;
        }

        for (TestCaseResult tr : tests) {
            if (tr.isPassed()) {
                Label badge = UiFactory.badge("PASSED", UiFactory.BadgeTone.GREEN);
                Label lbl = new Label(sampleRun ? "Sample test passed" : "Test passed");
                lbl.setFont(ThemePalette.bodyMedium(16));
                lbl.setTextFill(ThemePalette.INK);

                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);

                Label ms = new Label(tr.getElapsedMs() + " ms");
                ms.setFont(ThemePalette.monoFont(14));
                ms.setTextFill(ThemePalette.MUTED);

                HBox box = new HBox(14, badge, lbl, sp, ms);
                box.setAlignment(Pos.CENTER_LEFT);
                box.setPadding(new Insets(14, 18, 14, 18));
                box.setStyle("-fx-background-color: " + Constants.COLOR_PAPER + "; -fx-background-radius: 12;");
                outputCardsBox.getChildren().add(box);
            } else {
                Label badge = UiFactory.badge("FAILED", UiFactory.BadgeTone.RED);
                Label caseLbl = new Label(sampleRun ? "Sample test failed" : "Test failed");
                caseLbl.setFont(ThemePalette.bodyMedium(16));
                caseLbl.setTextFill(ThemePalette.INK);
                VBox details = new VBox(3);
                Label inLbl = new Label("Input " + tr.getInput().replace("\n", " "));
                Label expLbl = new Label("Expected " + tr.getExpectedOutput());
                Label gotLbl = new Label("Got " + (tr.getActualOutput().isEmpty() ? "<empty>" : tr.getActualOutput()));
                for (Label l : new Label[]{inLbl, expLbl, gotLbl}) {
                    l.setFont(ThemePalette.monoFont(15));
                    l.setTextFill(ThemePalette.INK);
                    l.setWrapText(true);
                }
                details.getChildren().addAll(caseLbl, inLbl, expLbl, gotLbl);
                HBox.setHgrow(details, Priority.ALWAYS);

                HBox box = new HBox(14, badge, details);
                box.setAlignment(Pos.TOP_LEFT);
                box.setPadding(new Insets(14, 18, 14, 18));
                box.getStyleClass().add("failed-box");
                outputCardsBox.getChildren().add(box);
            }
        }
    }

    private VBox buildDiagnosticCard(EvaluationResult.Verdict v, String msg) {
        UiFactory.BadgeTone tone = v == EvaluationResult.Verdict.TIME_LIMIT_EXCEEDED
                ? UiFactory.BadgeTone.AMBER
                : (v == EvaluationResult.Verdict.CODE_EMPTY ? UiFactory.BadgeTone.BLUE : UiFactory.BadgeTone.RED);

        Label badge = UiFactory.badge(v.getDisplayLabel(), tone);
        Label mono = new Label(msg);
        mono.setFont(ThemePalette.monoFont(15));
        mono.setTextFill(ThemePalette.INK);
        mono.setWrapText(true);
        mono.setMaxWidth(Double.MAX_VALUE);
        mono.setPadding(new Insets(12, 16, 12, 16));
        mono.setStyle("-fx-background-color: " + Constants.COLOR_PAPER + "; -fx-background-radius: 10;");

        VBox box = new VBox(10, badge, mono);
        box.setPadding(new Insets(14, 16, 14, 16));
        box.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 12; -fx-border-color: " + Constants.COLOR_LINE + "; -fx-border-radius: 12;");
        return box;
    }
}
