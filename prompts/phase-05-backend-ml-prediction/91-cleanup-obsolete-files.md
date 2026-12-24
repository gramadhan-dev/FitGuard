# Prompt 05-91 — Phase 05 cleanup (gated)

**Phase:** phase-05-backend-ml-prediction · **Objective (single):** Delete losing benchmark model files and EDA scratch exports; keep the winning artifact, scaler, training script, and model card.

## Read first
- `Phase 05 consistency report`

## Do
1. Dry-run list first; verify backend still loads the shipped artifact after cleanup.


## Verify before claiming done
- Cold-start backend loads model; parity test still passes.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
