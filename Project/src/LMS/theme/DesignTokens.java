package LMS.theme;

import java.awt.Color;

/**
 * Blue &amp; White design tokens — the typed, in-code source the Java application
 * consumes instead of hardcoded colors (Work Order WO-01; REQ-CTUTTB-001).
 *
 * <p>These constants mirror the canonical definitions in
 * {@code theme/design-tokens.json} and the CSS custom properties in
 * {@code theme/blue-white-theme.css}. Keep the three in sync: change a value in
 * one place and the whole theme follows, with no per-screen edits
 * (AC-CTUTTB-001.3).</p>
 *
 * <p>Each color is exposed twice: as a hex string (for logging, serialization,
 * or a web/GUI layer) and as an {@link java.awt.Color} (for a future Swing/AWT
 * front-end). The repository is currently console-based, so this class defines
 * the palette; later work orders (WO-02+) apply it.</p>
 *
 * <p>Naming and contrast ratios required by the work order are documented on
 * each token and can be verified at runtime via {@link #contrastRatio}.</p>
 */
public final class DesignTokens {

    /** Human-facing theme name, e.g. for an Appearance settings option (REQ-CTUTTB-002). */
    public static final String THEME_NAME = "Blue & White";
    /** Machine id used as the theme key (e.g. data-theme="blue-white"). */
    public static final String THEME_ID = "blue-white";

    private DesignTokens() { /* constants holder — do not instantiate */ }

    // --- Brand ------------------------------------------------------------
    /** Primary brand blue. White text on it = 5.75:1 (AA). */
    public static final String PRIMARY_HEX = "#1565C0";
    /** Primary hover/active and accessible focus ring. White text on it = 8.63:1 (AAA). */
    public static final String PRIMARY_HOVER_HEX = "#0D47A1";
    /** Secondary blue — UI accents / large text only (3.68:1 on white). */
    public static final String SECONDARY_HEX = "#1E88E5";
    /** Accent blue — UI accents / large text only (3.98:1 on white). */
    public static final String ACCENT_HEX = "#2979FF";
    /** Accent surface, e.g. badge background. Text #062B4A on it = 6.53:1 (AA). */
    public static final String ACCENT_SURFACE_HEX = "#64B5F6";

    // --- Surfaces ---------------------------------------------------------
    /** App background (blue-tinted white). */
    public static final String BACKGROUND_HEX = "#F4F8FC";
    /** Base surface white. */
    public static final String SURFACE_HEX = "#FFFFFF";
    /** Elevated panel / raised surface. */
    public static final String PANEL_HEX = "#E6F0FB";
    /** Decorative divider/border (non-essential; not a sole control indicator). */
    public static final String BORDER_HEX = "#C4DAF0";
    /** Accessible focus indicator (8.63:1 on white). */
    public static final String FOCUS_RING_HEX = "#0D47A1";

    // --- Text -------------------------------------------------------------
    /** Primary text on light surfaces. 15.54:1 on white (AAA). */
    public static final String TEXT_HEX = "#0A2540";
    /** Muted/secondary text. 6.51:1 on white (AA). */
    public static final String TEXT_MUTED_HEX = "#4A6076";
    /** Text/icon on primary blue. */
    public static final String TEXT_ON_PRIMARY_HEX = "#FFFFFF";
    /** Text/icon on the accent surface. */
    public static final String TEXT_ON_ACCENT_HEX = "#062B4A";

    // --- Status -----------------------------------------------------------
    /** Success. 5.13:1 on white (AA). */
    public static final String SUCCESS_HEX = "#2E7D32";
    /** Danger/error. 5.62:1 on white (AA). */
    public static final String DANGER_HEX = "#C62828";
    /** Warning text. 5.93:1 on white (AA). */
    public static final String WARNING_HEX = "#8A5A00";

    // --- java.awt.Color equivalents (for a future Swing/AWT GUI) ----------
    public static final Color PRIMARY = hex(PRIMARY_HEX);
    public static final Color PRIMARY_HOVER = hex(PRIMARY_HOVER_HEX);
    public static final Color SECONDARY = hex(SECONDARY_HEX);
    public static final Color ACCENT = hex(ACCENT_HEX);
    public static final Color ACCENT_SURFACE = hex(ACCENT_SURFACE_HEX);
    public static final Color BACKGROUND = hex(BACKGROUND_HEX);
    public static final Color SURFACE = hex(SURFACE_HEX);
    public static final Color PANEL = hex(PANEL_HEX);
    public static final Color BORDER = hex(BORDER_HEX);
    public static final Color FOCUS_RING = hex(FOCUS_RING_HEX);
    public static final Color TEXT = hex(TEXT_HEX);
    public static final Color TEXT_MUTED = hex(TEXT_MUTED_HEX);
    public static final Color TEXT_ON_PRIMARY = hex(TEXT_ON_PRIMARY_HEX);
    public static final Color TEXT_ON_ACCENT = hex(TEXT_ON_ACCENT_HEX);
    public static final Color SUCCESS = hex(SUCCESS_HEX);
    public static final Color DANGER = hex(DANGER_HEX);
    public static final Color WARNING = hex(WARNING_HEX);

    /** Parse a {@code #RRGGBB} string into an AWT color. */
    public static Color hex(String rgb) {
        String s = rgb.startsWith("#") ? rgb.substring(1) : rgb;
        return new Color(
                Integer.parseInt(s.substring(0, 2), 16),
                Integer.parseInt(s.substring(2, 4), 16),
                Integer.parseInt(s.substring(4, 6), 16));
    }

    /** WCAG 2.1 relative luminance of a color channel value (0..255). */
    private static double channel(int v) {
        double c = v / 255.0;
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    /** WCAG 2.1 relative luminance of a color. */
    public static double relativeLuminance(Color c) {
        return 0.2126 * channel(c.getRed())
             + 0.7152 * channel(c.getGreen())
             + 0.0722 * channel(c.getBlue());
    }

    /**
     * WCAG 2.1 contrast ratio between two colors, in the range 1.0..21.0.
     * Use to check a foreground/background pair against AA (4.5:1 text,
     * 3:1 large/UI) or AAA (7:1). Supports WO-05 (contrast compliance).
     */
    public static double contrastRatio(Color fg, Color bg) {
        double l1 = relativeLuminance(fg);
        double l2 = relativeLuminance(bg);
        double hi = Math.max(l1, l2);
        double lo = Math.min(l1, l2);
        return (hi + 0.05) / (lo + 0.05);
    }

    /** Convenience overload accepting {@code #RRGGBB} strings. */
    public static double contrastRatio(String fgHex, String bgHex) {
        return contrastRatio(hex(fgHex), hex(bgHex));
    }

    /**
     * Lightweight self-check (no test framework in this project): prints the
     * palette and asserts that the primary text and on-primary pairings meet
     * WCAG AA. Run with: {@code java LMS.theme.DesignTokens}.
     */
    public static void main(String[] args) {
        System.out.println("Theme: " + THEME_NAME + " (" + THEME_ID + ")");
        System.out.printf("text on surface     : %.2f:1%n", contrastRatio(TEXT_HEX, SURFACE_HEX));
        System.out.printf("text-muted on surface: %.2f:1%n", contrastRatio(TEXT_MUTED_HEX, SURFACE_HEX));
        System.out.printf("white on primary    : %.2f:1%n", contrastRatio(TEXT_ON_PRIMARY_HEX, PRIMARY_HEX));
        System.out.printf("primary link on surface: %.2f:1%n", contrastRatio(PRIMARY_HEX, SURFACE_HEX));

        boolean ok =
                contrastRatio(TEXT_HEX, SURFACE_HEX) >= 4.5
             && contrastRatio(TEXT_MUTED_HEX, SURFACE_HEX) >= 4.5
             && contrastRatio(TEXT_ON_PRIMARY_HEX, PRIMARY_HEX) >= 4.5
             && contrastRatio(PRIMARY_HEX, SURFACE_HEX) >= 4.5;
        if (!ok) {
            throw new AssertionError("Blue & White core text tokens fail WCAG AA (4.5:1)");
        }
        System.out.println("All core text tokens pass WCAG AA (>= 4.5:1).");
    }
}
