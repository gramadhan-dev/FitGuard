# Prompt 04-04 — Implement glucose + blood pressure logging

**Phase:** phase-04-android-core · **Objective (single):** Single-purpose log screen writing healthRecords with range validation matching Rules/API.

## Read first
- `DATABASE.md healthRecords`
- `PRD.md §6.2`
- `DESIGN_SYSTEM.md LabeledField`

## Do
1. Numeric keyboards, units shown, last-value prefill optional; invalid input explained inline without data loss.


## Verify before claiming done
- Emulator round-trip + range-validation tests (client and Rules) pass.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
