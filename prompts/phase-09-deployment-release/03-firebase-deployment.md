# Prompt 09-03 — Deploy Firebase Rules, indexes, and Hosting

**Phase:** phase-09-deployment-release · **Objective (single):** Deploy firestore.rules + indexes to fitguard-prod via firebase-tools in CI; publish the privacy-policy page to Hosting.

## Read first
- `DATABASE.md`
- `SECURITY.md §7`
- `TESTING.md CI`

## Do
1. Deploy rules/indexes ONLY after emulator tests pass in CI; no manual console edits (drift = blocker).
2. Hosting page reviewed for accurate data-handling claims.


## Verify before claiming done
- firebase deploy output + live rules test against prod with test accounts attached.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
