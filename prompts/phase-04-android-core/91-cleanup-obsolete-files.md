# Prompt 04-91 — Phase 04 cleanup (gated)

**Phase:** phase-04-android-core · **Objective (single):** Delete phase-04 mock/fake repositories and superseded placeholder screens.

## Read first
- `Phase 04 consistency report`

## Do
1. Dry-run list first; delete only items proven unused (build + tests after).
2. Never delete real repositories, strings, or test fixtures still referenced.


## Verify before claiming done
- assembleDebug + tests green after cleanup.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
