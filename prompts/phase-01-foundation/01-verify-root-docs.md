# Prompt 01-01 — Verify the root docs are the single source of truth

**Phase:** phase-01-foundation · **Objective (single):** Confirm PRD/AGENTS/ARCHITECTURE/SECURITY/DESIGN_SYSTEM/CODE_STYLE/DATABASE/API/TESTING agree with each other before any code exists.

## Read first
- `PRD.md`
- `AGENTS.md`
- `ARCHITECTURE.md`
- `SECURITY.md`
- `DATABASE.md`
- `API.md`
- `TESTING.md`

## Do
1. Cross-check: stack names, collection names, route names, env-var names, and quota numbers are identical everywhere.
2. List every contradiction found; fix the doc (docs first), never silently pick a side in code.
3. Confirm the no-billing / Spark-only constraint and "build from scratch, never reference *-old/" rule are stated consistently.


## Verify before claiming done
- A written consistency report exists listing each checked term and its occurrences.
- Zero unresolved contradictions remain.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
