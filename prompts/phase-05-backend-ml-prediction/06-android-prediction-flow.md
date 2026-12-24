# Prompt 05-06 — Wire the Android prediction flow

**Phase:** phase-05-backend-ml-prediction · **Objective (single):** Prediction screen (only for not-diagnosed users): prefilled inputs, edit, send with ID token, queue offline, render probability+label+disclaimer+cohort warning.

## Read first
- `PRD.md §6.5`
- `DESIGN_SYSTEM.md InfoBanner`
- `API.md`

## Do
1. Offline: request queued with capped backoff; result appears after sync; never block logging on prediction.


## Verify before claiming done
- Flow tested online/offline; diagnosed-user test devices never see the feature.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
