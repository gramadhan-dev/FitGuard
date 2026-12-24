# Prompt 07-17 — Run the FULL security audit

**Phase:** phase-07-security-hardening · **Objective (single):** Execute SECURITY.md §9 end-to-end and sign off with evidence — make no mistakes means verify, then claim.

## Read first
- `SECURITY.md §9 (all)`

## Do
1. Every checklist line: evidence link or explicit N/A with reason.
2. Critical/high findings block deployment phases until fixed and re-audited.


## Verify before claiming done
- Audit report signed; zero blockers.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
