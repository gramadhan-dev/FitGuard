# Prompt 08-90 — Phase 08 consistency check

**Phase:** phase-08-testing-qa · **Objective (single):** Confirm TESTING.md exit criteria are met or explicitly waived; docs match actual test landscape.

## Read first
- `TESTING.md`
- `All test suites`

## Do
1. Clean-checkout CI run reproduced.


## Verify before claiming done
- Report signed off.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
