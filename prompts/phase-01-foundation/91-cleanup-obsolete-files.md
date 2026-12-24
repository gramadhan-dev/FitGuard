# Prompt 01-91 — Phase 01 cleanup (gated)

**Phase:** phase-01-foundation · **Objective (single):** Delete only files made obsolete by phase 01 (superseded placeholder drafts, temp exports).

## Read first
- `Phase 01 consistency report`

## Do
1. Dry-run: list candidate deletions with one-line justification each; show the list before deleting anything.
2. Delete only approved obsolete files. NEVER delete root docs, firebase config, .env.example, or anything a later phase needs.


## Verify before claiming done
- git status shows only intended deletions; app/backend still build.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
