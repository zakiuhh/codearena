package com.codearena.ui.components;

import com.codearena.model.Competitor;
import com.codearena.model.EvaluationResult;
import com.codearena.model.Submission;
import com.codearena.model.UserAccount;
import com.codearena.service.ArenaManager;
import com.codearena.service.ScoreCalculator;
import com.codearena.ui.SceneRouter;
import com.codearena.ui.ThemePalette;
import com.codearena.util.Constants;
import com.codearena.util.FormatUtils;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * In-scene modal overlay for Profile, Preferences, and Submission History (Chapters 14, 15).
 * Integrates ListView, ComboBox, RadioButton, and CheckBox with observable listeners.
 */
public class ProfileHistoryDialog extends StackPane {

    private final ArenaManager manager;
    private final SceneRouter router;
    private final Runnable onClose;

    private final Label avatarLbl;
    private final Label usernameLbl;
    private final Label roleTierLbl;
    private final Label memberSinceLbl;
    private final Label statsSummaryLbl;
    private final ComboBox<String> langFilterCombo;
    private final ListView<Submission> historyListView;
    private final ToggleGroup defaultLangGroup;
    private final CheckBox lineNumbersCheck;

    public ProfileHistoryDialog(ArenaManager manager, SceneRouter router, Runnable onClose) {
        this.manager = manager;
        this.router = router;
        this.onClose = onClose;

        setStyle("-fx-background-color: rgba(20, 24, 43, 0.36);");
        setAlignment(Pos.CENTER);
        setOnMouseClicked(e -> {
            if (e.getTarget() == this && onClose != null) {
                onClose.run();
            }
        });

        VBox card = UiFactory.createCard(32);
        card.setMaxWidth(820);
        card.setMaxHeight(760);
        card.setPrefWidth(820);
        card.setSpacing(20);

        // Header row
        avatarLbl = new Label("CA");
        avatarLbl.setFont(ThemePalette.headingFont(22));
        avatarLbl.setTextFill(ThemePalette.VIOLET);
        avatarLbl.setAlignment(Pos.CENTER);
        avatarLbl.setMinSize(60, 60);
        avatarLbl.setPrefSize(60, 60);
        avatarLbl.setStyle("-fx-background-color: " + Constants.COLOR_VIOLET_TINT + "; -fx-background-radius: 999;");

        usernameLbl = new Label("username");
        usernameLbl.setFont(ThemePalette.headingFont(24));
        usernameLbl.setTextFill(ThemePalette.INK);

        roleTierLbl = new Label("Competitor · Silver Coder");
        roleTierLbl.setFont(ThemePalette.bodyMedium(15));
        roleTierLbl.setTextFill(ThemePalette.MUTED);

        memberSinceLbl = new Label("Member since —");
        memberSinceLbl.setFont(ThemePalette.bodyFont(13));
        memberSinceLbl.setTextFill(ThemePalette.MUTED);

        VBox userInfo = new VBox(3, usernameLbl, roleTierLbl, memberSinceLbl);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = UiFactory.secondaryButton("Close");
        closeBtn.setOnAction(e -> {
            if (onClose != null) {
                onClose.run();
            }
        });

        HBox header = new HBox(16, avatarLbl, userInfo, spacer, closeBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        statsSummaryLbl = new Label();
        statsSummaryLbl.setFont(ThemePalette.monoFont(14));
        statsSummaryLbl.setTextFill(ThemePalette.INK);
        statsSummaryLbl.setPadding(new Insets(12, 16, 12, 16));
        statsSummaryLbl.setMaxWidth(Double.MAX_VALUE);
        statsSummaryLbl.setStyle("-fx-background-color: " + Constants.COLOR_PAPER + "; -fx-background-radius: 12;");

        // Preferences row: RadioButtons for default language + CheckBox for line numbers
        Label prefTitle = UiFactory.sectionCaps("EDITOR PREFERENCES");
        defaultLangGroup = new ToggleGroup();
        HBox langRadios = new HBox(18);
        langRadios.setAlignment(Pos.CENTER_LEFT);
        for (String lang : Constants.SUPPORTED_LANGUAGES) {
            RadioButton rb = new RadioButton(lang);
            rb.setUserData(lang);
            rb.setToggleGroup(defaultLangGroup);
            rb.setFont(ThemePalette.bodyMedium(14));
            rb.setTextFill(ThemePalette.INK);
            if (lang.equalsIgnoreCase(manager.getActiveLanguage())) {
                rb.setSelected(true);
            }
            langRadios.getChildren().add(rb);
        }
        defaultLangGroup.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT != null && newT.getUserData() != null) {
                manager.setActiveLanguage(newT.getUserData().toString());
            }
        });

        lineNumbersCheck = new CheckBox("Show editor line numbers");
        lineNumbersCheck.setFont(ThemePalette.bodyMedium(14));
        lineNumbersCheck.setTextFill(ThemePalette.INK);
        lineNumbersCheck.selectedProperty().bindBidirectional(manager.showLineNumbersProperty());

        Region prefSpacer = new Region();
        HBox.setHgrow(prefSpacer, Priority.ALWAYS);
        HBox prefRow = new HBox(24, langRadios, prefSpacer, lineNumbersCheck);
        prefRow.setAlignment(Pos.CENTER_LEFT);
        VBox prefBox = new VBox(8, prefTitle, prefRow);

        // History header + ComboBox filter
        Label historyCaps = UiFactory.sectionCaps("SUBMISSION HISTORY");
        Region histSpacer = new Region();
        HBox.setHgrow(histSpacer, Priority.ALWAYS);

        langFilterCombo = new ComboBox<>();
        langFilterCombo.getStyleClass().add("ca-combo");
        langFilterCombo.getItems().addAll("All Languages", "Python", "Java", "C++");
        langFilterCombo.setValue("All Languages");
        langFilterCombo.valueProperty().addListener((obs, oldVal, newVal) -> refreshHistoryList());

        HBox historyHeader = new HBox(12, historyCaps, histSpacer, langFilterCombo);
        historyHeader.setAlignment(Pos.CENTER_LEFT);

        historyListView = new ListView<>();
        historyListView.getStyleClass().add("clean-list-view");
        historyListView.setPrefHeight(280);
        historyListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Submission item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                UiFactory.BadgeTone tone = item.getVerdict() == EvaluationResult.Verdict.ACCEPTED
                        ? UiFactory.BadgeTone.GREEN
                        : (item.getVerdict() == EvaluationResult.Verdict.TIME_LIMIT_EXCEEDED
                        ? UiFactory.BadgeTone.AMBER
                        : UiFactory.BadgeTone.RED);

                Label badge = UiFactory.badge(item.getShortVerdictLabel(), tone);
                Label title = new Label(item.getChallengeTitle());
                title.setFont(ThemePalette.bodyBold(15));
                title.setTextFill(ThemePalette.INK);

                Label timeLbl = new Label(item.getTimestamp());
                timeLbl.setFont(ThemePalette.bodyFont(13));
                timeLbl.setTextFill(ThemePalette.MUTED);

                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);

                Label langLbl = new Label(item.getLanguage() + " · " + item.getExecutionTimeMs() + " ms");
                langLbl.setFont(ThemePalette.monoFont(13));
                langLbl.setTextFill(ThemePalette.MUTED);

                HBox row = new HBox(12, badge, title, timeLbl, sp, langLbl);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(4, 6, 4, 6));
                setGraphic(row);
            }
        });

        // Footer actions
        Button contestBtn = UiFactory.limeButton("Enter Contest Mode");
        contestBtn.setOnAction(e -> {
            if (onClose != null) {
                onClose.run();
            }
            router.enterContestMode();
        });

        Button logoutBtn = UiFactory.secondaryButton("Log out");
        logoutBtn.setOnAction(e -> {
            if (onClose != null) {
                onClose.run();
            }
            manager.logout();
            router.navigateTo(SceneRouter.Route.AUTH);
        });

        Region footerSpacer = new Region();
        HBox.setHgrow(footerSpacer, Priority.ALWAYS);
        HBox footer = new HBox(12, contestBtn, footerSpacer, logoutBtn);
        footer.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(header, statsSummaryLbl, prefBox, historyHeader, historyListView, footer);
        getChildren().add(card);
    }

    public void refresh() {
        UserAccount user = manager.getCurrentUser();
        if (user == null) {
            return;
        }
        avatarLbl.setText(user.getInitials());
        usernameLbl.setText(user.getUsername());
        memberSinceLbl.setText("Member since " + user.getCreatedDate());

        if (user instanceof Competitor) {
            Competitor comp = (Competitor) user;
            String tier = ScoreCalculator.getRankTier(comp.getScore(), comp.getLevel());
            roleTierLbl.setText("Student · " + tier + " · Level " + comp.getLevel());
            statsSummaryLbl.setText("Score: " + FormatUtils.formatScore(comp.getScore()) + " pts"
                    + "   |   Solved: " + comp.getSolvedCount()
                    + "   |   Attempts: " + comp.getAttempts()
                    + "   |   Accuracy: " + comp.getAccuracyPercent() + "%");
        } else {
            roleTierLbl.setText("Administrator · Problem Bank & Feedback");
            statsSummaryLbl.setText("Role: Admin   |   Manage challenges, test suites, and student feedback.");
        }

        for (int i = 0; i < defaultLangGroup.getToggles().size(); i++) {
            Toggle toggle = defaultLangGroup.getToggles().get(i);
            if (toggle.getUserData() != null
                    && toggle.getUserData().toString().equalsIgnoreCase(manager.getActiveLanguage())) {
                toggle.setSelected(true);
            }
        }
        refreshHistoryList();
    }

    private void refreshHistoryList() {
        String filter = langFilterCombo.getValue();
        List<Submission> all = manager.getSubmissionsForCurrentUser();
        List<Submission> filtered = new ArrayList<>();
        for (Submission s : all) {
            if (filter == null || "All Languages".equals(filter) || s.getLanguage().equalsIgnoreCase(filter)) {
                filtered.add(s);
            }
        }
        historyListView.setItems(FXCollections.observableArrayList(filtered));
    }
}
