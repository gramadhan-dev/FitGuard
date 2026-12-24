# Prompt 07-15 — Audit Firestore security posture

**Phase:** phase-07-security-hardening · **Objective (single):** Re-verify Rules default-deny, indexes, query pagination, and Admin-SDK-only prediction writes.

## Read first
- `SECURITY.md §7`
- `DATABASE.md`

## Do
1. Emulator adversarial suite re-run; confirm no client path can write predictions.


## Verify before claiming done
- Evidence attached; findings fixed Rules-first.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
