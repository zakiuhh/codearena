package com.codearena.ui.views;

import com.codearena.model.Challenge;
import com.codearena.model.Competitor;
import com.codearena.model.EvaluationResult;
import com.codearena.model.Submission;
import com.codearena.model.UserAccount;
import com.codearena.service.ArenaManager;
import com.codearena.ui.SceneRouter;
import com.codearena.ui.ThemePalette;
import com.codearena.ui.components.DonutProgressRing;
import com.codearena.ui.components.UiFactory;
import com.codearena.util.Constants;
import com.codearena.util.FormatUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Dashboard / Home view replicating Home.png at 1920x1080 (Chapters 5, 14).
 */
public class HomeView extends ScrollPane {

    private final ArenaManager manager;
    private final SceneRouter router;

    private final Label recTitleLbl;
    private final HBox recBadgesRow;
    private final Button startProblemBtn;

    private final Label scoreNumberLbl;
    private final Label lastAcceptedLbl;

    private final Label streakCapsLbl;
    private final DonutProgressRing streakRing;

    private final VBox leaderboardListBox;
    private final VBox languageBarsBox;
    private final VBox recentSubmissionsBox;

    private Challenge recommendedChallenge;

    public HomeView(ArenaManager manager, SceneRouter router) {
        this.manager = manager;
        this.router = router;

        getStyleClass().add("clean-scroll");
        setFitToWidth(true);
        setStyle("-fx-background-color: " + Constants.COLOR_PAPER + ";");

        VBox page = new VBox(28);
        page.setAlignment(Pos.TOP_CENTER);
        page.setPadding(new Insets(36, 48, 40, 48));
        page.setStyle("-fx-background-color: " + Constants.COLOR_PAPER + ";");

        VBox content = new VBox(28);
        content.setMaxWidth(1640);
        content.setPrefWidth(1640);

        // Top Row: 3 Cards (50% / 25% / 25%) using GridPane
        GridPane topGrid = new GridPane();
        topGrid.setHgap(26);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(25);
        ColumnConstraints c3 = new ColumnConstraints();
        c3.setPercentWidth(25);
        topGrid.getColumnConstraints().addAll(c1, c2, c3);

        // Card 1: RECOMMENDED NEXT
        VBox recCard = UiFactory.createTintCard(32);
        recCard.setSpacing(14);
        recCard.setMinHeight(240);
        Label recCaps = UiFactory.sectionCaps("RECOMMENDED NEXT");
        recTitleLbl = new Label("Balanced Brackets");
        recTitleLbl.setFont(ThemePalette.headingFont(36));
        recTitleLbl.setTextFill(ThemePalette.INK);
        recTitleLbl.setWrapText(true);

        recBadgesRow = new HBox(10);
        recBadgesRow.setAlignment(Pos.CENTER_LEFT);

        Region recSpacer = new Region();
        VBox.setVgrow(recSpacer, Priority.ALWAYS);

        startProblemBtn = UiFactory.primaryButton("Start problem");
        startProblemBtn.setPadding(new Insets(12, 28, 12, 28));
        startProblemBtn.setOnAction(e -> {
            if (recommendedChallenge != null) {
                manager.setActiveChallenge(recommendedChallenge);
            }
            router.navigateTo(SceneRouter.Route.PRACTICE);
        });

        recCard.getChildren().addAll(recCaps, recTitleLbl, recBadgesRow, recSpacer, startProblemBtn);

        // Card 2: SCORE
        VBox scoreCard = UiFactory.createCard(32);
        scoreCard.setSpacing(10);
        scoreCard.setMinHeight(240);
        Label scoreCaps = UiFactory.sectionCaps("SCORE");

        Region sTop = new Region();
        VBox.setVgrow(sTop, Priority.ALWAYS);
        scoreNumberLbl = new Label("1,240");
        scoreNumberLbl.setFont(ThemePalette.headingFont(58));
        scoreNumberLbl.setTextFill(ThemePalette.INK);
        Region sBot = new Region();
        VBox.setVgrow(sBot, Priority.ALWAYS);

        lastAcceptedLbl = new Label("+84 last accepted");
        lastAcceptedLbl.setFont(ThemePalette.bodyBold(16));
        lastAcceptedLbl.setTextFill(ThemePalette.GREEN_FG);

        scoreCard.getChildren().addAll(scoreCaps, sTop, scoreNumberLbl, sBot, lastAcceptedLbl);

        // Card 3: LEVEL STREAK
        VBox streakCard = UiFactory.createCard(32);
        streakCard.setSpacing(16);
        streakCard.setMinHeight(240);
        streakCard.setAlignment(Pos.TOP_CENTER);
        streakCapsLbl = UiFactory.sectionCaps("LEVEL 2 STREAK");

        streakRing = new DonutProgressRing(136, 13);
        StackPane ringWrap = new StackPane(streakRing);
        VBox.setVgrow(ringWrap, Priority.ALWAYS);
        ringWrap.setAlignment(Pos.CENTER);

        streakCard.getChildren().addAll(streakCapsLbl, ringWrap);

        topGrid.add(recCard, 0, 0);
        topGrid.add(scoreCard, 1, 0);
        topGrid.add(streakCard, 2, 0);

        // Bottom Row: 2 Columns (50% / 50%)
        GridPane bottomGrid = new GridPane();
        bottomGrid.setHgap(26);
        ColumnConstraints b1 = new ColumnConstraints();
        b1.setPercentWidth(50);
        ColumnConstraints b2 = new ColumnConstraints();
        b2.setPercentWidth(50);
        bottomGrid.getColumnConstraints().addAll(b1, b2);

        // Left Card: LEADERBOARD (top 5)
        VBox leaderboardCard = UiFactory.createCard(32);
        leaderboardCard.setSpacing(18);
        leaderboardCard.setMinHeight(460);
        HBox lbHeader = new HBox();
        lbHeader.setAlignment(Pos.CENTER_LEFT);
        Label lbCaps = UiFactory.sectionCaps("LEADERBOARD");
        lbHeader.getChildren().add(lbCaps);
        lbHeader.setStyle("-fx-cursor: hand;");
        lbHeader.setOnMouseClicked(e -> router.navigateTo(SceneRouter.Route.LEADERBOARD));

        leaderboardListBox = new VBox(10);
        leaderboardCard.getChildren().addAll(lbHeader, leaderboardListBox);

        // Right Column: SOLVED BY LANGUAGE + RECENT SUBMISSIONS
        VBox rightCol = new VBox(26);

        VBox langCard = UiFactory.createCard(32);
        langCard.setSpacing(18);
        Label langCaps = UiFactory.sectionCaps("SOLVED BY LANGUAGE");
        languageBarsBox = new VBox(16);
        langCard.getChildren().addAll(langCaps, languageBarsBox);

        VBox recentCard = UiFactory.createCard(32);
        recentCard.setSpacing(16);
        VBox.setVgrow(recentCard, Priority.ALWAYS);
        Label recentCaps = UiFactory.sectionCaps("RECENT SUBMISSIONS");
        recentSubmissionsBox = new VBox(14);
        recentCard.getChildren().addAll(recentCaps, recentSubmissionsBox);

        rightCol.getChildren().addAll(langCard, recentCard);

        bottomGrid.add(leaderboardCard, 0, 0);
        bottomGrid.add(rightCol, 1, 0);

        content.getChildren().addAll(topGrid, bottomGrid);
        page.getChildren().add(content);
        setContent(page);
    }

    public void refresh() {
        // Recommended next challenge
        recommendedChallenge = manager.getRecommendedChallenge();
        recBadgesRow.getChildren().clear();
        if (recommendedChallenge != null) {
            recTitleLbl.setText(recommendedChallenge.getTitle());
            recBadgesRow.getChildren().addAll(
                    UiFactory.badge(recommendedChallenge.getDifficulty(), UiFactory.toneForDifficulty(recommendedChallenge.getDifficulty())),
                    UiFactory.badge(recommendedChallenge.getMaxPoints() + " pts", UiFactory.BadgeTone.BLUE)
            );
        }

        UserAccount current = manager.getCurrentUser();
        int[] langCounts = new int[]{0, 0, 0};

        if (current instanceof Competitor) {
            Competitor comp = (Competitor) current;
            scoreNumberLbl.setText(FormatUtils.formatScore(comp.getScore()));
            if (comp.getLastAcceptedPoints() > 0) {
                lastAcceptedLbl.setText("+" + comp.getLastAcceptedPoints() + " last accepted");
                lastAcceptedLbl.setTextFill(ThemePalette.GREEN_FG);
            } else {
                lastAcceptedLbl.setText("Ready for first accepted run");
                lastAcceptedLbl.setTextFill(ThemePalette.MUTED);
            }
            streakCapsLbl.setText("LEVEL " + comp.getLevel() + " STREAK");
            streakRing.setProgress(comp.getStreak(), Constants.STREAK_FOR_LEVEL_UP);
            langCounts = comp.getSolvedByLanguage();
        } else {
            scoreNumberLbl.setText("Admin");
            lastAcceptedLbl.setText("Problem Bank Manager");
            lastAcceptedLbl.setTextFill(ThemePalette.VIOLET);
            streakCapsLbl.setText("SYSTEM STATUS");
            streakRing.setProgress(manager.getChallenges().size(), Math.max(1, manager.getChallenges().size()));
        }

        // Leaderboard top 5
        leaderboardListBox.getChildren().clear();
        List<Competitor> ranked = manager.getSortedCompetitors(Competitor.SortCriteria.SCORE);
        if (ranked.isEmpty()) {
            Label emptyLb = new Label("No ranked students yet. Solve a problem in Practice to appear here.");
            emptyLb.setFont(ThemePalette.bodyFont(15));
            emptyLb.setTextFill(ThemePalette.MUTED);
            emptyLb.setWrapText(true);
            leaderboardListBox.getChildren().add(emptyLb);
        } else {
            int limit = Math.min(5, ranked.size());
            for (int i = 0; i < limit; i++) {
                Competitor c = ranked.get(i);
                boolean isMe = current != null && c.getUsername().equalsIgnoreCase(current.getUsername());
                leaderboardListBox.getChildren().add(buildLeaderboardRow(i + 1, c, isMe));
            }
        }

        // Language bars
        languageBarsBox.getChildren().clear();
        int maxCount = Math.max(1, Math.max(langCounts[0], Math.max(langCounts[1], langCounts[2])));
        languageBarsBox.getChildren().addAll(
                buildLanguageBar("Python", langCounts[0], maxCount, Constants.COLOR_VIOLET),
                buildLanguageBar("Java", langCounts[1], maxCount, "#8A4B00"),
                buildLanguageBar("C++", langCounts[2], maxCount, Constants.COLOR_GREEN_FG)
        );

        // Recent submissions
        recentSubmissionsBox.getChildren().clear();
        List<Submission> subs = manager.getSubmissionsForCurrentUser();
        if (subs.isEmpty()) {
            Label empty = new Label("No submissions yet. Start practicing to record runs.");
            empty.setFont(ThemePalette.bodyFont(15));
            empty.setTextFill(ThemePalette.MUTED);
            recentSubmissionsBox.getChildren().add(empty);
        } else {
            int subLimit = Math.min(3, subs.size());
            for (int i = 0; i < subLimit; i++) {
                recentSubmissionsBox.getChildren().add(buildRecentRow(subs.get(i)));
            }
        }
    }

    private HBox buildLeaderboardRow(int rank, Competitor c, boolean highlight) {
        HBox row = new HBox(18);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(16, 20, 16, 20));
        row.setStyle(highlight
                ? "-fx-background-color: " + Constants.COLOR_VIOLET_TINT + "; -fx-background-radius: 12; -fx-cursor: hand;"
                : "-fx-background-color: transparent; -fx-background-radius: 12; -fx-cursor: hand;");
        row.setOnMouseClicked(e -> router.navigateTo(SceneRouter.Route.LEADERBOARD));

        Label rankLbl = new Label(String.valueOf(rank));
        rankLbl.setFont(ThemePalette.bodyBold(16));
        rankLbl.setTextFill(highlight ? ThemePalette.VIOLET : ThemePalette.MUTED);
        rankLbl.setMinWidth(24);

        Label nameLbl = new Label(c.getUsername());
        nameLbl.setFont(highlight ? ThemePalette.bodyBold(17) : ThemePalette.bodyMedium(17));
        nameLbl.setTextFill(ThemePalette.INK);
        HBox.setHgrow(nameLbl, Priority.ALWAYS);
        nameLbl.setMaxWidth(Double.MAX_VALUE);

        Label lvlLbl = new Label("Lvl " + c.getLevel());
        lvlLbl.setFont(ThemePalette.bodyMedium(15));
        lvlLbl.setTextFill(ThemePalette.MUTED);
        lvlLbl.setMinWidth(74);

        Label solvedLbl = new Label(c.getSolvedCount() + " solved");
        solvedLbl.setFont(ThemePalette.bodyMedium(15));
        solvedLbl.setTextFill(ThemePalette.MUTED);
        solvedLbl.setMinWidth(100);

        Label scoreLbl = new Label(FormatUtils.formatScore(c.getScore()));
        scoreLbl.setFont(ThemePalette.bodyBold(17));
        scoreLbl.setTextFill(ThemePalette.INK);
        scoreLbl.setMinWidth(72);
        scoreLbl.setAlignment(Pos.CENTER_RIGHT);

        row.getChildren().addAll(rankLbl, nameLbl, lvlLbl, solvedLbl, scoreLbl);
        return row;
    }

    private HBox buildLanguageBar(String language, int count, int maxCount, String fillHex) {
        Label langLbl = new Label(language);
        langLbl.setFont(ThemePalette.bodyMedium(16));
        langLbl.setTextFill(ThemePalette.INK);
        langLbl.setMinWidth(82);

        double ratio = count <= 0 ? 0.04 : Math.max(0.12, (double) count / maxCount);

        StackPane track = new StackPane();
        track.setAlignment(Pos.CENTER_LEFT);
        track.setMinHeight(12);
        track.setPrefHeight(12);
        track.setMaxHeight(12);
        track.setStyle("-fx-background-color: " + Constants.COLOR_LINE + "; -fx-background-radius: 999;");
        HBox.setHgrow(track, Priority.ALWAYS);

        Region fill = new Region();
        fill.setMinHeight(12);
        fill.setPrefHeight(12);
        fill.setMaxHeight(12);
        fill.setStyle("-fx-background-color: " + fillHex + "; -fx-background-radius: 999;");
        fill.maxWidthProperty().bind(track.widthProperty().multiply(ratio));
        fill.prefWidthProperty().bind(track.widthProperty().multiply(ratio));

        track.getChildren().add(fill);

        Label countLbl = new Label(String.valueOf(count));
        countLbl.setFont(ThemePalette.bodyBold(16));
        countLbl.setTextFill(ThemePalette.MUTED);
        countLbl.setMinWidth(28);
        countLbl.setAlignment(Pos.CENTER_RIGHT);

        HBox row = new HBox(18, langLbl, track, countLbl);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private HBox buildRecentRow(Submission s) {
        UiFactory.BadgeTone tone = s.getVerdict() == EvaluationResult.Verdict.ACCEPTED
                ? UiFactory.BadgeTone.GREEN
                : (s.getVerdict() == EvaluationResult.Verdict.TIME_LIMIT_EXCEEDED
                ? UiFactory.BadgeTone.AMBER
                : UiFactory.BadgeTone.RED);

        Label badge = UiFactory.badge(s.getShortVerdictLabel(), tone);
        Label title = new Label(s.getChallengeTitle());
        title.setFont(ThemePalette.bodyMedium(16));
        title.setTextFill(ThemePalette.INK);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lang = new Label(s.getLanguage());
        lang.setFont(ThemePalette.bodyMedium(15));
        lang.setTextFill(ThemePalette.MUTED);

        HBox row = new HBox(14, badge, title, spacer, lang);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(4, 0, 4, 0));
        return row;
    }
}
