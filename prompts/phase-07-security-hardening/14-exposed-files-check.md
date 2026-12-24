# Prompt 07-14 — Check for exposed files

**Phase:** phase-07-security-hardening · **Objective (single):** Scan repo and deploy artifacts for .env, keystores, service-account JSON, backups, datasets.

## Read first
- `SECURITY.md §6,§9`

## Do
1. Check web-copyable paths on the chosen free host too, not just git.


## Verify before claiming done
- Scan output clean; any hit rotated + removed + documented.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
