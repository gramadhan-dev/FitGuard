# Prompt 07-07 — Audit rate limiting

**Phase:** phase-07-security-hardening · **Objective (single):** Load-test each limiter (global + /predict strict) and confirm 429 + Retry-After behaviour.

## Read first
- `SECURITY.md §5`
- `API.md conventions`

## Do
1. Confirm limits are per-user AND per-IP where required; legitimate burst (offline queue flush) not punished.


## Verify before claiming done
- Load test output attached.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
