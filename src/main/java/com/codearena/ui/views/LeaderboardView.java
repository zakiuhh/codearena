package com.codearena.ui.views;

import com.codearena.model.Competitor;
import com.codearena.model.UserAccount;
import com.codearena.service.ArenaManager;
import com.codearena.ui.SceneRouter;
import com.codearena.ui.ThemePalette;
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
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.List;

/**
 * Leaderboard view replicating Leaderboard.png and Empty-Leaderboard.png (Chapters 5, 13, 14).
 */
public class LeaderboardView extends StackPane {

    private final ArenaManager manager;
    private final SceneRouter router;

    private Competitor.SortCriteria currentCriteria = Competitor.SortCriteria.SCORE;

    private final ScrollPane populatedPane;
    private final StackPane emptyPane;

    private final HBox podiumRow;
    private final Button sortScoreBtn;
    private final Button sortAccBtn;
    private final Button sortSolvedBtn;
    private final VBox rowsContainer;

    public LeaderboardView(ArenaManager manager, SceneRouter router) {
        this.manager = manager;
        this.router = router;

        setStyle("-fx-background-color: " + Constants.COLOR_PAPER + ";");

        // 1. Populated Leaderboard Pane
        populatedPane = new ScrollPane();
        populatedPane.getStyleClass().add("clean-scroll");
        populatedPane.setFitToWidth(true);
        populatedPane.setStyle("-fx-background-color: " + Constants.COLOR_PAPER + ";");

        VBox page = new VBox();
        page.setAlignment(Pos.TOP_CENTER);
        page.setPadding(new Insets(36, 48, 40, 48));
        page.setStyle("-fx-background-color: " + Constants.COLOR_PAPER + ";");

        GridPane grid = new GridPane();
        grid.setMaxWidth(1640);
        grid.setPrefWidth(1640);
        grid.setHgap(28);

        ColumnConstraints leftC = new ColumnConstraints();
        leftC.setPercentWidth(38);
        ColumnConstraints rightC = new ColumnConstraints();
        rightC.setPercentWidth(62);
        grid.getColumnConstraints().addAll(leftC, rightC);

        // Left Card: TOP 3 THIS WEEK
        VBox podiumCard = UiFactory.createCard(32);
        podiumCard.setMinHeight(720);
        Label podiumCaps = UiFactory.sectionCaps("TOP 3 THIS WEEK");

        Region pushBottom = new Region();
        VBox.setVgrow(pushBottom, Priority.ALWAYS);

        podiumRow = new HBox(18);
        podiumRow.setAlignment(Pos.BOTTOM_CENTER);
        podiumCard.getChildren().addAll(podiumCaps, pushBottom, podiumRow);

        // Right Card: ALL STUDENTS
        VBox tableCard = UiFactory.createCard(32);
        tableCard.setMinHeight(720);
        tableCard.setSpacing(20);

        Label allCaps = UiFactory.sectionCaps("ALL STUDENTS");
        Region headSpacer = new Region();
        HBox.setHgrow(headSpacer, Priority.ALWAYS);

        sortScoreBtn = new Button("Score");
        sortAccBtn = new Button("Accuracy");
        sortSolvedBtn = new Button("Solved");
        sortScoreBtn.setOnAction(e -> changeSort(Competitor.SortCriteria.SCORE));
        sortAccBtn.setOnAction(e -> changeSort(Competitor.SortCriteria.ACCURACY));
        sortSolvedBtn.setOnAction(e -> changeSort(Competitor.SortCriteria.SOLVED));

        HBox sortTrack = new HBox(4, sortScoreBtn, sortAccBtn, sortSolvedBtn);
        sortTrack.getStyleClass().add("segmented-track");

        HBox tableHeader = new HBox(12, allCaps, headSpacer, sortTrack);
        tableHeader.setAlignment(Pos.CENTER_LEFT);

        rowsContainer = new VBox(8);
        VBox.setVgrow(rowsContainer, Priority.ALWAYS);

        Label tieNote = new Label("Ties are broken by name.");
        tieNote.setFont(ThemePalette.bodyFont(14));
        tieNote.setTextFill(ThemePalette.MUTED);

        HBox footerRow = new HBox(tieNote);
        footerRow.setAlignment(Pos.CENTER_LEFT);

        tableCard.getChildren().addAll(tableHeader, rowsContainer, footerRow);

        grid.add(podiumCard, 0, 0);
        grid.add(tableCard, 1, 0);
        page.getChildren().add(grid);
        populatedPane.setContent(page);

        // 2. Empty Leaderboard Pane (Empty-Leaderboard.png)
        emptyPane = new StackPane();
        emptyPane.setStyle("-fx-background-color: " + Constants.COLOR_PAPER + ";");

        VBox emptyCard = UiFactory.createCard(48);
        emptyCard.setMaxWidth(600);
        emptyCard.setPrefWidth(600);
        emptyCard.setMaxHeight(Region.USE_PREF_SIZE);
        emptyCard.setAlignment(Pos.CENTER);
        emptyCard.setSpacing(18);

        // Dashed podium outline illustration
        HBox dashedPodium = new HBox(16);
        dashedPodium.setAlignment(Pos.BOTTOM_CENTER);
        dashedPodium.setPadding(new Insets(8, 0, 12, 0));
        dashedPodium.getChildren().addAll(
                createDashedBar(84, 108),
                createDashedBar(84, 154),
                createDashedBar(84, 72)
        );

        Label emptyTitle = new Label("No students on the board yet");
        emptyTitle.setFont(ThemePalette.headingFont(32));
        emptyTitle.setTextFill(ThemePalette.INK);

        Label emptySub = new Label("Solve a problem to put the first score here.");
        emptySub.setFont(ThemePalette.bodyFont(17));
        emptySub.setTextFill(ThemePalette.MUTED);

        Button startPracticingBtn = UiFactory.primaryButton("Start practicing");
        startPracticingBtn.setPadding(new Insets(13, 32, 13, 32));
        startPracticingBtn.setOnAction(e -> router.navigateTo(SceneRouter.Route.PRACTICE));

        emptyCard.getChildren().addAll(dashedPodium, emptyTitle, emptySub, startPracticingBtn);
        emptyPane.getChildren().add(emptyCard);

        getChildren().addAll(populatedPane, emptyPane);
    }

    private Rectangle createDashedBar(double w, double h) {
        Rectangle r = new Rectangle(w, h);
        r.setArcWidth(14);
        r.setArcHeight(14);
        r.setFill(Color.TRANSPARENT);
        r.setStroke(Color.web("#C7CDD9"));
        r.setStrokeWidth(2);
        r.getStrokeDashArray().addAll(6.0, 5.0);
        return r;
    }

    private void changeSort(Competitor.SortCriteria criteria) {
        this.currentCriteria = criteria;
        refresh();
    }

    public void refresh() {
        List<Competitor> rankedByScore = manager.getSortedCompetitors(Competitor.SortCriteria.SCORE);
        boolean isEmpty = rankedByScore.isEmpty();

        populatedPane.setVisible(!isEmpty);
        populatedPane.setManaged(!isEmpty);
        emptyPane.setVisible(isEmpty);
        emptyPane.setManaged(isEmpty);

        if (isEmpty) {
            return;
        }

        // Update segmented sort buttons
        setSeg(sortScoreBtn, currentCriteria == Competitor.SortCriteria.SCORE);
        setSeg(sortAccBtn, currentCriteria == Competitor.SortCriteria.ACCURACY);
        setSeg(sortSolvedBtn, currentCriteria == Competitor.SortCriteria.SOLVED);

        // Podium always displays Top 3 by Score (Rank 2 left, Rank 1 center, Rank 3 right)
        podiumRow.getChildren().clear();
        Competitor first = rankedByScore.size() >= 1 ? rankedByScore.get(0) : null;
        Competitor second = rankedByScore.size() >= 2 ? rankedByScore.get(1) : null;
        Competitor third = rankedByScore.size() >= 3 ? rankedByScore.get(2) : null;

        if (second != null) {
            podiumRow.getChildren().add(buildPodiumColumn(2, second, 225, false));
        }
        if (first != null) {
            podiumRow.getChildren().add(buildPodiumColumn(1, first, 315, true));
        }
        if (third != null) {
            podiumRow.getChildren().add(buildPodiumColumn(3, third, 165, false));
        }

        // Right-side sorted list
        List<Competitor> displayed = manager.getSortedCompetitors(currentCriteria);
        UserAccount current = manager.getCurrentUser();
        rowsContainer.getChildren().clear();

        for (int i = 0; i < displayed.size(); i++) {
            Competitor c = displayed.get(i);
            boolean isMe = current != null && c.getUsername().equalsIgnoreCase(current.getUsername());
            rowsContainer.getChildren().add(buildStudentRow(i + 1, c, isMe));
        }
    }

    private VBox buildPodiumColumn(int rank, Competitor comp, double barHeight, boolean primary) {
        Label nameLbl = new Label(comp.getUsername());
        nameLbl.setFont(ThemePalette.bodyBold(16));
        nameLbl.setTextFill(ThemePalette.INK);

        Label ptsLbl = new Label(FormatUtils.formatScore(comp.getScore(), "pts"));
        ptsLbl.setFont(ThemePalette.bodyFont(14));
        ptsLbl.setTextFill(ThemePalette.MUTED);

        Label rankNum = new Label(String.valueOf(rank));
        rankNum.setFont(ThemePalette.headingFont(48));
        rankNum.setTextFill(primary ? ThemePalette.LIME : ThemePalette.VIOLET);

        StackPane bar = new StackPane(rankNum);
        bar.setAlignment(Pos.TOP_CENTER);
        bar.setPadding(new Insets(26, 0, 0, 0));
        bar.setPrefHeight(barHeight);
        bar.setMinHeight(barHeight);
        bar.setPrefWidth(150);
        bar.setStyle("-fx-background-color: " + (primary ? Constants.COLOR_VIOLET : Constants.COLOR_VIOLET_TINT)
                + "; -fx-background-radius: 18 18 0 0;");

        VBox col = new VBox(8, nameLbl, ptsLbl, bar);
        col.setAlignment(Pos.BOTTOM_CENTER);
        col.setMaxWidth(175);
        HBox.setHgrow(col, Priority.ALWAYS);
        return col;
    }

    private HBox buildStudentRow(int rank, Competitor c, boolean isMe) {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(18, 22, 18, 22));
        row.setStyle(isMe
                ? "-fx-background-color: " + Constants.COLOR_VIOLET_TINT + "; -fx-background-radius: 12;"
                : "-fx-background-color: transparent; -fx-background-radius: 12;");

        Label rankLbl = new Label(String.valueOf(rank));
        rankLbl.setFont(ThemePalette.bodyBold(16));
        rankLbl.setTextFill(isMe ? ThemePalette.VIOLET : ThemePalette.MUTED);
        rankLbl.setMinWidth(26);

        Label nameLbl = new Label(isMe ? c.getUsername() + " (you)" : c.getUsername());
        nameLbl.setFont(isMe ? ThemePalette.bodyBold(17) : ThemePalette.bodyMedium(17));
        nameLbl.setTextFill(ThemePalette.INK);
        HBox.setHgrow(nameLbl, Priority.ALWAYS);
        nameLbl.setMaxWidth(Double.MAX_VALUE);

        Label lvlLbl = new Label("Level " + c.getLevel());
        lvlLbl.setFont(ThemePalette.bodyMedium(15));
        lvlLbl.setTextFill(ThemePalette.MUTED);
        lvlLbl.setMinWidth(90);

        Label solvedLbl = new Label(c.getSolvedCount() + " solved");
        solvedLbl.setFont(ThemePalette.bodyMedium(15));
        solvedLbl.setTextFill(ThemePalette.MUTED);
        solvedLbl.setMinWidth(100);

        Label accLbl = new Label(c.getAccuracyPercent() + "%");
        accLbl.setFont(ThemePalette.bodyMedium(15));
        accLbl.setTextFill(ThemePalette.MUTED);
        accLbl.setMinWidth(70);

        Label scoreLbl = new Label(FormatUtils.formatScore(c.getScore()));
        scoreLbl.setFont(ThemePalette.bodyBold(17));
        scoreLbl.setTextFill(ThemePalette.INK);
        scoreLbl.setMinWidth(76);
        scoreLbl.setAlignment(Pos.CENTER_RIGHT);

        row.getChildren().addAll(rankLbl, nameLbl, lvlLbl, solvedLbl, accLbl, scoreLbl);
        return row;
    }

    private void setSeg(Button b, boolean active) {
        b.getStyleClass().removeAll("segmented-item", "segmented-item-active");
        b.getStyleClass().add(active ? "segmented-item-active" : "segmented-item");
    }
}
