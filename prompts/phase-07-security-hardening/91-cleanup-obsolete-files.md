# Prompt 07-91 — Phase 07 cleanup (gated)

**Phase:** phase-07-security-hardening · **Objective (single):** Delete audit scratch exports and temporary test payloads (never audit reports/evidence).

## Read first
- `Phase 07 consistency report`

## Do
1. Dry-run list first; scan again after cleanup for accidentally exposed scratch files.


## Verify before claiming done
- Re-scan clean; builds/tests green.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
