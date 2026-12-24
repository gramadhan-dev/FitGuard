# Prompt 02-90 — Phase 02 consistency check

**Phase:** phase-02-design-system-ux · **Objective (single):** Verify tokens/components/navigation/onboarding against DESIGN_SYSTEM.md and PRD.md; re-check contrast + large-text on every screen.

## Read first
- `DESIGN_SYSTEM.md`
- `PRD.md`

## Do
1. Screenshot every screen in light, dark, large-text; fix clippings.
2. Confirm exactly 4 nav destinations and ≤1 primary action per screen.


## Verify before claiming done
- Evidence attached; violations fixed or explicitly waived by owner.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
