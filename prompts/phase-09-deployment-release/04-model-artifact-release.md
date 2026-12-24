# Prompt 09-04 — Release the model artifact with the backend

**Phase:** phase-09-deployment-release · **Objective (single):** Version, hash, and ship model.json+weights+scaler.json+model card together; document rollback to previous version.

## Read first
- `ml/model-card.md`
- `API.md predict`
- `ARCHITECTURE.md`

## Do
1. Artifact hash recorded in runbook and exposed via /health modelVersion.


## Verify before claiming done
- Rollback drill: previous artifact redeployed and parity spot-check passes.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
