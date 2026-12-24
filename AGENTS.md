# AGENTS.md — Instructions for AI Coding Agents

Read this file and the root docs it references **before** writing any code.
Order: `PRD.md` → `ARCHITECTURE.md` → `DATABASE.md` → `API.md` →
`SECURITY.md` → `DESIGN_SYSTEM.md` → `CODE_STYLE.md` → `TESTING.md`.

## Project rule #1: build from scratch

Recreate FitGuard fresh from these documents. **Never** read, copy, import,
or adapt anything in `fitguard-app-old/`, `fitguard-backend-old/`,
`fitguard-machine-learning-old/`, `prompts-old/`, `prompt-materials-old/`,
`assets-old/`, or `fitguard-thesis-old/`. If a requirement seems missing,
follow these root docs; if they conflict, stop and ask — do not mine the
old folders for answers.

## Stack (fixed — do not substitute without asking)

- **Mobile:** Kotlin, Jetpack Compose + Material 3, MVVM (ViewModel + StateFlow),
  Firebase Auth/Firestore/FCM, WorkManager, Health Connect (new features).
- **Backend:** Node.js + TypeScript + Express, Firebase Admin SDK,
  TensorFlow.js (`@tensorflow/tfjs-node`) serving the TF.js model artifact.
- **ML:** Python + TensorFlow/Keras training only; exports a TF.js
  LayersModel (model.json + weights) consumed directly by the backend.
  Only the diabetes prediction model exists — no other ML features.
- **Database/Auth:** Firebase (Firestore + Firebase Auth). **No MySQL/SQL.**
- **Google budget rule:** Firebase **Spark (no-billing) only**. Never enable
  Cloud Run, Cloud Functions, Cloud Build, GCS, Vertex AI, or Blaze.
  If a task seems to require them, stop and ask.

## Work one objective at a time

Prompts in `prompts/` are organised by phase and each file has exactly one
objective. Execute them in order; do not merge two prompts into one task.
After each phase, run that phase's `90-phase-consistency-check.md` prompt.
Only after it passes, run the phase cleanup prompt (dry-run list first) to
delete files that the phase made obsolete. Never delete source, docs,
secrets templates, or data that a later phase needs.

## Non-negotiable security rules

(Full detail in `SECURITY.md` — these are the short version.)

1. No API keys, tokens, service-account keys, or `.env` values in git —
   ever. `.env.example` lists names only.
2. No password handling by app/backend code. Firebase Auth only; the
   backend verifies ID tokens, never sees passwords.
3. Protect every admin route: valid token **and** admin custom claim.
4. Check user access on every request: users touch only their own data.
5. Sanitize/validate **all** inputs on client **and** backend.
6. Rate-limit auth-adjacent and prediction endpoints.
7. CORS: explicit origin allowlist, never `*` with credentials.
8. Security headers on every backend response; debug mode off in release.
9. Keep dependencies updated; remove unused packages; run the audit
   (`SECURITY.md` §9) before declaring any phase done.
10. Check for exposed files (`.env`, keystores, service-account JSON,
    backups) before every commit/deploy.

## Code conventions (detail in `CODE_STYLE.md`)

- Kotlin: official style, Compose-first, no callbacks leaking into UI state;
  business logic in ViewModels/repositories, never in composables.
- TypeScript: strict mode, no `any` without justification, typed DTOs at
  every boundary, errors as typed results — never stack traces to clients.
- Names must match the docs (`DATABASE.md` collections, `API.md` routes).
  Renaming a collection/route is a doc change first, code second.

## Definition of done (per prompt)

Code written **and**: relevant tests pass (`TESTING.md`), no new secrets or
exposed files, docs updated if behaviour changed, phase consistency check
run. "It compiles" is not done. If you cannot verify something, say so
explicitly instead of guessing — make no mistakes means *verify, then claim*.

## When in doubt

Ask one precise question naming the decision needed. Prefer the smallest
change that satisfies the prompt. Never add a dependency, service, or
feature that the docs don't mention without asking first.
