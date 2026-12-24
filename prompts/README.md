# FitGuard — Prompt Library

Rewritten from scratch for the FitGuard rebuild. These prompts preserve the
*intent* of the previous prompt set (build feature-by-feature) but every
topic is re-expressed for THIS stack and these root docs. The old
React-Native-specific topics (NativeWind, Clerk, Zustand, Stream, Vision
Agents, PostHog) do not apply to a Kotlin/Firebase app and their slots are
repurposed — see the mapping in phase-00 below.

## How to use

- **Read first, every time:** 'AGENTS.md' in the repo root, then the docs
  named in the prompt's "Read first" list.
- **One objective per file.** Execute prompts in folder+number order. Do
  not merge prompts; do not skip the gates.
- **Phase gate:** '90-phase-consistency-check.md' must pass (with evidence)
  before '91-cleanup-obsolete-files.md' may delete anything. Cleanup is
  dry-run-list-first and never touches source, root docs, config, or
  evidence a later phase needs.
- **Security is woven in, not bolted on:** token verification, admin-route
  protection, input sanitization, rate limiting, CORS, security headers,
  debug-off, dependency updates, unused-package removal, exposed-file and
  leaked-secrets checks are explicit prompts (phase-05/07) and gate items
  (SECURITY.md §9). Passwords are hashed by Firebase Auth — our code never
  handles them.
- **No-billing rule:** Firebase Spark only on Google Cloud. Backend pilots
  run on a documented no-billing free host (phase-09 prompt 02).

## Phases

| Folder | Covers |
|---|---|
| phase-01-foundation | Docs verification, repo scaffold, Firebase Spark projects, Android + backend scaffolds |
| phase-02-design-system-ux | Design tokens, core components, navigation, onboarding UI, accessibility |
| phase-03-firebase-data-security | Firestore schema, Security Rules, indexes, emulator tests, token verification |
| phase-04-android-core | Auth, profile, dashboard, all logging, medication reminders, history/export |
| phase-05-backend-ml-prediction | Backend hardening, admin protection, TensorFlow training → TF.js → /predict |
| phase-06-new-features | Health Connect, smart alerts, streaks, insights, quick-add, doctor export, localisation |
| phase-07-security-hardening | One prompt per security-checklist item + full audit |
| phase-08-testing-qa | Unit/integration/parity/E2E passes, offline & quota behaviour |
| phase-09-deployment-release | Signed APK, no-billing backend deploy, Firebase deploy, model release, runbook, handover |

## Mapping from the previous prompt set (18 prompts → here)

| Old slot | New home |
|---|---|
| 01 nativewind setup | phase-02/01 design tokens (Material 3) + phase-01/04 scaffold |
| 02 design theme | phase-02/01 |
| 03 onboarding UI | phase-02/04 |
| 04 authentication UI | phase-02/04 + phase-04/01 |
| 05 clerk auth | phase-03/05 token verification + phase-04/01 (Firebase Auth) |
| 06 content system | phase-06/04 insights templates + PRD content rules |
| 07 language UI | phase-06/07 localisation |
| 08 zustand state | phase-04/03 (StateFlow + Firestore offline cache) |
| 09 bottom tab nav | phase-02/03 |
| 10 home UI | phase-04/03 |
| 11 lesson UI | phase-04/06-07 (logging/history instead of lessons) |
| 12 audio lesson UI | dropped (no lessons); slot → phase-04/05 reminders |
| 13 stream integration | dropped; slot → phase-06/01 Health Connect |
| 14 vision agents | dropped; slot → phase-05/03-05 TensorFlow prediction |
| 15 connection to UI | phase-05/06 Android prediction flow |
| 16 ai teacher improvements | dropped; slot → phase-03/04 rules tests |
| 17 live captions | dropped; slot → phase-06/02 smart alerts |
| 18 posthog analytics | phase-09/05 (Firebase Analytics/Crashlytics) |

Plus new: everything in phase-01/03/05/07/08/09 (Firebase, backend, ML,
security hardening, testing, deployment) — none of which the old set covered.
