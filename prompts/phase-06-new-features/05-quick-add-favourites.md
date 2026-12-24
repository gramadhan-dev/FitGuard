# Prompt 06-05 — NEW: quick-add favourites & recent meals

**Phase:** phase-06-new-features · **Objective (single):** One-tap re-add of recent meals and favourite water/activity entries from the Log tiles.

## Read first
- `PRD.md §6.2`
- `DESIGN_SYSTEM.md QuickAddRow`

## Do
1. Favourites derived from own meals collection only; pagination limits respected.


## Verify before claiming done
- Two-user emulator test: favourites never cross users.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
