# Prompt 07-09 — Audit CORS settings

**Phase:** phase-07-security-hardening · **Objective (single):** Verify allowlist-only CORS (no wildcard reflection) with preflight tests.

## Read first
- `SECURITY.md §5`
- `API.md`

## Do
1. Test: allowed origin ok, unknown origin blocked, credentials never wildcarded.


## Verify before claiming done
- curl evidence attached.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
