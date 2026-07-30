package LMS.theme;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * WCAG 2.1 contrast audit for the Blue &amp; White theme (Work Order WO-05).
 *
 * <p>Checks every meaningful text/background (and UI/non-text) pairing that the
 * theme actually renders against its required WCAG level and fails if any pair
 * falls short. This is the executable verification behind
 * "check all text/background combinations against WCAG AA": run
 * {@code java LMS.theme.AccessibilityAudit} and it prints a table and exits
 * non-zero on any violation, so it can gate CI.</p>
 *
 * <p>Colors come from {@link DesignTokens} — the audit checks the real tokens,
 * not copies, so shade adjustments are caught automatically.</p>
 */
public final class AccessibilityAudit {

    /** Required WCAG level for a pairing. */
    public enum Level {
        AA_TEXT(4.5, "AA text"),
        AA_LARGE(3.0, "AA large/UI"),
        AAA_TEXT(7.0, "AAA text");

        final double min;
        final String label;
        Level(double min, String label) { this.min = min; this.label = label; }
    }

    /** One foreground/background pairing to check. */
    static final class Check {
        final String name;
        final Color fg;
        final Color bg;
        final Level level;
        Check(String name, Color fg, Color bg, Level level) {
            this.name = name; this.fg = fg; this.bg = bg; this.level = level;
        }
    }

    private AccessibilityAudit() { }

    /** The pairings the Blue &amp; White UI actually renders. */
    static List<Check> checks() {
        List<Check> c = new ArrayList<>();
        // Body text on the three surfaces.
        c.add(new Check("text on surface",            DesignTokens.TEXT,           DesignTokens.SURFACE,       Level.AA_TEXT));
        c.add(new Check("text on background",         DesignTokens.TEXT,           DesignTokens.BACKGROUND,    Level.AA_TEXT));
        c.add(new Check("text on panel",              DesignTokens.TEXT,           DesignTokens.PANEL,         Level.AA_TEXT));
        c.add(new Check("muted text on surface",      DesignTokens.TEXT_MUTED,     DesignTokens.SURFACE,       Level.AA_TEXT));
        c.add(new Check("muted text on background",   DesignTokens.TEXT_MUTED,     DesignTokens.BACKGROUND,    Level.AA_TEXT));
        // Navigation / primary button label.
        c.add(new Check("on-primary text on primary", DesignTokens.TEXT_ON_PRIMARY, DesignTokens.PRIMARY,      Level.AA_TEXT));
        c.add(new Check("on-primary on primary-hover", DesignTokens.TEXT_ON_PRIMARY, DesignTokens.PRIMARY_HOVER, Level.AA_TEXT));
        // Links / primary text on light.
        c.add(new Check("primary link on surface",    DesignTokens.PRIMARY,        DesignTokens.SURFACE,       Level.AA_TEXT));
        c.add(new Check("primary link on background", DesignTokens.PRIMARY,        DesignTokens.BACKGROUND,    Level.AA_TEXT));
        c.add(new Check("primary-hover link on surface", DesignTokens.PRIMARY_HOVER, DesignTokens.SURFACE,     Level.AA_TEXT));
        // Badge text.
        c.add(new Check("on-accent text on accent surface", DesignTokens.TEXT_ON_ACCENT, DesignTokens.ACCENT_SURFACE, Level.AA_TEXT));
        // Status text on surface.
        c.add(new Check("success on surface",         DesignTokens.SUCCESS,        DesignTokens.SURFACE,       Level.AA_TEXT));
        c.add(new Check("danger on surface",          DesignTokens.DANGER,         DesignTokens.SURFACE,       Level.AA_TEXT));
        c.add(new Check("warning on surface",         DesignTokens.WARNING,        DesignTokens.SURFACE,       Level.AA_TEXT));
        // Non-text: focus ring and large/UI accents need only 3:1.
        c.add(new Check("focus ring on surface",      DesignTokens.FOCUS_RING,     DesignTokens.SURFACE,       Level.AA_LARGE));
        c.add(new Check("secondary (large/UI) on surface", DesignTokens.SECONDARY, DesignTokens.SURFACE,       Level.AA_LARGE));
        c.add(new Check("accent (large/UI) on surface", DesignTokens.ACCENT,       DesignTokens.SURFACE,       Level.AA_LARGE));
        return c;
    }

    /** Run the audit; returns the number of failures (0 = all pass). */
    public static int run(boolean print) {
        int failures = 0;
        if (print) {
            System.out.println("WCAG 2.1 contrast audit — Blue & White theme");
            System.out.printf("%-34s %8s  %-12s %s%n", "pairing", "ratio", "required", "result");
            System.out.println("--------------------------------------------------------------------------");
        }
        for (Check ch : checks()) {
            double r = DesignTokens.contrastRatio(ch.fg, ch.bg);
            boolean pass = r >= ch.level.min;
            if (!pass) failures++;
            if (print) {
                System.out.printf("%-34s %7.2f:1  %-12s %s%n",
                        ch.name, r, ch.level.label, pass ? "PASS" : "*** FAIL ***");
            }
        }
        if (print) {
            System.out.println("--------------------------------------------------------------------------");
            System.out.println(failures == 0
                    ? "All " + checks().size() + " pairings meet their WCAG target."
                    : failures + " pairing(s) FAILED WCAG.");
        }
        return failures;
    }

    public static void main(String[] args) {
        int failures = run(true);
        if (failures > 0) {
            // Non-zero exit so CI / a build step fails on any regression.
            System.exit(1);
        }
    }
}
