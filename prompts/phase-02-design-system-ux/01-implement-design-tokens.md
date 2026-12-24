# Prompt 02-01 — Implement design tokens (colour + typography)

**Phase:** phase-02-design-system-ux · **Objective (single):** Encode DESIGN_SYSTEM.md tokens as Material 3 theme (light canonical, dark derived) and the type scale incl. large-text variant.

## Read first
- `DESIGN_SYSTEM.md §2-3`

## Do
1. Define colour tokens exactly as specified; verify text contrast ≥ WCAG AA by measurement, list results.
2. Type scale: Body 16sp default, large-text Body ≥20sp; tabular figures for numeric entry.


## Verify before claiming done
- Theme screenshots (light/dark/large-text) attached; contrast table passes AA.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
