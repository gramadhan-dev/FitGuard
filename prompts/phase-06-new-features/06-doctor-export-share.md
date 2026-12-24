# Prompt 06-06 — NEW: doctor-visit export

**Phase:** phase-06-new-features · **Objective (single):** Generate a shareable CSV (and plain-text summary) for a chosen date range via the Android share sheet.

## Read first
- `PRD.md §6.4`
- `DATABASE.md §5`

## Do
1. Range capped (e.g. ≤90 days) to bound reads; file contains only caller data; no cloud upload of the export.


## Verify before claiming done
- Export diffed against emulator fixtures; oversized range rejected with explanation.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
