# Phase 01 · Prompt 01-04 — Android project scaffold report

**Prompt executed:** `prompts/phase-01-foundation/04-android-project-scaffold.md`
**Date:** 2026-12-21
**Result:** PASS — `assembleDebug` builds; app launches on emulator into the
four-tab navigation shell; Firebase BoM dependencies wired; no secrets.

## Toolchain (current, verified 2026-12-21)

| Piece | Version | Notes |
|---|---|---|
| Gradle wrapper | 9.6.0 | `gradlew` + `gradlew.bat` + `gradle/wrapper/` committed |
| Android Gradle Plugin | 9.5.3 | AGP 9 built-in Kotlin (no `kotlin-android` plugin) |
| Kotlin (Compose + Serialization plugins) | 2.4.0 | aligns KGP; `org.jetbrains.kotlin.plugin.compose`, `...plugin.serialization` |
| Compose BOM | 2026.12.00 | Material 3 1.5.0, Compose UI 1.13.1, icons-core 1.7.8 |
| Navigation Compose | 2.10.2 | typed `@Serializable` routes |
| kotlinx-serialization-json | 1.13.0 | |
| Firebase BoM | 35.3.0 | `firebase-auth`, `firebase-firestore`, `firebase-messaging`, `firebase-crashlytics` |
| google-services plugin | 4.6.0 | |
| Crashlytics Gradle plugin | 3.0.8 | |
| compileSdk | API 37.2 | `platforms;android-37.2` installed via sdkmanager |
| targetSdk / minSdk | 37 / 26 | Java/Kotlin target 17; build runs on JDK 21 |
| JDK | Oracle JDK 21.0.12 | on PATH |

## What was created (`android/`)

- `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`,
  `gradle/libs.versions.toml`, Gradle 9.6.0 wrapper.
- `app/build.gradle.kts`, `app/proguard-rules.pro` — release has
  `isMinifyEnabled = true`, `isShrinkResources = true`.
- `app/src/main/AndroidManifest.xml` — single exported `MainActivity`,
  `INTERNET` only, `allowBackup=false`.
- `MainActivity.kt` → `FitGuardTheme` → `FitGuardApp()` (single activity).
- `navigation/FitGuardDestination.kt` — `HomeRoute`, `LogRoute`,
  `MedicationRoute`, `ProfileRoute` (`@Serializable` data objects) and the
  four-tab enum.
- `ui/FitGuardApp.kt` — `Scaffold` + `NavHost` + `NavigationBar` (Home / Log /
  Medication / Profile), state saved per tab, single-top navigation.
- `ui/screens/` — `HomeScreen`, `LogScreen`, `MedicationScreen`,
  `ProfileScreen` placeholders sharing `PlaceholderScreen`.
- `ui/theme/` — `Color.kt`, `Type.kt`, `Theme.kt`: DESIGN_SYSTEM.md §2 colours
  (`primary #0B6E4F`, `secondary #2B6CB0`, `tertiary #B7791F`,
  `error #B3261E`, `background #F7FAF8`, `surface #FFFFFF`,
  `onSurface #16211C`, `outline #C7D2CC` + semantic data colours), dark scheme
  derived from the same hues, §3 type scale (Display 32 / Headline 24 /
  Title 20 / BodyLarge 18 / Body 16 / Label 14, line height ≥ 1.4×). No
  dynamic colour, no default purple.
- `res/values/strings.xml` (Indonesian default) + `res/values-en/strings.xml`
  (English) — all user-facing text in resources.
- `res/values/colors.xml`, `themes.xml`, adaptive launcher icon
  (`drawable/ic_launcher_foreground.xml`, `mipmap-anydpi-v26/ic_launcher*.xml`).
- `android/README.md` updated with structure, toolchain, Firebase config
  commands, SHA-1, build/run steps.

## Firebase wiring

- Registered Android app in **both** projects, package `com.fitguard.app`:
  - `fitguard-dev` → `1:972457442285:android:ab416689703c067c1f85e4`
  - `fitguard-prod` → `1:1054532034422:android:cddfd223cb5e03f403e457`
- Debug keystore SHA-1 `37:BA:78:3C:EB:C2:A6:E5:94:96:DC:33:57:D0:DE:E3:55:2E:D8:73`
  added to `fitguard-dev`. Adding the same SHA-1 to `fitguard-prod` returned
  `409 ALREADY_EXISTS` ("Oauth client already exists in a different project
  for package name com.fitguard.app and certificate hash …") — expected, so
  prod gets the release keystore SHA-1 in phase 09.
  **Correction (phase-01 gate, 2026-12-21):** despite the `409` OAuth error,
  the fingerprint record **was** created on `fitguard-prod`
  (`sha/c6201d5b4b580c47`). The consistency check found it and deleted it via
  the Firebase Management API; `firebase apps:android:sha:list --project
  fitguard-prod` now returns 0 entries. `fitguard-prod` stays clean until the
  release SHA-1 in phase 09 — see `01-90-phase-consistency-check.md`.
- `android/app/google-services.json` fetched from **fitguard-dev** via
  `firebase apps:sdkconfig ANDROID <appId> --project fitguard-dev --out ...`
  and stays **local-only** (gitignored, confirmed by `git check-ignore`).
  Prod config was downloaded to a temp path only for sanity check
  (`project_id=fitguard-prod`, package matches).
- No new Firebase service enabled; billing still off (no billing-linked step).
- Merged debug manifest contains `FirebaseInitProvider` with authority
  `com.fitguard.app.firebaseinitprovider`, `FirebaseMessagingService`, and
  `CrashlyticsRegistrar` — google-services + BoM wiring effective.

## Build verification

Command (from `android/`):

```
.\gradlew.bat assembleDebug --no-daemon --console=plain
```

- First attempt failed: `androidx.compose.ui:ui-android:1.13.1` requires
  compileSdk **37.1+** while only `android-37.0` was installed. Fix: installed
  `platforms;android-37.2` via `sdkmanager`, switched to the AGP 9 DSL
  `compileSdk { version = release(37) { minorApiLevel = 2 } }`.
- Re-run: **BUILD SUCCESSFUL in 3m 21s** — 39 actionable tasks (27 executed,
  12 up-to-date). Only warning: `stripDebugDebugSymbols` packages two
  prebuilt `.so` files unstripped (harmless).
- APK: `android/app/build/outputs/apk/debug/app-debug.apk` (20,667,474 bytes).
- `aapt2 dump badging`: package `com.fitguard.app`, versionCode 1,
  versionName 0.1.0, minSdk 26, targetSdk 37, launchable-activity
  `com.fitguard.app.MainActivity`.

## Launch verification (emulator)

AVD `fitguard_test` (API 37, `google_apis_playstore` x86_64), headless.

| Step | Result |
|---|---|
| `adb install -r app-debug.apk` | `Success` |
| `adb shell am start -W -n com.fitguard.app/.MainActivity` | `Status: ok`, `LaunchState: COLD`, `Activity: com.fitguard.app/.MainActivity` |
| `dumpsys activity activities` | `topResumedActivity=… com.fitguard.app/.MainActivity` |
| `adb logcat -d -s AndroidRuntime:E` | empty (no crash) |
| UI hierarchy (Home) | `Home` · `Today's health summary will appear here.` · bottom bar `Home`, `Log`, `Medication`, `Profile` (emulator locale `en-US`) |
| Tap **Log** tab | `Log` · `Choose what you want to log.` |
| Tap **Medication** tab | `Medication` · `Today's medication schedule will appear here.` |
| Tap **Profile** tab | `Profile` · `Account and settings will appear here.` |
| Tap **Home** tab | `Home` · `Today's health summary will appear here.` |

Screenshot captured at `android/build/evidence/fitguard-home.png` (build dir,
gitignored) and checked by pixel sampling (step 4): background `#F7FAF8`
(142,502 samples), nav bar `#FFFFFF` (16,959), active-nav teal `#0B6E4F`
(628), body text `#16211C` (480), unselected `#3F4A44` (315); **zero** samples
of Material 3 baseline purple roles (`#6750A4`, `#F3EDF7`, `#E8DEF8`,
`#1D192B`). The UI hierarchy separately confirms all four tab labels are
present and switching works; visual clipping was not machine-verified (no
vision tool was available), so it is not claimed here.

**Theme fix found during verification:** the first screenshot showed the nav
bar in Material 3 baseline purple-tinted surfaces (`#F3EDF7` container,
`#E8DEF8` indicator) because `lightColorScheme()` had only overridden the base
tokens, leaving `surfaceContainer`/`secondaryContainer`/`onSecondaryContainer`
at their defaults. `Theme.kt` now sets **every** M3 colour role from
DESIGN_SYSTEM tokens (both light and dark), and `NavigationBar`/`NavigationBarItem`
use `primary` for the active item (`DESIGN_SYSTEM.md` §2). Rebuilt,
reinstalled, re-screenshotted: the purple defaults are gone.

## Verify-before-done checklist

| Criterion | Status |
|---|---|
| `assembleDebug` passes on a clean checkout | ✅ fresh `android/` tree built from zero outputs; requires local `google-services.json` (documented in `android/README.md`) and SDK `android-37.2` |
| App launches to the navigation shell | ✅ cold start on emulator, four tabs reachable and switching |
| Design-system colour/typography tokens from the start, no default purple | ✅ `ui/theme` uses DESIGN_SYSTEM §2/§3 tokens; screenshot confirms teal accent |
| Firebase Auth/Firestore/FCM/Crashlytics via BoM | ✅ BoM 35.3.0 + plugins applied; merged manifest shows Firebase providers |
| `google-services.json` local file only, per-project correct | ✅ dev config in `app/google-services.json`, gitignored; prod config fetched only to temp; commands documented |
| Four destinations (Home, Log, Medication, Profile) as placeholders | ✅ typed routes + `NavigationBar` + placeholder screens |
| No secrets introduced | ✅ `git diff --cached`/staged scan: no `.env`, keystore, service account, or `google-services.json`; SHA-1 is a public certificate fingerprint |
| No `*-old/` folder referenced or read | ✅ |
| Docs updated first if any name/contract changed | n/a — no collection/route/env-var change; `android/README.md` + `firebase/README.md` updated with package name, app IDs, SHA-1 |

## Notes for later prompts

- Phase 09: swap `android/app/google-services.json` to the prod config and add
  the release keystore SHA-1 to `fitguard-prod`.
- Prompt 02-01: measure contrast (WCAG AA) and add the large-text type variant;
  current theme encodes the §2/§3 base tokens only.
- Prompt 02-03: replace placeholder screens with the real shell behaviour.
- FCM/notification permission and Firebase usage belong to later phases;
  no UI code calls Firebase directly.
