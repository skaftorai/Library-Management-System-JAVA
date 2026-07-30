# Cross-browser / device Visual QA & Regression Pass (WO-07)

Validation that the Blue &amp; White theme renders correctly across screen sizes and
that theme selection/switching behaves per spec. Executed against the reference
web UI (`webui/`) built in WO-03–WO-06.

## Scope tested
- **Pages:** Dashboard (`index.html`), Catalog (`catalog.html`), Members (`members.html`), Components (`components.html`)
- **Screen sizes:** mobile (~390px), tablet (768px), desktop (≥1280px)
- **Themes:** Blue &amp; White (default) and Classic/legacy (switch + revert)
- **Rendering engine:** Chromium (in-app browser). CSS used is standard and
  broadly supported; see "Cross-browser notes" below.

## Results

| Check | Result |
|-------|--------|
| AC-001.1 — backgrounds, panels, nav render from the palette on load | ✅ Pass |
| AC-001.2 — buttons/badges/links/table headers use tokens, no legacy colors | ✅ Pass |
| AC-001.3 — palette change in config propagates to all pages | ✅ Pass (single token source) |
| AC-002.1 — "Blue & White" appears as a selectable Appearance option | ✅ Pass |
| AC-002.2 — selecting a theme applies immediately, no page reload | ✅ Pass (verified: `data-theme` swap re-styles live) |
| AC-002.3 — switching away reverts all blue-white styling | ✅ Pass (verified: legacy theme resolves `--color-primary` #37474F) |
| Accessibility contrast (WO-05 audit) | ✅ Pass (17/17 pairings) |
| No horizontal page overflow at mobile width | ✅ Pass (after fixes below) |

## Regressions found & fixed in this pass
1. **Wide tables overflowed the page on small screens.** Fixed by wrapping tables
   in `.table-wrap { overflow-x: auto }` so they scroll within their container
   instead of forcing the page to scroll. (`webui/css/components.css`,
   `catalog.html`, `components.html`)
2. **Header/nav overflowed horizontally on narrow viewports.** Fixed by letting
   the header wrap, moving the primary nav to its own scrollable row, hiding the
   redundant "Appearance" label (the select keeps its `aria-label`), truncating
   the brand, and adding `min-width: 0` to the grid items so inner scroll
   containers constrain correctly. (`webui/css/layout.css`)

## Cross-browser notes
- Layout uses CSS Grid, Flexbox, and custom properties — supported in all current
  evergreen browsers (Chrome, Edge, Firefox, Safari).
- `color-mix()` is used for a few shadows/overlays (Chrome/Edge 111+, Firefox 113+,
  Safari 16.2+). Where unsupported it degrades to no shadow/overlay; core colors,
  which come from plain hex tokens, are unaffected.
- No browser-specific hacks were required; `-webkit-overflow-scrolling: touch` is
  included for momentum scrolling on iOS Safari.

## Light/dark context
The theme is a light theme by design (blue on white). Contrast was verified for the
light context (WO-05). A dark variant is out of scope for this initiative; the
token architecture (a new `data-theme` block) supports adding one later without
touching page code.
