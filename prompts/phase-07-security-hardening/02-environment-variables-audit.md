# Prompt 07-02 — Audit environment variables

**Phase:** phase-07-security-hardening · **Objective (single):** Inventory every env var (backend + CI + local) against ARCHITECTURE/API/SECURITY docs; remove unused ones.

## Read first
- `SECURITY.md §1`
- `API.md external services`

## Do
1. .env.example lists exactly the used names; host/CI secrets match; nothing secret-like in the Android app.


## Verify before claiming done
- Inventory table committed; missing/extra vars = 0.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
