# Prompt 02-91 — Phase 02 cleanup (gated)

**Phase:** phase-02-design-system-ux · **Objective (single):** Delete superseded design drafts/exports from phase 02 after consistency passes.

## Read first
- `Phase 02 consistency report`

## Do
1. Dry-run deletion list first with justifications; delete only approved items.
2. Never delete DESIGN_SYSTEM.md, theme/component source, or brand assets in use.


## Verify before claiming done
- Build still passes; no referenced asset missing.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
