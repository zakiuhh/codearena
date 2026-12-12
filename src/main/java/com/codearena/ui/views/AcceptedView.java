package com.codearena.ui.views;

import com.codearena.model.Challenge;
import com.codearena.model.EvaluationResult;
import com.codearena.model.TestCaseResult;
import com.codearena.service.ArenaManager;
import com.codearena.ui.SceneRouter;
import com.codearena.ui.ThemePalette;
import com.codearena.ui.components.UiFactory;
import com.codearena.util.Constants;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

/**
 * Accepted & Level-Up celebration view replicating Accepted-and-Level-Up.png (Chapter 14).
 */
public class AcceptedView extends StackPane {

    private final ArenaManager manager;
    private final SceneRouter router;

    private final Label pointsGainLbl;
    private final Label subtitleLbl;
    private final Label basePtsLbl;
    private final Label hintsRowTitleLbl;
    private final Label hintsPenaltyLbl;
    private final Label netPtsLbl;
    private final FlowPane testPillsPane;
    private final VBox levelBanner;
    private final Label levelHeadingLbl;
    private final Label levelSubLbl;

    private Challenge solvedChallenge;

    public AcceptedView(ArenaManager manager, SceneRouter router) {
        this.manager = manager;
        this.router = router;

        setStyle("-fx-background-color: " + Constants.COLOR_PAPER + ";");

        // Decorative geometric background accents from Accepted-and-Level-Up.png
        Circle limeCircle = new Circle(92, ThemePalette.LIME);
        StackPane.setAlignment(limeCircle, Pos.TOP_LEFT);
        StackPane.setMargin(limeCircle, new Insets(100, 0, 0, 145));

        Rectangle violetSquare = new Rectangle(46, 46, ThemePalette.VIOLET);
        violetSquare.setArcWidth(14);
        violetSquare.setArcHeight(14);
        StackPane.setAlignment(violetSquare, Pos.TOP_RIGHT);
        StackPane.setMargin(violetSquare, new Insets(140, 290, 0, 0));

        Circle lavenderCircle = new Circle(150, ThemePalette.VIOLET_TINT);
        StackPane.setAlignment(lavenderCircle, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(lavenderCircle, new Insets(0, 130, 80, 0));

        // Centered white card
        VBox card = UiFactory.createCard(42);
        card.setMaxWidth(620);
        card.setPrefWidth(620);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setSpacing(20);
        card.setAlignment(Pos.TOP_LEFT);

        Label acceptedPill = UiFactory.badge("ACCEPTED", UiFactory.BadgeTone.GREEN);

        pointsGainLbl = new Label("+84");
        pointsGainLbl.setFont(ThemePalette.headingFont(68));
        pointsGainLbl.setTextFill(ThemePalette.INK);

        subtitleLbl = new Label("Palindrome, solved in Java");
        subtitleLbl.setFont(ThemePalette.bodyFont(18));
        subtitleLbl.setTextFill(ThemePalette.MUTED);

        // Monospace breakdown box
        VBox breakdown = new VBox(10);
        breakdown.getStyleClass().add("mono-box");
        breakdown.setPadding(new Insets(20, 24, 20, 24));

        basePtsLbl = new Label("100");
        hintsRowTitleLbl = new Label("0 hints used");
        hintsPenaltyLbl = new Label("0");
        netPtsLbl = new Label("100");

        breakdown.getChildren().addAll(
                buildBreakdownRow(new Label("Base points"), basePtsLbl),
                buildBreakdownRow(hintsRowTitleLbl, hintsPenaltyLbl),
                buildBreakdownRow(new Label("You earned"), netPtsLbl)
        );

        testPillsPane = new FlowPane(10, 10);
        testPillsPane.setAlignment(Pos.CENTER_LEFT);

        levelBanner = new VBox(4);
        levelBanner.getStyleClass().add("lime-banner");
        levelBanner.setPadding(new Insets(20, 24, 20, 24));
        levelHeadingLbl = new Label("LEVEL UP");
        levelHeadingLbl.setFont(ThemePalette.headingFont(22));
        levelHeadingLbl.setTextFill(ThemePalette.INK);
        levelSubLbl = new Label("Level 2 unlocked. Medium problems are open.");
        levelSubLbl.setFont(ThemePalette.bodyMedium(16));
        levelSubLbl.setTextFill(ThemePalette.INK);
        levelBanner.getChildren().addAll(levelHeadingLbl, levelSubLbl);

        Button nextBtn = UiFactory.primaryButton("Next problem");
        nextBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(nextBtn, Priority.ALWAYS);
        nextBtn.setOnAction(e -> {
            Challenge next = manager.getNextChallengeAfter(solvedChallenge);
            if (next != null) {
                manager.setActiveChallenge(next);
            }
            router.navigateTo(SceneRouter.Route.PRACTICE);
        });

        Button tryLangBtn = UiFactory.secondaryButton("Try another language");
        tryLangBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(tryLangBtn, Priority.ALWAYS);
        tryLangBtn.setOnAction(e -> {
            if (solvedChallenge != null) {
                manager.setActiveChallenge(solvedChallenge);
            }
            router.navigateTo(SceneRouter.Route.PRACTICE);
        });

        HBox actions = new HBox(14, nextBtn, tryLangBtn);

        card.getChildren().addAll(acceptedPill, pointsGainLbl, subtitleLbl, breakdown, testPillsPane, levelBanner, actions);
        getChildren().addAll(limeCircle, violetSquare, lavenderCircle, card);
    }

    private HBox buildBreakdownRow(Label left, Label right) {
        left.setFont(ThemePalette.monoFont(16));
        left.setTextFill(ThemePalette.INK);
        left.setMinWidth(175);
        right.setFont(ThemePalette.monoBold(16));
        right.setTextFill(ThemePalette.INK);
        HBox row = new HBox(16, left, right);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    public void setResult(Challenge challenge, String language, EvaluationResult result) {
        this.solvedChallenge = challenge;
        int earned = result.getEarnedPoints();
        int base = result.getBasePoints();
        int penalty = result.getHintPenalty();
        int hintsUsed = result.getHintsUsed() > 0 ? result.getHintsUsed() : manager.getRevealedHintCount(challenge);
        if (hintsUsed == 0 && penalty > 0) {
            hintsUsed = 1;
        }

        pointsGainLbl.setText("+" + earned);
        subtitleLbl.setText(challenge.getTitle() + ", solved in " + language);
        basePtsLbl.setText(String.valueOf(base));
        hintsRowTitleLbl.setText(hintsUsed == 1 ? "1 hint used" : hintsUsed + " hints used");
        hintsPenaltyLbl.setText(penalty > 0 ? "-" + penalty : "0");
        netPtsLbl.setText(String.valueOf(earned));

        testPillsPane.getChildren().clear();
        TestCaseResult[] tests = result.getTestResults();
        for (TestCaseResult tr : tests) {
            testPillsPane.getChildren().add(UiFactory.badge("Test " + tr.getIndex() + " PASSED", UiFactory.BadgeTone.GREEN));
        }

        if (result.isLeveledUp()) {
            levelHeadingLbl.setText("LEVEL UP");
            String tierUnlock = result.getNewLevel() >= 3
                    ? "Hard problems and leaderboard mastery unlocked."
                    : "Medium problems are open.";
            levelSubLbl.setText("Level " + result.getNewLevel() + " unlocked. " + tierUnlock);
            levelBanner.setStyle("-fx-background-color: " + Constants.COLOR_LIME + "; -fx-background-radius: 14;");
        } else {
            levelHeadingLbl.setText("STREAK UPDATED");
            levelSubLbl.setText("Keep going! Reach " + Constants.STREAK_FOR_LEVEL_UP + " streak to unlock the next level.");
            levelBanner.setStyle("-fx-background-color: " + Constants.COLOR_VIOLET_TINT + "; -fx-background-radius: 14;");
        }
    }
}
