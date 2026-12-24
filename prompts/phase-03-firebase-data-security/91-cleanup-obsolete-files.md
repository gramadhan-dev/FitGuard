# Prompt 03-91 — Phase 03 cleanup (gated)

**Phase:** phase-03-firebase-data-security · **Objective (single):** Delete emulator seed dumps/temp exports made obsolete by phase 03.

## Read first
- `Phase 03 consistency report`

## Do
1. Dry-run list first; delete only approved items. Never delete rules/indexes/config or seed SCRIPT (data dumps only).


## Verify before claiming done
- Emulator tests still pass after cleanup.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
