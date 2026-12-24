# Prompt 06-04 — NEW: weekly insights card

**Phase:** phase-06-new-features · **Objective (single):** One plain-language insight per week (e.g. average glucose vs last week) computed on-device from dailySummaries.

## Read first
- `PRD.md §6.4`
- `DESIGN_SYSTEM.md InsightCard`

## Do
1. Insight text generated from templates; numbers traceable to summary docs; hide when data insufficient ("Log a few more days").


## Verify before claiming done
- Fixture summaries produce expected sentences in id+en.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
