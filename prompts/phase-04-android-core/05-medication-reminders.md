# Prompt 04-05 — Implement medications + on-device reminders

**Phase:** phase-04-android-core · **Objective (single):** Medication CRUD, schedule times, WorkManager/AlarmManager reminders, taken/missed marking updating doses/{dateId} and streaks.

## Read first
- `DATABASE.md medications/doses`
- `PRD.md §6.3`
- `SECURITY.md (no server scheduler exists — on-device only)`

## Do
1. Reminders fire offline; device reboot reschedules (boot receiver).
2. Snooze + grace period behaviour (new feature) implemented here; adherence strip reflects taken/missed.


## Verify before claiming done
- Device/emulator test: reminder fires at set time offline; taken/missed persists after sync.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
