# Prompt 06-07 — NEW: full localisation + large-text mode

**Phase:** phase-06-new-features · **Objective (single):** Complete id/en string coverage and the large-text accessibility toggle across every screen.

## Read first
- `DESIGN_SYSTEM.md §1,§8`
- `CODE_STYLE.md (strings)`

## Do
1. No hardcoded user-facing strings remain (lint/grep evidence); large-text re-check of all screens.


## Verify before claiming done
- Switch language + large text on device: no clipping, no missing translations.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
