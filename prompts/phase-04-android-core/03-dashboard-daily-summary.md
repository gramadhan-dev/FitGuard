# Prompt 04-03 — Build the dashboard with daily summaries

**Phase:** phase-04-android-core · **Objective (single):** Home screen reads dailySummaries (not raw logs) and maintains summary docs via client transactions.

## Read first
- `DATABASE.md §1,§4`
- `DESIGN_SYSTEM.md §5`

## Do
1. Transaction increments on log create/delete; bounded recompute on edit/delete; reconciliation recompute on stale day open (§15 of design doc in repo docs).
2. Offline queue with capped jittered backoff; local-only banner on repeated sync failure.


## Verify before claiming done
- Quota check: dashboard open ≈1 read; summary matches raw logs after create/edit/delete/offline-gap tests.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
