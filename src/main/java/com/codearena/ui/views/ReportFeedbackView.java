package com.codearena.ui.views;

import com.codearena.exception.DataPersistenceException;
import com.codearena.exception.InvalidSubmissionException;
import com.codearena.model.Competitor;
import com.codearena.model.UserAccount;
import com.codearena.service.ArenaManager;
import com.codearena.ui.ThemePalette;
import com.codearena.ui.components.UiFactory;
import com.codearena.util.AppPaths;
import com.codearena.util.Constants;
import com.codearena.util.FormatUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Feedback & Progress Report view replicating Report-and-Feedback.png (Chapters 5, 12, 14).
 */
public class ReportFeedbackView extends ScrollPane {

    private final ArenaManager manager;

    private int selectedRating = 5;
    private final Button[] ratingButtons = new Button[5];
    private final TextArea commentArea;
    private final Label feedbackStatusLbl;

    private final Label scoreTileVal;
    private final Label levelTileVal;
    private final Label solvedTileVal;
    private final Label attemptsTileVal;
    private final Label acceptedTileVal;
    private final Label accuracyTileVal;
    private final Label langBreakdownLbl;
    private final Label savePathCaptionLbl;

    public ReportFeedbackView(ArenaManager manager) {
        this.manager = manager;

        getStyleClass().add("clean-scroll");
        setFitToWidth(true);
        setStyle("-fx-background-color: " + Constants.COLOR_PAPER + ";");

        VBox page = new VBox();
        page.setAlignment(Pos.TOP_CENTER);
        page.setPadding(new Insets(36, 48, 40, 48));
        page.setStyle("-fx-background-color: " + Constants.COLOR_PAPER + ";");

        GridPane grid = new GridPane();
        grid.setMaxWidth(1640);
        grid.setPrefWidth(1640);
        grid.setHgap(28);

        ColumnConstraints leftC = new ColumnConstraints();
        leftC.setPercentWidth(48);
        ColumnConstraints rightC = new ColumnConstraints();
        rightC.setPercentWidth(52);
        grid.getColumnConstraints().addAll(leftC, rightC);

        // Left Card: FEEDBACK
        VBox feedbackCard = UiFactory.createCard(34);
        feedbackCard.setSpacing(18);
        feedbackCard.setMinHeight(720);

        Label fbCaps = UiFactory.sectionCaps("FEEDBACK");
        Label fbHeading = new Label("How is CodeArena so far?");
        fbHeading.setFont(ThemePalette.headingFont(34));
        fbHeading.setTextFill(ThemePalette.INK);

        HBox ratingsRow = new HBox(14);
        ratingsRow.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i < 5; i++) {
            final int rating = i + 1;
            Button btn = new Button(String.valueOf(rating));
            btn.setMinSize(66, 66);
            btn.setPrefSize(66, 66);
            btn.setOnAction(e -> selectRating(rating));
            ratingButtons[i] = btn;
            ratingsRow.getChildren().add(btn);
        }

        Label scaleCaption = new Label("1 is poor, 5 is excellent");
        scaleCaption.setFont(ThemePalette.bodyFont(14));
        scaleCaption.setTextFill(ThemePalette.MUTED);

        Label improveLabel = new Label("What should we improve?");
        improveLabel.setFont(ThemePalette.bodyBold(16));
        improveLabel.setTextFill(ThemePalette.INK);
        improveLabel.setPadding(new Insets(8, 0, 0, 0));

        commentArea = new TextArea();
        commentArea.getStyleClass().add("ca-textarea");
        commentArea.setPromptText("More Hard problems please.");
        commentArea.setWrapText(true);
        commentArea.setPrefHeight(220);

        feedbackStatusLbl = new Label();
        feedbackStatusLbl.setFont(ThemePalette.bodyMedium(14));
        feedbackStatusLbl.setWrapText(true);
        feedbackStatusLbl.setVisible(false);
        feedbackStatusLbl.setManaged(false);

        Region fbSpacer = new Region();
        VBox.setVgrow(fbSpacer, Priority.ALWAYS);

        Button sendBtn = UiFactory.primaryButton("Send feedback");
        sendBtn.setMaxWidth(Double.MAX_VALUE);
        sendBtn.setMinHeight(54);
        sendBtn.setOnAction(e -> handleSendFeedback());

        feedbackCard.getChildren().addAll(
                fbCaps, fbHeading, ratingsRow, scaleCaption,
                improveLabel, commentArea, feedbackStatusLbl, fbSpacer, sendBtn
        );

        // Right Card: PROGRESS REPORT
        VBox reportCard = UiFactory.createCard(34);
        reportCard.setSpacing(22);
        reportCard.setMinHeight(720);

        Label repCaps = UiFactory.sectionCaps("PROGRESS REPORT");

        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(16);
        statsGrid.setVgap(16);
        for (int c = 0; c < 3; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(33.33);
            statsGrid.getColumnConstraints().add(cc);
        }

        scoreTileVal = new Label("1,240");
        levelTileVal = new Label("2");
        solvedTileVal = new Label("6");
        attemptsTileVal = new Label("8");
        acceptedTileVal = new Label("6");
        accuracyTileVal = new Label("75%");

        statsGrid.add(buildStatTile(scoreTileVal, "Score"), 0, 0);
        statsGrid.add(buildStatTile(levelTileVal, "Level"), 1, 0);
        statsGrid.add(buildStatTile(solvedTileVal, "Solved"), 2, 0);
        statsGrid.add(buildStatTile(attemptsTileVal, "Attempts"), 0, 1);
        statsGrid.add(buildStatTile(acceptedTileVal, "Accepted"), 1, 1);
        statsGrid.add(buildStatTile(accuracyTileVal, "Accuracy"), 2, 1);

        Label langCaps = UiFactory.sectionCaps("SOLVED PER LANGUAGE");
        langCaps.setPadding(new Insets(6, 0, 0, 0));

        langBreakdownLbl = new Label("Python 4 / Java 1 / C++ 1");
        langBreakdownLbl.setFont(ThemePalette.bodyMedium(18));
        langBreakdownLbl.setTextFill(ThemePalette.INK);

        Region repSpacer = new Region();
        VBox.setVgrow(repSpacer, Priority.ALWAYS);

        Button saveReportBtn = UiFactory.limeButton("Save report");
        saveReportBtn.setMaxWidth(Double.MAX_VALUE);
        saveReportBtn.setMinHeight(54);
        saveReportBtn.setOnAction(e -> handleSaveReport());

        savePathCaptionLbl = new Label("Saves to " + AppPaths.getDataDirectory().getAbsolutePath());
        savePathCaptionLbl.setFont(ThemePalette.monoFont(14));
        savePathCaptionLbl.setTextFill(ThemePalette.MUTED);
        savePathCaptionLbl.setWrapText(true);

        VBox saveGroup = new VBox(10, saveReportBtn, savePathCaptionLbl);
        reportCard.getChildren().addAll(repCaps, statsGrid, langCaps, langBreakdownLbl, repSpacer, saveGroup);

        grid.add(feedbackCard, 0, 0);
        grid.add(reportCard, 1, 0);

        page.getChildren().add(grid);
        setContent(page);
        selectRating(5);
    }

    private VBox buildStatTile(Label valueLbl, String title) {
        valueLbl.setFont(ThemePalette.headingFont(34));
        valueLbl.setTextFill(ThemePalette.INK);

        Label sub = new Label(title);
        sub.setFont(ThemePalette.bodyFont(15));
        sub.setTextFill(ThemePalette.MUTED);

        VBox tile = new VBox(6, valueLbl, sub);
        tile.setPadding(new Insets(20, 22, 20, 22));
        tile.setStyle("-fx-background-color: " + Constants.COLOR_PAPER + "; -fx-background-radius: 14;");
        return tile;
    }

    private void selectRating(int rating) {
        this.selectedRating = rating;
        for (int i = 0; i < ratingButtons.length; i++) {
            Button b = ratingButtons[i];
            b.getStyleClass().removeAll("rating-btn", "rating-btn-active");
            b.getStyleClass().add((i + 1) == rating ? "rating-btn-active" : "rating-btn");
        }
    }

    public void refresh() {
        UserAccount user = manager.getCurrentUser();
        if (user instanceof Competitor) {
            Competitor comp = (Competitor) user;
            scoreTileVal.setText(FormatUtils.formatScore(comp.getScore()));
            levelTileVal.setText(String.valueOf(comp.getLevel()));
            solvedTileVal.setText(String.valueOf(comp.getSolvedCount()));
            attemptsTileVal.setText(String.valueOf(comp.getAttempts()));
            acceptedTileVal.setText(String.valueOf(comp.getAccepted()));
            accuracyTileVal.setText(comp.getAccuracyPercent() + "%");

            int[] counts = comp.getSolvedByLanguage();
            langBreakdownLbl.setText("Python " + counts[0] + " / Java " + counts[1] + " / C++ " + counts[2]);
            savePathCaptionLbl.setText("Saves to " + AppPaths.getDataDirectory().getAbsolutePath());
            savePathCaptionLbl.setTextFill(ThemePalette.MUTED);
        } else if (user != null) {
            scoreTileVal.setText("Admin");
            levelTileVal.setText("-");
            solvedTileVal.setText(String.valueOf(manager.getChallenges().size()));
            attemptsTileVal.setText("-");
            acceptedTileVal.setText("-");
            accuracyTileVal.setText("-");
            langBreakdownLbl.setText("Problem Bank Active (" + manager.getChallenges().size() + " challenges)");
            savePathCaptionLbl.setText("Saves to " + AppPaths.getDataDirectory().getAbsolutePath());
            savePathCaptionLbl.setTextFill(ThemePalette.MUTED);
        }
    }

    private void handleSendFeedback() {
        try {
            manager.submitFeedback(selectedRating, commentArea.getText());
            commentArea.clear();
            feedbackStatusLbl.setText("Thank you! Feedback saved to " + AppPaths.getFeedbackFile().getAbsolutePath());
            feedbackStatusLbl.setTextFill(ThemePalette.GREEN_FG);
            feedbackStatusLbl.setVisible(true);
            feedbackStatusLbl.setManaged(true);
        } catch (InvalidSubmissionException | DataPersistenceException ex) {
            feedbackStatusLbl.setText(ex.getMessage());
            feedbackStatusLbl.setTextFill(ThemePalette.RED_FG);
            feedbackStatusLbl.setVisible(true);
            feedbackStatusLbl.setManaged(true);
        }
    }

    private void handleSaveReport() {
        try {
            String path = manager.exportCurrentUserReport();
            savePathCaptionLbl.setText("Saved " + path);
            savePathCaptionLbl.setTextFill(ThemePalette.GREEN_FG);
        } catch (DataPersistenceException ex) {
            savePathCaptionLbl.setText(ex.getMessage());
            savePathCaptionLbl.setTextFill(ThemePalette.RED_FG);
        }
    }
}
