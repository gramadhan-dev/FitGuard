# Prompt 03-06 — Configure App Check (debug provider, dev only)

**Phase:** phase-03-firebase-data-security · **Objective (single):** Register the debug provider for emulator/device development; document that production enforcement waits for Play distribution (owner decision).

## Read first
- `SECURITY.md §7`
- `ARCHITECTURE.md`

## Do
1. Document enforcement state honestly in README/thesis notes — do not claim production App Check protection for the sideload pilot.


## Verify before claiming done
- Dev builds run with debug attestation; docs state production is Rules-guarded.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
