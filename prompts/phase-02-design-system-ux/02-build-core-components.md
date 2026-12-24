# Prompt 02-02 — Build the 8 core components

**Phase:** phase-02-design-system-ux · **Objective (single):** Implement PrimaryButton, QuickAddRow, StatCard, GoalRing, MedicationRow, InsightCard, InfoBanner, LabeledField as reusable Compose components.

## Read first
- `DESIGN_SYSTEM.md §4-6`
- `CODE_STYLE.md (Kotlin)`

## Do
1. Every component: ≥48dp targets, icon+label (never colour alone), 150-250ms motion, contentDescription for screen readers.
2. Preview each component in normal and large-text modes.


## Verify before claiming done
- Component previews pass the DESIGN_SYSTEM §8 accessibility checklist.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
