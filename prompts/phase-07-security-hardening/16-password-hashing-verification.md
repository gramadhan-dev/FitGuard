# Prompt 07-16 — Verify password hashing is delegated to Firebase Auth

**Phase:** phase-07-security-hardening · **Objective (single):** Prove no code stores/hashes/transmits passwords outside Firebase Auth SDKs.

## Read first
- `SECURITY.md §2`

## Do
1. Codebase search for password handling/logging; confirm backend never receives passwords.


## Verify before claiming done
- Signed statement + grep evidence; any hit = blocker.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
