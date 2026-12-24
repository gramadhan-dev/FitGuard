# Prompt 05-05 — Implement POST /api/v1/predict

**Phase:** phase-05-backend-ml-prediction · **Objective (single):** Backend loads the TF.js artifact at startup; endpoint verifies token, checks diagnosed-status, validates/sanitizes, rate-limits, infers, writes the prediction via Admin SDK.

## Read first
- `API.md POST /predict`
- `SECURITY.md §2-5`
- `DATABASE.md predictions`

## Do
1. Model missing at startup → /health reports modelLoaded:false and predict returns 503 (client queues).
2. Diagnosed user (profile check via Admin SDK) → 422 already_diagnosed.


## Verify before claiming done
- Integration tests: happy path writes doc + returns label/version; 400/401/422/429/503 paths verified.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
