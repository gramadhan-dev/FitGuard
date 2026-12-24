# Prompt 09-90 — Phase 09 consistency check (release gate)

**Phase:** phase-09-deployment-release · **Objective (single):** Full SECURITY.md §9 audit against the LIVE deployment + TESTING.md exit criteria.

## Read first
- `SECURITY.md §9`
- `TESTING.md exit criteria`

## Do
1. Live endpoint/header/CORS/rate-limit probes; secret scan of repo + artifacts.


## Verify before claiming done
- Release signed off or blocked with reasons.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
