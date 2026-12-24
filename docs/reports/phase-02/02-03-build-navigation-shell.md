# Phase 02 · Prompt 02-03 — Build the four-tab navigation shell report

**Prompt executed:** `prompts/phase-02-design-system-ux/03-build-navigation-shell.md`
**Date:** 2026-12-22
**Result:** PASS — Home / Log / Medication / Profile navigated by four bottom-nav
items, Log shows only five large single-purpose tiles, Profile gates the
prediction entry by diabetes status and hides secondary actions behind
progressive disclosure, and every screen has at most one primary action.
Unit, instrumented UI/accessibility, and screenshot runs are green.

## What changed

| File | Change |
|---|---|
| `android/app/src/main/java/com/fitguard/app/navigation/FitGuardDestination.kt` | Kept the four top-level routes; added typed log-entry routes (`GlucoseBpLogRoute`, `MealLogRoute`, `WaterLogRoute`, `ActivityLogRoute`, `MedicationDoseLogRoute`), `AddMedicationRoute`, `PredictionRoute`, `ProfileSection` + `ProfileSectionRoute(section)`. |
| `.../model/DiabetesStatus.kt` | `TYPE_1("type1")`, `TYPE_2("type2")`, `NONE("none")`, `UNKNOWN("unknown")`; `fromStoredValue` falls back to `UNKNOWN`; `showsPredictionEntry` is true only for `NONE` (PRD §6.5). |
| `.../ui/FitGuardApp.kt` | Bottom bar + `NavHost` for all destinations; hierarchy-aware selected tab; each Log tile opens its single-purpose screen; Profile prediction/section routes wired; 200ms fade transitions; tab taps/back return to tab roots; bottom bar stays visible on sub-screens. |
| `.../ui/screens/HomeScreen.kt` | Greeting, summary heading, honest empty-state card, one `PrimaryButton` (`Catat sekarang`) that switches to Log. |
| `.../ui/screens/LogScreen.kt` | `LogTile` enum and exactly five large cards (icon + title + helper text + chevron); no primary button; each card opens one destination. |
| `.../ui/screens/MedicationScreen.kt` | Honest empty schedule card and one `PrimaryButton` (`Tambah obat`) opening `AddMedicationRoute`. |
| `.../ui/screens/ProfileScreen.kt` | Gated prediction entry card; account/goals/accessibility rows; export/privacy/sign-out rows behind `Show more`/`Show less` (`animateContentSize`, rotating chevron, `stateDescription`); sign-out confirmation dialog; test tags on rows/dialog actions. |
| `.../ui/screens/ScreenScaffold.kt` | Shared screen header with 48dp labelled back button; single-purpose placeholder screens for the five log entries, add-medication, prediction (always with screening disclaimer) and profile sections. Replaced the phase-01 `PlaceholderScreen.kt`. |
| `.../ui/screens/ScreenPreviews.kt` | `@NormalComponentPreview` / `@LargeTextComponentPreview` previews for Home, Log, Medication and Profile (light + dark per annotation). |
| `android/app/src/main/res/drawable/ic_*.xml` | 14 Material Symbols Outlined 24dp vector drawables (nav, log tiles, profile rows); `ic_launcher_foreground.xml` untouched. No extended-icons dependency added. |
| `android/app/src/main/res/values/strings.xml`, `values-en/strings.xml` | Navigation, tile, placeholder, gating and disclosure copy in Indonesian (default) and English; 94 keys in each, parity verified. |
| `android/app/src/test/java/.../model/DiabetesStatusTest.kt` | Unit tests for value mapping, unknown fallback, unique stored values and prediction gating. |
| `android/app/src/androidTest/java/.../ui/NavigationShellTest.kt` | 8 UI tests: four nav items/order/lower-half placement, tab switching/selection, five tiles → five sub-screens, Home/Medication primary actions + tab/back root return, system back, prediction gating, progressive disclosure + sign-out dialog, primary-action counts. |
| `android/app/src/androidTest/java/.../ui/NavigationShellAccessibilityTest.kt` | 3 accessibility tests: large-text horizontal bounds on every tab/state, screen-reader/visual order on every tab, bottom-nav reachability on sub-screens. |
| `android/app/src/androidTest/java/.../ui/ScreenScreenshotTest.kt` | 2 tests capturing 12 light-theme PNGs (all four tabs × normal/large text plus placeholder, gated, expanded, prediction states). |
| `android/README.md` | Documented the shell, routes, gating, disclosure, previews, tests and evidence. |
| `docs/reports/phase-02/evidence/02-03/` | 12 PNG evidence files. |

No new dependencies; no Firebase, network, backend, storage or credential code
was touched.

## Navigation shell

| Screen | Destination | Content | Primary actions |
|---|---|---|---|
| Home | `HomeRoute` | Greeting, summary heading, empty-state card (real StatCards/medication/insight arrive in 04-03) | 1 (`Catat sekarang` → Log tab) |
| Log | `LogRoute` | Five large tiles only: Glucose/BP, Meal, Water, Activity, Medication dose | 0 |
| Log entries | `GlucoseBpLogRoute`, `MealLogRoute`, `WaterLogRoute`, `ActivityLogRoute`, `MedicationDoseLogRoute` | Single-purpose placeholder + labelled back; forms in 04-04/04-06 | 0 |
| Medication | `MedicationRoute` | Empty schedule card (timeline/adherence in 04-05) | 1 (`Tambah obat` → add screen) |
| Add medication | `AddMedicationRoute` | Single-purpose placeholder + labelled back | 0 |
| Profile | `ProfileRoute` | Prediction entry when eligible; account/goals/accessibility card; export/privacy/sign-out hidden behind disclosure | 1 only when prediction entry is shown |
| Prediction | `PredictionRoute` | Single-purpose placeholder + screening disclaimer + labelled back | 0 |
| Profile sections | `ProfileSectionRoute(section)` | Single-purpose placeholder + labelled back | 0 |

- Bottom bar stays visible on all sub-screens; selection follows hierarchy
  (log entries keep Log selected, add-medication keeps Medication selected,
  prediction/profile sections keep Profile selected).
- Tapping the selected tab from a sub-screen returns to that tab's root;
  the header back button and system back pop one destination.
- All UI copy comes from `strings.xml` via `stringResource`; no hardcoded
  user-facing strings in shipped screens.

## Prediction gating (PRD §6.5)

| Profile `diabetesStatus` | `DiabetesStatus` | Profile prediction entry |
|---|---|---|
| `type1` | `TYPE_1` | Hidden |
| `type2` | `TYPE_2` | Hidden |
| `none` | `NONE` | Shown (`Start prediction` primary action) |
| `unknown` / missing / unrecognised | `UNKNOWN` (fallback and `FitGuardApp` default) | Hidden |

`PredictionRoute` itself always renders the screening disclaimer copy, and
`ProfileScreen` only exposes the entry when `showsPredictionEntry` is true.

## DESIGN_SYSTEM §8 accessibility checklist verification

| Checklist item | Evidence |
|---|---|
| Large-text mode fits without clipping | `NavigationShellAccessibilityTest.largeText_allTabsStayWithinScreenWidth` checks every unmerged semantics node on Home/Log/Medication/Profile (including expanded profile) stays within root horizontal bounds; `ScreenScreenshotTest.largeTextScreenScreenshots` inspected: Log wraps titles/helpers, nav labels fit, Profile rows wrap. |
| Screen-reader labels on all icon buttons | Back `IconButton` has `cd_navigate_back`; bottom-nav items expose text labels; tiles/rows merge text and icons are decorative (`null`) so they are not double-announced; disclosure has text + `stateDescription` (`More settings shown/hidden`). |
| Focus order logical | `NavigationShellAccessibilityTest.screenReaderOrder_followsVisualOrderOnEveryTab` asserts top-to-bottom bounds on Home, Log tiles, Medication and Profile (entry → account → goals → accessibility → disclosure), plus left-to-right bottom-nav order; composition order matches. |
| Contrast AA | Screens use only shared `MaterialTheme.colorScheme` roles and existing tokens verified by `ThemeTokensTest` (light canonical min AA pass from 02-01); no new colours introduced. |
| Targets ≥48dp | Nav items asserted ≥48dp both axes; tiles min height 88dp (asserted ≥80dp) and full-width; back button 48dp; Profile rows ≥48–56dp; `PrimaryButton` ≥56dp; sign-out dialog buttons ≥48dp. |
| Colour never sole signal | Tiles pair icon + title + helper text + chevron; nav pairs icon + label; prediction card has text plus icon; disclosure has label + chevron rotation. |
| Works one-handed | Nav items stay in lower half on tabs and sub-screens (tested); primary actions full-width in lower content; back button top-left is reachable and duplicated by system back; no horizontal-only gestures. |

## Evidence (`docs/reports/phase-02/evidence/02-03/`)

Light canonical screenshots rendered on `fitguard_test` (API 37) on
`emulator-5554`; dark previews are defined in `ScreenPreviews.kt` and the
dark theme roles remain covered by `ThemeTokensTest` and the 02-01 screenshots.

| State | Normal | Large text |
|---|---|---|
| Home | `screen-home-normal.png` | `screen-home-large-text.png` |
| Log (five tiles) | `screen-log-normal.png` | `screen-log-large-text.png` |
| Medication | `screen-medication-normal.png` | `screen-medication-large-text.png` |
| Profile (prediction shown) | `screen-profile-normal.png` | `screen-profile-large-text.png` |
| Log entry placeholder | `screen-log-entry-glucose-normal.png` | — |
| Prediction placeholder + disclaimer | `screen-prediction-normal.png` | — |
| Profile expanded (show more) | `screen-profile-expanded-normal.png` | — |
| Profile gated (diagnosed → entry hidden) | `screen-profile-gated-normal.png` | — |

Visually inspected all 12 PNGs: no clipped copy, wrapped tile/row text,
disclaimer visible, bottom bar reachable, and the gated profile omits the
prediction card.

## Commands and results

| Check | Command | Result |
|---|---|---|
| Unit + debug APK + connected UI/screenshot tests (final, settled state) | `.\\gradlew.bat testDebugUnitTest assembleDebug connectedDebugAndroidTest --no-daemon --console=plain` from `android/` | **BUILD SUCCESSFUL in 17m 37s** (cold emulator boot); unit tests 16/0/0/0; connected tests 27/0/0/0; exit code 0. |
| First full green run (same production code) | Same command | **BUILD SUCCESSFUL in 7m 12s**; unit 16/0/0/0; connected 27/0/0/0. |
| Unit XML detail | `android/app/build/test-results/testDebugUnitTest/TEST-*.xml` | `DiabetesStatusTest` 4, `CoreComponentsLogicTest` 3, `ThemeTokensTest` 9; failures 0, errors 0. |
| Instrumented XML detail | `android/app/build/outputs/androidTest-results/connected/debug/TEST-fitguard_test(AVD) - 17.xml` | total tests=27, failures=0, errors=0, skipped=0: `NavigationShellTest` 8, `NavigationShellAccessibilityTest` 3, `ScreenScreenshotTest` 2, `CoreComponentsAccessibilityTest` 9, `ComponentScreenshotTest` 2, `ThemeScreenshotTest` 3. |
| Exit code | `android/app/build/outputs/androidTest-results/connected/debug/test-result-exit-code.txt` | `0`. |
| Static checks | `rg` scans of changed files | no lines >120 chars, no hardcoded `Text("…")` copy in screens/components, no `*-old` references, no secret keywords, no TODO/FIXME; `values`/`values-en` string count parity (94 each). |

Note: an intermediate rerun (after removing two unused test imports) failed
once in the pre-existing `ComponentScreenshotTest.normalTextComponentScreenshots`
with `Failed waiting for PixelCopy!` (a transient emulator capture failure,
unrelated to app code). After rebooting the emulator, the final full run above
passed every test with exit code 0; the 12 evidence PNGs were re-pulled from
that final run.

## Verify-before-done checklist

| Criterion | Status |
|---|---|
| Log tab = five large tiles only; each opens a single-purpose screen | ✅ `LogScreen.kt` + `NavigationShellTest.logTab_showsExactlyFiveLargeTiles_andEachOpensSinglePurposeScreen`; forms intentionally left to phase 04 as stated in prompt |
| Prediction entry appears only per PRD gating | ✅ `DiabetesStatusTest` (unit) + `NavigationShellTest.predictionEntry_isShownOnlyWhenNotDiagnosed` + `screen-profile-gated-normal.png` vs `screen-profile-normal.png` |
| Navigation reachable one-handed | ✅ bottom bar lower-half + visible on sub-screens (`NavigationShellAccessibilityTest.oneHanded_bottomNavStaysReachableOnSubScreens`, nav-order test) |
| Screen-reader order logical | ✅ `screenReaderOrder_followsVisualOrderOnEveryTab`; labels/semantics evidence above |
| No screen has >1 primary button | ✅ `everyTopLevelTab_hasAtMostOnePrimaryAction`, gating test, tile test (0 on Log/sub-screens), visual inspection |
| No secrets introduced; no `*-old/` referenced | ✅ no keys/tokens/env changes; static scans clean |
| Docs updated if names/contracts changed | ✅ no Firestore/API/env contract changed; `android/README.md` updated for new app-internal routes and files |

## Notes for later prompts

- 04-01: pass the real Firebase Auth sign-out callback into `FitGuardApp` →
  `ProfileScreen(onSignOut = ...)`; the confirmation dialog is already built.
- 04-02: replace the `FitGuardApp` default `DiabetesStatus.UNKNOWN` with the
  loaded profile value; gating stays in `DiabetesStatus.showsPredictionEntry`.
- 04-03 / 04-05: replace Home's and Medication's honest empty-state cards with
  live StatCards, next medication, InsightCard, timeline and adherence strip.
- 04-04 / 04-06: replace each `SinglePurposePlaceholderScreen` call for the
  five log destinations with the real form screen; routes are already wired.
- 05-06: build the prediction form into `PredictionRoute` and keep the
  screening disclaimer visible with/around results; also guard the prediction
  flow itself when `showsPredictionEntry` is false (defence in depth beyond
  hiding the entry).
- 06-07: Large text and language already flow through `FitGuardTheme` and
  `strings.xml`; no per-screen duplication needed.
