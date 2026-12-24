# Prompt 05-90 — Phase 05 consistency check

**Phase:** phase-05-backend-ml-prediction · **Objective (single):** Verify API contract, model card, artifact version, and PRD prediction gating all agree; re-run parity + endpoint tests.

## Read first
- `API.md`
- `PRD.md §6.5`
- `ml/model-card.md`

## Do
1. Confirm DATABASE.md prediction fields == backend writes == client reads.
2. Confirm no other ML model/feature exists in the codebase (only prediction).


## Verify before claiming done
- Evidence attached; mismatches fixed doc-first.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
