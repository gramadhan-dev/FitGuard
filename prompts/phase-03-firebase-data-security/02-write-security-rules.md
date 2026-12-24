# Prompt 03-02 — Write Firestore Security Rules

**Phase:** phase-03-firebase-data-security · **Objective (single):** Default-deny, owner-only Rules with field presence/type/range validation; predictions client-read-only.

## Read first
- `DATABASE.md §3`
- `SECURITY.md §3,§4,§7`
- `API.md schemas`

## Do
1. Mirror API validation ranges in Rules (e.g. glucose 20-600).
2. No cross-user paths exist in Rules — if a path needs another user, it needs a backend/admin design decision first.


## Verify before claiming done
- Rules deploy to emulator without errors; tests in next prompt.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
