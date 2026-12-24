# firebase/ — Firebase project config, Rules, indexes, Hosting public/

Spark-only (no billing) configuration for the two FitGuard projects.
Created by `prompts/phase-01-foundation/03-setup-firebase-spark-projects.md`.

## Projects

| Alias (`.firebaserc`) | Project ID | Project number | Display name |
|---|---|---|---|
| `default` / `dev` | `fitguard-dev` | `972457442285` | FitGuard Dev |
| `prod` | `fitguard-prod` | `1054532034422` | FitGuard Prod |

`.firebaserc` defaults to **dev**; deploy to prod only with an explicit
`--project prod` (never make prod the default).

## Enabled on Spark — checked 2026-12-21

| Product | fitguard-dev | fitguard-prod | Notes |
|---|---|---|---|
| Cloud Firestore, default database `(default)` | ✅ | ✅ | Location **`asia-southeast2`** (Jakarta), Standard edition, Native mode, pessimistic concurrency. Region is permanent once created. |
| Authentication | ✅ Email/Password + Google | ✅ Email/Password + Google | Enabled via the console (2026-12-21); verified through the Identity Toolkit Admin API. Only these two providers are on. |
| Hosting | default site exists (`fitguard-dev.web.app`) | default site exists (`fitguard-prod.web.app`) | Hosting content is deployed to **prod** only (phase 09). |
| FCM / Remote Config / App Check | available on Spark | available on Spark | Configured in later phases; no billing required. |

**Region choice:** `asia-southeast2` (Jakarta) — closest Firestore location to
Indonesian pilot users, single-region to stay inside the Spark no-cost quota
(which applies per project, regardless of location). `DATABASE.md` §1: default
database only, no extra databases.

### Not enabled (hard rule — `ARCHITECTURE.md` §Deployment constraints)

No billing account on either project (`gcloud billing projects describe` →
`billingEnabled: false`). No Cloud Run, Cloud Functions, Cloud Build, Artifact
Registry, Cloud Storage bucket, GCS export, Vertex AI, BigQuery tables,
Scheduler, or Pub/Sub resources. Do not enable any of these.

## Spark no-cost quotas — re-verified 2026-12-21

Source: https://firebase.google.com/pricing (checked 2026-12-21). Per project:

- **Cloud Firestore (Standard edition):** 1 GiB stored · 50K document reads/day ·
  20K document writes/day · 20K document deletes/day · 10 GiB/month egress.
  Matches `DATABASE.md` §4 — no change.
- **Authentication:** 50K MAU (Email/Password, Google). Phone Auth is Blaze-only.
- **Hosting:** 10 GB stored · 360 MB/day data transfer.
- **Remote Config:** 100,000 fetch requests/day per project.
- **FCM, Crashlytics, Analytics, App Check:** no-cost on Spark.
- **Cloud Functions, Cloud Storage, Cloud Run, Cloud Build:** not available on
  Spark (Blaze-only) — excluded by design.

## How Authentication was enabled (manual console, no billing)

New Spark projects have no Auth configuration, and initializing it through the
API requires billing — so it was enabled once in the console (no card needed):
Authentication → **Get started** → **Email/Password → Enable → Save** →
**Google → Enable → support email → Save**, for both `fitguard-dev` and
`fitguard-prod`. If a third project is ever created, repeat that click sequence
there. Do not use `identityPlatform:initializeAuth` (returns `BILLING_NOT_ENABLED`
without a billing account, and the project must stay on Spark).

## Registered Android apps (prompt 01-04, 2026-12-21)

Package/applicationId: `com.fitguard.app` (both projects). Registering an app
does not enable any paid service or change billing.

| Project | App ID | SHA-1 added |
|---|---|---|
| `fitguard-dev` | `1:972457442285:android:ab416689703c067c1f85e4` | debug keystore `37:BA:78:3C:EB:C2:A6:E5:94:96:DC:33:57:D0:DE:E3:55:2E:D8:73` |
| `fitguard-prod` | `1:1054532034422:android:cddfd223cb5e03f403e457` | none — release keystore SHA-1 added in phase 09 |

`fitguard-prod` must have **0** SHA-1 entries until phase 09. During prompt
01-04 the attempt to add the debug SHA-1 to prod returned `409 OAuth client
already exists in a different project`, but the fingerprint record was still
created; the phase-01 consistency gate caught this and deleted it on
2026-12-21 (`firebase apps:android:sha:list --project fitguard-prod` → count 0).
Never add the debug key fingerprint to prod.
`google-services.json` is **local-only** (gitignored) — download it
with `firebase apps:sdkconfig ANDROID <appId> --project <id> --out <file>`
(see `android/README.md`). Do not commit it.

## Files here

| Path | Phase | Purpose |
|---|---|---|
| `.firebaserc` | 01-03 ✅ | project aliases |
| `package.json`, `package-lock.json` | 03-01 ✅, extended 03-04 ✅ | emulator seed/verify + Rules test tooling (`firebase-admin`, `firebase`, `@firebase/rules-unit-testing` devDependencies; no runtime deps) |
| `seed/schema.mjs` | 03-01 ✅ | schema code constants (`DATE_ID_FORMAT = 'YYYY-MM-DD'`, collections, enums) |
| `seed/demo-fixtures.mjs` | 03-01 ✅ | emulator-only demo accounts + demo password/id fixtures |
| `seed/emulator-connection.mjs` | 03-01 ✅ | Admin SDK connection + `demo-*` emulator-only guard |
| `seed/seed-emulator.mjs` | 03-01 ✅ | seeds the demo user tree via `serverTimestamp()` |
| `seed/verify-emulator.mjs` | 03-01 ✅ | reads back and verifies the tree against `DATABASE.md` §1 |
| `seed/schema.test.mjs` | 03-01 ✅ | `node:test` unit tests for schema constants/helpers |
| `test/rules.test.mjs` | 03-04 ✅ | `node:test` + `@firebase/rules-unit-testing` Security Rules tests (emulator) |
| `firestore.rules` | 03-02 ✅ | Security Rules (`SECURITY.md` §3/§4/§7, `DATABASE.md` §3) |
| `firebase.json` | 03-02 ✅, extended 03-03 ✅ | emulator ports + Firestore rules/indexes wiring (`emulators:exec` loads `firestore.rules`); Hosting config lands in 09-03 |
| `firestore.indexes.json` | 03-03 ✅ | composite + single-field index declarations (`DATABASE.md` §2) |

Collection contract: `DATABASE.md` · protection model: `SECURITY.md`.

## Security Rules (prompt 03-02)

`firestore.rules` is default-deny: only `users/{uid}/…` (and its listed
subcollections) is reachable by clients, and only when
`request.auth.uid == uid`. Reads require an owner token; **writes** (create,
update, delete) additionally require `request.auth.token.email_verified ==
true`. Every other path — including the root `adminAuditLogs` collection —
is explicitly denied.

- **`users/{uid}` document** (maps): `profile` (name, birthYear, sex,
  heightCm, weightKg, diabetesStatus, goals, prefs) and optional
  `deletionMarker` are validated for exact field sets, types, enums and
  ranges. The document can only be deleted once a `deletionMarker` exists
  (marker-first account deletion).
- **Subcollections**: `healthRecords`, `medications`, `medications/{id}/doses`,
  `meals`, `waterDays`, `activityDays`, `dailySummaries`, `insights`,
  `fcmTokens` accept owner writes with exact field sets, types, enums,
  numeric ranges (glucose 20–600, BP 60–300/30–200, etc.), `HH:mm` time
  lists, `dateId` (`YYYY-MM-DD`) document ids and `utcOffsetMinutes`
  −840..840. `createdAt` / `updatedAt` / `generatedAt` / `requestedAt`
  must be server timestamps (`== request.time`); `createdAt` is immutable
  on update. `predictions` is **read-only for clients** — written only by
  the backend Admin SDK (which bypasses Rules). Exact bounds are listed in
  `DATABASE.md` §3.
- **No cross-user paths exist in Rules.** Any future feature that needs
  another user's data must be a backend/admin design decision first
  (`DATABASE.md` §3, `SECURITY.md` §3).

`firebase.json` wires `firestore.rules` and `firestore.indexes.json` into the
Firestore config, so `npm run seed:emulator` starts the emulators with the
Rules loaded and validated: `firebase emulators:exec --only firestore,auth
--project demo-fitguard "node seed/seed-emulator.mjs &&
node seed/verify-emulator.mjs"` (Admin SDK seeding bypasses Rules). Rules unit
tests live in `test/rules.test.mjs` (prompt 03-04).

## Firestore indexes (prompt 03-03)

`firestore.indexes.json` declares the query indexes from `DATABASE.md` §2:

- **Composite** (`indexes`): `medications` — `active` ASC + `createdAt` DESC.
  Serves `where('active', '==', true/false)` + `orderBy('createdAt', 'desc')`
  and `orderBy('active', 'asc').orderBy('createdAt', 'desc')` (Firestore adds
  `__name__` DESC automatically).
- **Single-field** (`fieldOverrides`): `healthRecords`, `meals`, `predictions`
  — `createdAt` at `COLLECTION` scope with ASC + DESC + CONTAINS modes
  preserved, making the descending dependency explicit. These are automatic
  collection-scope indexes; production Firestore rejects single-field entries
  under `indexes` ("configure using single field index controls"), so
  `fieldOverrides` is the deployable declaration.
- **No custom index** for `dateId`-keyed collections (`waterDays`,
  `activityDays`, `dailySummaries`, `doses`) or `insights`: read by document
  id / `__name__` range queries (Firestore's automatic document-id index).
  Note: the emulator rejects descending `__name__` scans, so date-range
  queries use ascending document-id order and reverse client-side.
- All history queries are paginated (`limit` + `startAfter`) — no
  whole-collection history listeners (`DATABASE.md` §2).

Verification: emulator starts cleanly with the indexes config; a query-plan
probe (`:indexUsage` endpoint) confirmed the medications query shapes require
only the declared composite index (`active ASC, createdAt DESC, __name__
DESC`), while single-field `createdAt` desc and `__name__` queries required no
additional index. Evidence: `docs/reports/phase-03/evidence/03-03/index-plan.txt`.

## Rules emulator tests & CI (prompt 03-04)

`test/rules.test.mjs` proves the Rules in the Firebase Emulator Suite with
`node:test` and `@firebase/rules-unit-testing` (mock tokens; no real Auth
accounts or production project needed). The emulator applies
`firestore.rules` from `firebase.json`; `clearFirestore()` runs before each
test and `withSecurityRulesDisabled` is used only to seed backend-written
documents (`predictions`, `adminAuditLogs`).

- **Coverage:** owner CRUD for the user document + every writable
  subcollection, marker-first account deletion, profile/deletionMarker field
  validation, all numeric bounds/enums/exact keys, `HH:mm` time lists,
  `dateId` ids, activity `exercises`, server timestamps + immutable
  `createdAt`, cross-user/unauth/unverified-owner denial, predictions
  client-read-only, `adminAuditLogs` + unknown paths default-denied, and
  paginated history (`limit` + `startAfter`).
- **Commands:** `npm run test:rules` (runs
  `firebase emulators:exec --only firestore,auth --project demo-fitguard
  "node --test test/rules.test.mjs"`); `npm test` runs the schema constants.
- **CI:** `.github/workflows/firestore-rules.yml` runs both on push/PR with
  Node 22, Temurin Java 21 and `firebase-tools@15.37.0` pinned; it uses only
  the `demo-fitguard` emulator project (no Firebase secrets).
- **Dependency note:** `@firebase/rules-unit-testing@5.x` + `firebase@12.x`
  are the Node 22-compatible pair (v6 requires Node >=24.12). `package.json`
  overrides `@grpc/grpc-js` to `^1.14.7` because Firebase 12 pins a range with
  a known advisory; `npm audit` reports 0 vulnerabilities.
- Evidence: `docs/reports/phase-03/evidence/03-04/rules-tests.txt`.

## Emulator seed & verification (prompt 03-01)

Emulator-only tooling that creates a demo user tree matching `DATABASE.md` §1.
**No production seed data:** `seed/emulator-connection.mjs` refuses to run
unless `GCLOUD_PROJECT` is a `demo-*` emulator project id **and** both
`FIRESTORE_EMULATOR_HOST` / `FIREBASE_AUTH_EMULATOR_HOST` are set (Firebase
CLI sets all three inside `emulators:exec`). It can never target `fitguard-dev`
or `fitguard-prod`.

```powershell
cd firebase
npm install           # devDependencies only (firebase-admin, firebase,
                      #   @firebase/rules-unit-testing)
npm test              # node:test schema constant tests (5 tests)
npm run test:rules    # Rules tests under firebase emulators:exec (21 tests)
npm run seed:emulator # firebase emulators:exec --project demo-fitguard
                      #   node seed/seed-emulator.mjs && node seed/verify-emulator.mjs
```

What `seed:emulator` creates (project `demo-fitguard`, fresh emulator each run,
re-runnable — previous demo data is cleared first):

- Auth users `demo-user` (`demo@fitguard.test`) and `demo-deleting-user`
  (`deleting@fitguard.test`), both `emailVerified: true`. The password is the
  emulator-only fixture `EMULATOR_ONLY_DEMO_PASSWORD` in
  `seed/demo-fixtures.mjs` — handed to the Auth emulator only, not a secret,
  never used by the app or backend.
- `users/demo-user`: `profile` map + subcollections `healthRecords` (2),
  `medications` (1, with `doses/{dateId}`), `meals` (2), `waterDays/{dateId}`,
  `activityDays/{dateId}`, `dailySummaries/{dateId}`, `predictions` (2, one with
  `imputed: ['pregnancies']`), `insights/{weekId}` (demo id `2026-W52`), and
  `fcmTokens` (1).
- `users/demo-deleting-user`: `profile` + `deletionMarker` maps (state machine
  fixture) and no subcollections.
- Root-level `adminAuditLogs` (1 backend-only audit entry, no health payloads).

Schema notes enforced by the seed and checked by `verify-emulator.mjs`:

- All timestamp fields are written with `FieldValue.serverTimestamp()`.
- Per-day document ids use `dateId` — format `YYYY-MM-DD`, device-local date,
  documented as `DATE_ID_FORMAT`/`DATE_ID_PATTERN` in `seed/schema.mjs`; every
  `dateId`-keyed doc also stores `utcOffsetMinutes` (minutes east of UTC).
- `profile` and `deletionMarker` are map fields on the `users/{uid}` document
  (Firestore cannot place a document directly under a document); all other
  `DATABASE.md` §1 entries are subcollections.
- `verify-emulator.mjs` prints the observed tree and exits non-zero on any
  collection/id/field/type/enum/timestamp mismatch.
