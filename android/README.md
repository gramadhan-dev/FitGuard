# android/ — FitGuard Android app

Kotlin + Jetpack Compose + Material 3, MVVM (ViewModel + StateFlow), single
activity. Scaffolded by `prompts/phase-01-foundation/04-android-project-scaffold.md`.

- Stack and rules: `AGENTS.md`, `CODE_STYLE.md`, `DESIGN_SYSTEM.md`
- No secret env vars. Firebase client config is public by design (guarded by
  Security Rules + App Check).
- `google-services.json` is a local-only file (gitignored, never committed).

## Toolchain (verified 2026-12-21)

| Piece | Version | Notes |
|---|---|---|
| Gradle wrapper | 9.6.0 | `gradlew` / `gradlew.bat` committed |
| Android Gradle Plugin | 9.5.3 | built-in Kotlin (no `kotlin-android` plugin) |
| Kotlin (KGP + Compose + Serialization plugins) | 2.4.0 | `org.jetbrains.kotlin.plugin.compose`, `...plugin.serialization` |
| Compose BOM | 2026.12.00 | Material 3 1.5.0 |
| Navigation Compose | 2.10.2 | typed `@Serializable` routes |
| Firebase BoM | 35.3.0 | Auth, Firestore, Messaging, Crashlytics |
| Google Services / Crashlytics plugins | 4.6.0 / 3.0.8 | |
| compileSdk | API 37.2 | `platforms;android-37.2` (Compose 1.13 needs 37.1+) |
| targetSdk / minSdk | 37 / 26 | Java/Kotlin target 17 (JDK 21 runs the build) |

## Layout

```
android/
├── settings.gradle.kts, build.gradle.kts, gradle.properties
├── gradle/libs.versions.toml          version catalog
├── gradle/wrapper/                    Gradle 9.6.0 wrapper
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    ├── google-services.json           LOCAL ONLY (gitignored)
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/fitguard/app/
        │   ├── MainActivity.kt
        │   ├── model/DiabetesStatus.kt             profile status + prediction gate
        │   ├── model/Onboarding.kt                 onboarding validation, draft, Sex/AppLanguage, BMI
        │   ├── navigation/FitGuardDestination.kt   typed routes, 4 tabs, onboarding, profile sections
        │   └── ui/
        │       ├── FitGuardApp.kt                  Scaffold + NavHost + bottom bar + onboarding flow
        │       ├── components/                     8 reusable core components + previews
        │       ├── screens/                        Home / Log / Medication / Profile shell,
        │       │                                   onboarding (welcome, auth, 3-step setup),
        │       │                                   single-purpose placeholders + previews
        │       └── theme/                          DESIGN_SYSTEM tokens (light canonical + dark)
        └── res/
            ├── values/strings.xml                  default locale = Bahasa Indonesia
            ├── values-en/strings.xml               English translation
            ├── values/colors.xml, themes.xml
            ├── drawable/                           14 Material Symbols vectors + launcher foreground
            └── mipmap-anydpi-v26/ic_launcher*.xml
```

Package/applicationId: **`com.fitguard.app`**.

## Firebase client config (`google-services.json`)

The file is **gitignored by policy** (see root `.gitignore`); it is not a
secret, but it is per-project and must match the environment. On a clean
checkout, fetch it before building (Firebase CLI logged in as the project
owner):

| Environment | Firebase project | App ID | Local file |
|---|---|---|---|
| Local/dev builds (default) | `fitguard-dev` | `1:972457442285:android:ab416689703c067c1f85e4` | `app/google-services.json` |
| Prod release (phase 09) | `fitguard-prod` | `1:1054532034422:android:cddfd223cb5e03f403e457` | swap into `app/google-services.json` at release time |

```powershell
# from android/
firebase apps:sdkconfig ANDROID 1:972457442285:android:ab416689703c067c1f85e4 `
  --project fitguard-dev --out "D:\Projects\Fitguard 2\android\app\google-services.json"
```

Registered SHA-1 (debug keystore, `~/.android/debug.keystore`, owner
`gramadhan.dev@gmail.com`): `37:BA:78:3C:EB:C2:A6:E5:94:96:DC:33:57:D0:DE:E3:55:2E:D8:73`
— added to `fitguard-dev` **only**. `fitguard-prod` has **no** SHA-1
registered; it gets the **release** keystore SHA-1 in phase 09 (keystore stays
outside git). The phase-01 consistency gate found that the earlier prod add
attempt had still recorded the debug fingerprint despite the `409` OAuth
error, and removed it (see `docs/reports/phase-01/01-90-phase-consistency-check.md`).

## Build / run

Requires `ANDROID_HOME` pointing at an SDK with `platforms;android-37.2` and
`build-tools;36.0.0`, JDK 17+ (verified with JDK 21), and `app/google-services.json`.

```powershell
cd android
.\gradlew.bat assembleDebug        # APK -> app/build/outputs/apk/debug/app-debug.apk
.\gradlew.bat installDebug         # install on emulator/device
adb shell am start -n com.fitguard.app/.MainActivity
.\gradlew.bat testDebugUnitTest    # JUnit: theme tokens/contrast, type scale, component logic, status gating
.\gradlew.bat connectedDebugAndroidTest   # emulator UI/accessibility tests + screenshots
```

## Navigation shell (prompts 01-04, 02-03)

- Four bottom-nav destinations only: **Home / Log / Medication / Profile**
  (`DESIGN_SYSTEM.md` §1.2, §5), always in the lower half for one-handed use
  and kept visible on sub-screens with hierarchy-aware selection.
- One primary action per screen: Home `Log now` → Log tab; Medication
  `Add medication` → placeholder; Profile `Start prediction` only when the
  user is *not diagnosed* (PRD §6.5). Log and sub-screens have no primary
  button.
- Log = five large icon + label tiles only (Glucose/BP, Meal, Water,
  Activity, Medication dose). Each opens a single-purpose screen with a
  48dp labelled back button; forms arrive in phase 04.
- Profile shows account, goals, accessibility and (when eligible) prediction;
  export, privacy and sign out sit behind a `Show more` disclosure
  (`animateContentSize`, rotating chevron, `stateDescription`). Sign out is a
  confirmation dialog; Firebase Auth wiring arrives in 04-01.
- Typed routes: top-level `HomeRoute`, `LogRoute`, `MedicationRoute`,
  `ProfileRoute`; log `GlucoseBpLogRoute`, `MealLogRoute`, `WaterLogRoute`,
  `ActivityLogRoute`, `MedicationDoseLogRoute`; `AddMedicationRoute`,
  `PredictionRoute`, `ProfileSectionRoute(ProfileSection)`.
- `model/DiabetesStatus.kt` maps Firestore profile `diabetesStatus`
  (`type1`/`type2`/`none`/`unknown`) and exposes `showsPredictionEntry`
  (only `none`). `FitGuardApp(diabetesStatus = ...)` defaults to `unknown`
  until the profile loads, so the entry stays hidden by default.
- Material Symbols Outlined 24dp vectors live in `res/drawable/` (no
  extended-icons dependency added). 200ms fade transitions between routes.
- Previews: `ScreenPreviews.kt` (4 tabs × normal / large text, light + dark).
- Tests: `DiabetesStatusTest` (JVM gating), `FitGuardDestinationTest`
  (2 JVM tests: exactly 4 destinations in HOME/LOG/MEDICATION/PROFILE order
  with distinct labels/icons), `NavigationShellTest` (8 UI tests: four tabs,
  five tiles, navigation/back, gating, disclosure, primary-action counts),
  `NavigationShellAccessibilityTest` (3 tests: large-text width, screen-reader
  order, one-handed reachability), `ScreenScreenshotTest` (4 tests, 72 PNGs:
  18 shell states × light/dark × normal/large-text).
- Evidence: `docs/reports/phase-02/02-03-build-navigation-shell.md` and
  `docs/reports/phase-02/evidence/02-03/`; consolidated light/dark/large-text
  re-check in `docs/reports/phase-02/02-90-phase-consistency-check.md` and
  `docs/reports/phase-02/evidence/02-90/`.
- Theme (prompt 02-01): `DESIGN_SYSTEM.md` §2 colour roles encoded exactly
  (light canonical: `primary #0B6E4F`, `secondary #2B6CB0`, `tertiary #B7791F`,
  `background #F7FAF8`, `surface #FFFFFF`, `onSurface #16211C`, …), dark
  tonal variants + fixed roles derived from the same hues, and semantic data
  colours exposed via `LocalFitGuardDataColors`. All text role pairs measure
  ≥ 4.5:1 (WCAG AA, covered by `ThemeTokensTest`); `onTertiary` was changed
  to dark ink `#1F1500` (4.95:1) because white on `#B7791F` is 3.64:1.
  Typography (§3): Body 16 / Title 20 / Headline 24 / Display 32 / Label 14
  with line height ≥ 1.4×; `FitGuardLargeTextTypography` (Body 20–22, Title
  24) is selected by `FitGuardTheme(largeText = true)`; numeric entry uses
  `TextStyle.tabularFigures()` (`fontFeatureSettings = "tnum"`).
  `ThemeScreenshotTest` captures 3 specimens (light, dark, large-text).
  Evidence: `docs/reports/phase-02/02-01-implement-design-tokens.md`,
  `docs/reports/phase-02/02-90-phase-consistency-check.md`, and
  `docs/reports/phase-02/evidence/02-90/`.

## Core components (prompt 02-02)

`ui/components/` builds the eight reusable `DESIGN_SYSTEM.md` §4 components
once; all copy is passed in (callers use `stringResource`), icons are paired
with labels, touch targets are ≥ 48dp, and large-text mode wraps instead of
clipping:

| Component | File | Notes |
|---|---|---|
| `PrimaryButton` | `PrimaryButton.kt` | full-width, min 56dp, optional leading icon |
| `QuickAddRow` | `QuickAddRow.kt` | `QuickAddOption` chips in a wrapping `FlowRow` |
| `StatCard` | `StatCard.kt` | label, tabular value + unit, trend arrow with spoken description, caption |
| `GoalRing` | `GoalRing.kt` | animated 200ms ring + percent text + progress semantics |
| `MedicationRow` | `MedicationRow.kt` | name, next dose time, Taken / Snooze / Missed actions |
| `InsightCard` | `InsightCard.kt` | weekly insight + animated Details disclosure |
| `InfoBanner` | `InfoBanner.kt` | `INFO` / `ATTENTION` tones, live-region, labelled dismiss |
| `LabeledField` | `LabeledField.kt` | label above field, unit suffix, inline error, numeric keyboard + tabular figures |

- `ComponentPreviews.kt` previews every component in normal and large-text
  modes (light + dark) using string resources.
- Shared dimensions: 16dp card radius, 48dp touch target, 56dp primary
  button, 200ms motion (`ComponentDefaults.kt`).
- Tests: `CoreComponentsLogicTest` (unit), `CoreComponentsAccessibilityTest`
  (touch targets, click callbacks, semantics, live region, large-text width),
  `ComponentScreenshotTest` (4 tests, 32 PNGs: 8 components × light/dark ×
  normal/large-text).
- Evidence: `docs/reports/phase-02/02-02-build-core-components.md` and
  `docs/reports/phase-02/evidence/02-02/`.

## Onboarding (prompt 02-04, UI-only)

`FitGuardApp(startOnboarding = true)` starts at `WelcomeRoute` and hides the
four-tab bottom bar until setup finishes; the default `startOnboarding = false`
keeps the Home start for existing shell tests. Finishing setup clears the
onboarding back stack and lands on `HomeRoute` in the four-tab shell.

- Welcome (`WelcomeRoute`, `WelcomeScreen`): value copy + 3 check-mark points
  + one `Start` primary action (`welcome_primary_action`) + footnote; no back.
- Auth entry (`AuthEntryRoute`, `AuthEntryScreen`): local `SIGN_IN` /
  `SIGN_UP` / `RESET` modes. Email + password fields validate locally (email
  format, password presence, sign-up minimum 8 characters); password uses
  `PasswordVisualTransformation` only and is never logged, stored or sent.
  Google button is a second auth path (not a primary action); reset mode shows
  a static confirmation `InfoBanner` (`auth_reset_sent`); sign-up shows the
  static email-verification note (`auth_verification_note`). Prompt 04-01
  wires Firebase Auth behind `onContinue`.
- Profile setup (`ProfileSetupAboutRoute` → `ProfileSetupDiabetesRoute` →
  `ProfileSetupPreferencesRoute`, `ProfileSetupScreens.kt`): three-step wizard
  sharing `SetupScaffold` ("Step X of 3" + `LinearProgressIndicator`), each
  step one primary action, per-step `rememberSaveable` state preserved across
  back navigation:
  1. About you: name, birth year, sex (radio-style `ChoiceOptionCard`),
     height cm, weight kg, live `BmiPreviewCard` (`BmiCalculator` from valid
     inputs; categories <18.5 / <25 / <30 / ≥30; formatted `%.1f`).
  2. Diabetes status: required choices `type1` / `type2` / `none` / `unknown`
     with plain-language explanations; `none` explains the risk estimate is
     available, `unknown` explains it is hidden. Stored values match
     `DiabetesStatus`, so prediction gating (PRD §6.5) follows the same enum.
  3. Preferences: daily water (default 2000 ml) + steps (default 8000) goals,
     large-text toggle, language (Indonesian default, English optional).
- Validation lives in `model/Onboarding.kt` (`OnboardingValidation`, bounds:
  height 50–250 cm, weight 10–500 kg, water 100–20000 ml, steps
  100–100000, birth year 1900–current, comma decimals accepted) with inline
  `FieldErrorText` / `LabeledField` errors and live regions. Server/Firestore
  re-validation is required when persistence arrives (04-02).
- All copy lives in `strings.xml` (Indonesian default, English `values-en/`);
  184 keys in each with parity verified. `ScreenPreviews.kt` adds normal +
  large-text previews (light + dark) for all five onboarding screens.
- Tests: `OnboardingValidationTest` (9 JVM tests: auth, profile, goals, BMI
  boundaries, stored values), `OnboardingFlowTest` (5 UI tests: full
  walkthrough to Home, auth reset flow, Google path, back navigation preserves
  values, one primary action per screen), `OnboardingAccessibilityTest`
  (4 tests: large-text horizontal bounds on every screen/state, top-to-bottom
  screen-reader order, ≥48dp targets, labelled back/dismiss icons),
  `OnboardingScreenshotTest` (4 tests, 36 PNGs: 9 onboarding states ×
  light/dark × normal/large-text, incl. reset and reset-sent states).
- Evidence: `docs/reports/phase-02/02-04-build-onboarding-screens.md` and
  `docs/reports/phase-02/evidence/02-04/`.

## Constraints

- **UI never touches Firebase directly** — composables → ViewModels →
  repositories. Dependencies are wired now; no Firebase calls in UI yet.
- All user-facing copy lives in `strings.xml` (Indonesian default, `values-en/`
  English).
- Release build: minify + shrink resources on (`CODE_STYLE.md`).
- No `*-old/` folder was read or referenced.
