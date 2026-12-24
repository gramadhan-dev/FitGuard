# Prompt 01-04 — Scaffold the Kotlin Android project

**Phase:** phase-01-foundation · **Objective (single):** Create a minimal, building Android app (Kotlin + Compose + Material 3, single activity, empty Home screen) with Firebase BoM dependencies wired.

## Read first
- `AGENTS.md stack`
- `CODE_STYLE.md (Kotlin)`
- `DESIGN_SYSTEM.md §2-3`

## Do
1. Use the design-system colour/typography tokens from the start — no default purple theme.
2. Add Firebase Auth/Firestore/FCM/Crashlytics dependencies via the Firebase BoM; add google-services.json via local file only (gitignored if your policy requires; it is not a secret but must be per-project correct).
3. Skeleton navigation with the four destinations (Home, Log, Medication, Profile) as placeholders.


## Verify before claiming done
- assembleDebug passes on a clean checkout; app launches to the navigation shell.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
