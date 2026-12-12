package com.codearena.ui.views;

import com.codearena.ui.SceneRouter;
import com.codearena.ui.ThemePalette;
import com.codearena.ui.components.UiFactory;
import com.codearena.util.Constants;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Diagnostic Run Feedback States screen replicating Error-Run-Feedback.png (Chapter 14).
 */
public class FeedbackStatesView extends VBox {

    public FeedbackStatesView(SceneRouter router) {
        setStyle("-fx-background-color: " + Constants.COLOR_PAPER + ";");
        setAlignment(Pos.TOP_CENTER);
        setPadding(new Insets(42, 48, 48, 48));
        VBox.setVgrow(this, Priority.ALWAYS);

        VBox container = new VBox(28);
        container.setMaxWidth(1640);
        container.setPrefWidth(1640);

        // Header Row
        Label title = new Label("Run feedback states");
        title.setFont(ThemePalette.headingFont(38));
        title.setTextFill(ThemePalette.INK);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button backBtn = UiFactory.secondaryButton("Back to editor");
        backBtn.setOnAction(e -> router.navigateTo(SceneRouter.Route.PRACTICE));

        HBox header = new HBox(16, title, spacer, backBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        // 2x2 Grid of State Cards
        GridPane grid = new GridPane();
        grid.setHgap(26);
        grid.setVgap(26);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(c1, c2);

        grid.add(buildStateCard(
                "COMPILATION ERROR",
                UiFactory.BadgeTone.RED,
                "main.cpp:3:5: error: expected ';' before 'return'",
                "The compiler rejected your code. The message shows the line and the reason."
        ), 0, 0);

        grid.add(buildStateCard(
                "RUNTIME ERROR",
                UiFactory.BadgeTone.RED,
                "ZeroDivisionError: division by zero",
                "Your program crashed, for example division by zero or list index out of range."
        ), 1, 0);

        grid.add(buildStateCard(
                "TIME LIMIT EXCEEDED",
                UiFactory.BadgeTone.AMBER,
                "Stopped after 5 seconds",
                "Usually an endless loop or a very slow method."
        ), 0, 1);

        grid.add(buildStateCard(
                "Code is empty",
                UiFactory.BadgeTone.BLUE,
                "Type a solution before pressing Run or Submit.",
                "Run and Submit both need some code to check."
        ), 1, 1);

        container.getChildren().addAll(header, grid);
        getChildren().add(container);
    }

    private VBox buildStateCard(String badgeText, UiFactory.BadgeTone tone, String snippet, String explanation) {
        VBox card = UiFactory.createCard(32);
        card.setSpacing(18);
        card.setMinHeight(290);

        Label badge = UiFactory.badge(badgeText, tone);

        Label monoBox = new Label(snippet);
        monoBox.setFont(ThemePalette.monoFont(16));
        monoBox.setTextFill(ThemePalette.INK);
        monoBox.setWrapText(true);
        monoBox.setMaxWidth(Double.MAX_VALUE);
        monoBox.setPadding(new Insets(18, 22, 18, 22));
        monoBox.getStyleClass().add("mono-box");

        Label desc = new Label(explanation);
        desc.setFont(ThemePalette.bodyFont(16));
        desc.setTextFill(ThemePalette.MUTED);
        desc.setWrapText(true);

        card.getChildren().addAll(badge, monoBox, desc);
        return card;
    }
}
