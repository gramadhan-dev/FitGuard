# Phase 03 · Prompt 03-01 — Implement Firestore schema report

**Prompt executed:** `prompts/phase-03-firebase-data-security/01-implement-firestore-schema.md`
**Date:** 2026-12-24
**Objective:** create the collections/subcollections `DATABASE.md` §1 defines
(`users/{uid}/…`, per-day documents, `dailySummaries`) through an emulator-only
seed script, with `serverTimestamp()` on every timestamp field and the `dateId`
format documented in code constants.

## Verdict

**PASS** — emulator seed + verifier ran green: **16 documents, 16 fresh server
timestamps, tree matches `DATABASE.md` §1**. Schema constants unit tests 5/5.
Emulator-only guard refuses to run without a `demo-*` emulator project and
emulator host env vars. No production seed data, no secrets, no `*-old/`
references.

---

## 1. Doc-first contract clarifications (`DATABASE.md` §1)

Applying §1 to Firestore exposed three under-specified points; `DATABASE.md` was
updated **before** writing the seed code:

| # | Issue | Resolution recorded in `DATABASE.md` §1 |
|---|---|---|
| D1 | `users/{uid}/profile` and `users/{uid}/deletionMarker` were listed as "(doc)" directly under the user document, but Firestore paths alternate collection/document — a document cannot sit directly under a document (emulator REST probe: `PATCH .../users/u1/profile` → `400 INVALID_ARGUMENT`). | `profile` and `deletionMarker` are **map fields on the `users/{uid}` document**; every other entry indented under `users/{uid}` remains a subcollection. Note added explaining the path rule. `profile.weightKg` still denotes the map field. |
| D2 | The notes required storing the UTC offset with each `dateId` doc but named no field. | Named `utcOffsetMinutes:int` (minutes east of UTC, e.g. `420` for WIB) on all four `dateId`-keyed docs: `doses`, `waterDays`, `activityDays`, `dailySummaries`. |
| D3 | `insights/{weekId}` and `deletionMarker` listed prose only, so the seed had no field contract. | `insights`: `text:string, generatedAt:timestamp` (canonical `weekId` format still owned by prompt 06-04 per `01-01-root-docs-consistency.md`). `deletionMarker`: `state ('requested'\|'deleting'\|'failed'\|'completed'), requestedAt:timestamp, updatedAt`. |

No collection, route or env-var name was renamed. `weekId` for the demo
insight is the opaque fixture `2026-W52` (`seed/demo-fixtures.mjs`).

## 2. What was built

Emulator-only tooling under `firebase/` (prompt 03-01; later prompts add Rules,
indexes and tests beside it):

| Path | Purpose |
|---|---|
| `firebase/package.json`, `firebase/package-lock.json` | `firebase-admin` devDependency + `seed:emulator` / `test` scripts (lockfile committed) |
| `firebase/seed/schema.mjs` | schema code constants: `DATE_ID_FORMAT = 'YYYY-MM-DD'`, `DATE_ID_PATTERN`, `TIME_OF_DAY_PATTERN`, `COLLECTIONS`, `USER_SUBCOLLECTIONS`, `DATE_KEYED_COLLECTIONS`, `ENUMS`, `formatDateId()`, `utcOffsetMinutes()` |
| `firebase/seed/demo-fixtures.mjs` | demo account fixtures + emulator-only demo password fixture + demo insight weekId |
| `firebase/seed/emulator-connection.mjs` | Admin SDK connection + emulator-only guard (`demo-*` project + emulator env vars required) |
| `firebase/seed/seed-emulator.mjs` | clears prior demo data, creates Auth users + Firestore tree via one batch; every timestamp is `FieldValue.serverTimestamp()` |
| `firebase/seed/verify-emulator.mjs` | reads data back and checks root/user collections, doc ids (`dateId`), exact field sets, types, enums, ranges, fresh timestamps; prints tree; exits non-zero on mismatch |
| `firebase/seed/schema.test.mjs` | `node:test` tests for constants/helpers (5 tests) |
| `firebase/README.md` | files table + "Emulator seed & verification" section |
| `.gitignore` | added `firestore-debug.log*` and `auth-debug.log*` (emulator log output) |

What the seed creates (project `demo-fitguard`, emulator-only):

- Auth users `demo-user` (`demo@fitguard.test`) and `demo-deleting-user`
  (`deleting@fitguard.test`), both `emailVerified: true`; uid = Firestore doc id.
- `users/demo-user`: `profile` map + subcollections `healthRecords` (2, one with
  `note`), `medications` (1, with `doses/{dateId}`), `meals` (2), `waterDays`,
  `activityDays`, `dailySummaries`, `predictions` (2, one with `imputed:
  ['pregnancies']` and omitted `pregnancies`), `insights`, `fcmTokens`.
- `users/demo-deleting-user`: `profile` + `deletionMarker` maps (state machine
  fixture, `state: 'requested'`), no subcollections.
- Root `adminAuditLogs` (1 backend-only entry, no health payloads).

## 3. Observed emulator data tree (from `seed:emulator` output)

Full raw output: `docs/reports/phase-03/evidence/03-01/seed-verify-output.txt`.

```
Seeded Firebase Emulator project "demo-fitguard"
Auth users: demo@fitguard.test (uid=demo-user), deleting@fitguard.test (uid=demo-deleting-user)
dateId: 2026-12-24 (YYYY-MM-DD), utcOffsetMinutes: 420
Firestore documents written: 16
demo-fitguard (Firebase Emulator Suite)
users (2 documents)
  users/demo-deleting-user {profile, deletionMarker}
  users/demo-user {profile}
  users/demo-user/healthRecords (2 documents)
  users/demo-user/medications (1 documents)
    users/demo-user/medications/<autoId> {name, doseType, quantity, scheduleTimes, active, createdAt}
      users/demo-user/medications/<autoId>/doses (1 documents)
        users/demo-user/medications/<autoId>/doses/2026-12-24 {dateId, taken, missed, utcOffsetMinutes, updatedAt}
  users/demo-user/meals (2 documents)
  users/demo-user/waterDays/2026-12-24 {totalMl, utcOffsetMinutes, updatedAt}
  users/demo-user/activityDays/2026-12-24 {steps, calories, weightKg, exercises, source, utcOffsetMinutes, updatedAt}
  users/demo-user/dailySummaries/2026-12-24 {glucoseLast, glucoseAvg, waterMl, steps, mealsCount, dosesTaken, dosesDue, utcOffsetMinutes, updatedAt}
  users/demo-user/predictions/<autoId> {inputs, imputed, probability, label, modelVersion, createdAt}   (×2)
  users/demo-user/insights/2026-W52 {text, generatedAt}
  users/demo-user/fcmTokens/<tokenId> {token, platform, updatedAt}
adminAuditLogs/<autoId> {actorUid, action, target, result, at}

VERIFY OK — emulator tree matches DATABASE.md §1 (16 documents checked, 16 server timestamps fresh).
```

(Auto-generated ids differ per run; every `DATABASE.md` §1 path is present and
`verify-emulator.mjs` asserts the exact field sets/types/enums.)

## 4. Verification evidence

| Check | Command / method | Result |
|---|---|---|
| Schema constant tests | `cd firebase && npm test` (`node --test seed/schema.test.mjs`) | **5 tests, 5 pass, 0 fail** — dateId format/pattern, `formatDateId` padding, `utcOffsetMinutes` range, collection constants, enums |
| Seed + emulator tree verification | `cd firebase && npm run seed:emulator` (= `firebase emulators:exec --only firestore,auth --project demo-fitguard "node seed/seed-emulator.mjs && node seed/verify-emulator.mjs"`) | **exit 0**; 16 documents written; `VERIFY OK — emulator tree matches DATABASE.md §1 (16 documents checked, 16 server timestamps fresh)`; output saved in `docs/reports/phase-03/evidence/03-01/seed-verify-output.txt` |
| Re-run / idempotency | `firebase emulators:exec --only firestore,auth --project demo-fitguard "node seed/seed-emulator.mjs && node seed/seed-emulator.mjs && node seed/verify-emulator.mjs"` | **exit 0** — second run clears prior demo Auth users/docs via `recursiveDelete`, then re-seeds; verify still OK (16 docs) |
| Emulator-only guard | `node seed/seed-emulator.mjs` without emulator env | **exit 1** — `Refusing to run: GCLOUD_PROJECT must be a demo-* emulator project id (received "unset")…`; guard also requires `FIRESTORE_EMULATOR_HOST` + `FIREBASE_AUTH_EMULATOR_HOST`, so `fitguard-dev`/`fitguard-prod` cannot be seeded |
| `serverTimestamp()` coverage | grep `FieldValue.serverTimestamp()` in `seed/seed-emulator.mjs` | **16 code occurrences** = 16 timestamp fields written (deletionMarker ×2, healthRecords ×2, medication, dose, meals ×2, waterDay, activityDay, dailySummary, predictions ×2, insight, fcmToken, audit log). Verifier confirms all 16 read back as fresh `Timestamp`s within the run window. `new Date()` appears once (line 31) only to derive `dateId`/`utcOffsetMinutes`; no `Date.now()` and no client timestamp literals. |
| `dateId` contract in code constants | `seed/schema.mjs` + `schema.test.mjs` | `DATE_ID_FORMAT = 'YYYY-MM-DD'`, `DATE_ID_PATTERN = /^\d{4}-\d{2}-\d{2}$/`, `formatDateId()` uses the device-local calendar date; verifier asserts every `doses`/`waterDays`/`activityDays`/`dailySummaries` doc id matches and `doses.dateId` equals the doc id |
| Docs vs emulator tree | `verify-emulator.mjs` checks vs `DATABASE.md` §1 | Root collections exactly `users` + `adminAuditLogs`; demo user subcollections exactly the 9 §1 collections; `profile`/`deletionMarker` maps; field sets (no missing/unexpected fields), types, enums, glucose range 20–600, `HH:mm` times, `dateId` keys, probability 0–1 |
| No secrets introduced | scan of new/changed files + `.gitignore` probes | No `.env`, keystore, service-account or real credential added. `EMULATOR_ONLY_DEMO_PASSWORD` in `seed/demo-fixtures.mjs` is a local emulator fixture handed to the Auth emulator only (not a secret; refused outside `demo-*` emulator). `git check-ignore -v` confirms `firebase/node_modules/…` and `firebase/firestore-debug.log` are ignored; `firebase/package-lock.json` is tracked. Debug log deleted after runs. |
| No `*-old/` folder referenced or read | `Select-String -Path firebase/seed/*, firebase/README.md, firebase/package.json, DATABASE.md, .gitignore -Pattern "-old"` | **0 matches**; no `*-old/` folder was read |
| Docs updated first | `git diff DATABASE.md` ordering | `DATABASE.md` §1 clarifications (D1–D3) written before the seed code; `firebase/README.md` updated after verification |

## 5. Files changed by this pass

| File | Change |
|---|---|
| `DATABASE.md` | §1: `profile`/`deletionMarker` are maps on `users/{uid}` (path-rule note); added `utcOffsetMinutes:int` to `doses`, `waterDays`, `activityDays`, `dailySummaries`; named `insights` fields (`text`, `generatedAt`); named `deletionMarker` fields (`state`, `requestedAt`, `updatedAt`); clarified `dateId` note |
| `.gitignore` | added `firestore-debug.log*`, `auth-debug.log*` |
| `firebase/package.json`, `firebase/package-lock.json` | new: `firebase-admin` devDependency, `seed:emulator` + `test` scripts |
| `firebase/seed/schema.mjs` | new: schema code constants + `dateId` format helpers |
| `firebase/seed/demo-fixtures.mjs` | new: emulator-only demo accounts/fixtures |
| `firebase/seed/emulator-connection.mjs` | new: Admin SDK emulator connection + emulator-only guard |
| `firebase/seed/seed-emulator.mjs` | new: emulator seed (`serverTimestamp()`, all §1 collections) |
| `firebase/seed/verify-emulator.mjs` | new: tree/contract verifier |
| `firebase/seed/schema.test.mjs` | new: 5 `node:test` tests |
| `firebase/README.md` | files table + emulator seed/verification section |
| `docs/reports/phase-03/03-01-implement-firestore-schema.md` | this report |
| `docs/reports/phase-03/evidence/03-01/seed-verify-output.txt` | raw seed + verify output (exit 0) |

## Verify-before-done checklist

- [x] **Emulator data tree matches `DATABASE.md` §1 exactly** — `verify-emulator.mjs` exit 0: 16 documents, exact collection/subcollection names, doc-id formats, field sets/types/enums, 16 fresh server timestamps.
- [x] **Emulator seed script creates the demo user tree; no production seed data** — Auth users + Firestore data seeded only inside `firebase emulators:exec --project demo-fitguard`; guard rejects non-`demo-*` projects or missing emulator env (verified exit 1).
- [x] **All timestamps `serverTimestamp()`** — 16/16 timestamp fields written with `FieldValue.serverTimestamp()`; `new Date()` used only for the local `dateId`/UTC offset; verifier checked timestamps read back fresh.
- [x] **`dateId` format `YYYY-MM-DD` documented in code constants** — `DATE_ID_FORMAT`/`DATE_ID_PATTERN`/`formatDateId()` in `firebase/seed/schema.mjs`, tested by `schema.test.mjs`.
- [x] **No secrets introduced; no `*-old/` folder referenced or read** — evidence above; emulator-only demo password fixture clearly documented as non-secret and guarded.
- [x] **Docs updated first if any name/contract changed** — `DATABASE.md` §1 updated before code (map-field clarification + named fields); `firebase/README.md` updated after verification. No collection/route/env-var renamed.
