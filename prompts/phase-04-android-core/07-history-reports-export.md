# Prompt 04-07 — Implement history, charts, and data export

**Phase:** phase-04-android-core · **Objective (single):** Paginated history lists, simple trend charts over dailySummaries, and client-side CSV export of own data.

## Read first
- `DATABASE.md §2,§5`
- `PRD.md §6.4`
- `DESIGN_SYSTEM.md StatCard/InsightCard`

## Do
1. Queries always limited/paginated; charts read summaries, not raw scans.
2. Export contains ONLY the caller data (verify by emulator two-user test).


## Verify before claiming done
- Export file diffed against emulator data; pagination tested at boundaries.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
