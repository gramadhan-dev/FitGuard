# Prompt 01-03 — Set up Firebase dev+prod projects on Spark (no billing)

**Phase:** phase-01-foundation · **Objective (single):** Create fitguard-dev and fitguard-prod Firebase projects with Auth + Firestore (default DB) enabled, and record project ids in firebase/.firebaserc — without enabling any Blaze/GCP service.

## Read first
- `ARCHITECTURE.md §Deployment constraints`
- `DATABASE.md`

## Do
1. Enable only: Authentication (Email + Google providers), Cloud Firestore (default database), Hosting (prod).
2. Do NOT enable Cloud Storage, Functions, Cloud Run, or link any billing account.
3. Record project ids and regions in firebase/README; re-verify current Spark quotas on the pricing page and note the date checked.


## Verify before claiming done
- Console screenshots/settings list shows Spark plan on both projects.
- No deployment step so far requires a card or billing account.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
