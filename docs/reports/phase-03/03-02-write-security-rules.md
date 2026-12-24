# Phase 03 · Prompt 03-02 — Write Firestore Security Rules report

**Prompt executed:** `prompts/phase-03-firebase-data-security/02-write-security-rules.md`
**Date:** 2026-12-24
**Objective:** default-deny, owner-only Firestore Rules with field
presence/type/range validation; predictions client-read-only.

## Verdict

**PASS** — `firebase/firestore.rules` compiles and loads in the Firestore
emulator via `firebase.json` (no rules-file warning / no compile errors), and a
temporary 42-case smoke run against `@firebase/rules-unit-testing` passed
**42/42** (owner CRUD allowed; other-user and anonymous denied; unverified
email writes denied; out-of-range/unknown-field/client-timestamp denied;
predictions client-write denied; `adminAuditLogs` denied; default-deny paths
denied). Full Rules unit tests land in prompt 03-04. No secrets introduced; no
`*-old/` folder referenced or read. No collection, route or env-var name
changed; `DATABASE.md` §3 gained the Rules validation-bounds contract **before**
the Rules were written.

---

## 1. Doc-first contract update (`DATABASE.md` §3)

Prompt 03-02 asks Rules to mirror API validation ranges, but only glucose
(20–600) was already specified in docs. To avoid undocumented contracts, the
ranges enforced on client-writable collections were documented in
`DATABASE.md` §3 **before** writing `firestore.rules` (no names renamed):

| Area | Bounds recorded in `DATABASE.md` §3 |
|---|---|
| `profile` | `birthYear` 1900..current year, `heightCm` 50..250, `weightKg` 10..500, `goals.waterMl` 100..20000, `goals.steps` 100..100000 (mirrors `OnboardingValidation.kt`), closed enums `sex` / `diabetesStatus` / `prefs.language` |
| `healthRecords` | `glucoseMgDl` 20..600, `systolic` 60..300, `diastolic` 30..200 with `systolic > diastolic`, `note` ≤500 chars |
| `meals` | `calories` 0..10000, `portion` >0 ≤100, `foodName` ≤200, `portionUnit` ≤30, closed `type` enum |
| Per-day docs | `dateId` id `YYYY-MM-DD`; `utcOffsetMinutes` −840..840; `totalMl` ≤50000; `steps` ≤200000; activity `calories` ≤50000; `weightKg` 10..500; `exercises` ≤10 of `{name ≤100, minutes 1..1440}`; `HH:mm` time lists ≤24; `quantity` 1..10000; counts ≤100 |
| Predictions | client-write ranges are never checked in Rules (writes denied); backend input schema ranges remain owned by `API.md` phase 05 |
| `deletionMarker` | closed `state` enum; `requestedAt` preserved on state updates; `updatedAt` server-timestamp; `users/{uid}` deletable only once a marker exists |
| Timestamps | server-timestamp only (`== request.time`); `createdAt` immutable on update; writer must have `email_verified == true` |

`API.md` was also read (`schemas`); prediction input ranges
(`age`, `bmi`, `pregnancies`, …) are intentionally left for phase 05-05 per
`docs/reports/phase-01/01-01-root-docs-consistency.md` §4 item 2 — Rules deny
all client prediction writes, so no client-writable path depends on them.

## 2. What was built

| Path | Purpose |
|---|---|
| `firebase/firestore.rules` | `rules_version = '2'`; default-deny; owner-only `users/{uid}/…`; exact field sets, types, enums, ranges, `HH:mm`/`dateId` patterns, server-timestamp checks; predictions read-only; `adminAuditLogs` denied; catch-all deny |
| `firebase/firebase.json` | emulator wiring: `firestore.rules` reference, auth/firestore ports, single-project mode (`--only firestore,auth` works with rules loaded) |
| `DATABASE.md` | §3 validation-bounds contract (doc-first) |
| `firebase/README.md` | files table updated (rules + firebase.json ✅) and "Security Rules" section |

Rules structure:

- `isOwner(uid)` = authenticated and `request.auth.uid == uid` for reads.
- `isVerifiedOwner(uid)` = owner **and** `request.auth.token.email_verified ==
  true` for every create/update/delete (`SECURITY.md` §2).
- `users/{uid}` document: `profile` required + optional `deletionMarker`;
  exact keys, enums, ranges; `deletionMarker.updatedAt == request.time`,
  `requestedAt` immutable once set, marker cannot be removed by update; delete
  requires an existing marker (marker-first account deletion).
- `healthRecords`, `medications` (+ nested `doses/{dateId}`), `meals`,
  `waterDays/{dateId}`, `activityDays/{dateId}`, `dailySummaries/{dateId}`,
  `insights/{weekId}`, `fcmTokens/{tokenId}`, `users/{uid}`: owner read;
  owner+verified writes; unknown keys rejected (`hasOnly`/`hasAll`); enum and
  range checks; `createdAt == request.time` on create and immutable on update;
  `updatedAt`/`generatedAt == request.time`; `dateId` document ids checked
  with the same `^[0-9]{4}-[0-9]{2}-[0-9]{2}$` pattern as
  `firebase/seed/schema.mjs`; `doses.dateId` must equal the document id.
- String caps reject control characters (`\x00-\x1F`, `\x7F`) and empty
  strings; optional `note`/`weightKg`/`glucoseLast`/`glucoseAvg` validated
  when present; `exercises` list capped at 10 and each map validated
  explicitly (Rules cannot iterate arbitrary lists); `HH:mm` time lists
  validated by joining + regex (≤24 items; scheduleTimes non-empty).
- `predictions/{predictionId}`: `allow read: if isOwner(uid); allow write: if
  false;` — Admin SDK writes bypass Rules (`DATABASE.md` §3, `SECURITY.md`
  §7).
- Root `adminAuditLogs/{logId}`: `allow read, write: if false;` and
  `match /{document=**} { allow read, write: if false; }` for anything not
  listed. No cross-user path exists in Rules (`DATABASE.md` §3).

## 3. Verification evidence

Raw outputs: `docs/reports/phase-03/evidence/03-02/rules-emulator-smoke.txt`
and `docs/reports/phase-03/evidence/03-02/seed-verify-with-rules.txt`.

| Check | Command / method | Result |
|---|---|---|
| Rules deploy/load in emulator | `firebase emulators:exec --only firestore,auth --project demo-fitguard "node seed/seed-emulator.mjs && node seed/verify-emulator.mjs"` (with `firebase.json` pointing at `firestore.rules`) | **exit 0**; emulator started with rules loaded (no "Did not find a Cloud Firestore rules file" warning, no rules compile error); seed tree verify still OK (16 docs, 16 fresh timestamps) — evidence `seed-verify-with-rules.txt` |
| Temporary Rules smoke check (not committed; full tests 03-04) | `firebase emulators:exec --only firestore,auth --project demo-fitguard "node seed/_smoke-rules.mjs"` using `@firebase/rules-unit-testing` installed with `--no-save --package-lock=false`, removed afterwards | **exit 0**, `SMOKE OK: 42 passed, 0 failed` — evidence `rules-emulator-smoke.txt`. Covered: owner create/read/delete healthRecord; other-user read/write denied; anonymous read denied; unverified owner write denied; glucose 20 allowed / 601 denied; systolic 301 denied; unknown field denied; client timestamp denied; profile create/read + invalid height/unknown field denied; deletionMarker add/invalid state/delete-with-marker; medication time-list valid/invalid; dose `dateId` id/mismatch checks; meal valid/invalid enum; waterDay valid/bad id; activity valid/empty/invalid exercise; dailySummary; prediction owner read allowed, client create/delete denied; insight; fcmToken; adminAuditLogs read/write denied; unknown subcollection denied |
| Schema constant tests (unchanged) | `cd firebase && npm test` | **5 tests, 5 pass, 0 fail** (after `npm ci` restored the lockfile-only `node_modules`) |
| Dependency tree restoration | `npm ci --no-fund --no-audit` after removing temp smoke script | exit 0; `firebase/package.json` / `package-lock.json` unchanged by the temporary smoke dependency (`git status` shows no modifications); temp script deleted |
| No secrets introduced | scan of new/changed files; no `.env`, keystore, service-account JSON or credential literals added; `firebase/package.json` unchanged (no new dependency) | clean |
| No `*-old/` folder referenced or read | `Select-String -Path firebase/firestore.rules, firebase/firebase.json, firebase/README.md, DATABASE.md -Pattern "-old"` | **0 matches**; no `*-old/` folder was read |
| Exposed-file / git hygiene | `git status --porcelain --untracked-files=all`; no debug logs left in `firebase/` | only intended new files (`firebase/firestore.rules`, `firebase/firebase.json`, report + evidence) plus prior 03-01 files; `firestore-debug.log` removed |
| Docs updated first | `DATABASE.md` §3 bounds added before `firestore.rules`; no collection/route/env-var renamed | done |

## 4. Notes / deferred to later prompts

- **Prompt 03-04** adds committed `@firebase/rules-unit-testing` Rules tests
  and CI wiring; the smoke check here was temporary and is not in the repo.
- **Prompt 03-03** will add `firebase.json`'s `firestore.indexes.json`
  reference alongside the indexes file.
- **Prompt 05-05** owns backend prediction input ranges in `API.md`; Rules
  already reject all client writes to `predictions`.
- `exercises` array-of-maps deep validation is unrolled for up to 10 items
  (Rules language has no list iteration); the cap is documented in
  `DATABASE.md` §3.
- `systolic`/`diastolic` bounds (60–300 / 30–200) are documented in
  `DATABASE.md` §3; if phase 05-05 chooses different prediction-input bounds,
  update docs first and align both (healthRecords and predictions remain
  distinct write paths).

## 5. Files changed by this pass

| File | Change |
|---|---|
| `DATABASE.md` | §3 expanded: default-deny + verified-email writes, server-timestamp rules, Rules validation bounds, prediction-range ownership note, marker-first delete |
| `firebase/firestore.rules` | new: complete default-deny owner-only Rules with validation |
| `firebase/firebase.json` | new: Firestore rules + emulator ports/auth wiring |
| `firebase/README.md` | files table (`firestore.rules`, `firebase.json` ✅) + Security Rules section |
| `docs/reports/phase-03/03-02-write-security-rules.md` | this report |
| `docs/reports/phase-03/evidence/03-02/rules-emulator-smoke.txt` | temporary 42-check smoke output (exit 0) |
| `docs/reports/phase-03/evidence/03-02/seed-verify-with-rules.txt` | seed + verify with rules loaded (exit 0) |

## Verify-before-done checklist

- [x] **Rules deploy to emulator without errors; tests in next prompt** — `firebase.json` wires `firestore.rules`; emulator started with rules loaded (no missing-rules warning / compile error); smoke 42/42 passed; full Rules tests are prompt 03-04.
- [x] **Default-deny, owner-only Rules with field presence/type/range validation; predictions client-read-only** — verified by smoke checks and rule review.
- [x] **No secrets introduced; no `*-old/` folder referenced or read** — evidence above.
- [x] **Docs updated first if any name/contract changed** — validation bounds added to `DATABASE.md` §3 before rules; no names/contracts renamed.
