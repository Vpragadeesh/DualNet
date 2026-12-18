# Theme Picker Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a Settings theme picker with Dark (default, unchanged), AMOLED Dark, and Light for the whole app.

**Architecture:** Three styles map new `dn_*` colour attributes to token sets — Dark reuses today's `@color/*` tokens, AMOLED Dark overrides the background family to black, Light uses a new light token set under `Material.Light`. Layouts/drawables reference `?attr/dn_*` instead of `@color/*`; code resolves attrs through the activity theme. The choice persists in `dualnet_settings` and applies via `setTheme()` before `setContentView`.

**Tech Stack:** Kotlin, plain `android.app.Activity` (no AppCompat), Android resources/styles, JUnit pure-JVM tests.

**Spec:** docs/superpowers/specs/2026-12-15-theme-design.md

## Global Constraints

- Plain `android.app.Activity` — no new dependencies (project rule).
- `minSdk 26`: `?attr/...` references in layouts and shape drawables are safe.
- Default is Dark; existing users see no change until they pick otherwise.
- No "System" mode — exactly Dark / AMOLED Dark / Light.
- The Settings card already holds SAVE LOCATION (`saveLocationRow`); THEME must not break it.
- Persist under the existing `DownloadFolder.PREFS` file (`dualnet_settings`), key `theme`.
- Download engine and `DownloadService` untouched.

## Review Focus

- A missed `@color/` ref renders the wrong palette on one surface (white-on-white or black-on-black) — pinned by the Task 3 zero-grep + Task 5 screenshots.
- `bg_card`/shape drawables still resolve the old dark grey under AMOLED — same Task 3/5 checks.
- Light theme with dark status-bar icons (invisible clock/icons) — Task 2 sets `windowLightStatusBar=true`; Task 5 screenshots confirm.
- Theme applied after `setContentView` or not persisted — Task 4 ordering; Task 5 force-stop/relaunch check.
- Tab icons (`#FFFFFF` vectors + `setColorFilter`) or verdict/pill drawables invisible on Light — Task 3 routes tints/colours through attrs; Task 5 screenshots all tabs.

---

### Task 1: ThemeMode enum

**Files:**
- Create: `app/src/main/java/dev/dualnet/ui/ThemeMode.kt`
- Test: `app/src/test/java/dev/dualnet/ui/ThemeModeTest.kt`

**Interfaces:**
- Consumes: nothing.
- Produces: `enum class ThemeMode(val stored: String, val label: String)` with `DARK("dark", "Dark")`, `AMOLED("amoled", "AMOLED Dark")`, `LIGHT("light", "Light")`; `fun ThemeMode.next(): ThemeMode` cycling DARK → AMOLED → LIGHT → DARK; `ThemeMode.fromStored(value: String?): ThemeMode` defaulting to `DARK`.

- [ ] **Step 1: Write the failing test**

```kotlin
package dev.dualnet.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {
    @Test fun defaultIsDark() = assertEquals(ThemeMode.DARK, ThemeMode.fromStored(null))
    @Test fun unknownFallsBackToDark() = assertEquals(ThemeMode.DARK, ThemeMode.fromStored("bogus"))
    @Test fun cycleOrderWraps() {
        assertEquals(ThemeMode.AMOLED, ThemeMode.DARK.next())
        assertEquals(ThemeMode.LIGHT, ThemeMode.AMOLED.next())
        assertEquals(ThemeMode.DARK, ThemeMode.LIGHT.next())
    }
    @Test fun storedRoundTrips() = ThemeMode.entries.forEach {
        assertEquals(it, ThemeMode.fromStored(it.stored))
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests "dev.dualnet.ui.ThemeModeTest"`
Expected: FAIL — unresolved `ThemeMode`.

- [ ] **Step 3: Implement `ThemeMode` in `app/src/main/java/dev/dualnet/ui/ThemeMode.kt`**

Enum only; `next()` via `entries[(ordinal + 1) % entries.size]`; companion `fromStored` via `entries.firstOrNull { it.stored == value } ?: DARK`. No Android imports (must stay pure JVM).

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests "dev.dualnet.ui.ThemeModeTest"`
Expected: PASS (4 tests).

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/dev/dualnet/ui/ThemeMode.kt app/src/test/java/dev/dualnet/ui/ThemeModeTest.kt
git commit -m "feat(theme): ThemeMode cycle Dark/AMOLED/Light"
```

### Task 2: Theme resources (attrs, palettes, styles)

**Files:**
- Create: `app/src/main/res/values/attrs.xml`
- Modify: `app/src/main/res/values/colors.xml`
- Modify: `app/src/main/res/values/themes.xml`

**Interfaces:**
- Consumes: `ThemeMode` (Task 1) only by name; no code yet.
- Produces: `R.attr.dn_<token>` (`format="color"`) for every token in `colors.xml` (27: `bg`, `bg_secondary`, `bg_tertiary`, `input_bg`, `track_bg`, `text_primary`, `text_secondary`, `text_tertiary`, `border`, `border_strong`, `wifi`, `wifi_bg`, `wifi_border`, `wifi_text`, `wifi_on_solid`, `cellular`, `cellular_bg`, `cellular_border`, `cellular_text`, `cellular_on_solid`, `accent`, `accent_on`, `danger_text`, `danger_bg`, `danger_border`, `neutral_text`, `neutral_bg`); styles `Theme.DualNet` (Dark, unchanged name/tokens), `Theme.DualNet.Amoled`, `Theme.DualNet.Light`; new colours `@color/<token>_light` (full set) and `@color/<token>_amoled` (differing tokens only).

- [ ] **Step 1: Add `attrs.xml`** — one `<attr name="dn_<token>" format="color"/>` per token listed above.

- [ ] **Step 2: Add palettes to `colors.xml`**
  - `*_light`: light surfaces (near-white bg, white cards, pale tracks), dark text (primary/secondary/tertiary all ≥ WCAG AA 4.5:1 on `bg_light`/`bg_secondary_light`), borders visible on white, darker teal/amber/danger variants readable on light backgrounds, `accent_on_light` readable on `accent_light`.
  - `*_amoled` (differing only): `bg`/`bg_secondary` = `#000000`, tertiary/input/track/neutral backgrounds near-black, semantic bgs (`wifi_bg`, `cellular_bg`, `danger_bg`, `neutral_bg`) near-black tints, borders dark greys still visible on black (e.g. `#262626` family). Text, solids, accent reuse dark tokens.

- [ ] **Step 3: Rework `themes.xml`**
  - `Theme.DualNet` (parent `android:Theme.Material.NoActionBar`, Dark): system attrs point at `dn_*` attrs (`android:windowBackground` → `?attr/dn_bg`, accent/text/status/nav likewise, `windowLightStatusBar=false`) plus every `dn_*` item → existing `@color/<token>`.
  - `Theme.DualNet.Amoled`: same parent and system-attr wiring; `dn_*` items → dark token except the `*_amoled` overrides from Step 2.
  - `Theme.DualNet.Light`: parent `android:Theme.Material.Light.NoActionBar`, `android:windowLightStatusBar=true`, `dn_*` items → `@color/<token>_light`. Keep `MicroLabel` style unchanged except its `textColor` → `?attr/dn_text_tertiary`.

- [ ] **Step 4: Verify resources build**

Run: `./gradlew :app:assembleDebug`
Expected: BUILD SUCCESSFUL (unused-attr/_light warnings, if any, are fine at this stage).

- [ ] **Step 5: Commit**

```bash
git add app/src/main/res/values/attrs.xml app/src/main/res/values/colors.xml app/src/main/res/values/themes.xml
git commit -m "feat(theme): dn_* attrs, AMOLED/Light palettes and styles"
```

### Task 3: Switch colour references to attrs (layout, drawables, code)

**Files:**
- Modify: `app/src/main/res/layout/activity_main.xml` (all `@color/<token>` → `?attr/dn_<token>`)
- Modify: `app/src/main/res/drawable/*.xml` shape drawables (same replacement; vector `ic_*` `#FFFFFF` fills stay — tinted in code)
- Modify: `app/src/main/java/dev/dualnet/MainActivity.kt` (`colorRes` → attr resolution, lines ~214-215, ~356-703 call sites, ~817 definition)
- Modify: `app/src/main/java/dev/dualnet/ui/CombineDiagramView.kt:35-40`

**Interfaces:**
- Consumes: `R.attr.dn_*` and the three styles (Task 2).
- Produces: `MainActivity.colorAttr(@AttrRes attr: Int): Int` and `CombineDiagramView.colorAttr(@AttrRes attr: Int): Int`, both resolving via `theme.obtainStyledAttributes(intArrayOf(attr))` with recycle; all existing `colorRes(R.color.x)` call sites become `colorAttr(R.attr.dn_x)`. Tab tinting (`showScreen`, ~lines 214-220) and `CombineDiagramView` paints consume these.

- [ ] **Step 1: Rewrite resource refs** — mechanically replace every `@color/<token>` with `?attr/dn_<token>` in `activity_main.xml` and `drawable/*.xml` shape files. Do not touch `values/`.

- [ ] **Step 2: Verify zero stragglers**

Run: `grep -rn "@color/" app/src/main/res/layout app/src/main/res/drawable`
Expected: no matches. (Review Focus: missed-ref check.)

- [ ] **Step 3: Convert code colour lookups**
  - `MainActivity`: replace `colorRes(id)` definition and every call site with `colorAttr(R.attr.dn_<token>)`; delete the `getColor` helper.
  - `CombineDiagramView`: replace the six `context.getColor(R.color.*)` fields (lines 35-40) with `colorAttr(R.attr.dn_*)` using the view's `context.theme`.
  - Leave `drawableRes` and all `setBackgroundResource` calls as-is (drawables now resolve `?attr` under the applied theme).

- [ ] **Step 4: Run tests + lint**

Run: `./gradlew :app:testDebugUnitTest :app:lintDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/res/layout/activity_main.xml app/src/main/res/drawable app/src/main/java/dev/dualnet/MainActivity.kt app/src/main/java/dev/dualnet/ui/CombineDiagramView.kt
git commit -m "refactor(theme): resolve colours via dn_* theme attrs"
```

### Task 4: Settings THEME row + apply/persist

**Files:**
- Modify: `app/src/main/res/layout/activity_main.xml` (Settings card, top: insert THEME row before `saveLocationRow` at ~line 735, followed by the existing 1dp divider pattern)
- Modify: `app/src/main/java/dev/dualnet/MainActivity.kt` (fields ~77-79 area, `onCreate` ~93-95, new `renderTheme()`/`cycleTheme()`, companion prefs key)

**Interfaces:**
- Consumes: `ThemeMode`/`next()`/`fromStored()`/`stored`/`label` (Task 1), attrs code path (Task 3).
- Produces: view ids `themeRow` (LinearLayout, clickable, `contentDescription="Choose theme"`) and `themeValue` (TextView, text `"<label> · tap to change"`); `MainActivity` applies `setTheme(when(mode) { DARK -> R.style.Theme_DualNet; AMOLED -> R.style.Theme_DualNet_Amoled; LIGHT -> R.style.Theme_DualNet_Light })` before `setContentView`; tap → save `theme`=next.stored to `DownloadFolder.PREFS`, `recreate()`.

- [ ] **Step 1: Add the THEME row to the layout** — clone the SAVE LOCATION row structure (`MicroLabel` "THEME" + value TextView `@+id/themeValue`, all `@color/` already `?attr/dn_*` per Task 3), insert above `saveLocationRow`, add the standard divider `View` after it.

- [ ] **Step 2: Wire `MainActivity`**
  - Read `ThemeMode.fromStored(prefs.getString("theme", null))` via `getSharedPreferences(DownloadFolder.PREFS, MODE_PRIVATE)`; `setTheme(...)` immediately after `super.onCreate(...)`, before `setContentView`.
  - Add `themeRow`/`themeValue` fields + `findViewById`; `renderTheme()` sets `themeValue.text = "${mode.label} · tap to change"`; call it during setup.
  - `themeRow.setOnClickListener` → compute `next()`, `edit().putString("theme", next.stored).apply()`, `recreate()`. Keep current mode in a `private var themeMode` so `renderTheme`/recreate stay consistent.

- [ ] **Step 3: Run tests + lint + build**

Run: `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleRelease`
Expected: BUILD SUCCESSFUL; existing 54 tests still pass.

- [ ] **Step 4: Commit**

```bash
git add app/src/main/res/layout/activity_main.xml app/src/main/java/dev/dualnet/MainActivity.kt
git commit -m "feat(theme): THEME row in Settings, persisted and applied on launch"
```

### Task 5: On-device verification (all themes, all tabs)

**Files:** none (fix-forward commits only if a defect is found).

**Interfaces:**
- Consumes: release APK from Task 4.
- Produces: evidence screenshots per theme; any defect fix re-enters the owning task above.

- [ ] **Step 1: Install and cycle**

```bash
export PATH=$PATH:~/Android/Sdk/platform-tools
adb -s 154e234e install -r app/build/outputs/apk/release/app-release.apk
adb -s 154e234e shell am start -n dev.dualnet/.MainActivity
```
On device: Settings → tap THEME through Dark → AMOLED Dark → Light → Dark, screenshotting each (Settings tab), plus Download and Networks tabs in Light and AMOLED.

- [ ] **Step 2: Check the Review Focus items visually** — no white-on-white/black-on-black; AMOLED card is black, not grey; Light status-bar icons dark; tab icons visible in all themes; input/pills/verdict readable; SAVE LOCATION row still shows `Download/DualNetSAF` and opens the picker.

- [ ] **Step 3: Persistence check** — set Light, `adb shell am force-stop dev.dualnet`, relaunch: still Light. Reset to Dark when done.

- [ ] **Step 4: If a defect is found, fix in the owning task's files, rerun Task 4 Step 3 + this task, commit the fix alone.**

Expected final state: `./gradlew :app:testDebugUnitTest :app:lintDebug` green; release APK installed; three-theme screenshots captured.
