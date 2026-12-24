# Prompt 07-13 — Remove unused packages

**Phase:** phase-07-security-hardening · **Objective (single):** Delete orphaned dependencies across Android/backend/ML with build-verified evidence.

## Read first
- `SECURITY.md §8`
- `CODE_STYLE.md`

## Do
1. Each removal proven by rebuild+tests; keep the list in the phase report.


## Verify before claiming done
- Builds/tests green; dependency count delta recorded.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
