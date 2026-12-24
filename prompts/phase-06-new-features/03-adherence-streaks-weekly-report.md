# Prompt 06-03 — NEW: adherence streaks + weekly report

**Phase:** phase-06-new-features · **Objective (single):** Compute taken/missed streaks and a weekly adherence summary from doses docs, shown on Medication + Home.

## Read first
- `DATABASE.md doses/dailySummaries`
- `PRD.md §6.3`

## Do
1. Follows the §15 summary rule: transactions + bounded recompute; no whole-history scans.


## Verify before claiming done
- Fixture week (mixed taken/missed/offline edits) renders correct streaks.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
