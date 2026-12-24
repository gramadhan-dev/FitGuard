# Prompt 07-04 — Audit authentication end-to-end

**Phase:** phase-07-security-hardening · **Objective (single):** Verify Firebase-Auth-only design: no password handling in our code, token verification everywhere required.

## Read first
- `SECURITY.md §2`
- `API.md auth flow`

## Do
1. Grep for password storage/logging/console leaks; test expired/forged tokens.


## Verify before claiming done
- Audit findings = 0 blockers; evidence attached.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
