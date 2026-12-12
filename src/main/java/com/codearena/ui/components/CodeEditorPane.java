package com.codearena.ui.components;

import com.codearena.ui.ThemePalette;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Monospace code editor with optional synchronized line-number gutter and Ctrl+Enter shortcut (Chapters 14, 15).
 */
public class CodeEditorPane extends HBox {

    private final VBox gutterBox;
    private final Label gutterLabel;
    private final TextArea codeArea;
    private final BooleanProperty showLineNumbers = new SimpleBooleanProperty(true);
    private Runnable onRunShortcut;
    private Runnable onCodeChanged;
    private boolean updatingInternally = false;

    public CodeEditorPane() {
        setAlignment(Pos.TOP_LEFT);
        setSpacing(4);
        setPadding(new Insets(12, 16, 12, 16));
        setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 0 0 16 16;");

        gutterLabel = new Label("1\n2\n3\n4\n5\n6\n7\n8");
        gutterLabel.setFont(ThemePalette.monoFont(16));
        gutterLabel.setTextFill(ThemePalette.MUTED);
        gutterLabel.setStyle("-fx-opacity: 0.72; -fx-line-spacing: 2px;");

        gutterBox = new VBox(gutterLabel);
        gutterBox.setAlignment(Pos.TOP_RIGHT);
        gutterBox.setPadding(new Insets(7, 10, 0, 10));
        gutterBox.setMinWidth(44);
        gutterBox.visibleProperty().bind(showLineNumbers);
        gutterBox.managedProperty().bind(showLineNumbers);

        codeArea = new TextArea();
        codeArea.getStyleClass().add("code-editor-area");
        codeArea.setFont(ThemePalette.monoFont(16));
        codeArea.setWrapText(false);
        HBox.setHgrow(codeArea, Priority.ALWAYS);

        codeArea.textProperty().addListener((obs, oldVal, newVal) -> {
            updateLineNumbers(newVal);
            if (!updatingInternally && onCodeChanged != null) {
                onCodeChanged.run();
            }
        });

        // Keyboard shortcut Ctrl+Enter to trigger Run (Chapter 15)
        codeArea.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER && event.isControlDown()) {
                event.consume();
                if (onRunShortcut != null) {
                    onRunShortcut.run();
                }
            } else if (event.getCode() == KeyCode.TAB) {
                event.consume();
                codeArea.replaceSelection("    ");
            }
        });

        getChildren().addAll(gutterBox, codeArea);
    }

    private void updateLineNumbers(String text) {
        int lines = 1;
        if (text != null && !text.isEmpty()) {
            for (int i = 0; i < text.length(); i++) {
                if (text.charAt(i) == '\n') {
                    lines++;
                }
            }
        }
        int displayLines = Math.max(8, lines);
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= displayLines; i++) {
            if (i > 1) {
                sb.append('\n');
            }
            sb.append(i);
        }
        gutterLabel.setText(sb.toString());
    }

    public String getText() {
        return codeArea.getText();
    }

    public void setText(String code) {
        updatingInternally = true;
        codeArea.setText(code == null ? "" : code);
        updateLineNumbers(codeArea.getText());
        updatingInternally = false;
    }

    public TextArea getCodeArea() {
        return codeArea;
    }

    public BooleanProperty showLineNumbersProperty() {
        return showLineNumbers;
    }

    public void setOnRunShortcut(Runnable onRunShortcut) {
        this.onRunShortcut = onRunShortcut;
    }

    public void setOnCodeChanged(Runnable onCodeChanged) {
        this.onCodeChanged = onCodeChanged;
    }
}
