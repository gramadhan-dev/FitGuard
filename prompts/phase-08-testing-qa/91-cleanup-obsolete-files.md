# Prompt 08-91 — Phase 08 cleanup (gated)

**Phase:** phase-08-testing-qa · **Objective (single):** Delete disposable QA recordings/seed dumps; keep reports and fixtures.

## Read first
- `Phase 08 consistency report`

## Do
1. Dry-run list first; never delete suites, fixtures, or evidence reports.


## Verify before claiming done
- CI still green after cleanup.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
