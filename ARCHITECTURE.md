# FitGuard — Architecture

Companion docs: `PRD.md` (what/why) · `DATABASE.md` (Firestore shape) ·
`API.md` (backend contract) · `SECURITY.md` (protection model).

## System overview

```
┌──────────────────────────── Android app (Kotlin / Compose) ───────────────────────────┐
│ UI (Compose, Material 3) ─ ViewModels (StateFlow) ─ Repositories                      │
│   ├─ Firebase Auth client            sign-in, token minting                           │
│   ├─ Firestore client (offline cache) all logs, direct under Security Rules           │
│   ├─ Retrofit/OkHttp client          ──► Node backend (prediction, privileged ops)    │
│   ├─ WorkManager/AlarmManager        medication reminders, threshold alerts (on-device)│
│   ├─ Health Connect                  steps/weight/exercise import                       │
│   └─ FCM receiver                    remote notifications (receive-only in v1)         │
└──────────────┬──────────────────────────────────────────────┬─────────────────────────┘
               │ ID token (Authorization: Bearer …)            │ SDK traffic
               ▼                                               ▼
┌─ Node.js backend (TypeScript/Express) ─┐        ┌─ Firebase (Spark, no billing) ───────┐
│ • verifyIdToken + role checks          │        │ Auth · Firestore (system of record)  │
│ • POST /api/v1/predict ─► TF.js model  │◄───────│ Security Rules · Indexes             │
│   (artifact loaded at startup,         │ Admin  │ Remote Config · App Check (dev)      │
│    versioned model.json + weights)     │ SDK    │ FCM · Hosting (privacy page, docs)   │
│ • privileged writes (predictions,      │        │ Crashlytics · Analytics              │
│   claims, links)                       │        └──────────────────────────────────────┘
│ • security headers, CORS, rate limits  │
└────────────────────────────────────────┘
        ▲
        │ offline training pipeline (Python/Keras) exports TF.js artifact + scaler.json
   ML workspace (not deployed): train → benchmark → export → parity test
```

## Components

### Android app
Single-activity Compose app, bottom navigation with **four** destinations
(Home, Log, Medication, Profile) — low clutter is a requirement (`PRD.md`).
Repositories own Firestore access; ViewModels expose immutable UI state;
the prediction screen calls the backend, queues the request offline, and
saves the returned result. Reminders and threshold alerts are generated
on-device (no server scheduler exists on Spark). Firestore offline
persistence is the local cache in v1 (no Room).

### Node.js backend (thin, stateless)
Exists only for what Firebase client-direct cannot do:
1. **Prediction inference** — loads the TF.js artifact once at startup;
   `POST /api/v1/predict` validates input, runs inference, writes the
   prediction record with the Admin SDK, returns probability/label/version.
2. **Privileged operations** — setting custom claims (e.g. future caregiver
   links), any cross-user aggregation, account-deletion execution.
3. **Service edge** — authentication/authorization checks, input
   sanitization, rate limiting, CORS, security headers (`API.md`, `SECURITY.md`).

It stores **no** user data of its own (Firestore is the system of record)
and holds **no** passwords. It needs a Firebase service account
(`FIREBASE_SERVICE_ACCOUNT_JSON` env, never committed).

### ML pipeline (offline)
Python/Keras notebook or script: load Pima `diabetes.csv`, clean
(zero-as-missing → median), **subset features only** (Age, Glucose,
BloodPressure, BMI, optional Pregnancies + family-history flag — see
`PRD.md` §6.5), benchmark logistic regression vs ANN vs random forest,
export winner + scaler to TF.js format. Output artifacts:
`model/model.json`, `model/weights.bin`, `model/scaler.json`,
`model/model-card.md`. The backend loads them at startup; a parity test
asserts Keras vs TF.js outputs match within tolerance (`TESTING.md`).

### Firebase (Spark only)
- **Auth:** email/password + Google. The backend verifies ID tokens.
- **Firestore:** default database only (the one free DB per project still
  applies per project). Projects: `fitguard-dev`, `fitguard-prod`.
- **Hosting:** static privacy-policy page (and docs if needed).
- **Remote Config:** prediction kill-switch/threshold override, goal
  defaults, feature flags for new features.
- **FCM:** receive-only in v1 (token registration; sending requires a
  server sender — phase 2 decision).
- **App Check:** debug provider in development; **not enforced** in the
  sideloaded pilot (Play Integrity needs Play distribution — owner decision).

## Deployment constraints (no billing — hard rule)

| Concern | Allowed | Forbidden (needs billing/Blaze) |
|---|---|---|
| Google services | Firebase Spark products above | Cloud Run, Cloud Functions, Cloud Build, GCS, Vertex AI, BigQuery, Scheduler, Pub/Sub |
| Backend hosting | Local/Docker for dev; a **no-billing free host** for pilot (evaluate at deploy time: e.g. Render Free container — sleeps; or Oracle Always Free VM — card verification, ops burden). Document the choice + cold-start behaviour | GCP services needing a billing account, incl. "free tier" GCP |
| Model artifact | Bundled with backend deployment; updates = redeploy backend | GCS/Firebase ML hosting (deprecated/Blaze) |
| CI | GitHub Actions (build, tests, emulator rules tests) | Cloud Build |

If a deployment target is found to require payment, that is a release
blocker to raise — not something to silently configure around.

## Environments

- **Local:** Android emulator/device, backend via `npm run dev`, Firebase
  Emulator Suite (Auth, Firestore), TF.js artifact from ML pipeline.
- **Dev:** `fitguard-dev` Firebase project + backend on the chosen free host.
- **Prod (pilot):** `fitguard-prod` Firebase project + backend on the chosen
  free host; sideloaded APK. Secrets via host env vars / GitHub secrets.

## Data flow (prediction)

1. User (not-diagnosed) opens Prediction, confirms/edits prefilled inputs
   (age, BMI from profile, latest glucose/BP).
2. App sends `POST /api/v1/predict` with Firebase ID token (queued offline).
3. Backend verifies token → validates + sanitizes → rate-limits → scales →
   TF.js inference → writes `users/{uid}/predictions/{autoId}` via Admin SDK.
4. Response `{probability, label, modelVersion, disclaimer}`; app shows
   screening copy + cohort warning when applicable.

## Key architectural decisions

1. **Firestore is the system of record; the backend is an inference/privilege
   edge, not a second database.** (Replaces MySQL entirely.)
2. **Client-direct for CRUD, backend for inference/privilege.** Rules guard
   the former; token + role checks guard the latter.
3. **No server scheduler:** reminders/alerts are on-device.
4. **One model, server-side:** TensorFlow.js artifact generated by the ML
   pipeline and loaded by the backend — never trained/served in the app.
5. **Quota-first data design:** daily summary documents and paginated
   queries keep Spark reads/writes inside budget (`DATABASE.md`).
