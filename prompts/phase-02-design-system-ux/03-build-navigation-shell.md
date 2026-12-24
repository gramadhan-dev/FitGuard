# Prompt 02-03 — Build the four-tab navigation shell

**Phase:** phase-02-design-system-ux · **Objective (single):** Wire Home / Log / Medication / Profile bottom navigation with one primary action per screen and progressive disclosure.

## Read first
- `DESIGN_SYSTEM.md §1,§5`
- `PRD.md`

## Do
1. Log tab = five large tiles only; each opens a single-purpose screen (built in phase-04).
2. Prediction entry appears in Profile/Health only per PRD gating.


## Verify before claiming done
- Navigation reachable one-handed; screen-reader order logical; no screen has >1 primary button.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
