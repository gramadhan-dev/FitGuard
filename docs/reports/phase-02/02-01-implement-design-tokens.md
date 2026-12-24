# Phase 02 · Prompt 02-01 — Implement design tokens report

**Prompt executed:** `prompts/phase-02-design-system-ux/01-implement-design-tokens.md`
**Date:** 2026-12-22
**Result:** PASS — `DESIGN_SYSTEM.md` §2–3 colour and type tokens are encoded
in the Material 3 theme (light canonical, dark tonal variants), every text
role pair passes WCAG AA by measurement, the large-text type scale is wired
via `FitGuardTheme(largeText = true)`, and numeric entry has a tabular-figures
style. Theme screenshots (light / dark / large-text) are attached below.

## What changed

| File | Change |
|---|---|
| `android/app/src/main/java/com/fitguard/app/ui/theme/Color.kt` | Kept the canonical §2 tokens exact; added Material 3 fixed roles (`primaryFixed*`, `secondaryFixed*`, `tertiaryFixed*`) and dark tonal variants; added `FitGuardDataColors` + dark semantic data colours (`FitGuardDarkDataColors`); corrected `FitGuardOnTertiary` to `#1F1500` (white on `#B7791F` measured 3.64:1, failing AA). |
| `android/app/src/main/java/com/fitguard/app/ui/theme/Theme.kt` | All Material 3 colour roles set for light and dark, including fixed roles and `surfaceTint` (no baseline purple defaults); `FitGuardLightColorScheme` / `FitGuardDarkColorScheme` exposed for tests; `LocalFitGuardDataColors` provided by the theme; `FitGuardTheme(darkTheme, largeText = false)` selects `FitGuardTypography` or `FitGuardLargeTextTypography`. |
| `android/app/src/main/java/com/fitguard/app/ui/theme/Type.kt` | Base scale Display 32 / Headline 24 / Title 20 / BodyLarge 18 / Body 16 / Label 14 with line height ≥ 1.4×; `FitGuardLargeTextTypography` (Body 20–22, Title 24, line height ≥ 1.4×); `TextStyle.tabularFigures()` sets `fontFeatureSettings = "tnum"` for numeric entry. Every M3 typography role mapped so no baseline sizes leak. |
| `android/app/src/test/java/com/fitguard/app/ui/theme/ThemeTokensTest.kt` | JUnit tests: canonical light token values, data colour values, AA contrast for all light/dark text pairs and fixed-role pairs, ≥ 3:1 data colours on surfaces, typography sizes/weights, line-height ratio ≥ 1.4×, and `tnum`. |
| `android/app/src/androidTest/java/com/fitguard/app/ui/theme/ThemeScreenshotTest.kt` | Instrumented renderer for the theme specimen in light, dark and large-text modes; writes PNG evidence to shared `Pictures/FitGuardEvidence/`. |
| `android/README.md` | Updated theme/large-text documentation and test commands. |
| `docs/reports/phase-02/evidence/02-01/` | Attached theme + app screenshots. |

No new dependencies. No collection, route, env-var or token name changed.

## Colour tokens and WCAG contrast measurements

Measured with the WCAG 2.x relative-luminance formula (sRGB linearisation,
`(L1 + 0.05) / (L2 + 0.05)`), also asserted in `ThemeTokensTest`.

### Canonical light tokens (`DESIGN_SYSTEM.md` §2 — exact values)

| Token | Value |
|---|---|
| `primary` / `glucose` | `#0B6E4F` |
| `onPrimary` | `#FFFFFF` |
| `secondary` / `water` | `#2B6CB0` |
| `tertiary` / `activity` | `#B7791F` |
| `error` | `#B3261E` |
| `background` | `#F7FAF8` |
| `surface` | `#FFFFFF` |
| `onSurface` | `#16211C` |
| `outline` | `#C7D2CC` |
| `medication` (semantic data) | `#6B4FA1` |

### Light theme text pairs (AA normal text ≥ 4.5:1)

| Foreground | Background | Ratio |
|---|---|---:|
| `onPrimary` `#FFFFFF` | `primary` `#0B6E4F` | 6.25 ✅ |
| `onPrimaryContainer` `#00382A` | `primaryContainer` `#D3F0E3` | 10.85 ✅ |
| `onSecondary` `#FFFFFF` | `secondary` `#2B6CB0` | 5.42 ✅ |
| `onSecondaryContainer` `#0A2E4E` | `secondaryContainer` `#D6E7F8` | 11.00 ✅ |
| `onTertiary` `#1F1500` | `tertiary` `#B7791F` | 4.95 ✅ |
| `onTertiaryContainer` `#3E2A00` | `tertiaryContainer` `#FBE2B7` | 10.85 ✅ |
| `onError` `#FFFFFF` | `error` `#B3261E` | 6.54 ✅ |
| `onErrorContainer` `#410E0B` | `errorContainer` `#F9DEDC` | 12.77 ✅ |
| `onBackground` `#16211C` | `background` `#F7FAF8` | 15.76 ✅ |
| `onSurface` `#16211C` | `surface` `#FFFFFF` | 16.56 ✅ |
| `onSurface` `#16211C` | `surfaceContainerHighest` `#DFE7E2` | 13.14 ✅ |
| `onSurface` `#16211C` | `background` `#F7FAF8` | 15.76 ✅ |
| `onSurfaceVariant` `#3F4A44` | `surface` `#FFFFFF` | 9.23 ✅ |
| `onSurfaceVariant` `#3F4A44` | `surfaceVariant` `#DDE5DF` | 7.19 ✅ |
| `inverseOnSurface` `#ECF1ED` | `inverseSurface` `#2B322E` | 11.49 ✅ |
| `primary` `#0B6E4F` | `surface` `#FFFFFF` | 6.25 ✅ |
| `secondary` `#2B6CB0` | `surface` `#FFFFFF` | 5.42 ✅ |
| `error` `#B3261E` | `surface` `#FFFFFF` | 6.54 ✅ |

**Minimum light text ratio: 4.95:1 — PASS.**

### Dark theme text pairs (AA normal text ≥ 4.5:1)

| Foreground | Background | Ratio |
|---|---|---:|
| `onPrimary` `#00382A` | `primary` `#6FD3AD` | 7.25 ✅ |
| `onPrimaryContainer` `#A6F2D3` | `primaryContainer` `#00513C` | 7.25 ✅ |
| `onSecondary` `#003258` | `secondary` `#9DC7F0` | 7.43 ✅ |
| `onSecondaryContainer` `#D3E4FF` | `secondaryContainer` `#124A78` | 7.17 ✅ |
| `onTertiary` `#402D00` | `tertiary` `#E5B96B` | 7.21 ✅ |
| `onTertiaryContainer` `#FFDEA8` | `tertiaryContainer` `#5C4200` | 7.28 ✅ |
| `onError` `#601410` | `error` `#F2B8B5` | 7.66 ✅ |
| `onErrorContainer` `#F9DEDC` | `errorContainer` `#8C1D18` | 7.17 ✅ |
| `onBackground` `#E3EAE5` | `background` `#0E1512` | 15.13 ✅ |
| `onSurface` `#E3EAE5` | `surface` `#16211C` | 13.53 ✅ |
| `onSurface` `#E3EAE5` | `surfaceContainerHighest` `#2B3631` | 10.25 ✅ |
| `onSurface` `#E3EAE5` | `background` `#0E1512` | 15.13 ✅ |
| `onSurfaceVariant` `#BFC9C3` | `surface` `#16211C` | 9.74 ✅ |
| `onSurfaceVariant` `#BFC9C3` | `surfaceVariant` `#3F4A44` | 5.43 ✅ |
| `inverseOnSurface` `#2B322E` | `inverseSurface` `#E3EAE5` | 10.74 ✅ |
| `primary` `#6FD3AD` | `surface` `#16211C` | 9.14 ✅ |
| `secondary` `#9DC7F0` | `surface` `#16211C` | 9.35 ✅ |
| `error` `#F2B8B5` | `surface` `#16211C` | 9.70 ✅ |

**Minimum dark text ratio: 5.43:1 — PASS.**

### Fixed roles (identical in light and dark; AA ≥ 4.5:1)

| Foreground | Background | Ratio |
|---|---|---:|
| `onPrimaryFixed` `#00382A` | `primaryFixed` `#A6F2D3` | 10.17 ✅ |
| `onPrimaryFixedVariant` `#00513C` | `primaryFixed` `#A6F2D3` | 7.25 ✅ |
| `onSecondaryFixed` `#003258` | `secondaryFixed` `#D3E4FF` | 10.21 ✅ |
| `onSecondaryFixedVariant` `#124A78` | `secondaryFixed` `#D3E4FF` | 7.17 ✅ |
| `onTertiaryFixed` `#402D00` | `tertiaryFixed` `#FFDEA8` | 10.21 ✅ |
| `onTertiaryFixedVariant` `#5C4200` | `tertiaryFixed` `#FFDEA8` | 7.28 ✅ |

### Semantic data colours (non-text / icon / ring — WCAG ≥ 3:1)

| Data colour | On light surface | On dark surface |
|---|---:|---:|
| Glucose `#0B6E4F` / `#6FD3AD` | 6.25 ✅ | 9.14 ✅ |
| Water `#2B6CB0` / `#9DC7F0` | 5.42 ✅ | 9.35 ✅ |
| Activity `#B7791F` / `#E5B96B` | 3.64 (≥ 3:1) ✅ | 9.05 ✅ |
| Medication `#6B4FA1` / `#B9A0E8` | 6.45 ✅ | 7.30 ✅ |

Usage note (measured, recorded so later screens do not misuse them):

- Light `tertiary` and `activity` `#B7791F` on `#FFFFFF` is **3.64:1** — it
  passes non-text (3:1) and large-text (3:1) contrast, but is **not** AA for
  normal-size text. The token value is pinned by `DESIGN_SYSTEM.md` §2, so
  normal attention copy uses `tertiaryContainer` `#FBE2B7` with
  `onTertiaryContainer` `#3E2A00` (10.85:1), `onSurface` (16.56:1), or an
  icon/mark in `tertiary` next to `onSurface` text. `Color.kt` carries this
  note at the token definition.
- Semantic data colours are always paired with label/icon; label text uses
  `onSurface` / `onSurfaceVariant`.
- Light `outline` `#C7D2CC` vs background is 1.48:1 (divider token as
  specified; not a text token). `inversePrimary` on `inverseSurface` is
  7.26:1 light / 5.11:1 dark.

## Typography verification

Base and large-text roles (sp, line height in parentheses):

| Role | Base | Large-text | Line height ratio |
|---|---|---|---|
| Display (all 3 roles) | 32 (45) | 40 (56) | 1.406 / 1.400 |
| Headline (all 3 roles) | 24 (34) | 30 (42) | 1.417 / 1.400 |
| Title (all 3 roles) | 20 (28) | 24 (34) | 1.400 / 1.417 |
| BodyLarge | 18 (26) | 22 (31) | 1.444 / 1.409 |
| Body (medium/small) | 16 (23) | 20 (28) | 1.438 / 1.400 |
| Label (all 3 roles) | 14 (20) | 17 (24) | 1.429 / 1.412 |

- Large-text mode satisfies §1.4 / §3 minimums: Body 20 ≥ 20, Title 24 ≥ 24.
- Every role keeps line height ≥ 1.4× (asserted in unit test).
- `TextStyle.tabularFigures()` copies the current style with
  `fontFeatureSettings = "tnum"`; used by numeric entry / value displays.

## Screenshots (attached)

| Evidence | What it shows |
|---|---|
| `docs/reports/phase-02/evidence/02-01/theme-light.png` | Theme specimen, light canonical scheme |
| `docs/reports/phase-02/evidence/02-01/theme-dark.png` | Theme specimen, dark tonal scheme |
| `docs/reports/phase-02/evidence/02-01/theme-large-text.png` | Theme specimen, light + large-text scale |
| `docs/reports/phase-02/evidence/02-01/app-light.png` | Real app Home screen in light mode (adb `screencap`) |
| `docs/reports/phase-02/evidence/02-01/app-dark.png` | Real app Home screen in dark mode after `cmd uimode night yes` |

The specimen screenshots were rendered by `ThemeScreenshotTest` on AVD
`fitguard_test` (API 37) and pulled with `adb pull`; inspected: no clipping
or clipped labels in any mode (data-colour labels use a 2×2 layout so the
large-text scale does not split words). App screenshots confirm the theme
propagates to Material 3 components (active nav primary/onPrimary, surfaces,
typography). No baseline purple defaults visible.

## Commands and results

| Check | Command | Result |
|---|---|---|
| Unit tests + debug build | `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain` (from `android/`) | **BUILD SUCCESSFUL** in 1m 43s; `ThemeTokensTest`: tests=9, failures=0, errors=0, skipped=0 |
| Instrumented theme screenshots | `.\gradlew.bat connectedDebugAndroidTest --no-daemon --console=plain` | **BUILD SUCCESSFUL** in 2m 39s; `ThemeScreenshotTest`: tests=3, failures=0, errors=0 |
| Fresh device re-run after final edit | `adb install -r app-debug.apk`; `adb install -r app-debug-androidTest.apk`; `adb shell am instrument -w -e class com.fitguard.app.ui.theme.ThemeScreenshotTest com.fitguard.app.test/androidx.test.runner.AndroidJUnitRunner` | `OK (3 tests)`, 30.6s; PNGs refreshed |
| App launch (light) | `adb shell am start -W -n com.fitguard.app/.MainActivity` | `Status: ok`, `LaunchState: COLD`, `topResumedActivity=com.fitguard.app/.MainActivity`; `adb logcat -d -s AndroidRuntime:E` empty |
| App launch (dark) | `adb shell cmd uimode night yes` then `screencap` | Dark scheme rendered; app resumed |

## Verify-before-done checklist

| Criterion | Status |
|---|---|
| Colour tokens defined exactly as §2 specified (light canonical) | ✅ canonical values unchanged and asserted in `ThemeTokensTest` |
| Text contrast ≥ WCAG AA verified by measurement, results listed | ✅ tables above; light min 4.95:1, dark min 5.43:1, fixed min 7.17:1; data colours ≥ 3:1 non-text |
| Type scale Body 16sp default, large-text Body ≥ 20sp, tabular figures | ✅ Base/Large typography + `tabularFigures()` tested; specimen screenshot in large mode |
| Theme screenshots (light/dark/large-text) attached | ✅ `docs/reports/phase-02/evidence/02-01/*.png` |
| No secrets introduced; no `*-old/` folder referenced or read | ✅ no credentials/keys added; no `*-old/` path read or referenced |
| Docs updated first if any name/contract changed | n/a — no collection/route/env-var/token name changed; `android/README.md` and this report updated |

## Security reminders (§9 subset relevant to this UI-only change)

- No API keys, tokens, service-account files or env values introduced; no new
  network, auth, storage or backend code.
- UI is static Compose tokens/preview only — no Firebase calls, no input
  handling, no password code, no debug flags changed.
- No new dependencies; release build flags untouched.
- No exposed files or secrets in the added evidence (theme sample text only).

## Notes for later prompts

- Components (02-02+) can consume semantic data colours via
  `LocalFitGuardDataColors.current` and numeric entry via
  `MaterialTheme.typography.<role>.tabularFigures()`.
- The large-text toggle UI/wiring across screens belongs to prompt 06-07;
  this prompt provides `FitGuardTheme(largeText = true)` and the tested scale.
- For light `tertiary` attention text at body size, use
  `onTertiaryContainer` on `tertiaryContainer` (or `onSurface` with an icon);
  `tertiary` alone is reserved for icons/marks/large text on light surfaces.
