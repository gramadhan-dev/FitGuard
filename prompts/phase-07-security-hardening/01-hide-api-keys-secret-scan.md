# Prompt 07-01 — Hide API keys + scan git history for leaked secrets

**Phase:** phase-07-security-hardening · **Objective (single):** Run a secret scanner over tree and history; fix .gitignore/env handling so no key can be committed.

## Read first
- `SECURITY.md §1,§9`

## Do
1. Scanner: gitleaks (or equivalent) in CI on every push.
2. If anything leaked: rotate first, delete second, document incident.


## Verify before claiming done
- Scan output clean and attached.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
