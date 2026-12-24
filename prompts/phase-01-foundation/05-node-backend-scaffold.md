# Prompt 01-05 — Scaffold the Node.js + TypeScript backend

**Phase:** phase-01-foundation · **Objective (single):** Create a minimal Express+TS backend with /health endpoint, central error handler, env-only config, ESLint/Prettier — no business routes yet.

## Read first
- `ARCHITECTURE.md`
- `API.md conventions`
- `CODE_STYLE.md (TypeScript)`
- `SECURITY.md §1,§5,§6`

## Do
1. Config module reads env only (PORT, NODE_ENV, ALLOWED_ORIGINS, MODEL_DIR, FIREBASE_SERVICE_ACCOUNT_JSON); missing required env fails fast with a clear message.
2. Add security headers + CORS allowlist middleware now (hardened in phase-07 audit).
3. Debug/verbose behaviour strictly behind NODE_ENV=development.


## Verify before claiming done
- npm run build passes; GET /health returns ok with modelLoaded:false; no secrets in repo (gitleaks clean).
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
