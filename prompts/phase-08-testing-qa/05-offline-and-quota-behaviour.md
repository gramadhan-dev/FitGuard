# Prompt 08-05 — Offline & quota-behaviour verification

**Phase:** phase-08-testing-qa · **Objective (single):** Verify queue/backoff/local-only banner and the quota model against emulator load simulation.

## Read first
- `DATABASE.md §4`
- `TESTING.md`

## Do
1. Simulated quota failure: entries kept locally, banner shows, sync resumes, no retry storm (request counts logged).


## Verify before claiming done
- Behaviour evidence attached; quota model updated if numbers moved.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
