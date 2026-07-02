package org.example.client.util;

import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.Label;
import javafx.scene.control.ComboBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.paint.Color;

/**
 * Factory tạo các component Cyberpunk đồng bộ.
 */
public final class CyberUI {

    private CyberUI() {}

    // ─── Buttons ─────────────────────────────────────────────────────────

    public static Button btnCyan(String text) {
        Button b = new Button(text);
        b.setStyle(Theme.btnPrimary());
        b.setOnMouseEntered(e -> b.setStyle(Theme.btnPrimaryHover()));
        b.setOnMouseExited(e -> b.setStyle(Theme.btnPrimary()));
        return b;
    }

    public static Button btnGreen(String text) {
        Button b = new Button(text);
        b.setStyle(Theme.btnSuccess());
        b.setOnMouseEntered(e -> b.setStyle(Theme.btnSuccessHover()));
        b.setOnMouseExited(e -> b.setStyle(Theme.btnSuccess()));
        return b;
    }

    public static Button btnRed(String text) {
        Button b = new Button(text);
        b.setStyle(Theme.btnDanger());
        b.setOnMouseEntered(e -> b.setStyle(Theme.btnDangerHover()));
        b.setOnMouseExited(e -> b.setStyle(Theme.btnDanger()));
        return b;
    }

    public static Button btnMagenta(String text) {
        Button b = new Button(text);
        b.setStyle(Theme.btnMagenta());
        b.setOnMouseEntered(e -> b.setStyle(Theme.btnMagentaHover()));
        b.setOnMouseExited(e -> b.setStyle(Theme.btnMagenta()));
        return b;
    }

    public static Button btnYellow(String text) {
        String base = "-fx-background-color: transparent;" +
            "-fx-text-fill: " + Theme.YELLOW + ";" +
            "-fx-border-color: " + Theme.YELLOW + ";" +
            "-fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;" +
            "-fx-padding: 10 22; -fx-font-size: 14; -fx-cursor: hand;" +
            "-fx-effect: dropshadow(three-pass-box, " + Theme.YELLOW + "66, 10, 0, 0, 0);";
        String hover = "-fx-background-color: " + Theme.YELLOW + "22;" +
            "-fx-text-fill: " + Theme.YELLOW + ";" +
            "-fx-border-color: " + Theme.YELLOW + ";" +
            "-fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;" +
            "-fx-padding: 10 22; -fx-font-size: 14; -fx-cursor: hand;" +
            "-fx-effect: dropshadow(three-pass-box, " + Theme.YELLOW + "aa, 18, 0, 0, 0);";
        Button b = new Button(text);
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e -> b.setStyle(base));
        return b;
    }

    // ─── Inputs ──────────────────────────────────────────────────────────

    public static TextField input(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(Theme.input());
        tf.focusedProperty().addListener((o, oldV, newV) ->
            tf.setStyle(newV ? Theme.inputFocused() : Theme.input()));
        return tf;
    }

    public static PasswordField passwordInput(String prompt) {
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        pf.setStyle(Theme.input());
        pf.focusedProperty().addListener((o, oldV, newV) ->
            pf.setStyle(newV ? Theme.inputFocused() : Theme.input()));
        return pf;
    }

    public static TextArea textArea(String prompt, int rows) {
        TextArea ta = new TextArea();
        ta.setPromptText(prompt);
        ta.setPrefRowCount(rows);
        ta.setStyle(Theme.input() + "-fx-control-inner-background: " + Theme.BG_SURFACE + ";");
        ta.focusedProperty().addListener((o, oldV, newV) ->
            ta.setStyle(newV ? Theme.inputFocused() + "-fx-control-inner-background: " + Theme.BG_SURFACE + ";"
                             : Theme.input() + "-fx-control-inner-background: " + Theme.BG_SURFACE + ";"));
        return ta;
    }

    // ─── Labels ──────────────────────────────────────────────────────────

    public static Label heading(String text) {
        Label l = new Label(text);
        l.setStyle(Theme.labelHeading());
        return l;
    }

    public static Label subLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + Theme.TEXT_SUB + "; -fx-font-size: 13;");
        return l;
    }

    public static Label fieldLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + Theme.CYAN_DIM + "; -fx-font-size: 12; -fx-font-weight: bold;");
        return l;
    }

    public static Label errorLabel() {
        Label l = new Label();
        l.setTextFill(Color.web(Theme.RED));
        l.setStyle("-fx-font-size: 13;");
        l.setWrapText(true);
        return l;
    }

    public static Label successLabel() {
        Label l = new Label();
        l.setTextFill(Color.web(Theme.GREEN));
        l.setStyle("-fx-font-size: 13;");
        return l;
    }

    // ─── Stat card ───────────────────────────────────────────────────────

    /**
     * Stat card with glowing border.
     * @param icon emoji icon
     * @param title card title
     * @param valueLabel shared label to update later
     * @param glowColor hex color for glow
     */
    public static javafx.scene.layout.VBox statCard(String icon, String title, Label valueLabel, String glowColor) {
        javafx.scene.layout.VBox card = new javafx.scene.layout.VBox(6);
        card.setPadding(new javafx.geometry.Insets(18, 22, 18, 22));
        card.setPrefWidth(200);
        card.setMinWidth(160);
        card.setStyle(
            "-fx-background-color: " + Theme.BG_PANEL + ";" +
            "-fx-border-color: " + glowColor + ";" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;" +
            "-fx-effect: dropshadow(three-pass-box, " + glowColor + "88, 16, 0, 0, 0);"
        );

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 24;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: " + Theme.TEXT_SUB + "; -fx-font-size: 12;");

        valueLabel.setStyle("-fx-text-fill: " + glowColor + "; -fx-font-size: 26; -fx-font-weight: bold;" +
                            "-fx-font-family: 'Consolas';" +
                            "-fx-effect: dropshadow(three-pass-box, " + glowColor + "aa, 8, 0, 0, 0);");

        card.getChildren().addAll(iconLabel, titleLabel, valueLabel);
        return card;
    }
}
