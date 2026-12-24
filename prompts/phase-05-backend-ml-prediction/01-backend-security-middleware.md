# Prompt 05-01 — Harden backend middleware

**Phase:** phase-05-backend-ml-prediction · **Objective (single):** Security headers, CORS allowlist, body-size caps, rate limiting, and central typed error handling on the Node backend.

## Read first
- `SECURITY.md §4-6`
- `API.md conventions`

## Do
1. Helmet-equivalent headers on EVERY response incl. errors; CORS from ALLOWED_ORIGINS only.
2. Rate limiters: global + strict limiter exported for /predict.


## Verify before claiming done
- curl checks: headers present, disallowed origin blocked, oversized body rejected, 429 trips under load test.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
