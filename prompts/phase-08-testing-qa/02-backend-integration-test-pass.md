# Prompt 08-02 — Backend integration-test pass

**Phase:** phase-08-testing-qa · **Objective (single):** Exercise every endpoint incl. error paths against the emulator.

## Read first
- `TESTING.md`
- `API.md`

## Do
1. Auth matrix, validation matrix, rate limit, CORS, headers, admin paths.


## Verify before claiming done
- Suite green in CI; evidence attached.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
