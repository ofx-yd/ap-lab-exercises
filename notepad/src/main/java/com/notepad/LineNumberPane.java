package com.notepad;

import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

/**
 * A sidebar that displays line numbers aligned with a TextArea.
 * Syncs scroll position and repaints whenever text changes.
 */
public class LineNumberPane extends VBox {

    private final TextArea editor;
    private double fontSize   = 15;
    private String fontFamily = "Consolas";
    private boolean darkMode  = true;

    public LineNumberPane(TextArea editor) {
        this.editor = editor;
        setMinWidth(48);
        setPrefWidth(52);
        setMaxWidth(64);
        setPadding(new Insets(0, 6, 0, 6));
        setAlignment(javafx.geometry.Pos.TOP_RIGHT);
        repaint();

        // Repaint whenever text changes
        editor.textProperty().addListener((o, ov, nv) -> repaint());
        // Repaint on scroll so numbers stay visually aligned
        editor.scrollTopProperty().addListener((o, ov, nv) -> setTranslateY(-nv.doubleValue()));
    }

    public void repaint() {
        getChildren().clear();

        String text  = editor.getText();
        int lineCount = text.isEmpty() ? 1 : text.split("\n", -1).length;

        // Current line (1-based)
        String before = text.substring(0, Math.min(editor.getCaretPosition(), text.length()));
        int currentLine = before.split("\n", -1).length;

        for (int i = 1; i <= lineCount; i++) {
            Text num = new Text(String.valueOf(i));
            num.setFont(Font.font(fontFamily, i == currentLine ? FontWeight.BOLD : FontWeight.NORMAL, fontSize));
            num.setFill(i == currentLine
                    ? (darkMode ? Color.rgb(200, 220, 255) : Color.rgb(50, 80, 140))
                    : (darkMode ? Color.rgb(90, 115, 140)  : Color.rgb(160, 160, 160)));
            num.setTextAlignment(TextAlignment.RIGHT);
            getChildren().add(num);
        }
    }

    public void setStyle(double fontSize, String fontFamily, boolean darkMode) {
        this.fontSize   = fontSize;
        this.fontFamily = fontFamily;
        this.darkMode   = darkMode;
        repaint();

        String bg = darkMode ? "#0a1520" : "#f0f0f0";
        String border = darkMode ? "#1a3a5a" : "#cccccc";
        setStyle(
            "-fx-background-color:" + bg + ";" +
            "-fx-border-color:" + border + ";" +
            "-fx-border-width:0 1 0 0;"
        );
    }
}
