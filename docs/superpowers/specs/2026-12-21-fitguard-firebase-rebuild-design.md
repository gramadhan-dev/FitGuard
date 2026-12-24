# FitGuard Rebuild — Design Document

**Date:** 2026-12-21
**Status:** Awaiting owner approval (no code before approval)
**Approach chosen:** A1 — Native Android (Kotlin) + Firebase Spark only, no custom backend server

> **Partly superseded — the root docs win.** This is a dated design record
> (2026-12-21). Where it disagrees with `PRD.md`, `ARCHITECTURE.md`,
> `DATABASE.md`, `API.md`, `SECURITY.md`, `DESIGN_SYSTEM.md`, `CODE_STYLE.md`
> or `TESTING.md`, follow the root docs. Known deltas:
> 1. §2, §5, §8, §12 "no custom server" **and** "on-device LiteRT/TFLite
>    inference" are replaced: a thin Node.js/TypeScript backend serves the
>    TF.js model at `POST /api/v1/predict` and performs privileged operations;
>    the app never loads a model (`ARCHITECTURE.md`, `API.md`).
> 2. §5 collection names: `waterLogs/` → `waterDays/{dateId}`,
>    `physicalLogs/` → `activityDays/{dateId}`; `insights/`,
>    `deletionMarker` and the root-level `adminAuditLogs/` are added
>    (`DATABASE.md` §1).
> 3. §8.2/§8.3/§10 artifact, parity and updates: the export is TF.js
>    (`model.json` + weights + `scaler.json`) with a Keras↔TF.js parity test,
>    and model updates ship by redeploying the backend — not a `.tflite`
>    downloaded from Hosting (`ARCHITECTURE.md` §Deployment constraints,
>    `TESTING.md`).
> 4. §9 phase-2 candidates are mostly v1 scope (phase 6): Health Connect
>    import, adherence streaks + weekly summary, and the weekly insights card
>    (`PRD.md` §6.2–6.4). Caregiver push stays out of v1.
> 5. §7 "email verification before writes (builder's call)" is settled:
>    verification is required before health-data writes, in Rules and in the
>    backend (`SECURITY.md` §2, `API.md` §Authentication flow).
> 6. §1, §11 references to mining or archiving `*-old/` artifacts are
>    superseded: the rebuild is from scratch — nothing in any `*-old/` folder
>    is read, copied or adapted (`AGENTS.md` rule #1, `PRD.md` §Rule).

---

## 1. Intent and why

The 2024 Bangkit capstone snapshot in this workspace (`fitguard-app-old/`,
`fitguard-backend-old/`, `fitguard-machine-learning-old/`) is three disconnected
pieces: an Android app that was never wired to its backend, an Express/MySQL
server the team had to host and operate, and notebooks whose trained model does
not match what the server actually served (6 of 8 features, no scaler).

The rebuild starts from scratch with one direction:

- **Replace MySQL/Express with Firebase** (Firestore + Firebase Auth).
- **Use only Google services that work with no billing account and no payment
  method** — the Firebase **Spark** plan.
- **Run the predictive model on the device**, so prediction works with no
  backend at all.
- Keep the work consistent with the thesis, *Implementasi Arsitektur
  Serverless Computing untuk Aplikasi FitGuard*: Google operates the backend;
  the team builds clients, data rules, and configuration — not servers.

The three Bangkit divisions are preserved, with shifted duties (Section 6).

## 2. Goals, non-goals, anti-goals

### Goals

1. A working Android diabetes self-management app: daily logging of blood
   glucose/blood pressure, medication reminders and adherence, meals/nutrition,
   water intake, and physical activity, with a dashboard of trends.
2. On-device diabetes risk screening (probability + label, clearly not a
   diagnosis) that works offline.
3. All cloud data stored in Firestore, protected by owner-only Security Rules.
4. Zero recurring cost and zero billing account: everything runs on Spark
   free quotas, sized for a pilot (hundreds of daily users, not millions).
5. Cloud-team work is real and visible: Firebase project architecture,
   schema/Rules/indexes as code, deployment automation, App Check, Remote
   Config, FCM setup, quota monitoring.
6. Thesis-defensible architecture: serverless/BaaS, with load and quota
   behaviour documented honestly (tested on emulator — see Section 10).

### Non-goals (v1)

- No custom server in production (no Express, no Cloud Run, no Functions).
- No file uploads (no avatar photos) — avatars are initials generated locally.
- No web dashboard, no doctor/caregiver sharing, no server-sent push alerts.
- No glucometer/wearable hardware integration, no CGM forecasting (the old
  LSTM model) — the app collects manual logs, which is what those features need.
- No migration of old MySQL data (the old system was a prototype).

### Anti-goals (what would make this a failure even if it "works")

- Needing a credit card, a billing account, or a 90-day trial at any point.
- Health data readable by anyone other than its owner.
- Presenting the screening result as a medical diagnosis.
- Burning a daily Spark quota in normal use (Spark *disables* the product for
  the rest of the month when a quota is exceeded — this must be designed
  against, not discovered in production).

## 3. Hard constraints (verified against current vendor pricing, Dec 2026)

**Allowed on Spark (no payment info needed):**

- Firebase Authentication — email/password and social sign-in.
- Cloud Firestore — 1 GiB stored, 50,000 reads/day, 20,000 writes/day,
  20,000 deletes/day, 10 GiB/month egress; exactly **one** free database
  per project.
- Firebase Hosting — 10 GB storage, 360 MB/day transfer (privacy policy page,
  downloadable model files).
- No-cost products: Cloud Messaging (FCM), Remote Config, App Check,
  Analytics, Crashlytics, Performance Monitoring, A/B Testing.

**Excluded — require Blaze/billing, so excluded from v1:**

- Cloud Functions (both generations), Cloud Run, Cloud Build, Artifact
  Registry, Vertex AI, BigQuery, Cloud Scheduler, Pub/Sub, Secret Manager.
  (Google's GCP "Free Tier" itself requires a billing account.)
- Cloud Storage — Blaze-only since Feb 2026; therefore **no uploads in v1**.
- Phone/SMS authentication — billed per SMS.
- Firebase ML custom-model hosting — deprecated, shuts down 15 Jun 2027.
  Models are bundled/downloaded instead (Section 8).

**Consequences that shape the whole design:**

- There is **no server code in production**. Business rules live in Security
  Rules and client code; scheduled behaviour (medication reminders) runs
  **on the device** (WorkManager/AlarmManager).
- Every Firestore read/write is budgeted (Section 10).
- Limits change over time; the builder must re-verify quotas against the
  Firebase pricing page at implementation time.

## 4. Approaches considered

| Approach | What it is | Trade-off | Decision |
|---|---|---|---|
| **A. Native Kotlin + Firebase Spark (A1)** | Rebuild Android app natively; Firestore/Auth direct from client; on-device TFLite/LiteRT prediction; local notifications | Android-only; Spark can't be load-tested in prod (emulator instead). Best fit: Health Connect, LiteRT, thesis continuity with original app | **Chosen** |
| B. Flutter + Firebase Spark | Cross-platform from day one, web later | Discards Kotlin work; Health Connect/LiteRT via plugins; thesis framing around Android weakens | Rejected |
| C. Firebase + own backend on GCP (Cloud Run/Functions) | Keep Express/TF.js server, Google-managed | Requires billing account — violates the core constraint; $300 trial cliffs at 90 days | Rejected |
| A2. A1 + slim Express inference API on free hosting | Firebase for data; old `/predict` survives on Render Free (sleeps, 512 MB) or Oracle Always Free VM (card verification, reclaim risk) | Two inference paths to build/test; ops burden returns; a babysat VM contradicts the "serverless" thesis | Rejected for v1; documented fallback if the team later wants server inference |

## 5. Architecture

```
Android app (Kotlin)
├── Firebase Auth ................ sign-in (email/password, Google)
├── Cloud Firestore .............. all health logs (client-direct, Rules-guarded)
│     users/{uid}/
│       profile (onboarding data)
│       healthRecords/        glucose, systolic/diastolic BP, timestamp
│       medications/          name, schedule; doses/{dateId} taken/missed
│       meals/                type, food, calories, portion
│       waterLogs/            time, quantity
│       physicalLogs/         steps, calories, exercises
│       predictions/          inputs, probability, label, modelVersion
│       dailySummaries/{date} denormalized day totals (cheap dashboard reads)
│       fcmTokens/{tokenId}   device tokens (receive-only push)
├── LiteRT (on-device) ......... bundled .tflite + scaler → risk screening, offline
├── WorkManager / AlarmManager . medication + threshold reminders, on-device
├── Health Connect ............. optional steps/weight sync (phase 2 candidate)
├── Remote Config .............. prediction threshold, goals, feature kill-switches
├── App Check (dev only) ....... debug provider in development; NOT enforced
│                              in production for the sideloaded pilot (owner
│                              decision, §15) — Security Rules are the guard
└── Hosting (static) ........... privacy policy page, downloadable model updates

Firebase projects: fitguard-dev, fitguard-prod (separate Spark projects,
separate quotas). Local development uses the Firebase Emulator Suite.
```

Old MySQL tables map 1:1 to the subcollections above; `users` becomes the
Auth account plus a `profile` document. Writes use `serverTimestamp`.
Dashboard reads the `dailySummaries` documents (≈1 read) instead of scanning
raw logs — this is the main quota-protection mechanism. Queries that list
history are paginated with `limit()`.

## 6. Team division (preserved, duties shifted)

| Division | Owns in the rebuild |
|---|---|
| **Android (2)** | App UI/flows; Firestore client + offline persistence; reminders; Health Connect; on-device LiteRT inference; charts |
| **ML (3)** | Retraining/benchmarking; scaler + TFLite export; Keras↔TFLite parity tests; dataset/model card; nutrition rule engine |
| **Cloud (2)** | Firebase projects/environments; schema, `firestore.rules`, indexes as IaC in git; App Check; Remote Config schema; FCM; Hosting pages + model-file publishing; GitHub Actions CI (build + emulator rules tests); quota monitoring and incident runbook; backup/export procedure |

## 7. Security model

- Every document is under `users/{uid}/…`; Rules allow read/write only when
  `request.auth.uid == uid`. No cross-user reads in v1 (no sharing feature).
- Rules encode the old server validation: field presence, types, and sane
  ranges (e.g. glucose 20–600 mg/dL, quantity > 0), rejecting extra/malformed
  fields on create.
- Email verification required before writes (or before sensitive writes —
  builder's call, documented).
- App Check is **not enforced in production for the pilot** (owner decision):
  the pilot is a sideloaded APK, and Play Integrity attestation requires
  Google Play distribution (Play Console, US$25) — excluded by the
  no-payment anti-goal. Security Rules above are the production guard.
  App Check runs with the debug provider in development. If the app later
  ships via Play, enabling enforcement is a config change, not a redesign.
- One free database per project: use the default database only; no
  Realtime Database sidecar.

## 8. ML / prediction without a backend

1. **Train:** clean Pima `diabetes.csv` (768 rows) — replace biologically
   impossible zeros with medians; standardize. **Retrain on the subset of
   features the app can actually collect** (owner decision, §15):
   Age, Glucose, BloodPressure, BMI (from onboarding height/weight), plus
   Pregnancies and a self-reported family-history flag (the collectable
   stand-in for the derived DiabetesPedigreeFunction) where the user
   provides them. SkinThickness and Insulin are **dropped** — lab/clinical
   values a consumer app user cannot self-report; median-imputing them
   would collapse predictions toward a constant. Benchmark logistic
   regression vs the ANN vs random forest; known full-feature ANN result is
   ≈72% test accuracy (subset accuracy will be somewhat lower — report it
   honestly); pick the best *simple* model, not the most complex.
2. **Export:** scaler parameters + model converted to `.tflite`, with a parity
   test (Keras vs LiteRT outputs within tolerance) in CI.
3. **Ship:** model bundled in APK assets (v1). Later updates: `.tflite` file on
   Firebase Hosting, version + hash via Remote Config, downloaded and cached
   by the app — no app-store release needed for model updates.
4. **Predict:** on-device, offline, in milliseconds. Threshold from Remote
   Config (default 0.5). Result stored to `predictions/` with inputs,
   probability, label, and `modelVersion`.
5. **Audience gating (owner decision, §15):** the app is management-first
   for diagnosed patients. The prediction feature is shown only to users
   who indicated at onboarding that they have **not** been diagnosed; for
   diagnosed users it is hidden (a risk-of-diabetes score is meaningless
   once diagnosed). Where the user does not match the Pima cohort (women
   ≥21, Pima heritage), show a cohort-mismatch warning rather than blocking.
6. **Honesty requirements:** UI copy says risk *screening*, never diagnosis,
   with a disclaimer. The model card documents limits: Pima cohort (women
   ≥21, Pima heritage), subset-model accuracy as measured, not validated on
   Indonesian users.
6. The old LSTM/CGM model and HUPA raw data move to a research archive
   outside the product repo (see thesis notes, Section 10).

## 9. Feature scope (v1)

**In:** auth + onboarding profile (age, sex, height, weight, diabetes type) ·
dashboard with daily summaries and trend charts · glucose/BP logging ·
medication CRUD + local reminder notifications + taken/missed adherence ·
meal logging · water logging · manual physical activity logging ·
on-device prediction (shown only to users indicating no diagnosis, §8.5) ·
history lists (paginated) · settings (notification
toggle, thresholds) · client-side data export (CSV/JSON) · account and data
deletion (delete user data, then Auth user; requires re-authentication) ·
privacy policy page on Hosting.

**Phase 2 candidates (builder sequenced):** Health Connect sync (steps/
weight), model download updates, streaks/gamification polish, caregiver
push (needs a sender — Functions/Blaze decision at that time).

## 10. Testing, quotas, and the thesis angle

- **Emulator-first:** Rules unit tests, indexes verification, and a load/
  quota simulation run against the emulator — *not* production Spark, because
  exceeding a Spark quota disables the product until reset.
- **Quota budget:** honest target ≈30 reads and 25–40 writes per active
  user/day (list/listen discipline, daily summaries, no whole-collection
  listeners), supporting a pilot of roughly 200–500 DAU within the
  50k-read/20k-write daily quotas. The builder includes a one-page quota
  **and storage-growth** model in the plan (§15).
- **Thesis alignment:** the architecture is serverless/BaaS by construction.
  The thesis effectiveness chapter should report emulator load behaviour +
  quota modelling, and state this limitation plainly, rather than claiming
  production load results Spark cannot produce.
- **CI:** GitHub Actions — Android build/unit tests, Rules emulator tests,
  TFLite parity test. (Cloud Build is billing-gated and excluded.)
- **Backups:** v1 = user-owned client-side export (in scope, §9) plus
  emulator/local export for development. No Admin-SDK service-account key in
  CI (§15); point-in-time recovery is Blaze-only and out of scope.

## 11. What is removed from the old workspace

- `fitguard-backend-old/` entire server (Express/Sequelize/MySQL/JWT/Docker/
  GCS/TF.js-node) → archived as reference; only its validation schemas and
  data model survive (Sections 5, 7, 8).
- `fitguard-machine-learning-old/` product code → notebooks archived;
  HUPA-UCM raw data (5,671 files) and merged CSV leave the repo (external
  archive + data card); only processed `diabetes.csv` is kept.
- `prompts-old/`, `prompt-materials-old/`, `assets-old/` (unrelated language
  app) → moved to their own repository/archive.
- Old Android app → mined for screens/flows only; dead references
  (manifest/nav classes that don't exist), duplicated dependencies, and
  mock-only ViewModels are not carried over.

## 12. Decisions already made (owner)

- Approach **A1** (native Kotlin, Firebase Spark only, no custom server).
- MySQL → Firestore; GCP usage limited to no-billing Firebase Spark products.
- Predictive ML runs **on-device** (LiteRT/TFLite); no inference backend.
- Three-division team structure preserved with the duties in Section 6.
- v1 excludes uploads, sharing, web dashboard, and server-sent push.
- Prediction is **management-first-gated**: trained on the collectable
  feature subset (no SkinThickness/Insulin), shown only to users indicating
  no diagnosis, with cohort-mismatch warnings instead of blocks.
- Pilot distribution is a **sideloaded APK with no payment**; App Check is
  not enforced in production (Rules are the guard) until/unless the app
  ships via Google Play.

## 13. Left to the builder

- Exact dependency versions and Gradle cleanup; whether Firestore offline
  persistence alone suffices for v1 (recommended: yes, no Room in v1).
- Final model choice from the benchmark (Section 8.1) and its threshold.
- Health Connect: v1 or phase 2.
- Firebase project names/regions (choose a low-cost region; document why),
  CI specifics, seed-data script (emulator only, never prod).
- Re-verifying all Spark quotas/limits at implementation time.

## 14. Success criteria

1. `assembleDebug` builds; core logging/reminder/prediction flows work
   offline-first and sync to Firestore when online.
2. Rules emulator tests pass (owner-only access, validation ranges enforced).
3. TFLite parity test passes; prediction result matches the trained model.
4. No billing account, no card, no Blaze anywhere in the setup — verifiable
   from project settings and `firebase.json`.
5. Quota model shows a pilot of a few hundred DAU fits daily Spark limits.
6. Thesis architecture section can be rewritten from this document without
   inventing capabilities the system doesn't have.

---

## 15. Builder-check resolutions (2026-12-21)

> Reviewer findings: 8 gaps ranked by importance. Items 3, 4, 6, 7, 8 below
> are settled as builder calls (owner may correct any of them). Items 1, 2
> and 5 were owner decisions, now resolved and recorded at the end of this
> section.

**Settled builder calls:**

- **Write/read budget (finding 4):** the "≤10 writes/user/day" target in §10
  is withdrawn as unreachable. Honest budget: ~25–40 writes and ~30 reads per
  active user/day, giving a pilot ceiling of roughly 200–500 DAU against the
  20k-write/50k-read daily Spark quotas. `dailySummaries` are maintained by
  the client via Firestore transactions (increment on create, decrement on
  delete), with a bounded recompute-from-that-day's-entries on edit/delete
  and a reconciliation recompute when the dashboard opens a day whose
  summary may be stale (offline gap / second device). Pilot assumes one
  primary device per user; multi-device summary drift is a known, documented
  limitation.
- **Storage growth (finding 3):** §10 must include a storage model, not only
  read/write budgets. High-frequency logs (water, physical activity) are
  stored as per-day documents; detailed entries (glucose/BP, medications,
  meals) remain individual documents. At ~0.5–1 KB/document incl. index
  overhead, 1 GiB lasts months at pilot scale — the plan must state the
  modelled exhaustion date for the target pilot size and the rollup trigger
  (compact old detailed logs into `dailySummaries` + archived monthly docs)
  before that date. Rollup deletes count against the 20k/day delete quota
  and must be spread/batched client-side.
- **Account/data deletion (finding 6):** client-side, batched and resumable:
  write a `deletionRequestedAt` marker first (Rules then deny further reads),
  then delete subcollections in batches with a progress UI that can resume
  after interruption, then delete the Auth user after re-authentication.
  Per-day documents (above) bound the document count for heavy users.
- **Backups (finding 7):** the GitHub-Actions/Admin-SDK export in §10 is
  **dropped for v1** — a Rules-bypassing service-account key in CI is not an
  acceptable default for health data. v1 backup = user-owned client-side
  export (already in scope) + emulator/local export for development.
  Server-side export revisited only with a documented key-rotation and
  incident procedure, or if Blaze native export ever becomes available.
- **Quota-trip degradation (finding 8):** offline-first queue with capped,
  jittered exponential backoff (no retry storm on quota reset); after
  repeated Firestore failures the app shows a visible "local-only mode"
  banner, keeps accepting entries locally, and syncs when service returns.
  Entries are never discarded because a quota tripped.

**Owner decisions (2026-12-21):**

- **Findings 1–2 — prediction:** management-first. Retrain on the collectable
  subset (Age, Glucose, BloodPressure, BMI, optional Pregnancies +
  family-history flag); drop SkinThickness/Insulin. Prediction shown only
  to users indicating no diagnosis; cohort mismatch (Pima: women ≥21) is a
  warning, not a block. Folded into §8–§9 and §12.
- **Finding 5 — distribution/App Check:** no payment. Sideloaded APK pilot;
  App Check debug-only in development, not enforced in production; Security
  Rules are the guard. Folded into §5, §7 and §12.
