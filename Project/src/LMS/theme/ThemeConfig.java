package LMS.theme;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Global theme configuration (Work Order WO-02) — the single central place that
 * registers the available themes, tracks which one is active, and resolves the
 * active theme's palette. Mirrors {@code theme/themes.json}.
 *
 * <p>Changing the active theme here re-themes the whole application from one
 * place, with no per-screen edits (AC-CTUTTB-001.3). The registered, selectable
 * themes are what an Appearance-settings option would enumerate
 * (AC-CTUTTB-002.1); {@link #setActive} swaps the palette in memory with no
 * reload (AC-CTUTTB-002.2) and switching to {@link #LEGACY} reverts all
 * blue-white styling (AC-CTUTTB-002.3).</p>
 *
 * <p>This repository is console-based, so this class defines the configuration;
 * a GUI/web layer (WO-03+) reads {@link #activeColor} instead of hardcoding
 * colors, and a web layer sets {@code data-theme} to {@link Theme#dataThemeAttribute()}.</p>
 */
public final class ThemeConfig {

    /** A colour role, resolved per active theme (names match the CSS custom properties). */
    public enum Role {
        PRIMARY, PRIMARY_HOVER, SECONDARY, ACCENT, ACCENT_SURFACE,
        BACKGROUND, SURFACE, PANEL, BORDER, FOCUS_RING,
        TEXT, TEXT_MUTED, TEXT_ON_PRIMARY, TEXT_ON_ACCENT,
        SUCCESS, DANGER, WARNING
    }

    /** A registered theme: id, display name, whether users may pick it, and its web data-theme value. */
    public static final class Theme {
        private final String id;
        private final String displayName;
        private final boolean selectable;
        private final String dataThemeAttribute;

        Theme(String id, String displayName, boolean selectable, String dataThemeAttribute) {
            this.id = id;
            this.displayName = displayName;
            this.selectable = selectable;
            this.dataThemeAttribute = dataThemeAttribute;
        }

        public String id() { return id; }
        public String displayName() { return displayName; }
        public boolean selectable() { return selectable; }
        public String dataThemeAttribute() { return dataThemeAttribute; }

        @Override public String toString() { return displayName + " (" + id + ")"; }
    }

    /** Blue &amp; White — the default theme, backed by {@link DesignTokens}. */
    public static final Theme BLUE_WHITE =
            new Theme(DesignTokens.THEME_ID, DesignTokens.THEME_NAME, true, "blue-white");
    /** Classic/legacy neutrals, so users can switch away from Blue &amp; White and back. */
    public static final Theme LEGACY =
            new Theme("legacy", "Classic (Legacy)", true, "legacy");

    private static final List<Theme> THEMES =
            Collections.unmodifiableList(new ArrayList<>(List.of(BLUE_WHITE, LEGACY)));

    /** The configured default (themes.json -> "default"). */
    public static final Theme DEFAULT = BLUE_WHITE;

    private static Theme active = DEFAULT;

    private ThemeConfig() { /* static config holder */ }

    /** All registered themes (an Appearance UI lists the selectable ones). */
    public static List<Theme> available() { return THEMES; }

    /** The currently active theme. */
    public static Theme active() { return active; }

    /** Look up a registered theme by id, or {@code null} if unknown. */
    public static Theme byId(String id) {
        for (Theme t : THEMES) {
            if (t.id.equalsIgnoreCase(id)) return t;
        }
        return null;
    }

    /**
     * Switch the active theme (in memory, no reload — AC-CTUTTB-002.2/002.3).
     * @throws IllegalArgumentException if the id is not a registered, selectable theme.
     */
    public static void setActive(String id) {
        Theme t = byId(id);
        if (t == null || !t.selectable) {
            throw new IllegalArgumentException("Unknown or non-selectable theme: " + id);
        }
        active = t;
    }

    /** Resolve a role to the active theme's colour. */
    public static Color activeColor(Role role) {
        return colorFor(active, role);
    }

    /** Resolve a role to a specific theme's colour. */
    public static Color colorFor(Theme theme, Role role) {
        if (theme == BLUE_WHITE) {
            return blueWhite(role);
        }
        return legacy(role);
    }

    private static Color blueWhite(Role role) {
        switch (role) {
            case PRIMARY:          return DesignTokens.PRIMARY;
            case PRIMARY_HOVER:    return DesignTokens.PRIMARY_HOVER;
            case SECONDARY:        return DesignTokens.SECONDARY;
            case ACCENT:           return DesignTokens.ACCENT;
            case ACCENT_SURFACE:   return DesignTokens.ACCENT_SURFACE;
            case BACKGROUND:       return DesignTokens.BACKGROUND;
            case SURFACE:          return DesignTokens.SURFACE;
            case PANEL:            return DesignTokens.PANEL;
            case BORDER:           return DesignTokens.BORDER;
            case FOCUS_RING:       return DesignTokens.FOCUS_RING;
            case TEXT:             return DesignTokens.TEXT;
            case TEXT_MUTED:       return DesignTokens.TEXT_MUTED;
            case TEXT_ON_PRIMARY:  return DesignTokens.TEXT_ON_PRIMARY;
            case TEXT_ON_ACCENT:   return DesignTokens.TEXT_ON_ACCENT;
            case SUCCESS:          return DesignTokens.SUCCESS;
            case DANGER:           return DesignTokens.DANGER;
            case WARNING:          return DesignTokens.WARNING;
            default: throw new IllegalArgumentException("Unhandled role: " + role);
        }
    }

    /** Neutral legacy palette (mirrors theme/legacy-theme.css). */
    private static Color legacy(Role role) {
        switch (role) {
            case PRIMARY:          return DesignTokens.hex("#37474F");
            case PRIMARY_HOVER:    return DesignTokens.hex("#263238");
            case SECONDARY:        return DesignTokens.hex("#546E7A");
            case ACCENT:           return DesignTokens.hex("#00838F");
            case ACCENT_SURFACE:   return DesignTokens.hex("#B2DFDB");
            case BACKGROUND:       return DesignTokens.hex("#FAFAFA");
            case SURFACE:          return DesignTokens.hex("#FFFFFF");
            case PANEL:            return DesignTokens.hex("#EEEEEE");
            case BORDER:           return DesignTokens.hex("#E0E0E0");
            case FOCUS_RING:       return DesignTokens.hex("#263238");
            case TEXT:             return DesignTokens.hex("#212121");
            case TEXT_MUTED:       return DesignTokens.hex("#616161");
            case TEXT_ON_PRIMARY:  return DesignTokens.hex("#FFFFFF");
            case TEXT_ON_ACCENT:   return DesignTokens.hex("#06373C");
            case SUCCESS:          return DesignTokens.hex("#2E7D32");
            case DANGER:           return DesignTokens.hex("#C62828");
            case WARNING:          return DesignTokens.hex("#8A5A00");
            default: throw new IllegalArgumentException("Unhandled role: " + role);
        }
    }

    /** Lightweight self-check (no test framework in this project). */
    public static void main(String[] args) {
        System.out.println("Available themes:");
        for (Theme t : available()) {
            System.out.println("  - " + t + (t == DEFAULT ? " [default]" : ""));
        }
        System.out.println("Active (default): " + active());
        if (active() != BLUE_WHITE) throw new AssertionError("default should be Blue & White");
        if (!activeColor(Role.PRIMARY).equals(DesignTokens.PRIMARY)) {
            throw new AssertionError("blue-white PRIMARY should resolve to DesignTokens.PRIMARY");
        }

        setActive("legacy");
        System.out.println("After switch: " + active());
        if (activeColor(Role.PRIMARY).equals(DesignTokens.PRIMARY)) {
            throw new AssertionError("switching to legacy must revert blue-white styling (AC-002.3)");
        }

        setActive("blue-white");
        if (active() != BLUE_WHITE) throw new AssertionError("should switch back to Blue & White");
        System.out.println("Reverted to: " + active());
        System.out.println("Theme configuration OK.");
    }
}
