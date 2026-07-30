# Blue &amp; White — Design Tokens (WO-01)

Foundational color palette and design tokens for the Library Management System's
**Blue &amp; White** theme. This is Phase-1, foundation-only work: it *defines* the
tokens. Applying them to screens/components is handled by later work orders
(WO-02 theme config, WO-03/WO-04 restyle, WO-06 rollout, WO-05 contrast audit).

## Files (single source of truth → derived)

| File | Purpose |
|------|---------|
| [`design-tokens.json`](design-tokens.json) | **Canonical** token definitions — names, hex values, roles, contrast ratios. |
| [`blue-white-theme.css`](blue-white-theme.css) | CSS custom properties under `:root[data-theme="blue-white"]` for a GUI/web layer. |
| [`../Project/src/LMS/theme/DesignTokens.java`](../Project/src/LMS/theme/DesignTokens.java) | Typed Java constants (`String` hex + `java.awt.Color`) plus a WCAG `contrastRatio()` helper. |

### Global theme configuration (WO-02)

| File | Purpose |
|------|---------|
| [`themes.json`](themes.json) | **Central theme registry** — lists available themes, names the `active`/`default`, points each at its token set. |
| [`theme-config.css`](theme-config.css) | Global CSS entry point: imports each theme's variables and applies Blue &amp; White as the default. |
| [`legacy-theme.css`](legacy-theme.css) | Neutral "Classic" theme so users can switch away from Blue &amp; White and back (AC-CTUTTB-002.3). |
| [`../Project/src/LMS/theme/ThemeConfig.java`](../Project/src/LMS/theme/ThemeConfig.java) | Central Java config: available themes, active-theme selection (`setActive`), and role→color resolution. |

Switch the whole app by changing `active` in `themes.json` (web: `data-theme` on the
root; Java: `ThemeConfig.setActive("blue-white" | "legacy")`) — one place, every screen.

Change a value in `design-tokens.json` and mirror it in the two derived files.
Because every consumer references the same named token, a palette change
propagates everywhere with no per-screen edits (**AC-CTUTTB-001.3**).

## Palette

### Brand
| Token | Hex | Notes |
|-------|-----|-------|
| `primary` | `#1565C0` | Primary brand blue. |
| `primary-hover` | `#0D47A1` | Hover/active + accessible focus ring. |
| `secondary` | `#1E88E5` | UI accents / large text only. |
| `accent` | `#2979FF` | UI accents / large text only. |
| `accent-surface` | `#64B5F6` | Badge/pill background. |

### Surfaces
| Token | Hex | Notes |
|-------|-----|-------|
| `background` | `#F4F8FC` | App background (blue-tinted white). |
| `surface` | `#FFFFFF` | Base white surface. |
| `panel` | `#E6F0FB` | Elevated panel. |
| `border` | `#C4DAF0` | Decorative divider (not a sole control indicator). |
| `focus-ring` | `#0D47A1` | Focus indicator. |

### Text
| Token | Hex | Notes |
|-------|-----|-------|
| `text` | `#0A2540` | Primary text. |
| `text-muted` | `#4A6076` | Secondary text. |
| `text-on-primary` | `#FFFFFF` | On primary blue. |
| `text-on-accent` | `#062B4A` | On accent surface. |

### Status
| Token | Hex |
|-------|-----|
| `success` | `#2E7D32` |
| `danger` | `#C62828` |
| `warning` | `#8A5A00` |

## Contrast ratios (WCAG 2.1)

AA needs ≥ 4.5:1 for body text, ≥ 3:1 for large text / UI components; AAA ≥ 7:1.
All text tokens meet at least AA against their intended backgrounds.

| Foreground | Background | Ratio | Grade |
|-----------|-----------|------:|-------|
| text `#0A2540` | surface `#FFFFFF` | 15.54:1 | AAA |
| text `#0A2540` | background `#F4F8FC` | 14.56:1 | AAA |
| text `#0A2540` | panel `#E6F0FB` | 13.48:1 | AAA |
| text-muted `#4A6076` | surface `#FFFFFF` | 6.51:1 | AA |
| white `#FFFFFF` | primary `#1565C0` | 5.75:1 | AA |
| white `#FFFFFF` | primary-hover `#0D47A1` | 8.63:1 | AAA |
| primary `#1565C0` (link) | surface `#FFFFFF` | 5.75:1 | AA |
| secondary `#1E88E5` | surface `#FFFFFF` | 3.68:1 | AA large/UI |
| accent `#2979FF` | surface `#FFFFFF` | 3.98:1 | AA large/UI |
| text-on-accent `#062B4A` | accent-surface `#64B5F6` | 6.53:1 | AA |
| focus-ring `#0D47A1` | surface `#FFFFFF` | 8.63:1 | AA UI (non-text) |
| success `#2E7D32` | surface `#FFFFFF` | 5.13:1 | AA |
| danger `#C62828` | surface `#FFFFFF` | 5.62:1 | AA |
| warning `#8A5A00` | surface `#FFFFFF` | 5.93:1 | AA |
| border `#C4DAF0` | surface `#FFFFFF` | 1.44:1 | decorative only |

Verify at runtime with `DesignTokens.contrastRatio(fg, bg)`; running
`java LMS.theme.DesignTokens` prints the core ratios and asserts they pass AA.

## Note on scope

This repository is a **console-based** Java application (no GUI/web layer today).
These tokens are defined so a future front-end can consume them without
introducing hardcoded colors. The runtime behaviors in REQ-CTUTTB-002 (an
Appearance-settings option, live theme switching, revert-on-switch) depend on a
UI layer that does not yet exist here — see the question raised on WO-01.
