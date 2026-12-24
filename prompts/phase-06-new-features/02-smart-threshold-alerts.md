# Prompt 06-02 — NEW: smart at-log-time threshold alerts

**Phase:** phase-06-new-features · **Objective (single):** After saving a glucose/BP reading, show a calm on-device notice when it crosses user-configured thresholds.

## Read first
- `PRD.md §6.6`
- `DESIGN_SYSTEM.md §1.6,§7`

## Do
1. Thresholds editable in Profile; copy suggests an action, never diagnoses; no push/server involved.


## Verify before claiming done
- Boundary tests: below/at/above threshold; alert suppressed for duplicate saves.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
