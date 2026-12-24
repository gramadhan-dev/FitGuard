# Phase 02 · Prompt 02-04 — Build welcome + onboarding screens report

**Prompt executed:** `prompts/phase-02-design-system-ux/04-build-onboarding-screens.md`
**Date:** 2026-12-23
**Result:** PASS — Welcome, auth entry (sign in / sign up / reset / Google)
and the three-step profile setup (about you with live BMI, required diabetes
status with plain-language explanations, daily goals / large text / language)
render per PRD.md §6.1 as static UI only: no backend, Firebase, network or
credential calls. All copy lives in `strings.xml` (Indonesian default, English
translation, 184 keys each), large-text mode fits without clipping, and every
onboarding screen has exactly one primary action. Unit, instrumented
UI/accessibility, and screenshot runs are green.

## What changed

| File | Change |
|---|---|
| `.../model/Onboarding.kt` | `Sex` (`male`/`female`), `AppLanguage` (`id`/`en`), `BmiCategory`, `BmiCalculator` (validate → compute → format `%.1f`), `ProfileSetupDraft` defaults (2000 ml / 8000 steps / `id` / large text off), `AuthFieldIssue`, `TextFieldIssue`, `OnboardingValidation` (email format, password presence + sign-up ≥ 8 chars, non-blank name, birth year 1900–current, height 50–250 cm, weight 10–500 kg, water 100–20000 ml, steps 100–100000, comma decimals accepted). |
| `.../ui/components/LabeledField.kt` | Optional `testTag` (inner `OutlinedTextField`), `keyboardType`, `visualTransformation`, `trailingIcon`; existing label/unit/error/numeric behaviour unchanged. |
| `.../navigation/FitGuardDestination.kt` | Typed onboarding routes: `WelcomeRoute`, `AuthEntryRoute`, `ProfileSetupAboutRoute`, `ProfileSetupDiabetesRoute`, `ProfileSetupPreferencesRoute`. |
| `.../ui/FitGuardApp.kt` | `startOnboarding: Boolean = false` param (existing tests keep Home start) selecting `WelcomeRoute` as start; bottom bar rendered only on the four shell destinations (hidden throughout onboarding); onboarding destinations wired; `onFinish` navigates `HomeRoute` clearing the onboarding back stack (`popUpTo(graph.findStartDestination().id) { inclusive = true }`, `launchSingleTop = true`). |
| `.../ui/screens/WelcomeScreen.kt` | App mark, title, body, card of three check-mark points (log, medication, prediction), primary action `welcome_primary_action`, footnote; no back button. |
| `.../ui/screens/AuthEntryScreen.kt` | Shared header + back; local `SIGN_IN` / `SIGN_UP` / `RESET` modes; email + password `LabeledField`s (password uses `PasswordVisualTransformation` only, never logged/stored); local validation via `OnboardingValidation`; Google button (`auth_google_button`); forgot-password reset flow with static `InfoBanner` confirmation (`auth_reset_sent`, live region, dismissible); sign-up shows static email-verification note (`auth_verification_note`, live region); mode switching clears password/attempted/resetSent. Valid submit calls `onContinue` (stub for 04-01). |
| `.../ui/screens/ProfileSetupScreens.kt` | `ProfileSetupAboutScreen`, `ProfileSetupDiabetesScreen`, `ProfileSetupPreferencesScreen` sharing `SetupScaffold` (`ScreenHeader` back + "Langkah X dari 3" + `LinearProgressIndicator`); `ChoiceOptionCard` (radio-style `selectable`, `Role.RadioButton`, 2dp primary border when selected + `RadioButton`), `ToggleOptionCard` (`toggleable`, `Role.Switch`), `BmiPreviewCard` (live BMI value + category + note, empty copy until valid height/weight), `FieldErrorText` (`liveRegion = Polite`); per-step `rememberSaveable` state survives back navigation; validate on primary click. |
| `.../ui/screens/ScreenPreviews.kt` | Normal + large-text previews (light + dark via existing annotations) for all five onboarding screens. |
| `res/values/strings.xml`, `res/values-en/strings.xml` | Full Indonesian (default) and English onboarding copy: welcome, auth, setup steps, field labels/placeholders/errors, diabetes options (titles + plain-language bodies + gating note), BMI categories/note, preference labels/notes, `onboarding_step_progress`, `action_continue`. 184 keys in each file, parity verified. |
| `android/app/src/test/java/.../model/OnboardingValidationTest.kt` | 9 unit tests: auth email/password rules (sign-in vs sign-up), name, birth year bounds/format, height/weight ranges + comma decimals, daily goal integer ranges, BMI compute/format/boundaries/fromInput, stored-value mappings and draft defaults. |
| `android/app/src/androidTest/java/.../ui/OnboardingFlowTest.kt` | 5 UI tests: full walkthrough Welcome → auth → About (BMI 23.4 normal) → Diabetes (`none`) → Preferences → Home with 4-tab shell; auth reset flow validation/confirmation/dismiss/back; Google button path; back navigation preserves entered setup values; exactly one primary action on every onboarding screen/mode. |
| `android/app/src/androidTest/java/.../ui/OnboardingAccessibilityTest.kt` | 4 tests: large-text horizontal bounds on every onboarding screen/state (incl. error states, reset sent, filled BMI, toggled prefs); top-to-bottom screen-reader order; ≥48dp targets on all buttons/fields/options/toggle/back; labelled back and dismiss icon buttons. |
| `android/app/src/androidTest/java/.../ui/OnboardingScreenshotTest.kt` | 2 tests capturing 14 light-theme PNGs (7 states × normal/large text) to MediaStore `Pictures/FitGuardEvidence`. |
| `android/README.md` | Documented onboarding routes, screens, validation, gating, tests and evidence. |
| `docs/reports/phase-02/evidence/02-04/` | 14 PNG evidence files. |

No new dependencies; no Firebase, Firestore, network, backend, storage or
credential code was added. `google-services.json` stays gitignored/local.

## Onboarding flow (PRD.md §6.1)

| Step | Route | Content | Primary actions |
|---|---|---|---|
| Welcome | `WelcomeRoute` | App mark, title, body, 3 check-mark value points, footnote; no back | 1 (`Mulai` / `Start` → auth entry) |
| Auth entry | `AuthEntryRoute` | Email + password (sign in/sign up), Google button, forgot-password link, mode switch; reset mode email-only → static confirmation banner; sign-up verification note; password-handling footnote | 1 (`Sign in` / `Create account` / `Send reset link`) |
| Setup 1/3 — About you | `ProfileSetupAboutRoute` | Name, birth year, sex (radio cards), height cm, weight kg, live BMI preview card + category | 1 (`Continue` → diabetes step) |
| Setup 2/3 — Diabetes status | `ProfileSetupDiabetesRoute` | Required single choice of 4 options with plain-language explanation bodies, gating note, "not a diagnosis" note | 1 (`Continue` → preferences step) |
| Setup 3/3 — Preferences | `ProfileSetupPreferencesRoute` | Daily water (2000 ml) + steps (8000) goals, large-text switch, language (Indonesian default / English), language note | 1 (`Finish` → Home, back stack cleared) |

- Bottom navigation stays hidden for the whole onboarding flow and returns on
  Home with the four tabs (Home selected).
- Every screen is a scrollable `Column` with min-height cards/fields and
  wrapping text; large-text mode fits without clipping.
- All UI copy is read from `strings.xml` via `stringResource`; no hardcoded
  copy in the new screens or model.

## Diabetes status and prediction gating (PRD.md §6.5)

| Option title (id default) | Stored value | `DiabetesStatus` | Plain-language explanation | Prediction entry later |
|---|---|---|---|---|
| Diabetes tipe 1 | `type1` | `TYPE_1` | Body explains type 1 | Hidden |
| Diabetes tipe 2 | `type2` | `TYPE_2` | Body explains type 2 | Hidden |
| Tidak terdiagnosis diabetes | `none` | `NONE` | Body says the risk estimate is available | Shown |
| Lebih suka tidak menjawab | `unknown` | `UNKNOWN` | Body says the risk estimate stays hidden | Hidden |

The question is required (validation error with live region until an option is
chosen). The gating note states that the prediction feature is only available
for "Tidak terdiagnosis diabetes". Step 2 maps each choice directly to the
`DiabetesStatus` stored value, so the same enum drives `showsPredictionEntry`
on Profile once 04-02 persists the profile.

## DESIGN_SYSTEM §8 accessibility checklist verification

| Checklist item | Evidence |
|---|---|
| Large-text mode fits without clipping | `OnboardingAccessibilityTest.largeText_allOnboardingScreensAndErrorStatesStayWithinScreenWidth` asserts every unmerged semantics node on Welcome, Auth (sign in, errors, sign up, reset, reset-sent), Setup About (empty, errors, filled + BMI), Setup Diabetes (error, selected) and Setup Preferences (error, toggled) stays within root horizontal bounds; all 14 normal/large-text screenshots visually inspected: titles wrap, cards grow, no text clipped. |
| Screen-reader labels on all icon buttons | Back `IconButton` uses `cd_navigate_back`, `InfoBanner` dismiss uses `cd_dismiss` (both asserted via `onNodeWithContentDescription` in `iconButtons_haveScreenReaderLabels`); decorative check/info icons are `contentDescription = null`; option cards merge descendants with `Role.RadioButton` / `Role.Switch` so labels and states announce once. |
| Focus order logical | `screenReaderOrder_followsVisualOrderOnEveryOnboardingScreen` asserts monotonic top-to-bottom positions on Welcome (title → body → points → primary → footnote), Auth (intro → fields → primary → Google → links → note), Setup About (name → year → sex options → height → weight → BMI card → primary), Diabetes (4 options → gating note → primary) and Preferences (water → steps → toggle → languages → primary); composition order matches. |
| Contrast AA | Screens use only shared `MaterialTheme.colorScheme` roles and existing typography tokens; the light canonical palette and dark variants are verified AA by `ThemeTokensTest` (02-01). No new colours introduced. |
| Targets ≥48dp | `touchTargets_areAtLeast48dpOnEveryOnboardingScreen` asserts 56dp+ primary/Google/field heights, ≥48×48dp back buttons, radio options, language options, toggle and link buttons, and ≥56dp goal/text fields. |
| Colour never sole signal | Selected options show 2dp primary border + filled `RadioButton` + selected semantics; toggle shows switch thumb + on/off state; errors show inline text + live region, not colour alone; sex/language/diabetes all use text labels. |
| Works one-handed | Onboarding screens hide the bottom bar, keep full-width primary actions at the end of a vertical scroll and a 48dp top-left back plus system back; no horizontal-only gestures. After finishing, the four-tab shell keeps nav in the lower half (02-03 tests). |

Validation errors are announced (`FieldErrorText` and `AuthNoticeCard` /
`InfoBanner` use `liveRegion = LiveRegionMode.Polite`), and error text appears
next to the field/group rather than as a toast.

## Evidence (`docs/reports/phase-02/evidence/02-04/`)

Light canonical screenshots rendered on `fitguard_test` (API 37) on
`emulator-5554`; dark previews are defined in `ScreenPreviews.kt` and dark
theme roles remain covered by `ThemeTokensTest` plus 02-01 screenshots.

| State | Normal | Large text |
|---|---|---|
| Welcome | `onboarding-welcome-normal.png` | `onboarding-welcome-large-text.png` |
| Auth — sign in | `onboarding-auth-signin-normal.png` | `onboarding-auth-signin-large-text.png` |
| Auth — sign up (verification note) | `onboarding-auth-signup-normal.png` | `onboarding-auth-signup-large-text.png` |
| Setup 1/3 — About you (empty) | `onboarding-setup-about-normal.png` | `onboarding-setup-about-large-text.png` |
| Setup 1/3 — About you (filled, BMI 23.4 normal) | `onboarding-setup-about-bmi-normal.png` | `onboarding-setup-about-bmi-large-text.png` |
| Setup 2/3 — Diabetes status (option selected) | `onboarding-setup-diabetes-normal.png` | `onboarding-setup-diabetes-large-text.png` |
| Setup 3/3 — Preferences | `onboarding-setup-preferences-normal.png` | `onboarding-setup-preferences-large-text.png` |

Visually inspected all 14 PNGs: no clipped or overlapping copy, long titles
and option bodies wrap cleanly in large text, the single primary action is
visually dominant, the BMI preview shows `23.4` + normal category, the
diabetes option bodies and gating note are readable, and the preferences
defaults show 2000 ml / 8000 steps with Indonesian selected.

## Commands and results

| Check | Command | Result |
|---|---|---|
| Unit + debug APK + connected UI/screenshot tests (final, settled state) | `.\\gradlew.bat testDebugUnitTest assembleDebug connectedDebugAndroidTest --no-daemon --console=plain` from `android/` | **BUILD SUCCESSFUL in 14m 12s**; exit code 0; unit tests 25/0/0/0; connected tests 38/0/0/0. |
| Unit XML detail | `android/app/build/test-results/testDebugUnitTest/TEST-*.xml` | `DiabetesStatusTest` 4, `OnboardingValidationTest` 9, `CoreComponentsLogicTest` 3, `ThemeTokensTest` 9; failures 0, errors 0. |
| Instrumented XML detail | `android/app/build/outputs/androidTest-results/connected/debug/TEST-fitguard_test(AVD) - 17.xml` | 38 test cases, 0 failures, 0 errors, 0 skipped: `NavigationShellTest` 8, `NavigationShellAccessibilityTest` 3, `OnboardingFlowTest` 5, `OnboardingAccessibilityTest` 4, `OnboardingScreenshotTest` 2, `ScreenScreenshotTest` 2, `CoreComponentsAccessibilityTest` 9, `ComponentScreenshotTest` 2, `ThemeScreenshotTest` 3. |
| Exit code | `android/app/build/outputs/androidTest-results/connected/debug/test-result-exit-code.txt` | `0`. |
| Static checks | `rg` scans and XML counts of changed files | no lines >120 chars; no hardcoded `Text("…")`/placeholder/contentDescription copy in onboarding screens/model; no `*-old` references in `android/`; no secret keywords or `AIza`/service-account literals in app/test sources; `google-services.json` and `.env` untracked; `values` / `values-en` string count parity (184 each, zero key diff); no TODO/FIXME/println/Log calls in new files. |
| Screenshot pull | `adb -s emulator-5554 pull /sdcard/Pictures/FitGuardEvidence` after clearing the folder before the run | 45 PNGs regenerated by the full suite; the 14 `onboarding-*.png` copied to evidence folder. |

Intermediate fixes before the final run (all in new tests, no production
change): the accessibility order test originally used `boundsInRoot.top` on
two nodes scrolled out of view (a semantics node entirely above the viewport
reports a clipped 0-height bound at the root top), so it now compares
`positionInRoot.y` (layout position), which is stable regardless of viewport;
and one back-navigation assertion used `assertIsDisplayed` on the step title
when the scroll position had shifted, changed to `assertExists` while the
restored fields are scrolled into view and asserted displayed. The final full
run passed every test with exit code 0.

## Verify-before-done checklist

| Criterion | Status |
|---|---|
| All copy in `strings.xml` (id default + en); large-text fits without clipping | ✅ 184 keys each with parity; large-text width test + 7 large-text screenshots; no hardcoded screen copy |
| Diabetes-status question included with plain-language explanations, drives gating later | ✅ `ProfileSetupDiabetesScreen`: required 4-option radio group with title + body per option and gating note; stored values match `DiabetesStatus` (`type1`/`type2`/`none`/`unknown`) |
| UI walkthrough recorded/screenshot; DESIGN_SYSTEM §8 checklist passes per screen | ✅ 14 PNGs in `evidence/02-04/`; `OnboardingFlowTest` full walkthrough; `OnboardingAccessibilityTest` 4 tests + per-screen checklist table above |
| Static/UI state only — no backend calls | ✅ no Firebase/network code imported or called; valid submit/Google/Finish only navigate locally |
| No screen has >1 primary action | ✅ `everyOnboardingScreen_hasExactlyOnePrimaryAction` + `fullWalkthrough` assertions; one `PrimaryButton` per screen |
| Bottom nav hidden during onboarding, four tabs on Home after finish | ✅ `fullWalkthrough` + screenshots |
| No secrets introduced; no `*-old/` referenced or read | ✅ static scans clean; no credential/key handling; password only in `rememberSaveable` UI state for local validation, never logged/persisted/sent |
| Docs updated if any name/contract changed | ✅ no Firestore collection / API route / env var changed; `android/README.md` updated for the app-internal onboarding routes, tests and evidence |
| Tests pass, exit code 0 | ✅ unit 25, connected 38, 0 failures/errors/skipped, `BUILD SUCCESSFUL in 14m 12s` |

## Security notes (SECURITY.md)

- Passwords stay in UI-only `rememberSaveable` state long enough for local
  presence/length validation and are masked with
  `PasswordVisualTransformation`; they are never logged, stored to disk,
  copied into `ProfileSetupDraft` or sent anywhere. Firebase Auth owns the
  real password handling when 04-01 wires the callbacks (rule 2).
- Validation here is for explaining mistakes in the form only; the same
  bounds must be enforced again in Firestore Rules / backend before
  persistence (rule 5; `SECURITY.md` §4).
- Email/password values are not logged; no analytics or crash keys were added.
- No new dependencies, no `google-services.json` changes, no keys/tokens in
  source or tests, no `*-old/` references.

## Notes for later prompts

- 04-01: pass Firebase Auth callbacks into `FitGuardApp`/`AuthEntryScreen`
  (`onContinue` today is the navigation stub) and choose the real start
  destination from auth state instead of the `startOnboarding` flag; map
  `auth/email-already-in-use`, wrong-password and unverified-email errors to
  inline field/banner messages; keep the reset confirmation banner and the
  Google entry wired to real Firebase flows. The 04-01 happy-path UI test can
  reuse the tags `auth_email_field`, `auth_password_field`,
  `auth_forgot_password`, `auth_switch_mode`, `auth_google_button`,
  `auth_reset_sent`, `auth_verification_note`.
- 04-02: replace the per-step `rememberSaveable` fields with a
  ViewModel/holder built from `ProfileSetupDraft`, write the collected values
  to `users/{uid}/profile` (`name`, `birthYear`, `sex`, `heightCm`,
  `weightKg`, `diabetesStatus`, `goals{waterMl,steps}`,
  `prefs{largeText,language,notifEnabled}`), apply `largeText` and
  `language` immediately via `FitGuardTheme`, and feed `diabetesStatus` back
  to `FitGuardApp` so Profile gating uses the saved value. Enforce the same
  validation bounds in Rules.
- 04-03: Home reads `dailySummaries`; the empty-state card and greeting are
  currently static.
- 06-07: language/large-text already flow through `strings.xml` and
  `FitGuardTheme`; the English strings added here cover the onboarding flow.
