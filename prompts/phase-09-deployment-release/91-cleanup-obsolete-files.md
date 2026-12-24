# Prompt 09-91 — Phase 09 cleanup (gated)

**Phase:** phase-09-deployment-release · **Objective (single):** Delete deployment scratch (temp keys copies must be rotated/destroyed per runbook, build intermediates, obsolete candidates).

## Read first
- `Phase 09 consistency report`
- `Runbook`

## Do
1. Dry-run list first; keystore/service-account handling per SECURITY.md — never commit, never casually delete the only copy.


## Verify before claiming done
- Final scan clean; release artifacts intact.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
