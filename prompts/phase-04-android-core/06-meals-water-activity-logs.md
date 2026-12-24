# Prompt 04-06 — Implement meal, water, and activity logging

**Phase:** phase-04-android-core · **Objective (single):** Meals (typed, calories/portion), waterDays per-day doc with quick-add, activityDays manual entry (steps/calories/exercises).

## Read first
- `DATABASE.md meals/waterDays/activityDays`
- `PRD.md §6.2`
- `DESIGN_SYSTEM.md QuickAddRow`

## Do
1. Water quick-add updates the per-day doc in one write; recent meals one-tap re-add (new feature).


## Verify before claiming done
- Per-day docs round-trip; daily summary totals match after each log type.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
