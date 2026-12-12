package com.codearena.ui.views;

import com.codearena.exception.CompilerNotFoundException;
import com.codearena.service.ArenaManager;
import com.codearena.ui.SceneRouter;
import com.codearena.ui.ThemePalette;
import com.codearena.ui.components.UiFactory;
import com.codearena.util.AppPaths;
import com.codearena.util.Constants;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Compiler Missing help view replicating Error-Compiler-Missing.png (Chapters 12, 14).
 */
public class CompilerMissingView extends StackPane {

    private final ArenaManager manager;
    private final SceneRouter router;

    private final Label titleLbl;
    private final Label bodyLbl;
    private final Label step1Text;
    private final Label commandLbl;
    private final Button fallbackLangBtn;
    private String fallbackLang = "Python";
    private Runnable onRetry;

    public CompilerMissingView(ArenaManager manager, SceneRouter router) {
        this.manager = manager;
        this.router = router;

        setStyle("-fx-background-color: " + Constants.COLOR_PAPER + ";");
        setPadding(new Insets(40));

        VBox card = UiFactory.createCard(42);
        card.setMaxWidth(680);
        card.setPrefWidth(680);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setSpacing(20);

        Label errorPill = UiFactory.badge("Cannot start the compiler", UiFactory.BadgeTone.RED);

        titleLbl = new Label("g++ was not found");
        titleLbl.setFont(ThemePalette.headingFont(38));
        titleLbl.setTextFill(ThemePalette.INK);

        bodyLbl = new Label("CodeArena could not start g++ for your C++ code. It is not installed or not on PATH.");
        bodyLbl.setFont(ThemePalette.bodyFont(17));
        bodyLbl.setTextFill(ThemePalette.MUTED);
        bodyLbl.setWrapText(true);

        step1Text = new Label("Install a C++ compiler. Windows: MinGW-w64 or MSYS2.");
        HBox step1 = buildNumberedStep(1, step1Text);
        HBox step2 = buildNumberedStep(2, new Label("Open a new terminal and check it works."));
        HBox step3 = buildNumberedStep(3, new Label("Restart CodeArena and press Run again."));

        VBox stepsBox = new VBox(14, step1, step2, step3);
        stepsBox.setPadding(new Insets(6, 0, 6, 0));

        commandLbl = new Label("g++ --version");
        commandLbl.setFont(ThemePalette.monoFont(16));
        commandLbl.setTextFill(ThemePalette.INK);
        commandLbl.setMaxWidth(Double.MAX_VALUE);
        commandLbl.setPadding(new Insets(16, 20, 16, 20));
        commandLbl.getStyleClass().add("mono-box");

        Button tryAgainBtn = UiFactory.primaryButton("Try again");
        tryAgainBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(tryAgainBtn, Priority.ALWAYS);
        tryAgainBtn.setOnAction(e -> {
            if (onRetry != null) {
                onRetry.run();
            } else {
                router.navigateTo(SceneRouter.Route.PRACTICE);
            }
        });

        fallbackLangBtn = UiFactory.secondaryButton("Use Python instead");
        fallbackLangBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(fallbackLangBtn, Priority.ALWAYS);
        fallbackLangBtn.setOnAction(e -> {
            manager.setActiveLanguage(fallbackLang);
            if (onRetry != null) {
                onRetry.run();
            } else {
                router.navigateTo(SceneRouter.Route.PRACTICE);
            }
        });

        HBox buttons = new HBox(14, tryAgainBtn, fallbackLangBtn);

        card.getChildren().addAll(errorPill, titleLbl, bodyLbl, stepsBox, commandLbl, buttons);
        getChildren().add(card);
    }

    private HBox buildNumberedStep(int num, Label textLbl) {
        Label numCircle = new Label(String.valueOf(num));
        numCircle.setFont(ThemePalette.bodyBold(14));
        numCircle.setTextFill(ThemePalette.VIOLET);
        numCircle.setAlignment(Pos.CENTER);
        numCircle.setMinSize(30, 30);
        numCircle.setPrefSize(30, 30);
        numCircle.setStyle("-fx-background-color: " + Constants.COLOR_VIOLET_TINT + "; -fx-background-radius: 999;");

        textLbl.setFont(ThemePalette.bodyFont(16));
        textLbl.setTextFill(ThemePalette.INK);
        textLbl.setWrapText(true);

        HBox row = new HBox(14, numCircle, textLbl);
        row.setAlignment(Pos.TOP_LEFT);
        return row;
    }

    public void configure(CompilerNotFoundException ex, Runnable onRetry) {
        this.onRetry = onRetry;
        String exe = ex.getExecutableName();
        String lang = ex.getLanguageName();
        titleLbl.setText(exe + " was not found");
        bodyLbl.setText("CodeArena could not start " + exe + " for your " + lang + " code. It is not installed or not on PATH.");
        String toolsFolder = AppPaths.getToolsDirectory().getAbsolutePath();
        if ("Java".equalsIgnoreCase(lang)) {
            step1Text.setText(
                    "Java support is included with this installed copy of CodeArena. "
                    + "If javac is still unavailable, install a full JDK 27 (not just a JRE) "
                    + "and restart CodeArena. Optional portable tools folder: "
                    + toolsFolder
            );
            fallbackLang = "Python";
            fallbackLangBtn.setText("Use Python instead");
        } else if ("Python".equalsIgnoreCase(lang)) {
            step1Text.setText(
                    "Install Python 3 from python.org and enable 'Add python.exe to PATH' during setup. "
                    + "CodeArena also checks common install folders and its per-user tools folder: "
                    + toolsFolder
            );
            fallbackLang = "Java";
            fallbackLangBtn.setText("Use Java instead");
        } else {
            step1Text.setText(
                    "Install MinGW-w64 / MSYS2 and make sure 'g++ --version' works in a new terminal. "
                    + "CodeArena also checks common MinGW folders and its per-user tools folder: "
                    + toolsFolder
            );
            fallbackLang = "Python";
            fallbackLangBtn.setText("Use Python instead");
        }
        commandLbl.setText(ex.getVerifyCommand());
    }
}
