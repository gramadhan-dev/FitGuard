# Prompt 07-12 — Update all dependencies

**Phase:** phase-07-security-hardening · **Objective (single):** Refresh Android (BoM/Gradle), npm, and Python deps; run audits; fix breaking changes minimally.

## Read first
- `SECURITY.md §8`
- `CODE_STYLE.md lockfiles`

## Do
1. Commit lockfiles; note any major-version jumps + migration notes.


## Verify before claiming done
- npm audit + Gradle checks: no critical/high; full test suite green.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
