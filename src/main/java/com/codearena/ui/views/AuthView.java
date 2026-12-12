package com.codearena.ui.views;

import com.codearena.exception.DataPersistenceException;
import com.codearena.exception.InvalidSubmissionException;
import com.codearena.service.ArenaManager;
import com.codearena.ui.SceneRouter;
import com.codearena.ui.ThemePalette;
import com.codearena.ui.components.UiFactory;
import com.codearena.util.Constants;
import com.codearena.util.SecurityUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Split-screen Authentication view implementing Login, Login Error, and Register states
 * from Login.png, Login-Error.png, and Register.png (Chapters 14, 15).
 */
public class AuthView extends HBox {

    private enum Mode {
        SETUP,
        LOGIN,
        REGISTER
    }

    private final ArenaManager manager;
    private final SceneRouter router;

    private Mode currentMode = Mode.LOGIN;
    private boolean hasLoginError = false;
    private boolean hasSetupError = false;

    private final HBox tabTrack;
    private final Button loginTabBtn;
    private final Button registerTabBtn;
    private final Label errorBanner;
    private final Label formHeading;
    private final TextField usernameField;
    private final HBox registerValidationRow;
    private final Label lenRulePill;
    private final Label charRulePill;
    private final PasswordField passwordField;
    private final Label passwordHelperLbl;
    private final Label confirmLabel;
    private final PasswordField confirmPasswordField;
    private final VBox confirmGroup;
    private final Button forgotBtn;
    private final Label forgotHintLbl;
    private final Button primaryBtn;
    private final Button secondaryBtn;
    private final Label footerNoteLbl;

    public AuthView(ArenaManager manager, SceneRouter router) {
        this.manager = manager;
        this.router = router;

        setMinSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setFillHeight(true);

        // Left 50% Hero Panel (#ECEAFF)
        VBox leftPane = buildHeroPane();
        leftPane.prefWidthProperty().bind(widthProperty().multiply(0.5));
        HBox.setHgrow(leftPane, Priority.ALWAYS);

        // Right 50% Form Panel (#FFFFFF)
        StackPane rightPane = new StackPane();
        rightPane.setStyle("-fx-background-color: #FFFFFF;");
        rightPane.prefWidthProperty().bind(widthProperty().multiply(0.5));
        HBox.setHgrow(rightPane, Priority.ALWAYS);

        VBox formContainer = new VBox(18);
        formContainer.setMaxWidth(450);
        formContainer.setPrefWidth(450);
        formContainer.setAlignment(Pos.CENTER_LEFT);
        StackPane.setAlignment(formContainer, Pos.CENTER);

        // Segmented switcher [ Login | Register ]
        loginTabBtn = new Button("Login");
        registerTabBtn = new Button("Register");
        loginTabBtn.setOnAction(e -> switchMode(Mode.LOGIN));
        registerTabBtn.setOnAction(e -> switchMode(Mode.REGISTER));

        tabTrack = new HBox(4, loginTabBtn, registerTabBtn);
        tabTrack.getStyleClass().add("segmented-track");
        tabTrack.setMaxWidth(Region.USE_PREF_SIZE);

        // Login error banner
        errorBanner = new Label("Wrong username or password.");
        errorBanner.setFont(ThemePalette.bodyBold(15));
        errorBanner.setMaxWidth(Double.MAX_VALUE);
        errorBanner.setPadding(new Insets(14, 18, 14, 18));
        errorBanner.setStyle("-fx-background-color: " + Constants.COLOR_RED_BG + "; -fx-background-radius: 12; -fx-text-fill: " + Constants.COLOR_RED_FG + ";");
        errorBanner.setVisible(false);
        errorBanner.setManaged(false);

        formHeading = new Label("Welcome back");
        formHeading.setFont(ThemePalette.headingFont(34));
        formHeading.setTextFill(ThemePalette.INK);
        formHeading.setWrapText(true);

        Label userLabel = new Label("Username");
        userLabel.setFont(ThemePalette.bodyBold(15));
        userLabel.setTextFill(ThemePalette.INK);

        usernameField = new TextField();
        usernameField.getStyleClass().add("ca-input");
        usernameField.setPromptText("3 to 20 letters, digits or _");
        usernameField.setFont(ThemePalette.bodyFont(16));
        usernameField.setMinHeight(50);

        lenRulePill = UiFactory.badge("3 to 20 characters", UiFactory.BadgeTone.NEUTRAL);
        charRulePill = UiFactory.badge("Letters, digits, _ only", UiFactory.BadgeTone.NEUTRAL);
        registerValidationRow = new HBox(10, lenRulePill, charRulePill);
        registerValidationRow.setVisible(false);
        registerValidationRow.setManaged(false);

        // Live validation listener (Chapter 15)
        usernameField.textProperty().addListener((obs, oldVal, newVal) -> updateLiveValidationPills(newVal));

        VBox userGroup = new VBox(8, userLabel, usernameField, registerValidationRow);

        Label passLabel = new Label("Password");
        passLabel.setFont(ThemePalette.bodyBold(15));
        passLabel.setTextFill(ThemePalette.INK);

        passwordField = new PasswordField();
        passwordField.getStyleClass().add("ca-input");
        passwordField.setPromptText("••••");
        passwordField.setFont(ThemePalette.bodyFont(16));
        passwordField.setMinHeight(50);
        passwordField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                handlePrimarySubmit();
            }
        });

        passwordHelperLbl = new Label("At least 4 characters.");
        passwordHelperLbl.setFont(ThemePalette.bodyFont(14));
        passwordHelperLbl.setTextFill(ThemePalette.MUTED);

        VBox passGroup = new VBox(8, passLabel, passwordField, passwordHelperLbl);

        confirmLabel = new Label("Confirm password");
        confirmLabel.setFont(ThemePalette.bodyBold(15));
        confirmLabel.setTextFill(ThemePalette.INK);

        confirmPasswordField = new PasswordField();
        confirmPasswordField.getStyleClass().add("ca-input");
        confirmPasswordField.setPromptText("Re-enter the password");
        confirmPasswordField.setFont(ThemePalette.bodyFont(16));
        confirmPasswordField.setMinHeight(50);
        confirmPasswordField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                handlePrimarySubmit();
            }
        });

        confirmGroup = new VBox(8, confirmLabel, confirmPasswordField);
        confirmGroup.setVisible(false);
        confirmGroup.setManaged(false);

        forgotBtn = new Button("Forgot password?");
        forgotBtn.setFont(ThemePalette.bodyMedium(15));
        forgotBtn.setPadding(Insets.EMPTY);
        forgotBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + Constants.COLOR_VIOLET + "; -fx-cursor: hand;");
        forgotHintLbl = new Label("Ask your administrator to reset a password, or register a new Student account.");
        forgotHintLbl.setFont(ThemePalette.bodyFont(13));
        forgotHintLbl.setTextFill(ThemePalette.VIOLET);
        forgotHintLbl.setWrapText(true);
        forgotHintLbl.setVisible(false);
        forgotHintLbl.setManaged(false);
        forgotBtn.setOnAction(e -> {
            boolean show = !forgotHintLbl.isVisible();
            forgotHintLbl.setVisible(show);
            forgotHintLbl.setManaged(show);
        });

        primaryBtn = UiFactory.primaryButton("Log in");
        primaryBtn.setMaxWidth(Double.MAX_VALUE);
        primaryBtn.setMinHeight(52);
        primaryBtn.setOnAction(e -> handlePrimarySubmit());

        secondaryBtn = UiFactory.secondaryButton("Register as Student");
        secondaryBtn.setMaxWidth(Double.MAX_VALUE);
        secondaryBtn.setMinHeight(52);
        secondaryBtn.setOnAction(e -> {
            if (currentMode == Mode.LOGIN) {
                switchMode(Mode.REGISTER);
            } else {
                switchMode(Mode.LOGIN);
            }
        });

        footerNoteLbl = new Label("Accounts are stored locally for this Windows user.");
        footerNoteLbl.setFont(ThemePalette.bodyFont(14));
        footerNoteLbl.setTextFill(ThemePalette.MUTED);
        footerNoteLbl.setWrapText(true);

        formContainer.getChildren().addAll(
                tabTrack,
                errorBanner,
                formHeading,
                userGroup,
                passGroup,
                confirmGroup,
                forgotBtn,
                forgotHintLbl,
                primaryBtn,
                secondaryBtn,
                footerNoteLbl
        );

        rightPane.getChildren().add(formContainer);
        getChildren().addAll(leftPane, rightPane);
        this.currentMode = manager.needsAdminSetup() ? Mode.SETUP : Mode.LOGIN;
        refreshModeUi();
    }

    private VBox buildHeroPane() {
        VBox left = new VBox();
        left.setStyle("-fx-background-color: " + Constants.COLOR_VIOLET_TINT + ";");
        left.setPadding(new Insets(46, 68, 46, 68));

        HBox brand = UiFactory.createBrandMark(42, 24);

        Region topSpacer = new Region();
        VBox.setVgrow(topSpacer, Priority.ALWAYS);

        Label headline = new Label("One problem. Three\nlanguages. No\ninternet.");
        headline.setFont(ThemePalette.headingFont(58));
        headline.setTextFill(ThemePalette.INK);
        headline.setStyle("-fx-line-spacing: -4px;");

        HBox langBadges = new HBox(12,
                UiFactory.badge("Python", UiFactory.BadgeTone.BLUE),
                UiFactory.badge("Java", UiFactory.BadgeTone.AMBER),
                UiFactory.badge("C++", UiFactory.BadgeTone.GREEN)
        );
        langBadges.setPadding(new Insets(10, 0, 20, 0));

        // Floating white code snippet card with overlapping bottom-right badge
        VBox snippetCard = new VBox(8);
        snippetCard.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 18; -fx-effect: dropshadow(gaussian, rgba(20, 24, 43, 0.10), 18, 0.0, 0, 6);");
        snippetCard.setPadding(new Insets(26, 30, 32, 30));
        snippetCard.setMaxWidth(510);
        snippetCard.setPrefWidth(510);

        Label line1 = new Label("a, b = map(int, input().split())");
        line1.setFont(ThemePalette.monoFont(18));
        line1.setTextFill(ThemePalette.INK);

        Label line2 = new Label("print(a + b)");
        line2.setFont(ThemePalette.monoFont(18));
        line2.setTextFill(ThemePalette.INK);

        snippetCard.getChildren().addAll(line1, line2);

        Label acceptedPill = UiFactory.badge("ACCEPTED +84", UiFactory.BadgeTone.GREEN);
        acceptedPill.setFont(ThemePalette.bodyBold(13));
        StackPane.setAlignment(acceptedPill, Pos.BOTTOM_RIGHT);
        acceptedPill.setTranslateX(-14);
        acceptedPill.setTranslateY(13);

        StackPane cardWithPill = new StackPane(snippetCard, acceptedPill);
        cardWithPill.setMaxWidth(510);
        cardWithPill.setAlignment(Pos.TOP_LEFT);

        VBox heroCenter = new VBox(20, headline, langBadges, cardWithPill);
        heroCenter.setAlignment(Pos.CENTER_LEFT);

        Region bottomSpacer = new Region();
        VBox.setVgrow(bottomSpacer, Priority.ALWAYS);

        Label bottomNote = new Label("Code runs on your own machine. Your data stays in local files.");
        bottomNote.setFont(ThemePalette.bodyFont(16));
        bottomNote.setTextFill(ThemePalette.MUTED);

        left.getChildren().addAll(brand, topSpacer, heroCenter, bottomSpacer, bottomNote);
        return left;
    }

    public void resetToLogin() {
        hasLoginError = false;
        hasSetupError = false;
        usernameField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
        forgotHintLbl.setVisible(false);
        forgotHintLbl.setManaged(false);
        if (manager.needsAdminSetup()) {
            this.currentMode = Mode.SETUP;
            refreshModeUi();
        } else {
            switchMode(Mode.LOGIN);
        }
    }

    private void switchMode(Mode mode) {
        if (manager.needsAdminSetup() && mode != Mode.SETUP) {
            return;
        }
        this.currentMode = mode;
        this.hasLoginError = false;
        this.hasSetupError = false;
        refreshModeUi();
    }

    private void updateLiveValidationPills(String username) {
        boolean lenOk = SecurityUtils.hasValidUsernameLength(username);
        boolean charsOk = SecurityUtils.hasValidUsernameCharacters(username);
        styleValidationPill(lenRulePill, lenOk);
        styleValidationPill(charRulePill, charsOk);
    }

    private void styleValidationPill(Label pill, boolean valid) {
        if (valid) {
            pill.setStyle("-fx-background-color: " + Constants.COLOR_GREEN_BG + "; -fx-background-radius: 999; -fx-text-fill: " + Constants.COLOR_GREEN_FG + ";");
        } else {
            pill.setStyle("-fx-background-color: " + Constants.COLOR_NEUTRAL_BG + "; -fx-background-radius: 999; -fx-text-fill: " + Constants.COLOR_MUTED + ";");
        }
    }

    private void refreshModeUi() {
        boolean isSetup = currentMode == Mode.SETUP;
        boolean isLogin = currentMode == Mode.LOGIN;
        boolean isRegister = currentMode == Mode.REGISTER;

        tabTrack.setVisible(!isSetup);
        tabTrack.setManaged(!isSetup);

        loginTabBtn.getStyleClass().removeAll("segmented-item", "segmented-item-active");
        registerTabBtn.getStyleClass().removeAll("segmented-item", "segmented-item-active");
        loginTabBtn.getStyleClass().add(isLogin ? "segmented-item-active" : "segmented-item");
        registerTabBtn.getStyleClass().add(isRegister ? "segmented-item-active" : "segmented-item");

        registerValidationRow.setVisible(isRegister);
        registerValidationRow.setManaged(isRegister);
        if (isRegister) {
            updateLiveValidationPills(usernameField.getText());
        }

        confirmGroup.setVisible(isSetup);
        confirmGroup.setManaged(isSetup);

        boolean showError = (isLogin && hasLoginError) || (isSetup && hasSetupError);
        errorBanner.setVisible(showError);
        errorBanner.setManaged(showError);

        passwordField.getStyleClass().removeAll("ca-input", "ca-input-error");
        passwordField.getStyleClass().add(showError ? "ca-input-error" : "ca-input");
        confirmPasswordField.getStyleClass().removeAll("ca-input", "ca-input-error");
        confirmPasswordField.getStyleClass().add(showError ? "ca-input-error" : "ca-input");

        if (isSetup) {
            formHeading.setText("Create the administrator account");
            usernameField.setPromptText("3 to 20 letters, digits or _");
            passwordField.setPromptText("At least 8 characters");
            passwordHelperLbl.setText("At least 8 characters. Choose a password only you know.");
            passwordHelperLbl.setTextFill(ThemePalette.MUTED);
            forgotBtn.setVisible(false);
            forgotBtn.setManaged(false);
            forgotHintLbl.setVisible(false);
            forgotHintLbl.setManaged(false);
            primaryBtn.setText("Create administrator");
            secondaryBtn.setVisible(false);
            secondaryBtn.setManaged(false);
            footerNoteLbl.setText("No default administrator credentials are included. This account is stored locally for this Windows user.");
        } else if (isLogin) {
            formHeading.setText("Welcome back");
            usernameField.setPromptText("3 to 20 letters, digits or _");
            passwordField.setPromptText("••••");
            secondaryBtn.setVisible(true);
            secondaryBtn.setManaged(true);
            if (hasLoginError) {
                passwordHelperLbl.setText("Check your password and try again.");
                passwordHelperLbl.setTextFill(ThemePalette.RED_FG);
                forgotBtn.setVisible(false);
                forgotBtn.setManaged(false);
                primaryBtn.setText("Try again");
                secondaryBtn.setText("Create an account");
                footerNoteLbl.setText("Forgot your password? Ask the administrator.");
            } else {
                passwordHelperLbl.setText("At least 4 characters.");
                passwordHelperLbl.setTextFill(ThemePalette.MUTED);
                forgotBtn.setVisible(true);
                forgotBtn.setManaged(true);
                primaryBtn.setText("Log in");
                secondaryBtn.setText("Register as Student");
                footerNoteLbl.setText("Accounts are stored locally for this Windows user.");
            }
        } else {
            formHeading.setText("Create your account");
            usernameField.setPromptText("3 to 20 letters, digits or _");
            passwordField.setPromptText("••••");
            passwordHelperLbl.setText("At least 4 characters.");
            passwordHelperLbl.setTextFill(ThemePalette.MUTED);
            forgotBtn.setVisible(false);
            forgotBtn.setManaged(false);
            forgotHintLbl.setVisible(false);
            forgotHintLbl.setManaged(false);
            primaryBtn.setText("Register as Student");
            secondaryBtn.setText("I already have an account");
            footerNoteLbl.setText("Passwords are stored as SHA-256 hashes on this computer.");
        }
    }

    private void handlePrimarySubmit() {
        String user = usernameField.getText();
        String pass = passwordField.getText();

        if (currentMode == Mode.SETUP) {
            try {
                manager.createInitialAdmin(user, pass, confirmPasswordField.getText());
                hasSetupError = false;
                passwordField.clear();
                confirmPasswordField.clear();
                router.navigateTo(SceneRouter.Route.HOME);
            } catch (InvalidSubmissionException | DataPersistenceException ex) {
                hasSetupError = true;
                errorBanner.setText(ex.getMessage());
                refreshModeUi();
            }
        } else if (currentMode == Mode.LOGIN) {
            try {
                manager.authenticate(user, pass);
                hasLoginError = false;
                passwordField.clear();
                router.navigateTo(SceneRouter.Route.HOME);
            } catch (InvalidSubmissionException ex) {
                hasLoginError = true;
                errorBanner.setText(ex.getMessage());
                refreshModeUi();
            }
        } else {
            try {
                manager.registerStudent(user, pass);
                hasLoginError = false;
                passwordField.clear();
                router.navigateTo(SceneRouter.Route.HOME);
            } catch (InvalidSubmissionException | DataPersistenceException ex) {
                errorBanner.setText(ex.getMessage());
                errorBanner.setVisible(true);
                errorBanner.setManaged(true);
            }
        }
    }
}
