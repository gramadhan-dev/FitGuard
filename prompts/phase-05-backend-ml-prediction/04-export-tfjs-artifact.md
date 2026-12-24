# Prompt 05-04 — Export the TF.js artifact for the backend

**Phase:** phase-05-backend-ml-prediction · **Objective (single):** Export the winning model + scaler to TF.js (model.json + weights) with version + hash, into backend model/ via the export script.

## Read first
- `ARCHITECTURE.md ML pipeline`
- `CODE_STYLE.md (Python)`

## Do
1. Artifact is self-contained (no GCS, no downloads at runtime); scaler.json ships with means/stds + imputation medians.
2. Bump model version string; update model card.


## Verify before claiming done
- Parity test: Keras vs TF.js predictions match within tolerance on the test set.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
