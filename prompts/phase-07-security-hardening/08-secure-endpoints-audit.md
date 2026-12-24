# Prompt 07-08 — Audit endpoint security posture

**Phase:** phase-07-security-hardening · **Objective (single):** TLS/body-cap/error-shape review for every route.

## Read first
- `SECURITY.md §5`
- `API.md`

## Do
1. Oversized body rejected; errors generic; no stack/drive-by leakage in any response sample.


## Verify before claiming done
- Sampled responses archived as evidence.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
