# Prompt 09-05 — Monitoring, quota alerts, and incident runbook

**Phase:** phase-09-deployment-release · **Objective (single):** Wire Crashlytics/Analytics, define daily Firebase-usage checks, quota-trip response, secret-rotation and rollback procedures.

## Read first
- `SECURITY.md §10`
- `DATABASE.md §4`

## Do
1. Runbook names owners per team division (Cloud owns quotas/alerts).


## Verify before claiming done
- Runbook reviewed in a tabletop drill; alert recipients confirmed.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
