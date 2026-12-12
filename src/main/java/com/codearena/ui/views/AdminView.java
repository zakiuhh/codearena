package com.codearena.ui.views;

import com.codearena.exception.DataPersistenceException;
import com.codearena.exception.InvalidSubmissionException;
import com.codearena.model.Challenge;
import com.codearena.model.FeedbackEntry;
import com.codearena.service.ArenaManager;
import com.codearena.ui.ThemePalette;
import com.codearena.ui.components.UiFactory;
import com.codearena.util.Constants;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Admin Problem Bank & Feedback Summary view replicating Admin-Panel.png (Chapters 14, 15).
 */
public class AdminView extends ScrollPane {

    private final ArenaManager manager;

    private String selectedDifficulty = "Easy";
    private final Button easyBtn;
    private final Button mediumBtn;
    private final Button hardBtn;
    private final CheckBox debugChallengeCheck;

    private final TextField titleField;
    private final TextArea descArea;
    private final TextField hint1Field;
    private final TextField hint2Field;
    private final TextField hint3Field;
    private final Label formStatusLbl;

    private final TextArea testCasesArea;
    private final ListView<Challenge> problemBankList;
    private final VBox feedbackDrawerBox;
    private final VBox feedbackEntriesBox;
    private boolean feedbackVisible = false;

    public AdminView(ArenaManager manager) {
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

        // Left Card: ADD PROBLEM
        VBox addCard = UiFactory.createCard(32);
        addCard.setSpacing(18);
        addCard.setMinHeight(720);

        Label addCaps = UiFactory.sectionCaps("ADD PROBLEM");
        Region addHeadSpacer = new Region();
        HBox.setHgrow(addHeadSpacer, Priority.ALWAYS);

        debugChallengeCheck = new CheckBox("Debug challenge (1.25x pts)");
        debugChallengeCheck.setFont(ThemePalette.bodyMedium(13));
        debugChallengeCheck.setTextFill(ThemePalette.MUTED);

        HBox addHeader = new HBox(12, addCaps, addHeadSpacer, debugChallengeCheck);
        addHeader.setAlignment(Pos.CENTER_LEFT);

        easyBtn = new Button("Easy");
        mediumBtn = new Button("Medium");
        hardBtn = new Button("Hard");
        easyBtn.setOnAction(e -> selectDifficulty("Easy"));
        mediumBtn.setOnAction(e -> selectDifficulty("Medium"));
        hardBtn.setOnAction(e -> selectDifficulty("Hard"));

        HBox diffTrack = new HBox(4, easyBtn, mediumBtn, hardBtn);
        diffTrack.getStyleClass().add("segmented-track");
        diffTrack.setMaxWidth(Double.MAX_VALUE);

        Label titleLbl = new Label("Title");
        titleLbl.setFont(ThemePalette.bodyBold(15));
        titleLbl.setTextFill(ThemePalette.INK);

        titleField = new TextField();
        titleField.getStyleClass().add("ca-input");
        titleField.setPromptText("Sum of Two Numbers");
        titleField.setMinHeight(48);

        Label descLbl = new Label("Description (include an example)");
        descLbl.setFont(ThemePalette.bodyBold(15));
        descLbl.setTextFill(ThemePalette.INK);

        descArea = new TextArea();
        descArea.getStyleClass().add("ca-textarea");
        descArea.setPromptText("Read two integers and print their sum.");
        descArea.setWrapText(true);
        descArea.setPrefHeight(165);

        hint1Field = new TextField();
        hint1Field.getStyleClass().add("ca-input");
        hint1Field.setPromptText("Hint 1");
        hint1Field.setMinHeight(48);

        hint2Field = new TextField();
        hint2Field.getStyleClass().add("ca-input");
        hint2Field.setPromptText("Hint 2");
        hint2Field.setMinHeight(48);

        hint3Field = new TextField();
        hint3Field.getStyleClass().add("ca-input");
        hint3Field.setPromptText("Hint 3");
        hint3Field.setMinHeight(48);

        HBox hintsRow = new HBox(12, hint1Field, hint2Field, hint3Field);
        HBox.setHgrow(hint1Field, Priority.ALWAYS);
        HBox.setHgrow(hint2Field, Priority.ALWAYS);
        HBox.setHgrow(hint3Field, Priority.ALWAYS);

        formStatusLbl = new Label();
        formStatusLbl.setFont(ThemePalette.bodyMedium(14));
        formStatusLbl.setWrapText(true);
        formStatusLbl.setVisible(false);
        formStatusLbl.setManaged(false);

        Region pushBottom = new Region();
        VBox.setVgrow(pushBottom, Priority.ALWAYS);

        Button addBtn = UiFactory.primaryButton("Add problem");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setMinHeight(54);
        addBtn.setOnAction(e -> handleAddProblem());

        addCard.getChildren().addAll(addHeader, diffTrack, titleLbl, titleField, descLbl, descArea, hintsRow, formStatusLbl, pushBottom, addBtn);

        // Right Column: TEST CASE + PROBLEM BANK
        VBox rightCol = new VBox(24);

        // Top Card: TEST CASE
        VBox testsCard = UiFactory.createCard(28);
        testsCard.setSpacing(14);

        Label testsCaps = UiFactory.sectionCaps("TEST CASE");
        testCasesArea = new TextArea("3 5\n===\n8");
        testCasesArea.getStyleClass().add("ca-mono-textarea");
        testCasesArea.setPrefHeight(225);

        Label testsHelper = new Label("Each problem has exactly one test case. Use === between input and expected output.");
        testsHelper.setFont(ThemePalette.bodyFont(14));
        testsHelper.setTextFill(ThemePalette.MUTED);

        testsCard.getChildren().addAll(testsCaps, testCasesArea, testsHelper);

        // Bottom Card: PROBLEM BANK
        VBox bankCard = UiFactory.createCard(28);
        bankCard.setSpacing(16);
        VBox.setVgrow(bankCard, Priority.ALWAYS);

        Label bankCaps = UiFactory.sectionCaps("PROBLEM BANK");

        problemBankList = new ListView<>();
        problemBankList.getStyleClass().add("clean-list-view");
        problemBankList.setPrefHeight(290);
        problemBankList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Challenge item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label diffBadge = UiFactory.badge(item.getDifficulty(), UiFactory.toneForDifficulty(item.getDifficulty()));
                Label title = new Label(item.getTitle());
                title.setFont(ThemePalette.bodyMedium(16));
                title.setTextFill(ThemePalette.INK);

                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);

                Button delBtn = new Button("Delete");
                delBtn.getStyleClass().add("btn-danger-outline");
                delBtn.setOnAction(e -> handleDelete(item));

                HBox row = new HBox(14, diffBadge, title, sp, delBtn);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(6, 4, 6, 4));
                setGraphic(row);
            }
        });

        feedbackEntriesBox = new VBox(8);
        feedbackDrawerBox = new VBox(10, UiFactory.sectionCaps("STUDENT FEEDBACK SUMMARY"), feedbackEntriesBox);
        feedbackDrawerBox.setPadding(new Insets(14, 16, 14, 16));
        feedbackDrawerBox.setStyle("-fx-background-color: " + Constants.COLOR_PAPER + "; -fx-background-radius: 12;");
        feedbackDrawerBox.setVisible(false);
        feedbackDrawerBox.setManaged(false);

        Button showFeedbackBtn = UiFactory.secondaryButton("Show feedback summary");
        showFeedbackBtn.setOnAction(e -> {
            feedbackVisible = !feedbackVisible;
            showFeedbackBtn.setText(feedbackVisible ? "Hide feedback summary" : "Show feedback summary");
            feedbackDrawerBox.setVisible(feedbackVisible);
            feedbackDrawerBox.setManaged(feedbackVisible);
            if (feedbackVisible) {
                refreshFeedbackSummary();
            }
        });

        bankCard.getChildren().addAll(bankCaps, problemBankList, showFeedbackBtn, feedbackDrawerBox);

        rightCol.getChildren().addAll(testsCard, bankCard);

        grid.add(addCard, 0, 0);
        grid.add(rightCol, 1, 0);

        page.getChildren().add(grid);
        setContent(page);
        selectDifficulty("Easy");
    }

    private void selectDifficulty(String diff) {
        this.selectedDifficulty = diff;
        setSeg(easyBtn, "Easy".equals(diff));
        setSeg(mediumBtn, "Medium".equals(diff));
        setSeg(hardBtn, "Hard".equals(diff));
    }

    private void setSeg(Button b, boolean active) {
        b.getStyleClass().removeAll("segmented-item", "segmented-item-active");
        b.getStyleClass().add(active ? "segmented-item-active" : "segmented-item");
    }

    public void refresh() {
        problemBankList.setItems(FXCollections.observableArrayList(manager.getChallenges()));
        if (feedbackVisible) {
            refreshFeedbackSummary();
        }
    }

    private void refreshFeedbackSummary() {
        feedbackEntriesBox.getChildren().clear();
        List<FeedbackEntry> entries = manager.getFeedbackEntries();
        if (entries.isEmpty()) {
            Label none = new Label("No feedback submissions yet.");
            none.setFont(ThemePalette.bodyFont(14));
            none.setTextFill(ThemePalette.MUTED);
            feedbackEntriesBox.getChildren().add(none);
            return;
        }
        double sum = 0;
        for (FeedbackEntry entry : entries) {
            sum += entry.getRating();
        }
        double avg = sum / entries.size();

        Label avgLbl = new Label(String.format("Average rating: %.1f / 5.0 (%d responses)", avg, entries.size()));
        avgLbl.setFont(ThemePalette.bodyBold(14));
        avgLbl.setTextFill(ThemePalette.VIOLET);
        feedbackEntriesBox.getChildren().add(avgLbl);

        for (FeedbackEntry entry : entries) {
            Label row = new Label(entry.toFormattedReport());
            row.setFont(ThemePalette.bodyFont(14));
            row.setTextFill(ThemePalette.INK);
            row.setWrapText(true);
            feedbackEntriesBox.getChildren().add(row);
        }
    }

    private void handleAddProblem() {
        String type = debugChallengeCheck.isSelected() ? "Debug" : "Algorithm";
        String[] hints = new String[]{
                hint1Field.getText().trim(),
                hint2Field.getText().trim(),
                hint3Field.getText().trim()
        };
        try {
            Challenge created = manager.addChallenge(
                    type,
                    titleField.getText(),
                    selectedDifficulty,
                    descArea.getText(),
                    hints,
                    testCasesArea.getText()
            );
            titleField.clear();
            descArea.clear();
            hint1Field.clear();
            hint2Field.clear();
            hint3Field.clear();
            showStatus("Added \"" + created.getTitle() + "\" (" + created.getDifficulty() + ", " + created.getMaxPoints() + " pts).", true);
            refresh();
        } catch (InvalidSubmissionException | DataPersistenceException ex) {
            showStatus(ex.getMessage(), false);
        }
    }

    private void handleDelete(Challenge item) {
        try {
            manager.deleteChallenge(item);
            showStatus("Removed \"" + item.getTitle() + "\" from the problem bank.", true);
            refresh();
        } catch (DataPersistenceException ex) {
            showStatus(ex.getMessage(), false);
        }
    }

    private void showStatus(String msg, boolean ok) {
        formStatusLbl.setText(msg);
        formStatusLbl.setTextFill(ok ? ThemePalette.GREEN_FG : ThemePalette.RED_FG);
        formStatusLbl.setVisible(true);
        formStatusLbl.setManaged(true);
    }
}
