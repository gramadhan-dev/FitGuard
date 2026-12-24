# Prompt 07-10 — Audit security headers

**Phase:** phase-07-security-hardening · **Objective (single):** Verify the full header set on success AND error responses.

## Read first
- `SECURITY.md §5`

## Do
1. CSP, nosniff, frame denial, referrer policy, HSTS (prod) checked per route.


## Verify before claiming done
- Header dumps attached; missing header = blocker.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
