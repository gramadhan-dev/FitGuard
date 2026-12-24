# Prompt 01-90 — Phase 01 consistency check

**Phase:** phase-01-foundation · **Objective (single):** Verify phase-01 outputs against all root docs and the SECURITY.md §9 subset (secrets, env vars, exposed files).

## Read first
- `All root docs`
- `SECURITY.md §9`

## Do
1. Re-run prompt 01 checks; confirm repo tree, project ids, and env names match docs.
2. Run secret scan; confirm .gitignore covers .env/*.jks/service-account JSON.
3. Record pass/fail evidence in the phase report.


## Verify before claiming done
- Consistency report signed off; failures fixed in docs or scaffold, not ignored.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
