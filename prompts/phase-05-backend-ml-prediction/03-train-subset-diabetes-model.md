# Prompt 05-03 — Train the diabetes prediction model (subset features)

**Phase:** phase-05-backend-ml-prediction · **Objective (single):** In ml/, train on Pima diabetes.csv using ONLY collectable features (Age, Glucose, BloodPressure, BMI, optional Pregnancies + family-history flag); benchmark LR vs ANN vs RF.

## Read first
- `PRD.md §6.5`
- `DATABASE.md predictions inputs`
- `TESTING.md (ML)`

## Do
1. Clean zero-as-missing with medians; standardize; stratified split; report metrics per model incl. the subset-vs-8-feature accuracy delta honestly.
2. Record dataset version, seeds, and cleaning steps in ml/model-card.md.


## Verify before claiming done
- Metrics reproduced from a clean re-run; model card states cohort limits (women ≥21, Pima) and that this is screening, not diagnosis.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
