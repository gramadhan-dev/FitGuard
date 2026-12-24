# Prompt 08-01 — Android unit-test pass

**Phase:** phase-08-testing-qa · **Objective (single):** Bring ViewModel/repository/calculator coverage to the TESTING.md minimums.

## Read first
- `TESTING.md`
- `CODE_STYLE.md`

## Do
1. Fakes for Firestore/backend; dispatcher injection; summary-transaction logic covered.


## Verify before claiming done
- Test report with counts/coverage attached.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
