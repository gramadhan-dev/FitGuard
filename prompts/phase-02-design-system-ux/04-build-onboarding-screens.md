# Prompt 02-04 — Build welcome + onboarding screens (UI only)

**Phase:** phase-02-design-system-ux · **Objective (single):** Welcome screen, auth entry, and profile setup screens per PRD §6.1 — static/UI state only, no backend calls yet.

## Read first
- `PRD.md §6.1`
- `DESIGN_SYSTEM.md`
- `CODE_STYLE.md (strings)`

## Do
1. All copy in strings.xml (id + en); large-text mode fits without clipping.
2. Diabetes-status question included (drives prediction gating later) with plain-language explanations.


## Verify before claiming done
- UI walkthrough recorded/screenshot; accessibility checklist (§8) passes per screen.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
