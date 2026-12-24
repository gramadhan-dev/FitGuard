# Prompt 09-06 — Handover docs + thesis evidence pack

**Phase:** phase-09-deployment-release · **Objective (single):** Assemble final README/runbook and the evidence the thesis needs (architecture, audit report, quota model, deployment notes) — claims matching reality.

## Read first
- `All root docs`
- `Phase reports 01-09`

## Do
1. Every thesis claim traced to evidence; Spark limits and emulator-testing limitation stated plainly.


## Verify before claiming done
- Evidence pack index complete; no claim without a source.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
