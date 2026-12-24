# Prompt 07-90 — Phase 07 consistency check

**Phase:** phase-07-security-hardening · **Objective (single):** Confirm hardening changed no behaviour/contracts unintentionally (route shapes, error codes, docs).

## Read first
- `API.md`
- `SECURITY.md`
- `TESTING.md`

## Do
1. Full test suite re-run; diff docs vs actual middleware/config.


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
