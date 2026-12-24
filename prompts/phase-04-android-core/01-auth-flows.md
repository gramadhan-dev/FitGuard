# Prompt 04-01 — Implement authentication flows

**Phase:** phase-04-android-core · **Objective (single):** Sign-up, sign-in (email + Google), email verification gate, sign-out, password-reset via Firebase Auth built-ins.

## Read first
- `PRD.md §6.1`
- `API.md authentication flow`
- `SECURITY.md §2`
- `DESIGN_SYSTEM.md`

## Do
1. No password ever leaves the Firebase SDKs or is logged/stored by our code.
2. Health-data writes blocked until email verified (UX message + Rules).


## Verify before claiming done
- UI tests: happy path, wrong password, unverified state, reset flow.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
