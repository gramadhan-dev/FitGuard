# Prompt 04-90 — Phase 04 consistency check

**Phase:** phase-04-android-core · **Objective (single):** Verify every flow against PRD §6, DATABASE.md shapes, and DESIGN_SYSTEM accessibility checklist.

## Read first
- `PRD.md`
- `DATABASE.md`
- `DESIGN_SYSTEM.md`

## Do
1. Manual pass on a real device/emulator: register → profile → log all five types offline → sync → medication reminder.
2. Confirm no screen exceeds one primary action; large-text still fits.


## Verify before claiming done
- Evidence (screenshots/logs) attached; defects fixed before cleanup.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
