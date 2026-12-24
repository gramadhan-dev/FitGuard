# Prompt 06-91 — Phase 06 cleanup (gated)

**Phase:** phase-06-new-features · **Objective (single):** Delete feature-flag leftovers and superseded fixture data from phase 06.

## Read first
- `Phase 06 consistency report`

## Do
1. Dry-run list first; delete only approved items; re-run affected tests.


## Verify before claiming done
- All phase-06 tests still green.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
