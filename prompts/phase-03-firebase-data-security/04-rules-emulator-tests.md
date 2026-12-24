# Prompt 03-04 — Test Security Rules in the emulator

**Phase:** phase-03-firebase-data-security · **Objective (single):** Prove owner-only access and validation with rules-unit tests.

## Read first
- `TESTING.md`
- `SECURITY.md §9`

## Do
1. Cases: owner CRUD ok; other-user read/write denied; unauthenticated denied; out-of-range field denied; client write to predictions denied.
2. Run in CI (GitHub Actions) against emulators.


## Verify before claiming done
- Test output green and attached; failures fixed in Rules, not tests weakened.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
