# FitGuard — Testing Strategy

Rule: **verify, then claim.** Every prompt's definition of done requires
the listed tests passing with output evidence. Emulator-first: nothing in
this strategy requires Blaze, billing, or production traffic.

## Test layers

| Layer | Where | Covers |
|---|---|---|
| Rules unit tests | Firebase Emulator (Auth+Firestore), `@firebase/rules-unit-testing` | Owner-only access, field validation ranges, predictions read-only for clients, default-deny |
| Backend unit/integration | Node test runner + supertest against Emulator (Admin SDK → emulator host) | Auth middleware (valid/expired/forged token), admin claim guard, schema validation, rate limit 429, CORS allowlist, security headers, error body shape |
| Android unit tests | JUnit + coroutines-test | ViewModels, repositories (fake Firestore/backend), calculators (BMI, summaries, streaks), offline queue/backoff |
| Android UI tests | Compose UI test (key flows only) | Onboarding, log glucose, medication taken, prediction result rendering, large-text mode layout |
| ML parity tests | Python + Node | Keras vs TF.js output tolerance; scaler round-trip; model-card metrics reproduced from the exported artifact |
| Security audit | `SECURITY.md` §9 checklist + gitleaks + `npm audit` | Phase gates and pre-deploy |

## Per-feature minimums

- **Auth:** sign-up/in/out, email verification gate, password-reset flow
  (Firebase built-ins), backend rejects missing/expired/forged tokens.
- **Firestore data:** create/read/update/delete own docs; cross-user denied;
  range validation (glucose 20–600 etc.) denied; pagination works.
- **Medication:** schedule → reminder fires (Robolectric/manual device
  check documented), taken/missed updates streak + summary transaction.
- **Backend predict:** happy path writes prediction doc + returns label;
  diagnosed-user rejection; invalid input 400; rate-limit 429; model
  missing → 503 (client queues).
- **New features:** Health Connect import dedupes by day; insights never
  contradict summary docs; export CSV matches own subcollections exactly.
- **Quota behaviour:** queue survives offline; quota-failure shows
  local-only banner; backoff caps (no retry storm).

## Environments & data

- Emulator Suite for Rules/backend integration; seed data script is
  emulator-only (never run against prod).
- ML tests use the public Pima CSV only.
- CI (GitHub Actions): Android build+unit tests, backend tests, Rules
  emulator tests, ML parity test if artifact changed, secret scan.
  (Cloud Build is billing-gated — excluded.)

## Phase gates (see `prompts/`)

Each phase ends with `90-phase-consistency-check.md`: run that phase's
tests, the `SECURITY.md` §9 subset, and a docs-vs-code consistency review
(collections, routes, env vars, feature flags). Only then may the cleanup
prompt delete phase-obsolete files (dry-run list first, never source/docs/
secrets templates).

## Exit criteria (whole project)

1. All layers above green in CI on a clean checkout.
2. Full security audit (`SECURITY.md` §9) signed off with evidence.
3. Quota + storage model documented and within Spark limits for the pilot.
4. Manual device pass: complete one full day of logging offline, sync,
   prediction, reminder, export — on a real Android device, large-text on.
