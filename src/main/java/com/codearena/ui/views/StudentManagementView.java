package com.codearena.ui.views;

import com.codearena.exception.DataPersistenceException;
import com.codearena.model.Competitor;
import com.codearena.model.Submission;
import com.codearena.service.ArenaManager;
import com.codearena.service.ScoreCalculator;
import com.codearena.ui.ThemePalette;
import com.codearena.ui.components.UiFactory;
import com.codearena.util.Constants;
import com.codearena.util.FormatUtils;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Admin Student Management System view replacing Feedback for Admin accounts (Chapters 14, 15).
 * Allows inspecting registered students, searching/sorting, and removing student accounts.
 */
public class StudentManagementView extends ScrollPane {

    private enum SortMode {
        NAME,
        SCORE,
        LEVEL
    }

    private final ArenaManager manager;

    private SortMode sortMode = SortMode.NAME;
    private Competitor selectedStudent;

    private final TextField searchField;
    private final Button sortNameBtn;
    private final Button sortScoreBtn;
    private final Button sortLevelBtn;
    private final Label statusBannerLbl;
    private final ListView<Competitor> studentListView;
    private final Label emptyListLbl;

    private final Label totalStudentsTileVal;
    private final Label rankedStudentsTileVal;
    private final Label totalSubmissionsTileVal;
    private final Label avgScoreTileVal;

    private final VBox detailContentBox;

    public StudentManagementView(ArenaManager manager) {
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
        leftC.setPercentWidth(58);
        ColumnConstraints rightC = new ColumnConstraints();
        rightC.setPercentWidth(42);
        grid.getColumnConstraints().addAll(leftC, rightC);

        // Left Card: STUDENT MANAGEMENT
        VBox listCard = UiFactory.createCard(32);
        listCard.setSpacing(18);
        listCard.setMinHeight(720);

        Label mgmtCaps = UiFactory.sectionCaps("STUDENT MANAGEMENT");

        sortNameBtn = new Button("Name");
        sortScoreBtn = new Button("Score");
        sortLevelBtn = new Button("Level");
        sortNameBtn.setOnAction(e -> changeSort(SortMode.NAME));
        sortScoreBtn.setOnAction(e -> changeSort(SortMode.SCORE));
        sortLevelBtn.setOnAction(e -> changeSort(SortMode.LEVEL));

        HBox sortTrack = new HBox(4, sortNameBtn, sortScoreBtn, sortLevelBtn);
        sortTrack.getStyleClass().add("segmented-track");

        Region headSpacer = new Region();
        HBox.setHgrow(headSpacer, Priority.ALWAYS);
        HBox cardHeader = new HBox(12, mgmtCaps, headSpacer, sortTrack);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        searchField = new TextField();
        searchField.getStyleClass().add("ca-input");
        searchField.setPromptText("Search students by username...");
        searchField.setMinHeight(48);
        searchField.textProperty().addListener((obs, o, n) -> refreshListOnly());

        statusBannerLbl = new Label();
        statusBannerLbl.setFont(ThemePalette.bodyMedium(14));
        statusBannerLbl.setPadding(new Insets(10, 14, 10, 14));
        statusBannerLbl.setMaxWidth(Double.MAX_VALUE);
        statusBannerLbl.setVisible(false);
        statusBannerLbl.setManaged(false);

        emptyListLbl = new Label("No students registered yet. Students appear here after creating an account.");
        emptyListLbl.setFont(ThemePalette.bodyFont(16));
        emptyListLbl.setTextFill(ThemePalette.MUTED);
        emptyListLbl.setWrapText(true);
        emptyListLbl.setPadding(new Insets(24, 8, 24, 8));

        studentListView = new ListView<>();
        studentListView.getStyleClass().add("clean-list-view");
        VBox.setVgrow(studentListView, Priority.ALWAYS);
        studentListView.setPrefHeight(480);
        studentListView.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            selectedStudent = newSel;
            refreshDetailCard();
        });

        studentListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Competitor item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label avatar = new Label(item.getInitials());
                avatar.setFont(ThemePalette.bodyBold(14));
                avatar.setTextFill(ThemePalette.VIOLET);
                avatar.setAlignment(Pos.CENTER);
                avatar.setMinSize(40, 40);
                avatar.setPrefSize(40, 40);
                avatar.setStyle("-fx-background-color: " + Constants.COLOR_VIOLET_TINT + "; -fx-background-radius: 999;");

                Label nameLbl = new Label(item.getUsername());
                nameLbl.setFont(ThemePalette.bodyBold(16));
                nameLbl.setTextFill(ThemePalette.INK);

                Label joinedLbl = new Label("Joined " + item.getCreatedDate());
                joinedLbl.setFont(ThemePalette.bodyFont(13));
                joinedLbl.setTextFill(ThemePalette.MUTED);

                VBox nameCol = new VBox(2, nameLbl, joinedLbl);

                Label lvlBadge = UiFactory.badge("Level " + item.getLevel(), UiFactory.BadgeTone.BLUE);

                Label statsLbl = new Label(item.getSolvedCount() + " solved · "
                        + item.getAccuracyPercent() + "% · "
                        + FormatUtils.formatScore(item.getScore(), "pts"));
                statsLbl.setFont(ThemePalette.bodyMedium(14));
                statsLbl.setTextFill(ThemePalette.MUTED);

                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);

                Button removeBtn = new Button("Remove");
                removeBtn.getStyleClass().add("btn-danger-outline");
                removeBtn.setOnAction(e -> handleRemoveStudent(item));

                HBox row = new HBox(14, avatar, nameCol, lvlBadge, statsLbl, sp, removeBtn);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(8, 8, 8, 8));
                setGraphic(row);
            }
        });

        listCard.getChildren().addAll(cardHeader, searchField, statusBannerLbl, emptyListLbl, studentListView);

        // Right Column: OVERVIEW + STUDENT DETAILS
        VBox rightCol = new VBox(24);

        VBox overviewCard = UiFactory.createCard(28);
        overviewCard.setSpacing(16);
        Label overviewCaps = UiFactory.sectionCaps("OVERVIEW");

        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(14);
        statsGrid.setVgap(14);
        for (int c = 0; c < 2; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(50);
            statsGrid.getColumnConstraints().add(cc);
        }

        totalStudentsTileVal = new Label("0");
        rankedStudentsTileVal = new Label("0");
        totalSubmissionsTileVal = new Label("0");
        avgScoreTileVal = new Label("0");

        statsGrid.add(buildTile(totalStudentsTileVal, "Registered Students"), 0, 0);
        statsGrid.add(buildTile(rankedStudentsTileVal, "Ranked Scorers"), 1, 0);
        statsGrid.add(buildTile(totalSubmissionsTileVal, "Total Submissions"), 0, 1);
        statsGrid.add(buildTile(avgScoreTileVal, "Average Score"), 1, 1);

        overviewCard.getChildren().addAll(overviewCaps, statsGrid);

        VBox detailCard = UiFactory.createCard(28);
        detailCard.setSpacing(14);
        VBox.setVgrow(detailCard, Priority.ALWAYS);
        Label detailCaps = UiFactory.sectionCaps("STUDENT DETAILS");
        detailContentBox = new VBox(14);
        VBox.setVgrow(detailContentBox, Priority.ALWAYS);
        detailCard.getChildren().addAll(detailCaps, detailContentBox);

        rightCol.getChildren().addAll(overviewCard, detailCard);

        grid.add(listCard, 0, 0);
        grid.add(rightCol, 1, 0);

        page.getChildren().add(grid);
        setContent(page);
    }

    private VBox buildTile(Label valueLbl, String title) {
        valueLbl.setFont(ThemePalette.headingFont(32));
        valueLbl.setTextFill(ThemePalette.INK);
        Label sub = new Label(title);
        sub.setFont(ThemePalette.bodyFont(14));
        sub.setTextFill(ThemePalette.MUTED);
        VBox box = new VBox(4, valueLbl, sub);
        box.setPadding(new Insets(16, 18, 16, 18));
        box.setStyle("-fx-background-color: " + Constants.COLOR_PAPER + "; -fx-background-radius: 14;");
        return box;
    }

    private void changeSort(SortMode mode) {
        this.sortMode = mode;
        refreshListOnly();
    }

    public void refresh() {
        statusBannerLbl.setVisible(false);
        statusBannerLbl.setManaged(false);
        refreshOverviewTiles();
        refreshListOnly();
        refreshDetailCard();
    }

    private void refreshOverviewTiles() {
        List<Competitor> all = manager.getAllStudents();
        int ranked = manager.getSortedCompetitors(Competitor.SortCriteria.SCORE).size();
        int sumScore = 0;
        for (Competitor c : all) {
            sumScore += c.getScore();
        }
        int avg = all.isEmpty() ? 0 : (int) Math.round((double) sumScore / all.size());

        totalStudentsTileVal.setText(String.valueOf(all.size()));
        rankedStudentsTileVal.setText(String.valueOf(ranked));
        totalSubmissionsTileVal.setText(String.valueOf(manager.getTotalSubmissionCount()));
        avgScoreTileVal.setText(FormatUtils.formatScore(avg));
    }

    private void refreshListOnly() {
        setSeg(sortNameBtn, sortMode == SortMode.NAME);
        setSeg(sortScoreBtn, sortMode == SortMode.SCORE);
        setSeg(sortLevelBtn, sortMode == SortMode.LEVEL);

        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        List<Competitor> all = manager.getAllStudents();
        List<Competitor> filtered = new ArrayList<>();
        for (Competitor c : all) {
            if (query.isEmpty() || c.getUsername().toLowerCase(Locale.ROOT).contains(query)) {
                filtered.add(c);
            }
        }

        sortStudents(filtered, sortMode);

        boolean isEmpty = filtered.isEmpty();
        emptyListLbl.setVisible(isEmpty);
        emptyListLbl.setManaged(isEmpty);
        if (isEmpty && !query.isEmpty()) {
            emptyListLbl.setText("No student matches \"" + searchField.getText().trim() + "\".");
        } else if (isEmpty) {
            emptyListLbl.setText("No students registered yet. Students appear here after creating an account.");
        }
        studentListView.setVisible(!isEmpty);
        studentListView.setManaged(!isEmpty);
        studentListView.setItems(FXCollections.observableArrayList(filtered));

        if (selectedStudent != null && !filtered.contains(selectedStudent)) {
            selectedStudent = filtered.isEmpty() ? null : filtered.get(0);
        }
    }

    private void sortStudents(List<Competitor> list, SortMode mode) {
        for (int i = 0; i < list.size() - 1; i++) {
            int best = i;
            for (int j = i + 1; j < list.size(); j++) {
                if (comesBefore(list.get(j), list.get(best), mode)) {
                    best = j;
                }
            }
            if (best != i) {
                Competitor temp = list.get(i);
                list.set(i, list.get(best));
                list.set(best, temp);
            }
        }
    }

    private boolean comesBefore(Competitor a, Competitor b, SortMode mode) {
        if (mode == SortMode.SCORE) {
            return a.compareBy(b, Competitor.SortCriteria.SCORE) < 0;
        }
        if (mode == SortMode.LEVEL) {
            if (a.getLevel() != b.getLevel()) {
                return a.getLevel() > b.getLevel();
            }
            return a.getScore() > b.getScore();
        }
        return a.getUsername().compareToIgnoreCase(b.getUsername()) < 0;
    }

    private void refreshDetailCard() {
        detailContentBox.getChildren().clear();
        if (selectedStudent == null) {
            Label hint = new Label("Select a student from the list to inspect their solved problems, accuracy, and submission activity.");
            hint.setFont(ThemePalette.bodyFont(15));
            hint.setTextFill(ThemePalette.MUTED);
            hint.setWrapText(true);
            detailContentBox.getChildren().add(hint);
            return;
        }

        Competitor s = selectedStudent;
        String tier = ScoreCalculator.getRankTier(s.getScore(), s.getLevel());

        Label name = new Label(s.getUsername());
        name.setFont(ThemePalette.headingFont(26));
        name.setTextFill(ThemePalette.INK);

        Label meta = new Label(tier + " · Level " + s.getLevel() + " · Joined " + s.getCreatedDate());
        meta.setFont(ThemePalette.bodyMedium(14));
        meta.setTextFill(ThemePalette.MUTED);

        int[] langs = s.getSolvedByLanguage();
        Label metrics = new Label("Score: " + FormatUtils.formatScore(s.getScore(), "pts")
                + "\nSolved: " + s.getSolvedCount()
                + "   |   Attempts: " + s.getAttempts()
                + "   |   Accuracy: " + s.getAccuracyPercent() + "%"
                + "\nLanguages: Python " + langs[0] + " / Java " + langs[1] + " / C++ " + langs[2]);
        metrics.setFont(ThemePalette.monoFont(14));
        metrics.setTextFill(ThemePalette.INK);
        metrics.setMaxWidth(Double.MAX_VALUE);
        metrics.setPadding(new Insets(14, 16, 14, 16));
        metrics.getStyleClass().add("mono-box");

        Label recentCaps = UiFactory.sectionCaps("RECENT ACTIVITY");
        VBox recentBox = new VBox(6);
        List<Submission> subs = manager.getSubmissionsForUser(s.getUsername());
        if (subs.isEmpty()) {
            Label none = new Label("No submissions yet.");
            none.setFont(ThemePalette.bodyFont(14));
            none.setTextFill(ThemePalette.MUTED);
            recentBox.getChildren().add(none);
        } else {
            int limit = Math.min(4, subs.size());
            for (int i = 0; i < limit; i++) {
                Submission sub = subs.get(i);
                Label row = new Label("• " + sub.getShortVerdictLabel() + " — " + sub.getChallengeTitle() + " (" + sub.getLanguage() + ")");
                row.setFont(ThemePalette.bodyFont(14));
                row.setTextFill(ThemePalette.INK);
                recentBox.getChildren().add(row);
            }
        }

        Region sp = new Region();
        VBox.setVgrow(sp, Priority.ALWAYS);

        Button removeSelectedBtn = new Button("Remove student account");
        removeSelectedBtn.getStyleClass().add("btn-danger-outline");
        removeSelectedBtn.setMaxWidth(Double.MAX_VALUE);
        removeSelectedBtn.setMinHeight(46);
        removeSelectedBtn.setOnAction(e -> handleRemoveStudent(s));

        detailContentBox.getChildren().addAll(name, meta, metrics, recentCaps, recentBox, sp, removeSelectedBtn);
    }

    private void handleRemoveStudent(Competitor student) {
        try {
            manager.removeStudent(student);
            if (student.equals(selectedStudent)) {
                selectedStudent = null;
            }
            refreshOverviewTiles();
            refreshListOnly();
            refreshDetailCard();
            statusBannerLbl.setText("Removed student \"" + student.getUsername() + "\" and cleared their submissions.");
            statusBannerLbl.setStyle("-fx-background-color: " + Constants.COLOR_GREEN_BG
                    + "; -fx-background-radius: 10; -fx-text-fill: " + Constants.COLOR_GREEN_FG + ";");
            statusBannerLbl.setVisible(true);
            statusBannerLbl.setManaged(true);
        } catch (DataPersistenceException ex) {
            statusBannerLbl.setText(ex.getMessage());
            statusBannerLbl.setStyle("-fx-background-color: " + Constants.COLOR_RED_BG
                    + "; -fx-background-radius: 10; -fx-text-fill: " + Constants.COLOR_RED_FG + ";");
            statusBannerLbl.setVisible(true);
            statusBannerLbl.setManaged(true);
        }
    }

    private void setSeg(Button b, boolean active) {
        b.getStyleClass().removeAll("segmented-item", "segmented-item-active");
        b.getStyleClass().add(active ? "segmented-item-active" : "segmented-item");
    }
}
