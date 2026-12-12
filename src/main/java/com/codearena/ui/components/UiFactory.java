package com.codearena.ui.components;

import com.codearena.ui.ThemePalette;
import com.codearena.util.Constants;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Reusable Daylight Arena component builders demonstrating method overloading (Chapter 6).
 */
public final class UiFactory {

    public enum BadgeTone {
        GREEN,
        RED,
        AMBER,
        BLUE,
        VIOLET,
        NEUTRAL
    }

    private UiFactory() {
    }

    public static HBox createBrandMark(double boxSize, double fontSize) {
        Rectangle bg = new Rectangle(boxSize, boxSize);
        bg.setArcWidth(boxSize * 0.48);
        bg.setArcHeight(boxSize * 0.48);
        bg.setFill(ThemePalette.VIOLET);

        double s = boxSize / 34.0;
        Polyline leftBracket = new Polyline(
                13.0 * s, 11.5 * s,
                8.2 * s, 17.0 * s,
                13.0 * s, 22.5 * s
        );
        leftBracket.setStroke(ThemePalette.LIME);
        leftBracket.setStrokeWidth(2.3 * s);
        leftBracket.setStrokeLineCap(StrokeLineCap.ROUND);
        leftBracket.setStrokeLineJoin(StrokeLineJoin.ROUND);
        leftBracket.setFill(Color.TRANSPARENT);

        Line slash = new Line(18.6 * s, 10.5 * s, 15.4 * s, 23.5 * s);
        slash.setStroke(ThemePalette.LIME);
        slash.setStrokeWidth(2.2 * s);
        slash.setStrokeLineCap(StrokeLineCap.ROUND);

        Polyline rightBracket = new Polyline(
                21.0 * s, 11.5 * s,
                25.8 * s, 17.0 * s,
                21.0 * s, 22.5 * s
        );
        rightBracket.setStroke(ThemePalette.LIME);
        rightBracket.setStrokeWidth(2.3 * s);
        rightBracket.setStrokeLineCap(StrokeLineCap.ROUND);
        rightBracket.setStrokeLineJoin(StrokeLineJoin.ROUND);
        rightBracket.setFill(Color.TRANSPARENT);

        Group icon = new Group(leftBracket, slash, rightBracket);
        StackPane badge = new StackPane(bg, icon);
        badge.setMinSize(boxSize, boxSize);
        badge.setPrefSize(boxSize, boxSize);
        badge.setMaxSize(boxSize, boxSize);

        Label brandName = new Label("CodeArena");
        brandName.setFont(ThemePalette.headingFont(fontSize));
        brandName.setTextFill(ThemePalette.INK);

        HBox row = new HBox(12, badge, brandName);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    public static VBox createCard(double padding) {
        VBox box = new VBox();
        box.getStyleClass().add("surface-card");
        box.setPadding(new Insets(padding));
        return box;
    }

    public static VBox createTintCard(double padding) {
        VBox box = new VBox();
        box.getStyleClass().add("tint-card");
        box.setPadding(new Insets(padding));
        return box;
    }

    public static Label sectionCaps(String text) {
        Label label = new Label(text.toUpperCase());
        label.getStyleClass().add("section-caps");
        label.setFont(ThemePalette.bodyBold(13));
        label.setTextFill(ThemePalette.MUTED);
        return label;
    }

    public static Label badge(String text, BadgeTone tone) {
        switch (tone) {
            case GREEN:
                return badge(text, Constants.COLOR_GREEN_BG, Constants.COLOR_GREEN_FG);
            case RED:
                return badge(text, Constants.COLOR_RED_BG, Constants.COLOR_RED_FG);
            case AMBER:
                return badge(text, Constants.COLOR_AMBER_BG, Constants.COLOR_AMBER_FG);
            case BLUE:
                return badge(text, Constants.COLOR_BLUE_BG, Constants.COLOR_BLUE_FG);
            case VIOLET:
                return badge(text, Constants.COLOR_VIOLET_TINT, Constants.COLOR_VIOLET);
            case NEUTRAL:
            default:
                return badge(text, Constants.COLOR_NEUTRAL_BG, Constants.COLOR_MUTED);
        }
    }

    public static Label badge(String text, String bgHex, String fgHex) {
        Label lbl = new Label(text);
        lbl.setFont(ThemePalette.bodyBold(13));
        lbl.setPadding(new Insets(5, 12, 5, 12));
        lbl.setStyle("-fx-background-color: " + bgHex + "; -fx-background-radius: 999; -fx-text-fill: " + fgHex + ";");
        return lbl;
    }

    public static BadgeTone toneForDifficulty(String difficulty) {
        if ("Medium".equalsIgnoreCase(difficulty)) {
            return BadgeTone.AMBER;
        } else if ("Hard".equalsIgnoreCase(difficulty)) {
            return BadgeTone.RED;
        }
        return BadgeTone.GREEN;
    }

    public static BadgeTone toneForLanguage(String language) {
        if ("Java".equalsIgnoreCase(language)) {
            return BadgeTone.AMBER;
        } else if ("C++".equalsIgnoreCase(language)) {
            return BadgeTone.GREEN;
        }
        return BadgeTone.BLUE;
    }

    public static Button primaryButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-primary");
        btn.setFont(ThemePalette.bodyBold(16));
        btn.setMinHeight(46);
        return btn;
    }

    public static Button secondaryButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-secondary");
        btn.setFont(ThemePalette.bodyBold(16));
        btn.setMinHeight(46);
        return btn;
    }

    public static Button limeButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-lime");
        btn.setFont(ThemePalette.bodyBold(16));
        btn.setMinHeight(46);
        return btn;
    }
}
