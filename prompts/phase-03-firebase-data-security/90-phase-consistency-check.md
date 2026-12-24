# Prompt 03-90 — Phase 03 consistency check

**Phase:** phase-03-firebase-data-security · **Objective (single):** Compare implemented schema/Rules/indexes/token-auth against DATABASE.md, API.md and SECURITY.md §9 subset.

## Read first
- `DATABASE.md`
- `API.md`
- `SECURITY.md §9`

## Do
1. Re-run Rules tests + backend auth tests; verify env-var names match docs.


## Verify before claiming done
- Report signed off with test evidence.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
