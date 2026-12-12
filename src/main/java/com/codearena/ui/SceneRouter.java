package com.codearena.ui;

import com.codearena.exception.CompilerNotFoundException;
import com.codearena.model.Challenge;
import com.codearena.model.EvaluationResult;
import com.codearena.service.ArenaManager;
import com.codearena.ui.components.ProfileHistoryDialog;
import com.codearena.ui.components.TopNavBar;
import com.codearena.ui.views.AcceptedView;
import com.codearena.ui.views.AdminView;
import com.codearena.ui.views.AuthView;
import com.codearena.ui.views.CompilerMissingView;
import com.codearena.ui.views.ContestView;
import com.codearena.ui.views.FeedbackStatesView;
import com.codearena.ui.views.HomeView;
import com.codearena.ui.views.LeaderboardView;
import com.codearena.ui.views.PracticeView;
import com.codearena.ui.views.ReportFeedbackView;
import com.codearena.ui.views.StudentManagementView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * Stateful screen router inside the 1920x1080 primary Stage (Chapters 3, 14, 15).
 */
public class SceneRouter {

    public enum Route {
        AUTH,
        HOME,
        PRACTICE,
        CONTEST,
        LEADERBOARD,
        ADMIN,
        FEEDBACK,
        STUDENT_MANAGEMENT,
        ACCEPTED,
        FEEDBACK_STATES,
        COMPILER_MISSING
    }

    private final ArenaManager manager;
    private final StackPane rootStack;
    private final BorderPane shellPane;
    private final TopNavBar topNavBar;
    private final ProfileHistoryDialog profileDialog;

    private final AuthView authView;
    private final HomeView homeView;
    private final PracticeView practiceView;
    private final ContestView contestView;
    private final LeaderboardView leaderboardView;
    private final AdminView adminView;
    private final ReportFeedbackView reportFeedbackView;
    private final StudentManagementView studentManagementView;
    private final AcceptedView acceptedView;
    private final FeedbackStatesView feedbackStatesView;
    private final CompilerMissingView compilerMissingView;

    private Route currentRoute = Route.AUTH;

    public SceneRouter(ArenaManager manager) {
        this.manager = manager;
        this.rootStack = new StackPane();
        this.shellPane = new BorderPane();

        this.topNavBar = new TopNavBar(manager, this, this::openProfileDialog);
        this.profileDialog = new ProfileHistoryDialog(manager, this, this::closeProfileDialog);
        this.profileDialog.setVisible(false);
        this.profileDialog.setManaged(false);

        this.authView = new AuthView(manager, this);
        this.homeView = new HomeView(manager, this);
        this.practiceView = new PracticeView(manager, this);
        this.contestView = new ContestView(manager, this);
        this.leaderboardView = new LeaderboardView(manager, this);
        this.adminView = new AdminView(manager);
        this.reportFeedbackView = new ReportFeedbackView(manager);
        this.studentManagementView = new StudentManagementView(manager);
        this.acceptedView = new AcceptedView(manager, this);
        this.feedbackStatesView = new FeedbackStatesView(this);
        this.compilerMissingView = new CompilerMissingView(manager, this);

        this.rootStack.getChildren().addAll(shellPane, profileDialog);
        navigateTo(Route.AUTH);
    }

    public Region getRoot() {
        return rootStack;
    }

    public Route getCurrentRoute() {
        return currentRoute;
    }

    public void navigateTo(Route route) {
        boolean isAdmin = manager.getCurrentUser() != null && manager.getCurrentUser().canManageProblems();
        if ((route == Route.ADMIN || route == Route.STUDENT_MANAGEMENT) && !isAdmin) {
            route = Route.HOME;
        }
        if (route == Route.FEEDBACK && isAdmin) {
            route = Route.STUDENT_MANAGEMENT;
        }

        if (currentRoute == Route.CONTEST && route != Route.CONTEST) {
            contestView.stopSync();
        }
        this.currentRoute = route;
        closeProfileDialog();
        topNavBar.updateRoleVisibility(manager.getCurrentUser());

        switch (route) {
            case AUTH:
                shellPane.setTop(null);
                authView.resetToLogin();
                shellPane.setCenter(authView);
                break;

            case CONTEST:
                shellPane.setTop(null);
                contestView.startSync();
                shellPane.setCenter(contestView);
                break;

            case ACCEPTED:
                shellPane.setTop(null);
                shellPane.setCenter(acceptedView);
                break;

            case HOME:
                shellPane.setTop(topNavBar);
                topNavBar.setActiveRoute(Route.HOME);
                homeView.refresh();
                shellPane.setCenter(homeView);
                break;

            case PRACTICE:
                shellPane.setTop(topNavBar);
                topNavBar.setActiveRoute(Route.PRACTICE);
                practiceView.refresh();
                shellPane.setCenter(practiceView);
                break;

            case LEADERBOARD:
                shellPane.setTop(topNavBar);
                topNavBar.setActiveRoute(Route.LEADERBOARD);
                leaderboardView.refresh();
                shellPane.setCenter(leaderboardView);
                break;

            case ADMIN:
                shellPane.setTop(topNavBar);
                topNavBar.setActiveRoute(Route.ADMIN);
                adminView.refresh();
                shellPane.setCenter(adminView);
                break;

            case FEEDBACK:
                shellPane.setTop(topNavBar);
                topNavBar.setActiveRoute(Route.FEEDBACK);
                reportFeedbackView.refresh();
                shellPane.setCenter(reportFeedbackView);
                break;

            case STUDENT_MANAGEMENT:
                shellPane.setTop(topNavBar);
                topNavBar.setActiveRoute(Route.STUDENT_MANAGEMENT);
                studentManagementView.refresh();
                shellPane.setCenter(studentManagementView);
                break;

            case FEEDBACK_STATES:
                shellPane.setTop(topNavBar);
                topNavBar.setActiveRoute(Route.PRACTICE);
                shellPane.setCenter(feedbackStatesView);
                break;

            case COMPILER_MISSING:
                shellPane.setTop(topNavBar);
                topNavBar.setActiveRoute(Route.PRACTICE);
                shellPane.setCenter(compilerMissingView);
                break;
        }
    }

    public void enterContestMode() {
        navigateTo(Route.CONTEST);
    }

    public void showAcceptedCelebration(Challenge challenge, String language, EvaluationResult result) {
        acceptedView.setResult(challenge, language, result);
        navigateTo(Route.ACCEPTED);
    }

    public void showCompilerMissing(CompilerNotFoundException ex, Runnable onRetry) {
        compilerMissingView.configure(ex, onRetry);
        navigateTo(Route.COMPILER_MISSING);
    }

    private void openProfileDialog() {
        profileDialog.refresh();
        profileDialog.setVisible(true);
        profileDialog.setManaged(true);
    }

    private void closeProfileDialog() {
        profileDialog.setVisible(false);
        profileDialog.setManaged(false);
    }
}
