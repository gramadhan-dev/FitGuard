# Prompt 06-90 — Phase 06 consistency check

**Phase:** phase-06-new-features · **Objective (single):** Verify each new feature against its PRD §6.x clause; confirm no feature leaked scope (no sharing/upload/server-push creep).

## Read first
- `PRD.md`
- `DATABASE.md`
- `DESIGN_SYSTEM.md`

## Do
1. Re-run feature tests; update PRD status per feature.


## Verify before claiming done
- Signed-off report; scope creep either removed or doc-amended first.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
