package com.codearena.app;

import com.codearena.exception.DataPersistenceException;
import com.codearena.service.ArenaManager;
import com.codearena.ui.SceneRouter;
import com.codearena.ui.ThemePalette;
import com.codearena.util.AppPaths;
import com.codearena.util.Constants;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.transform.Scale;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.net.URL;

/**
 * Main JavaFX Application entry point configuring the Daylight Arena Stage (Chapter 14).
 * Uses 1920x1080 target resolution and automatically scales to fit the host screen's
 * DPI-aware visual bounds so the window never overflows or clips on scaled displays.
 */
public class CodeArenaApp extends Application {

    private ArenaManager arenaManager;

    @Override
    public void start(Stage primaryStage) {
        ThemePalette.loadFonts();

        try {
            arenaManager = new ArenaManager();
        } catch (DataPersistenceException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("CodeArena Initialization Error");
            alert.setHeaderText("Could not load local data files");
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
            Platform.exit();
            return;
        }

        SceneRouter router = new SceneRouter(arenaManager);
        Region contentRoot = router.getRoot();

        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
        double stageW = Math.min(Constants.WINDOW_WIDTH, visualBounds.getWidth());
        double stageH = Math.min(Constants.WINDOW_HEIGHT, visualBounds.getHeight());

        Pane viewportWrapper = createResponsiveWrapper(contentRoot);
        Scene scene = new Scene(viewportWrapper, stageW, stageH);

        Runnable applyResponsiveScale = () -> updateViewportScale(scene, viewportWrapper, contentRoot);
        scene.widthProperty().addListener((obs, o, n) -> applyResponsiveScale.run());
        scene.heightProperty().addListener((obs, o, n) -> applyResponsiveScale.run());

        String cssUrl = resolveStylesheetUrl();
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl);
        }

        primaryStage.setTitle("CodeArena — Daylight Arena");
        primaryStage.setScene(scene);
        primaryStage.setWidth(stageW);
        primaryStage.setHeight(stageH);
        primaryStage.setMinWidth(Math.min(960, visualBounds.getWidth()));
        primaryStage.setMinHeight(Math.min(600, visualBounds.getHeight()));
        primaryStage.setX(visualBounds.getMinX() + Math.max(0, (visualBounds.getWidth() - stageW) / 2.0));
        primaryStage.setY(visualBounds.getMinY() + Math.max(0, (visualBounds.getHeight() - stageH) / 2.0));
        if (visualBounds.getWidth() < Constants.WINDOW_WIDTH || visualBounds.getHeight() < Constants.WINDOW_HEIGHT) {
            primaryStage.setMaximized(true);
        }
        primaryStage.setOnCloseRequest(e -> {
            if (arenaManager != null) {
                arenaManager.shutdown();
            }
        });
        primaryStage.show();
        applyResponsiveScale.run();
        Platform.runLater(applyResponsiveScale);

        // Maximizing the Stage can finish after the first few pulses. Apply the
        // final scale again once the window has settled so the 1920x1080 design
        // fits the actual display from the very first frame.
        PauseTransition settle = new PauseTransition(Duration.millis(150));
        settle.setOnFinished(e -> applyResponsiveScale.run());
        settle.play();
    }

    public static Pane createResponsiveWrapper(Region contentRoot) {
        Pane wrapper = new Pane(contentRoot);
        wrapper.setStyle("-fx-background-color: " + Constants.COLOR_PAPER + ";");
        // The scaled content keeps its 1920x1080 virtual size, but the wrapper
        // must not inherit that minimum size or the Stage grows wider than the
        // display and clips the right-hand panel on 1366x768/1280x720 screens.
        wrapper.setMinSize(0, 0);
        Scale scale = new Scale(1.0, 1.0, 0, 0);
        contentRoot.getTransforms().add(scale);
        wrapper.getProperties().put("viewportScale", scale);
        return wrapper;
    }

    public static void updateViewportScale(Scene scene, Pane wrapper, Region contentRoot) {
        double w = scene.getWidth();
        double h = scene.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        double factor = Math.min(1.0, Math.min(w / Constants.WINDOW_WIDTH, h / Constants.WINDOW_HEIGHT));
        Scale scale = (Scale) wrapper.getProperties().get("viewportScale");
        if (scale != null) {
            scale.setX(factor);
            scale.setY(factor);
        }
        double virtualW = w / factor;
        double virtualH = h / factor;
        contentRoot.setMinSize(virtualW, virtualH);
        contentRoot.setPrefSize(virtualW, virtualH);
        contentRoot.setMaxSize(virtualW, virtualH);
    }

    private String resolveStylesheetUrl() {
        URL resource = getClass().getResource("/css/codearena.css");
        if (resource != null) {
            return resource.toExternalForm();
        }
        if (!AppPaths.isPackaged()) {
            File fallback = new File("src/main/resources/css/codearena.css");
            return fallback.exists() ? fallback.toURI().toString() : null;
        }
        return null;
    }

    @Override
    public void stop() {
        if (arenaManager != null) {
            arenaManager.shutdown();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
