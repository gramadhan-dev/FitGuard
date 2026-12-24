# Phase 03 · Prompt 03-04 — Rules emulator tests report

**Prompt executed:** `prompts/phase-03-firebase-data-security/04-rules-emulator-tests.md`
**Date:** 2026-12-24
**Objective:** prove owner-only access and validation with rules-unit tests;
run them in CI (GitHub Actions) against emulators.

## Verdict

**PASS** — `firebase/test/rules.test.mjs` (21 `node:test` cases, 154
assertion call sites, table-driven where useful) passes **21/21** against the
Firebase Emulator Suite via `@firebase/rules-unit-testing`. All required cases
are covered: owner CRUD allowed, other-user read/write denied, unauthenticated
denied, out-of-range/unknown-field/client-timestamp denied, and client writes
to `predictions` denied. No Rules change was required; the first run passed
with zero failures and no test was weakened. A GitHub Actions workflow
(`.github/workflows/firestore-rules.yml`) runs the same commands on push/PR.
Schema constant tests remain **5/5**, `npm audit --audit-level=high` reports
**0 vulnerabilities**, and `npm run seed:emulator` still passes (16 documents,
16 fresh server timestamps). No secrets introduced; no other folder referenced
or read.

---

## 1. What was built

| Path | Purpose |
|---|---|
| `firebase/test/rules.test.mjs` | `node:test` + `@firebase/rules-unit-testing` Rules tests; loads `firestore.rules` into the emulator, clears Firestore before each test, uses mock tokens (`withSecurityRulesDisabled` only to seed backend-written `predictions` / `adminAuditLogs`) |
| `firebase/package.json` | `test:rules` script; devDependencies `@firebase/rules-unit-testing` `^5.0.2` + `firebase` `^12.19.0`; `overrides.@grpc/grpc-js` `^1.14.7` for a clean audit |
| `firebase/package-lock.json` | updated lockfile for the above (verified with `npm ci`) |
| `.github/workflows/firestore-rules.yml` | GitHub Actions workflow: Node 22 + Temurin Java 21 + `firebase-tools@15.37.0`; `npm ci`, `npm audit --audit-level=high`, `npm test`, `npm run test:rules` |
| `firebase/README.md` | files table (`test/rules.test.mjs`, extended package.json), "Rules emulator tests & CI" section, updated command block |

Test command (`npm run test:rules`):

```
firebase emulators:exec --only firestore,auth --project demo-fitguard "node --test test/rules.test.mjs"
```

CI workflow (`.github/workflows/firestore-rules.yml`): triggers on `push` and
`pull_request`, `permissions: contents: read`, concurrency cancellation,
`actions/checkout@v7`, `actions/setup-node@v7` (Node 22, npm cache keyed on
`firebase/package-lock.json`), `actions/setup-java@v6` (Temurin 21 for the
Firestore emulator), global `firebase-tools@15.37.0`, then `npm ci`,
`npm audit --audit-level=high`, `npm test`, and `npm run test:rules` in
`firebase/`. Runs against the `demo-fitguard` emulator project only — **no
Firebase credentials or secrets**.

## 2. Coverage (21 test cases)

| Area | Cases proved |
|---|---|
| Owner CRUD | `users/{uid}` profile create/read/update + marker-first deletion flow; `healthRecords`; `medications` + `doses/{dateId}`; `meals`; `waterDays`, `activityDays`, `dailySummaries`, `insights`, `fcmTokens`; paginated history (`limit` + `startAfter`) |
| Cross-user | other verified user denied read/list/create/update/delete on owner's user document and subcollections; other user can create own document and record |
| Unauthenticated | anonymous reads/writes denied on user document, health record, `adminAuditLogs`, unknown path |
| Unverified owner | reads own data allowed; create/update/delete denied for `email_verified: false` and missing claim |
| `profile` validation | birthYear 1899/future, heightCm 49/251, weightKg 9/501, goals bounds, closed enums, wrong types, control characters, missing/unknown keys; lower/upper bounds allowed |
| `deletionMarker` | invalid state, client `requestedAt`/`updatedAt`, unknown/missing key denied; valid marker add, state advance preserving `requestedAt`, `requestedAt`/`updatedAt` immutability, marker removal denied, delete only with marker |
| `healthRecords` validation | glucose 19/601/float/string, systolic 59/301, diastolic 29/201, `systolic <= diastolic`, note 501/control char, unknown/missing field, client timestamp; lower/upper bounds allowed; update immutable `createdAt`, invalid update denied |
| `medications` validation | name/doseType caps, quantity 0/10001/float, `scheduleTimes` empty/`24:00`/`8:00`/`08:60`/non-string/not-list/25 items/24 items allowed, `active` type, client timestamp, unknown/missing key, update immutable `createdAt` |
| `doses` validation | bad doc id, `dateId` mismatch/type, `taken`/`missed` format/size, `utcOffsetMinutes` ±841/float/±840 allowed, client `updatedAt`, unknown/missing key, update requires server `updatedAt` |
| `meals` validation | calories -1/10001/float, portion 0/-1/101, boundary 0/0.01/100/10000 allowed, type enum, foodName/portionUnit caps/control chars, client timestamp, unknown/missing key, immutable `createdAt` |
| `waterDays` validation | bad doc id, totalMl -1/50001/float, boundary 0/50000 allowed, offset ±841/float, client `updatedAt`, unknown/missing key |
| `activityDays` validation | bad doc id, steps/calories/weightKg bounds, 11 exercises denied vs 10 allowed, exercise name/minutes/keys, non-list exercises, source enum, offset, client `updatedAt`, unknown/missing key, optional `weightKg` absent allowed |
| `dailySummaries` validation | bad doc id, glucoseLast/Avg bounds/types, waterMl/steps/count bounds, offset, client `updatedAt`, unknown/missing key, optional glucose fields absent allowed, lower/upper bounds allowed |
| `insights` / `fcmTokens` | text/token caps, control char, wrong type, client timestamps, unknown/missing keys, update requires server timestamp |
| `predictions` | owner read + paginated query allowed (backend-seeded doc); owner create/update/delete denied; other and anonymous read denied; other create denied |
| `adminAuditLogs` / default deny | owner/other reads + owner writes/updates/deletes denied; unknown top-level collection, unknown subcollection, nested path under `healthRecords`, and listing all `users` denied |

## 3. Verification evidence

Raw output: `docs/reports/phase-03/evidence/03-04/rules-tests.txt`.

| Check | Command / method | Result |
|---|---|---|
| Rules emulator tests | `cd firebase && npm run test:rules` (under `firebase emulators:exec --only firestore,auth --project demo-fitguard "node --test test/rules.test.mjs"`) | **exit 0**; `# tests 21 / # pass 21 / # fail 0`; emulator started and stopped cleanly — evidence `rules-tests.txt` |
| Schema constant tests | `cd firebase && npm test` | **exit 0**; `# tests 5 / # pass 5 / # fail 0` — evidence `rules-tests.txt` |
| Lockfile reproducibility | `cd firebase && npm ci --no-fund --no-audit` | **exit 0**; 176 packages installed from lockfile; `package-lock.json` in sync |
| Dependency audit | `cd firebase && npm audit --audit-level=high` | **exit 0**; `found 0 vulnerabilities` |
| Emulator seed/verify unaffected | `cd firebase && npm run seed:emulator` | **exit 0**; `VERIFY OK — emulator tree matches DATABASE.md §1 (16 documents checked, 16 server timestamps fresh)` |
| CI workflow syntax | parsed `.github/workflows/firestore-rules.yml` with `js-yaml` | valid; job `firestore-rules` with 8 steps |
| Hosted GitHub Actions run | GitHub Actions `Firestore Rules` workflow run [#1](https://github.com/gramadhan-dev/FitGuard/actions/runs/51496178153) on commit `6dff5bb` | **success** — all steps passed (`npm ci`, audit, schema constant tests, Security Rules emulator tests) |
| No secrets introduced | scan of changed files; workflow uses no `secrets.*`, no `.env`/keys/service accounts; only emulator fixture data | clean |
| No other folder referenced or read | `Select-String` over changed source/config files; no other folder path read | no matches |
| Exposed files / git hygiene | `git status --porcelain --untracked-files=all`; no debug logs left in `firebase/` | only intended files; `firestore-debug.log` removed |
| Temporary scripts | `firebase/test/` contains only `rules.test.mjs`; `firebase/seed/` contains only committed seed files | clean |

**CI verified on GitHub:** after the repository was pushed, GitHub Actions run
`Firestore Rules #1` ([run 51496178153](https://github.com/gramadhan-dev/FitGuard/actions/runs/51496178153))
completed with conclusion **success** on commit `6dff5bb`; every step passed
(`npm ci`, `npm audit --audit-level=high`, schema constant tests 5/5, Rules
emulator tests 21/21). The same suites were re-run locally on 2026-12-24 after
a clean `npm ci`: schema 5/5, seed/verify `VERIFY OK` (16 documents), Rules
21/21, audit 0 vulnerabilities.

## 4. Notes / deferred

- Dependency pair: `@firebase/rules-unit-testing@5.0.2` + `firebase@12.19.0`
  was chosen because v6 requires Node >=24.12 and the project targets Node
  `>=22.9.0` (`firebase/package.json`). `package.json` overrides
  `@grpc/grpc-js` to `^1.14.7` (the Firebase 12 SDK pins a range containing a
  known advisory) — `npm audit` is clean and all tests pass.
- `cd firebase && npm ci` emits a non-fatal `EBADENGINE` warning for transitive
  `@firebase/util@1.15.4` (pinned by `firebase-admin`'s
  `@firebase/database-types`), which declares Node >=24.12; install and tests
  succeed on Node 22.23.4. (The backend package resolves the same warning with
  an npm override to `@firebase/util@1.15.3`; prompt 03-04 predates that.) Revisit
  when the Node baseline moves to 24.
- No collection/route/env-var name or contract changed, so no doc-first edit
  was required; `DATABASE.md`/`SECURITY.md`/`API.md` already specified the
  Rules contract and test requirements (`TESTING.md` already lists Rules unit
  tests + GitHub Actions CI).
- Future prompts may add backend/Android/ML jobs to CI; prompt 03-05 added the
  standalone `Backend` workflow (`.github/workflows/backend.yml`).

## 5. Files changed by this pass

| File | Change |
|---|---|
| `firebase/test/rules.test.mjs` | new: 21 Rules emulator test cases |
| `firebase/package.json` | `test:rules` script; added `@firebase/rules-unit-testing` + `firebase` devDependencies; `@grpc/grpc-js` override |
| `firebase/package-lock.json` | updated lockfile for new devDependencies/override |
| `.github/workflows/firestore-rules.yml` | new: GitHub Actions Rules emulator test workflow |
| `firebase/README.md` | files table + "Rules emulator tests & CI (prompt 03-04)" section + command block |
| `docs/reports/phase-03/03-04-rules-emulator-tests.md` | this report |
| `docs/reports/phase-03/evidence/03-04/rules-tests.txt` | unit + Rules test output (both exit 0) |

## Verify-before-done checklist

- [x] **Cases: owner CRUD ok; other-user read/write denied; unauthenticated denied; out-of-range field denied; client write to predictions denied** — all covered and green (21/21).
- [x] **Run in CI (GitHub Actions) against emulators** — `.github/workflows/firestore-rules.yml` committed; YAML validated; same commands green locally; hosted run awaits push/PR (caveat above).
- [x] **Test output green and attached; failures fixed in Rules, not tests weakened** — evidence `docs/reports/phase-03/evidence/03-04/rules-tests.txt`; no Rules edits needed after the run; no assertions weakened.
- [x] **No secrets introduced; no other folder referenced or read** — scan clean; no credentials or other folders touched.
- [x] **Docs updated first if any name/contract changed** — no names/contracts changed; docs updated for the test/CI setup and commands.
