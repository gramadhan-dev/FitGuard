# Prompt 08-03 — ML parity + metrics QA

**Phase:** phase-08-testing-qa · **Objective (single):** Reproduce model-card metrics from the shipped TF.js artifact only.

## Read first
- `TESTING.md (ML)`
- `ml/model-card.md`

## Do
1. Keras-vs-TF.js tolerance test on held-out set; scaler round-trip; diagnosed-gating data path sanity.


## Verify before claiming done
- Numbers in model card == numbers from artifact; discrepancies = blocker.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
