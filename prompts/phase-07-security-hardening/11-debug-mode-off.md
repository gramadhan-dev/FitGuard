# Prompt 07-11 — Turn off debug mode everywhere (release)

**Phase:** phase-07-security-hardening · **Objective (single):** Verify production builds: backend NODE_ENV=production behaviour, Android release flags, no debug routes/endpoints.

## Read first
- `SECURITY.md §6`

## Do
1. Attempt to reach debug endpoints in prod config — must 404/be disabled.


## Verify before claiming done
- Release artifact inspection evidence attached.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
