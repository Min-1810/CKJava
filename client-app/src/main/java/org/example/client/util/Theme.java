package org.example.client.util;

/**
 * Cyberpunk theme constants — single source of truth cho toàn bộ UI.
 * Palette: Dark navy bg + Neon Cyan primary + Neon Magenta accent + Yellow warning
 */
public final class Theme {

    private Theme() {}

    // ── Palette ──────────────────────────────────────────────────────────
    public static final String BG_DEEP    = "#080c14";   // nền sâu nhất
    public static final String BG_PANEL   = "#0d1117";   // panel / card
    public static final String BG_SURFACE = "#111827";   // surface nhẹ hơn
    public static final String BG_HOVER   = "#1a2535";   // hover state

    public static final String CYAN       = "#00f5ff";   // neon cyan — primary
    public static final String CYAN_DIM   = "#00bcd4";   // cyan mờ hơn
    public static final String MAGENTA    = "#ff00aa";   // neon magenta — accent
    public static final String MAGENTA_DIM= "#c0006e";
    public static final String YELLOW     = "#ffd600";   // warning / highlight
    public static final String GREEN      = "#00ff88";   // success
    public static final String RED        = "#ff3355";   // danger / delete

    public static final String TEXT_MAIN  = "#e8f4f8";   // text chính
    public static final String TEXT_SUB   = "#7a9ab0";   // text phụ
    public static final String TEXT_DIM   = "#3d5a6a";   // text mờ / placeholder
    public static final String BORDER     = "#1e3a4a";   // border thường
    public static final String BORDER_GLOW= "#00f5ff44"; // border glow

    // ── Typography ───────────────────────────────────────────────────────
    public static final String FONT_MAIN  = "Consolas, Courier New, monospace";
    public static final double SIZE_H1    = 24;
    public static final double SIZE_H2    = 18;
    public static final double SIZE_BODY  = 14;
    public static final double SIZE_SMALL = 12;

    // ── Inline CSS builders ───────────────────────────────────────────────

    /** Nền toàn màn hình */
    public static String rootBg() {
        return "-fx-background-color: " + BG_DEEP + ";";
    }

    /** Card/panel viền cyan glow */
    public static String card() {
        return "-fx-background-color: " + BG_PANEL + ";" +
               "-fx-border-color: " + CYAN_DIM + ";" +
               "-fx-border-width: 1;" +
               "-fx-border-radius: 10;" +
               "-fx-background-radius: 10;" +
               "-fx-effect: dropshadow(three-pass-box, " + CYAN + "33, 18, 0, 0, 0);";
    }

    /** Card viền magenta */
    public static String cardMagenta() {
        return "-fx-background-color: " + BG_PANEL + ";" +
               "-fx-border-color: " + MAGENTA_DIM + ";" +
               "-fx-border-width: 1;" +
               "-fx-border-radius: 10;" +
               "-fx-background-radius: 10;" +
               "-fx-effect: dropshadow(three-pass-box, " + MAGENTA + "44, 18, 0, 0, 0);";
    }

    /** Text field / input */
    public static String input() {
        return "-fx-background-color: " + BG_SURFACE + ";" +
               "-fx-text-fill: " + TEXT_MAIN + ";" +
               "-fx-prompt-text-fill: " + TEXT_DIM + ";" +
               "-fx-border-color: " + BORDER + ";" +
               "-fx-border-width: 1;" +
               "-fx-border-radius: 8;" +
               "-fx-background-radius: 8;" +
               "-fx-padding: 10 14;" +
               "-fx-font-size: " + SIZE_BODY + ";";
    }

    /** Input focused — glow cyan */
    public static String inputFocused() {
        return "-fx-background-color: " + BG_SURFACE + ";" +
               "-fx-text-fill: " + TEXT_MAIN + ";" +
               "-fx-border-color: " + CYAN + ";" +
               "-fx-border-width: 1.5;" +
               "-fx-border-radius: 8;" +
               "-fx-background-radius: 8;" +
               "-fx-padding: 10 14;" +
               "-fx-font-size: " + SIZE_BODY + ";" +
               "-fx-effect: dropshadow(three-pass-box, " + CYAN + "66, 10, 0, 0, 0);";
    }

    /** Nút primary — cyan */
    public static String btnPrimary() {
        return "-fx-background-color: transparent;" +
               "-fx-text-fill: " + CYAN + ";" +
               "-fx-border-color: " + CYAN + ";" +
               "-fx-border-width: 1.5;" +
               "-fx-border-radius: 8;" +
               "-fx-background-radius: 8;" +
               "-fx-padding: 10 22;" +
               "-fx-font-size: " + SIZE_BODY + ";" +
               "-fx-cursor: hand;" +
               "-fx-effect: dropshadow(three-pass-box, " + CYAN + "77, 12, 0, 0, 0);";
    }

    public static String btnPrimaryHover() {
        return "-fx-background-color: " + CYAN + "22;" +
               "-fx-text-fill: " + CYAN + ";" +
               "-fx-border-color: " + CYAN + ";" +
               "-fx-border-width: 1.5;" +
               "-fx-border-radius: 8;" +
               "-fx-background-radius: 8;" +
               "-fx-padding: 10 22;" +
               "-fx-font-size: " + SIZE_BODY + ";" +
               "-fx-cursor: hand;" +
               "-fx-effect: dropshadow(three-pass-box, " + CYAN + "aa, 20, 0, 0, 0);";
    }

    /** Nút danger — red/magenta */
    public static String btnDanger() {
        return "-fx-background-color: transparent;" +
               "-fx-text-fill: " + RED + ";" +
               "-fx-border-color: " + RED + ";" +
               "-fx-border-width: 1.5;" +
               "-fx-border-radius: 8;" +
               "-fx-background-radius: 8;" +
               "-fx-padding: 10 22;" +
               "-fx-font-size: " + SIZE_BODY + ";" +
               "-fx-cursor: hand;" +
               "-fx-effect: dropshadow(three-pass-box, " + RED + "66, 10, 0, 0, 0);";
    }

    public static String btnDangerHover() {
        return "-fx-background-color: " + RED + "22;" +
               "-fx-text-fill: " + RED + ";" +
               "-fx-border-color: " + RED + ";" +
               "-fx-border-width: 1.5;" +
               "-fx-border-radius: 8;" +
               "-fx-background-radius: 8;" +
               "-fx-padding: 10 22;" +
               "-fx-font-size: " + SIZE_BODY + ";" +
               "-fx-cursor: hand;" +
               "-fx-effect: dropshadow(three-pass-box, " + RED + "aa, 20, 0, 0, 0);";
    }

    /** Nút success — green */
    public static String btnSuccess() {
        return "-fx-background-color: transparent;" +
               "-fx-text-fill: " + GREEN + ";" +
               "-fx-border-color: " + GREEN + ";" +
               "-fx-border-width: 1.5;" +
               "-fx-border-radius: 8;" +
               "-fx-background-radius: 8;" +
               "-fx-padding: 10 22;" +
               "-fx-font-size: " + SIZE_BODY + ";" +
               "-fx-cursor: hand;" +
               "-fx-effect: dropshadow(three-pass-box, " + GREEN + "66, 10, 0, 0, 0);";
    }

    public static String btnSuccessHover() {
        return "-fx-background-color: " + GREEN + "22;" +
               "-fx-text-fill: " + GREEN + ";" +
               "-fx-border-color: " + GREEN + ";" +
               "-fx-border-width: 1.5;" +
               "-fx-border-radius: 8;" +
               "-fx-background-radius: 8;" +
               "-fx-padding: 10 22;" +
               "-fx-font-size: " + SIZE_BODY + ";" +
               "-fx-cursor: hand;" +
               "-fx-effect: dropshadow(three-pass-box, " + GREEN + "aa, 18, 0, 0, 0);";
    }

    /** Nút magenta */
    public static String btnMagenta() {
        return "-fx-background-color: transparent;" +
               "-fx-text-fill: " + MAGENTA + ";" +
               "-fx-border-color: " + MAGENTA + ";" +
               "-fx-border-width: 1.5;" +
               "-fx-border-radius: 8;" +
               "-fx-background-radius: 8;" +
               "-fx-padding: 10 22;" +
               "-fx-font-size: " + SIZE_BODY + ";" +
               "-fx-cursor: hand;" +
               "-fx-effect: dropshadow(three-pass-box, " + MAGENTA + "66, 10, 0, 0, 0);";
    }

    public static String btnMagentaHover() {
        return "-fx-background-color: " + MAGENTA + "22;" +
               "-fx-text-fill: " + MAGENTA + ";" +
               "-fx-border-color: " + MAGENTA + ";" +
               "-fx-border-width: 1.5;" +
               "-fx-border-radius: 8;" +
               "-fx-background-radius: 8;" +
               "-fx-padding: 10 22;" +
               "-fx-font-size: " + SIZE_BODY + ";" +
               "-fx-cursor: hand;" +
               "-fx-effect: dropshadow(three-pass-box, " + MAGENTA + "aa, 18, 0, 0, 0);";
    }

    /** Label tiêu đề neon */
    public static String labelHeading() {
        return "-fx-text-fill: " + CYAN + ";" +
               "-fx-font-size: " + SIZE_H1 + ";" +
               "-fx-font-weight: bold;" +
               "-fx-font-family: 'Consolas';";
    }

    public static String labelSub() {
        return "-fx-text-fill: " + TEXT_SUB + ";" +
               "-fx-font-size: " + SIZE_BODY + ";";
    }

    /** TableView dark cyberpunk */
    public static String tableStyle() {
        return "-fx-background-color: " + BG_PANEL + ";" +
               "-fx-border-color: " + BORDER + ";" +
               "-fx-border-width: 1;" +
               "-fx-border-radius: 10;" +
               "-fx-background-radius: 10;" +
               "-fx-table-cell-border-color: " + BORDER + ";" +
               "-fx-control-inner-background: " + BG_PANEL + ";" +
               "-fx-selection-bar: " + CYAN + "22;" +
               "-fx-selection-bar-non-focused: " + CYAN + "11;";
    }

    /** Sidebar nav item normal */
    public static String navNormal() {
        return "-fx-background-color: transparent;" +
               "-fx-text-fill: " + TEXT_SUB + ";" +
               "-fx-padding: 14 20;" +
               "-fx-cursor: hand;" +
               "-fx-font-size: 14;" +
               "-fx-alignment: center-left;";
    }

    /** Sidebar nav item active */
    public static String navActive() {
        return "-fx-background-color: " + CYAN + "15;" +
               "-fx-text-fill: " + CYAN + ";" +
               "-fx-padding: 14 20;" +
               "-fx-cursor: hand;" +
               "-fx-font-size: 14;" +
               "-fx-border-color: transparent transparent transparent " + CYAN + ";" +
               "-fx-border-width: 0 0 0 3;" +
               "-fx-alignment: center-left;" +
               "-fx-effect: dropshadow(three-pass-box, " + CYAN + "55, 10, 0, 5, 0);";
    }

    /** Separator line */
    public static String separator() {
        return "-fx-border-color: " + BORDER + "; -fx-border-width: 0 0 1 0;";
    }

    /** Dialog/popup overlay card */
    public static String dialogCard() {
        return "-fx-background-color: " + BG_PANEL + ";" +
               "-fx-border-color: " + CYAN_DIM + ";" +
               "-fx-border-width: 1;" +
               "-fx-border-radius: 14;" +
               "-fx-background-radius: 14;" +
               "-fx-effect: dropshadow(three-pass-box, " + CYAN + "55, 30, 0, 0, 0);";
    }

    /** ComboBox/ChoiceBox dark */
    public static String comboStyle() {
        return "-fx-background-color: " + BG_SURFACE + ";" +
               "-fx-text-fill: " + TEXT_MAIN + ";" +
               "-fx-border-color: " + BORDER + ";" +
               "-fx-border-width: 1;" +
               "-fx-border-radius: 8;" +
               "-fx-background-radius: 8;" +
               "-fx-padding: 6 10;" +
               "-fx-font-size: 13;";
    }
}
