# Prompt 04-02 — Implement profile setup

**Phase:** phase-04-android-core · **Objective (single):** Persist onboarding profile (age, sex, height, weight, diabetes status, goals, prefs) to users/{uid}/profile.

## Read first
- `DATABASE.md profile`
- `PRD.md §6.1`

## Do
1. BMI computed and shown from height/weight (used later by prediction).
2. Large-text toggle + language setting applied immediately.


## Verify before claiming done
- Profile round-trips through Firestore emulator; BMI display verified.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
