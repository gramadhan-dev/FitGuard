# Phase 02 · Prompt 02-02 — Build the 8 core components report

**Prompt executed:** `prompts/phase-02-design-system-ux/02-build-core-components.md`
**Date:** 2026-12-22
**Result:** PASS — the eight `DESIGN_SYSTEM.md` §4 components are implemented
in `ui/components/`, previewed in normal and large-text modes, and covered by
a green unit + instrumented accessibility/screenshot run. All text is passed
in from `strings.xml` (no hardcoded UI copy in shipped composables), no new
dependencies were added, and no contract/collection/route/env var changed.

## What changed

| File | Change |
|---|---|
| `android/app/src/main/java/com/fitguard/app/ui/components/ComponentDefaults.kt` | Shared 16dp card shape, 48dp touch target, 56dp primary-button height, 200ms motion constant. |
| `.../components/PrimaryButton.kt` | Full-width primary action, ≥ 56dp, optional leading icon, Material 3 ripple/state feedback. |
| `.../components/QuickAddRow.kt` | `QuickAddOption` chips in a wrapping `FlowRow`; 48dp min height, icon + label. |
| `.../components/StatCard.kt` | Label, large tabular value, unit, trend arrow with spoken direction, plain-language caption. |
| `.../components/GoalRing.kt` | Canvas progress ring (200ms animation), percent text, label, progress semantics + spoken percentage. |
| `.../components/MedicationRow.kt` | Name, next dose time, Taken / Snooze / Missed actions with icons + labels (wrap in large text). |
| `.../components/InsightCard.kt` | Plain-language insight + "Details" disclosure (200ms content/chevron animation, state description). |
| `.../components/InfoBanner.kt` | `INFO` / `ATTENTION` calm notice with icon, text, live-region, labelled dismiss button. |
| `.../components/LabeledField.kt` | Label above field, unit suffix, inline error text + error semantics, numeric keyboard + tabular figures, ≥ 56dp field. |
| `.../components/ComponentPreviews.kt` | 16 preview functions (8 components × normal / large-text) with light + dark `@Preview` variants (32 preview configurations), all copy from string resources. |
| `android/app/src/main/res/values/strings.xml`, `values-en/strings.xml` | Component defaults (Taken/Snooze/Missed, trend labels, Details, dismiss, goal spoken text) and preview-only sample copy in id + en. |
| `android/app/src/test/java/.../ui/components/CoreComponentsLogicTest.kt` | Unit tests for progress clamping, percentage rounding/over-target, and motion range 150–250ms. |
| `android/app/src/androidTest/java/.../ui/components/CoreComponentsAccessibilityTest.kt` | 9 UI tests: touch targets, click callbacks, semantics/trend/goal disclosure/error, live region, large-text width fit. |
| `android/app/src/androidTest/java/.../ui/components/ComponentScreenshotTest.kt` | Captures every component in normal and large-text modes, asserts bounds are not clipped, writes PNGs to shared Pictures storage. |
| `android/README.md` | Documents components, previews, tests, and evidence. |
| `docs/reports/phase-02/evidence/02-02/` | 16 component screenshots (8 normal + 8 large-text). |

No new dependencies; no Firebase/network/backend/storage code touched.

## Components and accessibility behaviour

| Component | API highlights | ≥48dp target | Non-colour signal | Screen-reader semantics | Motion |
|---|---|---|---|---|---|
| `PrimaryButton` | `text`, `onClick`, `enabled`, optional `icon` / `iconContentDescription` | 56dp min height, full width | icon + text label | button role + visible text; optional icon description | Material 3 ripple/state layer |
| `QuickAddRow` | `options: List<QuickAddOption(label, icon, onClick)>` | 48dp min height, wraps via `FlowRow` | icon + text on each chip | chip text + click action; decorative icon null | Material 3 ripple/state layer |
| `StatCard` | `label`, `value`, `unit?`, `caption`, `trend: UP/DOWN/FLAT`, `trendDescription?`, `accentColor` | non-interactive card | arrow shape + caption + label (never colour alone) | merged card text + trend `contentDescription` (`stat_trend_*`) | none (static data; value uses tabular figures) |
| `GoalRing` | `label`, `progress` (0..1+), `color`, `ringSize` | non-interactive | percent text + label + ring shape | `contentDescription` `"<label>: <n>%"` + `ProgressBarRangeInfo` 0..1 | `animateFloatAsState` tween 200ms |
| `MedicationRow` | `name`, `nextDoseTime`, `onTaken/onSnooze/onMissed`, optional label res overrides | 48dp min per action; wraps in large text | each action has icon (check/bell/close) + visible label | buttons expose labels; decorative icons null | Material 3 ripple/state layer |
| `InsightCard` | `insight`, `details`, `title?`, `initiallyExpanded` | 48dp disclosure button | visible "Details" label + rotating chevron | button text + `stateDescription` (shown/hidden) | `animateContentSize` + chevron rotate 200ms |
| `InfoBanner` | `text`, `onDismiss`, `tone: INFO/ATTENTION`, dismiss description res | 48dp dismiss `IconButton` | tone uses info/warning icon + text; never error red | `liveRegion = Polite`; dismiss has `contentDescription` (`cd_dismiss`); icon decorative | Material 3 ripple/state layer |
| `LabeledField` | `label`, `value`, `onValueChange`, `unit?`, `errorText?`, `placeholder?`, `numeric`, `imeAction`, `keyboardType` | 56dp min field height | inline error text + error state; label visible | field `contentDescription` `"<label>, <unit>"`, error announced via `SemanticsProperties.Error` | `animateContentSize` tween 200ms |

Shared motion rule: explicit transitions use `FitGuardMotionDurationMs = 200`
(inside the documented 150–250ms band) via Compose animation APIs that honour
the system motion-duration scale; no component uses gesture-only actions.

### Contrast (WCAG AA from shared theme tokens)

Components consume only `MaterialTheme.colorScheme` roles and
`LocalFitGuardDataColors` verified by `ThemeTokensTest` (prompt 02-01):

- `onPrimary`/`primary` 6.25:1; `onPrimaryContainer`/`primaryContainer` 10.85:1
- `onSecondaryContainer`/`secondaryContainer` 11.00:1; `onTertiaryContainer`/`tertiaryContainer` 10.85:1
- `onSurface`/`surface` 16.56:1; `onSurfaceVariant`/`surface` 9.23:1; `onBackground`/`background` 15.76:1
- `error`/`surface` 6.54:1 (inline error text); `primary`/`surface` 6.25:1 (Details button / outlined text)
- Non-text data/ring colours on surface ≥ 3:1 (water 5.42:1, activity 3.64:1 light / 9.05:1 dark, glucose 6.25:1; dark all ≥ 7.3:1); ring track uses the outline token and the percent label carries the value.

## Previews (normal + large text)

`ComponentPreviews.kt` defines two preview configurations per component:

- `@NormalComponentPreview`: `Normal` and `Normal (dark)` (360×640dp)
- `@LargeTextComponentPreview`: `Large text` and `Large text (dark)` (360×800dp)

Each preview wraps `FitGuardTheme(largeText = ...)` and renders the component
on `background` with 20dp margins. Preview copy comes from `values/strings.xml`
and `values-en/strings.xml`; no hardcoded UI text appears in composables.

### Screenshot evidence (`docs/reports/phase-02/evidence/02-02/`)

Rendered by `ComponentScreenshotTest` on `fitguard_test` (API 37) in light
canonical mode and pulled with `adb pull`; each capture also passes a
programmatic bounds check against the padded root so clipping fails the test.
Inspected visually: no clipped text, no colour-only signals. Dark `@Preview`
configurations are defined for every component (IDE rendering); the on-device
screenshot evidence is light canonical only, while dark-theme token roles and
contrast are verified by `ThemeTokensTest` and the 02-01 theme screenshots.

| Component | Normal | Large text |
|---|---|---|
| PrimaryButton | `component-primary-button-normal.png` | `component-primary-button-large-text.png` |
| QuickAddRow | `component-quick-add-row-normal.png` | `component-quick-add-row-large-text.png` |
| StatCard | `component-stat-card-normal.png` | `component-stat-card-large-text.png` |
| GoalRing | `component-goal-ring-normal.png` | `component-goal-ring-large-text.png` |
| MedicationRow | `component-medication-row-normal.png` | `component-medication-row-large-text.png` |
| InsightCard | `component-insight-card-normal.png` | `component-insight-card-large-text.png` |
| InfoBanner | `component-info-banner-normal.png` | `component-info-banner-large-text.png` |
| LabeledField | `component-labeled-field-normal.png` | `component-labeled-field-large-text.png` |

## DESIGN_SYSTEM §8 accessibility checklist verification

| Checklist item | Evidence |
|---|---|
| Large-text mode still fits without clipping | `CoreComponentsAccessibilityTest.largeTextComponentsStayWithinScreenWidth` (all 8 components inside screen width after scroll); `ComponentScreenshotTest` bounds assertions for every component in normal + large text; visual inspection of all 16 PNGs (FlowRow wraps QuickAdd/Medication actions, InsightCard/details and LabeledField error wrap). |
| Screen-reader labels on all icon buttons | InfoBanner dismiss is the only standalone icon button → `contentDescription = stringResource(R.string.cd_dismiss)`, asserted in `infoBanner_hasLiveRegionAndLabelledDismissTarget`. StatCard trend arrow has default localized `contentDescription` asserted in `statCard_announcesTrendAndShowsValueAndCaption`. GoalRing has description + progress semantics asserted. Decorative icons paired with visible text use `null` (standard accessibility practice to avoid duplicate announcements). |
| Focus order logical | Components use natural layout order (top-to-bottom text → disclosure/actions; banner text → dismiss). No custom traversal groups or `clearAndSetSemantics` reordering (GoalRing clears only its internal duplicate text in favour of one combined node). |
| Contrast AA | Shared token pairs measured in `ThemeTokensTest` (light min 4.95:1, dark min 5.43:1) and used by the components; component tokens listed above. |
| Targets ≥48dp | Explicit min sizes (`48dp` buttons/chips/disclosure/dismiss, `56dp` PrimaryButton/LabeledField); asserted via `assertHeightIsAtLeast`/`assertWidthIsAtLeast` in `CoreComponentsAccessibilityTest` for every interactive target. |
| Colour never sole signal | Icons + labels on all actions/chips; GoalRing shows % text + label; StatCard arrow shape + spoken description + caption; InfoBanner has icon + text + never error red; LabeledField shows inline error text + error semantics. |
| Works one-handed | No gesture-only actions; full-width primary and large targets; actions stay in wrapping rows (FlowRow) rather than horizontal scroll off-screen. |

## Commands and results

| Check | Command | Result |
|---|---|---|
| Unit tests + debug APK + connected UI/screenshot tests | `.\\gradlew.bat testDebugUnitTest assembleDebug connectedDebugAndroidTest --no-daemon --console=plain` from `android/` | **BUILD SUCCESSFUL in 4m 17s**; `ThemeTokensTest` tests=9 failures=0; `CoreComponentsLogicTest` tests=3 failures=0; connected tests=14 failures=0 errors=0 (ThemeScreenshotTest 3 + CoreComponentsAccessibilityTest 9 + ComponentScreenshotTest 2). |
| Evidence pulled | `adb pull /sdcard/Pictures/FitGuardEvidence/. docs/reports/phase-02/evidence/02-02/` | 16 component PNGs present (theme PNGs kept in 02-01 evidence). |
| Unit XML detail | `app/build/test-results/testDebugUnitTest/TEST-*.xml` | `ThemeTokensTest`: 9/0/0/0; `CoreComponentsLogicTest`: 3/0/0/0 |
| Instrumented XML detail | `app/build/outputs/androidTest-results/connected/debug/TEST-fitguard_test(AVD) - 17.xml` | tests=14, failures=0, errors=0, skipped=0 |

## Verify-before-done checklist

| Criterion | Status |
|---|---|
| 8 components implemented as reusable Compose components | ✅ `PrimaryButton`, `QuickAddRow`, `StatCard`, `GoalRing`, `MedicationRow`, `InsightCard`, `InfoBanner`, `LabeledField` in `ui/components/` |
| ≥48dp targets, icon+label (never colour alone), 150–250ms motion, contentDescription for screen readers | ✅ table above; asserted in `CoreComponentsAccessibilityTest` + `CoreComponentsLogicTest`; explicit animated components use 200ms tweens and Material 3 feedback |
| Preview each component in normal and large-text modes | ✅ `ComponentPreviews.kt` (16 preview functions, light + dark variants = 32 preview configurations) and 16 rendered PNGs |
| Component previews pass DESIGN_SYSTEM §8 accessibility checklist | ✅ checklist table above; 14 instrumented tests green including large-text bounds; screenshots inspected |
| No secrets introduced; no `*-old/` folder referenced or read | ✅ no keys/env/credentials changed; no `*-old/` references in new files |
| Docs updated first if any name/contract changed | n/a — no collection, field, route, env var or token name changed; `android/README.md` and this report updated |

## Security reminders (SECURITY.md)

- No API keys, tokens, service-account files or `.env` values added.
- No Firebase, auth, network, password or debug-flag changes; components are
  stateless/token-driven UI.
- No new dependencies; existing catalog untouched.
- All user-facing copy is in `strings.xml` (id default + en); previews also
  use string resources.
- No exposed files in added evidence (static component samples only).

## Notes for later prompts

- Use `LocalFitGuardDataColors.current` for semantic colours
  (`glucose`, `water`, `activity`, `medication`) and pass them to
  `StatCard(accentColor = ...)` / `GoalRing(color = ...)`.
- `LabeledField(numeric = true)` selects `KeyboardType.Number` and applies
  `tabularFigures()`; pass `keyboardType = KeyboardType.Decimal` for decimal
  inputs.
- Large-text mode is activated once at the app/theme level via
  `FitGuardTheme(largeText = true)`; do not scale components separately.
- `MedicationRow` action labels default to the localized Taken / Snooze /
  Missed resources and can be overridden via `@StringRes` parameters.
- `InfoBannerTone.ATTENTION` uses the amber tertiary container (never error
  red) and includes the required screening-disclaimer copy in the preview.
