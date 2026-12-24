# Prompt 08-04 — End-to-end UX + accessibility pass

**Phase:** phase-08-testing-qa · **Objective (single):** Full-day scenario on a real device: offline logging → sync → reminder → prediction → export; large-text + screen reader pass.

## Read first
- `PRD.md`
- `DESIGN_SYSTEM.md §8`
- `TESTING.md exit criteria`

## Do
1. Record device, Android version, steps, and any defect with screenshot.


## Verify before claiming done
- Signed QA report; P0 defects = 0.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
