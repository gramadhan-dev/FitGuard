# Prompt 09-01 — Build the signed Android release (sideload pilot)

**Phase:** phase-09-deployment-release · **Objective (single):** Produce a signed, debuggable=false release APK and verify it on a clean device (no Play Console payment).

## Read first
- `SECURITY.md §6`
- `ARCHITECTURE.md environments`

## Do
1. Keystore lives outside git (local/CI secret); document custody + backup by owner.
2. Re-verify Firebase config points at fitguard-prod.


## Verify before claiming done
- Release APK installs and passes the phase-08 smoke scenario; debug flags verified off.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
