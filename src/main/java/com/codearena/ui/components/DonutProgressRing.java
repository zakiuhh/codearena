package com.codearena.ui.components;

import com.codearena.ui.ThemePalette;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;

/**
 * Vector circular donut streak ring matching Home.png (`2/3`).
 */
public class DonutProgressRing extends StackPane {

    private final Arc progressArc;
    private final Label centerLabel;

    public DonutProgressRing(double diameter, double strokeWidth) {
        double radius = (diameter - strokeWidth) / 2.0;

        Circle track = new Circle(diameter / 2.0, diameter / 2.0, radius);
        track.setFill(Color.TRANSPARENT);
        track.setStroke(ThemePalette.LINE);
        track.setStrokeWidth(strokeWidth);

        progressArc = new Arc(diameter / 2.0, diameter / 2.0, radius, radius, 90, 0);
        progressArc.setType(ArcType.OPEN);
        progressArc.setFill(Color.TRANSPARENT);
        progressArc.setStroke(ThemePalette.VIOLET);
        progressArc.setStrokeWidth(strokeWidth);
        progressArc.setStrokeLineCap(StrokeLineCap.ROUND);

        // Anchor bounding box so Arc rotation never shifts StackPane center
        Circle boundsFix = new Circle(diameter / 2.0, diameter / 2.0, diameter / 2.0);
        boundsFix.setFill(Color.TRANSPARENT);
        Group graphic = new Group(boundsFix, track, progressArc);

        centerLabel = new Label("0/3");
        centerLabel.setFont(ThemePalette.headingFont(28));
        centerLabel.setTextFill(ThemePalette.INK);

        setMinSize(diameter, diameter);
        setPrefSize(diameter, diameter);
        setMaxSize(diameter, diameter);
        setAlignment(Pos.CENTER);
        getChildren().addAll(graphic, centerLabel);
    }

    public void setProgress(int current, int total) {
        int safeTotal = Math.max(1, total);
        double ratio = Math.min(1.0, Math.max(0.0, (double) current / safeTotal));
        progressArc.setLength(-360.0 * ratio);
        centerLabel.setText(current + "/" + safeTotal);
    }
}
