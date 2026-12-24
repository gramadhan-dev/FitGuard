# Prompt 05-02 — Protect admin routes and audit them

**Phase:** phase-05-backend-ml-prediction · **Objective (single):** Implement requireAdmin (token + admin claim) for /api/v1/admin/* and audit-log every admin action.

## Read first
- `API.md admin routes`
- `SECURITY.md §3`

## Do
1. Non-admin valid user → 403; no token → 401; admin actions write audit records (who/when/what, no health payloads).
2. Claims are set only via backend Admin SDK with operator credential; never self-grant.


## Verify before claiming done
- Integration tests for 401/403/200 paths + audit record exists.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
