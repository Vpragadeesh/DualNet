# Theme picker (Dark / AMOLED Dark / Light) — short design

## Intent
Let the user choose the app appearance from Settings: the existing **Dark**,
a pure-black **AMOLED Dark**, and **Light**. Today the app is dark-only:
`values/colors.xml` tokens, one `Theme.DualNet` style, plain `Activity`.

## Goals / non-goals
- Goals: three whole-app themes selectable in the Settings page; choice
  persists across restarts; default stays Dark so existing users see no
  change; all three tabs (Download, Networks, Settings) consistent.
- Non-goals: no "System" mode (user listed three explicit themes), no accent
  picker, no Material You/dynamic colour, no AppCompat, download engine and
  service untouched.

## Constraints
- Plain `android.app.Activity` — no new dependencies (project rule).
- `minSdk 26`: `?attr/...` references in layouts and shape drawables are safe.
- The Settings card already holds SAVE LOCATION; THEME must not break it.

## Approaches considered
- **A. Theme attributes (chosen).** Add `dn_*` colour attrs; three styles map
  them to token sets — Dark reuses today's `@color/*` tokens unchanged,
  AMOLED overrides the background family to near/pure black, Light maps to a
  new light token set under `Theme.Material.Light`. Layouts/drawables switch
  `@color/<token>` → `?attr/dn_<token>` (92 refs, mechanical). Handles all
  three themes exactly; no dependency. Cost: the rename pass.
- **B. `values-night` + forced uiMode.** Smallest diff, but resource
  qualifiers yield only two palettes; Dark vs AMOLED would need a resources
  wrapper hack. Rejected: it cannot cleanly serve both requested darks.
- **C. AppCompatDelegate.** Adds a dependency to a deliberately
  dependency-free app and still gives only two modes natively. Rejected.

## Design (A, concretely)
- `values/attrs.xml`: one `format="color"` attr per token in `colors.xml`
  (27 today): `dn_bg`, `dn_bg_secondary`, …, `dn_neutral_bg`.
- `values/themes.xml`: `Theme.DualNet` (Dark, parent
  `android:Theme.Material.NoActionBar`), `Theme.DualNet.Amoled` (same parent,
  black `dn_*` background family + borders readable on black, semantic tints
  near-black), `Theme.DualNet.Light` (parent
  `android:Theme.Material.Light.NoActionBar`, `windowLightStatusBar=true`,
  light tokens; text tokens meet WCAG AA on the light backgrounds).
  System attrs (`windowBackground`, status/nav bar colours) point at the
  `dn_*` attrs so they follow the style.
- New colour resources only where they differ: `*_light` full set;
  `*_amoled` just the bg/border/tint family (text/accent/solids reuse dark).
- `layout/activity_main.xml` + `res/drawable/*`: `@color/x` → `?attr/dn_x`
  everywhere (grep for `@color/` outside `values/` must return zero).
- Code colour lookups (`MainActivity.colorRes`, all
  `CombineDiagramView` colours) resolve attrs via
  `theme.obtainStyledAttributes(...)` instead of `resources.getColor`.
  Vector icons stay `#FFFFFF` + code tint; verify the tint resolves per theme.
- Settings UI: a THEME row at the top of the Settings card, same pattern as
  SAVE LOCATION — label `THEME`, value `Dark · tap to change`, ids
  `themeRow`/`themeValue`. Tap cycles Dark → AMOLED Dark → Light → Dark,
  stores `theme` (`dark|amoled|light`) in the existing `dualnet_settings`
  prefs, then `recreate()`.
- `MainActivity.onCreate`: read the pref and `setTheme(...)` **before**
  `setContentView`. Cycle logic lives in a tiny pure `ThemeMode` enum
  (default Dark, `next()`) so it is unit-testable on the JVM.

## Builder's calls
- Exact light/AMOLED hex values (within the contrast rules above).
- Attribute/helper shape for resolving colours in code, if it stays small.

## Verification
- `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleRelease`
  (new JVM tests: default is Dark, cycle order wraps).
- On the phone: screenshot Download/Networks/Settings in each of the three
  themes; check status-bar icon contrast, tab icons, cards, input, pills,
  verdict banner; confirm SAVE LOCATION row still works and the choice
  survives a force-stop/relaunch.
