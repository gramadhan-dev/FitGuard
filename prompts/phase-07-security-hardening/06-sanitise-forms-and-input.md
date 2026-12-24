# Prompt 07-06 — Audit form sanitization/validation

**Phase:** phase-07-security-hardening · **Objective (single):** Fuzz every form + endpoint schema: types, ranges, lengths, unknown fields, markup injection.

## Read first
- `SECURITY.md §4`
- `API.md conventions`

## Do
1. Client and backend validation matrices compared; discrepancies fixed doc-first.


## Verify before claiming done
- Fuzz/validation test results attached; no 500s on hostile input.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
