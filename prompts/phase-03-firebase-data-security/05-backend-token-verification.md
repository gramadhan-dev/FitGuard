# Prompt 03-05 — Add Firebase token verification to the backend

**Phase:** phase-03-firebase-data-security · **Objective (single):** Implement requireAuth middleware (Admin SDK verifyIdToken) and wire it to a protected probe route.

## Read first
- `API.md conventions`
- `SECURITY.md §2-3`
- `ARCHITECTURE.md`

## Do
1. Backend derives uid ONLY from the verified token; expired/forged/missing → 401/403 typed errors.
2. Service-account credentials from env only; never logged.


## Verify before claiming done
- Integration tests: valid token passes; expired/forged/missing fail; cross-user probe impossible.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
