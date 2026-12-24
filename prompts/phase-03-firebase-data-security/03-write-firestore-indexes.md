# Prompt 03-03 — Commit Firestore indexes

**Phase:** phase-03-firebase-data-security · **Objective (single):** Define the composite/single-field indexes from DATABASE.md §2 in firestore.indexes.json.

## Read first
- `DATABASE.md §2`

## Do
1. Indexes cover: healthRecords/meals/predictions by createdAt desc; medications active+createdAt.
2. Every future query in PRD §6 must be satisfiable by these indexes + pagination.


## Verify before claiming done
- Emulator applies indexes cleanly; query plans match expectations.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
