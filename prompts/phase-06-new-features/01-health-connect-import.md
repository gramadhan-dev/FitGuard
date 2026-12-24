# Prompt 06-01 — NEW: Health Connect import

**Phase:** phase-06-new-features · **Objective (single):** Import steps/weight/exercise from Health Connect into activityDays with source=healthConnect, deduplicated per day.

## Read first
- `PRD.md §6.2 (new)`
- `DATABASE.md activityDays`
- `Android permissions guidance`

## Do
1. Permission flow explains benefit in plain language; denial falls back to manual entry silently.
2. Re-import same day never double-counts (idempotent merge).


## Verify before claiming done
- Emulator/device test with sample Health Connect data; manual entry still works.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
