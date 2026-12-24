# Prompt 03-01 — Implement the Firestore schema

**Phase:** phase-03-firebase-data-security · **Objective (single):** Create collections/subcollections exactly as DATABASE.md defines (users/{uid}/…), including per-day documents and dailySummaries.

## Read first
- `DATABASE.md`
- `PRD.md §6`

## Do
1. Use emulator seed script to create a demo user tree; no production seed data.
2. All timestamps serverTimestamp(); dateId format YYYY-MM-DD documented in code constants.


## Verify before claiming done
- Emulator data tree matches DATABASE.md §1 exactly.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
