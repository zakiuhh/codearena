package com.codearena.ui.components;

import com.codearena.model.UserAccount;
import com.codearena.service.ArenaManager;
import com.codearena.ui.SceneRouter;
import com.codearena.ui.ThemePalette;
import com.codearena.util.Constants;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Persistent top navigation bar shared across standard screens (Chapters 14, 15).
 * Adapts visible tabs by user role: hides Admin for Students and replaces Feedback
 * with Student Management for Admins.
 */
public class TopNavBar extends HBox {

    private final Button homeBtn;
    private final Button practiceBtn;
    private final Button leaderboardBtn;
    private final Button adminBtn;
    private final Button feedbackBtn;
    private final Button studentsBtn;

    public TopNavBar(ArenaManager manager, SceneRouter router, Runnable onProfileClick) {
        getStyleClass().add("topbar");
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(14, 42, 14, 42));
        setMinHeight(76);
        setPrefHeight(76);
        setSpacing(10);

        HBox brand = UiFactory.createBrandMark(38, 22);
        brand.setStyle("-fx-cursor: hand;");
        brand.setOnMouseClicked(e -> router.navigateTo(SceneRouter.Route.HOME));

        Region brandSpacer = new Region();
        brandSpacer.setMinWidth(28);

        homeBtn = createNavButton("Home", SceneRouter.Route.HOME, router);
        practiceBtn = createNavButton("Practice", SceneRouter.Route.PRACTICE, router);
        leaderboardBtn = createNavButton("Leaderboard", SceneRouter.Route.LEADERBOARD, router);
        adminBtn = createNavButton("Admin", SceneRouter.Route.ADMIN, router);
        feedbackBtn = createNavButton("Feedback", SceneRouter.Route.FEEDBACK, router);
        studentsBtn = createNavButton("Student Management", SceneRouter.Route.STUDENT_MANAGEMENT, router);
        studentsBtn.setVisible(false);
        studentsBtn.setManaged(false);

        Region flexSpacer = new Region();
        HBox.setHgrow(flexSpacer, Priority.ALWAYS);

        Button timerPill = new Button();
        timerPill.textProperty().bind(manager.clockTextProperty());
        timerPill.setFont(ThemePalette.monoBold(15));
        timerPill.setTextFill(ThemePalette.INK);
        timerPill.setPadding(new Insets(9, 18, 9, 18));
        timerPill.setStyle("-fx-background-color: " + Constants.COLOR_PAPER + "; -fx-background-radius: 999; -fx-cursor: hand;");
        timerPill.setTooltip(new Tooltip("Click to enter Contest Mode"));
        timerPill.setOnMouseEntered(e -> timerPill.setStyle("-fx-background-color: " + Constants.COLOR_VIOLET_TINT + "; -fx-background-radius: 999; -fx-cursor: hand;"));
        timerPill.setOnMouseExited(e -> timerPill.setStyle("-fx-background-color: " + Constants.COLOR_PAPER + "; -fx-background-radius: 999; -fx-cursor: hand;"));
        timerPill.setOnAction(e -> router.enterContestMode());

        Label scoreLbl = new Label();
        scoreLbl.textProperty().bind(manager.scoreTextProperty());
        scoreLbl.setFont(ThemePalette.bodyBold(16));
        scoreLbl.setTextFill(ThemePalette.INK);
        scoreLbl.setPadding(new Insets(0, 6, 0, 8));

        Label levelBadge = new Label();
        levelBadge.textProperty().bind(manager.levelBadgeProperty());
        levelBadge.setFont(ThemePalette.bodyBold(14));
        levelBadge.setPadding(new Insets(7, 15, 7, 15));
        levelBadge.setStyle("-fx-background-color: " + Constants.COLOR_BLUE_BG + "; -fx-background-radius: 999; -fx-text-fill: " + Constants.COLOR_BLUE_FG + ";");

        Button avatarBtn = new Button();
        avatarBtn.textProperty().bind(manager.initialsProperty());
        avatarBtn.setFont(ThemePalette.bodyBold(15));
        avatarBtn.setMinSize(42, 42);
        avatarBtn.setPrefSize(42, 42);
        avatarBtn.setMaxSize(42, 42);
        avatarBtn.setStyle("-fx-background-color: " + Constants.COLOR_VIOLET_TINT + "; -fx-background-radius: 999; -fx-text-fill: " + Constants.COLOR_VIOLET + "; -fx-cursor: hand;");
        avatarBtn.setTooltip(new Tooltip("Profile, Submission History & Preferences"));
        avatarBtn.setOnAction(e -> {
            if (onProfileClick != null) {
                onProfileClick.run();
            }
        });

        HBox rightCluster = new HBox(14, timerPill, scoreLbl, levelBadge, avatarBtn);
        rightCluster.setAlignment(Pos.CENTER_RIGHT);

        getChildren().addAll(
                brand,
                brandSpacer,
                homeBtn,
                practiceBtn,
                leaderboardBtn,
                adminBtn,
                feedbackBtn,
                studentsBtn,
                flexSpacer,
                rightCluster
        );
    }

    public void updateRoleVisibility(UserAccount user) {
        boolean isAdmin = user != null && user.canManageProblems();
        adminBtn.setVisible(isAdmin);
        adminBtn.setManaged(isAdmin);

        feedbackBtn.setVisible(!isAdmin);
        feedbackBtn.setManaged(!isAdmin);

        studentsBtn.setVisible(isAdmin);
        studentsBtn.setManaged(isAdmin);
    }

    private Button createNavButton(String title, SceneRouter.Route route, SceneRouter router) {
        Button btn = new Button(title);
        btn.getStyleClass().add("nav-pill");
        btn.setFont(ThemePalette.bodyMedium(16));
        btn.setOnAction(e -> router.navigateTo(route));
        return btn;
    }

    public void setActiveRoute(SceneRouter.Route route) {
        setPillState(homeBtn, route == SceneRouter.Route.HOME);
        setPillState(practiceBtn,
                route == SceneRouter.Route.PRACTICE
                        || route == SceneRouter.Route.ACCEPTED
                        || route == SceneRouter.Route.FEEDBACK_STATES
                        || route == SceneRouter.Route.COMPILER_MISSING);
        setPillState(leaderboardBtn, route == SceneRouter.Route.LEADERBOARD);
        setPillState(adminBtn, route == SceneRouter.Route.ADMIN);
        setPillState(feedbackBtn, route == SceneRouter.Route.FEEDBACK);
        setPillState(studentsBtn, route == SceneRouter.Route.STUDENT_MANAGEMENT);
    }

    private void setPillState(Button btn, boolean active) {
        btn.getStyleClass().removeAll("nav-pill", "nav-pill-active");
        btn.getStyleClass().add(active ? "nav-pill-active" : "nav-pill");
        btn.setFont(active ? ThemePalette.bodyBold(16) : ThemePalette.bodyMedium(16));
    }
}
