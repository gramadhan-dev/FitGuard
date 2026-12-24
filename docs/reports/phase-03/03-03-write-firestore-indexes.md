# Phase 03 · Prompt 03-03 — Write Firestore indexes report

**Prompt executed:** `prompts/phase-03-firebase-data-security/03-write-firestore-indexes.md`
**Date:** 2026-12-24
**Objective:** define the composite/single-field indexes from `DATABASE.md` §2
in `firestore.indexes.json`; every future query in `PRD.md` §6 must be
satisfiable by these indexes + pagination.

## Verdict

**PASS** — `firebase/firestore.indexes.json` declares the medications composite
index and the explicit `createdAt` single-field declarations; `firebase.json`
wires the indexes file; the emulator starts cleanly with the config; a
query-plan probe ran 7 representative queries and the emulator's `:indexUsage`
report matched the declared composite index exactly (**17 config/plan checks
passed, 7/7 queries served**). Seed + verify still green (16 documents) and
schema tests 5/5. No secrets introduced; no `*-old/` folder referenced or read.
`DATABASE.md` §2 was updated **before** the index file with directions and the
single-field declaration approach (no collection/route/env-var renamed).

---

## 1. Doc-first contract clarification (`DATABASE.md` §2)

`DATABASE.md` §2 named the collections but not directions or how single-field
indexes should be expressed. Updated first:

| Topic | Clarification recorded in `DATABASE.md` §2 |
|---|---|
| `healthRecords` / `meals` / `predictions` | `createdAt` descending — automatic collection-scope single-field indexes, declared explicitly in `fieldOverrides` (Firestore rejects single-field entries under `indexes`; all three default modes ASC/DESC/CONTAINS kept enabled) |
| `medications` | composite **`active` ASC + `createdAt` DESC** — serves `where('active', '==', true/false)` + `orderBy('createdAt', 'desc')` and `orderBy('active', 'asc').orderBy('createdAt', 'desc')` |
| `dateId`-keyed collections + `insights` | read by document id / `__name__` range queries (date order = document-id order); covered by Firestore's automatic document-id index — no custom index |
| Pagination | unchanged: `limit` + `startAfter`; never whole-collection listeners on history |

## 2. What was built

| Path | Purpose |
|---|---|
| `firebase/firestore.indexes.json` | `indexes`: medications composite (`active` ASC, `createdAt` DESC). `fieldOverrides`: `healthRecords`, `meals`, `predictions` `createdAt` single-field declarations at `COLLECTION` scope with ASC + DESC + CONTAINS (explicit DESC dependency, defaults preserved) |
| `firebase/firebase.json` | `firestore.indexes: "firestore.indexes.json"` added alongside rules + emulator ports |
| `DATABASE.md` | §2 directions, single-field declaration note, dateId/no-custom-index note |
| `firebase/README.md` | files table updated (indexes ✅, firebase.json extended) + "Firestore indexes" section with query coverage and emulator `__name__` descending limitation |

Why `fieldOverrides` instead of single-field entries under `indexes`:
production Firestore rejects a single-field entry in `indexes` ("this index is
not necessary, configure using single field index controls"); collection-scope
single-field indexes are automatic and controlled via `fieldOverrides`
(verified against Firebase's index-definition docs). Keeping ASC + CONTAINS in
each override preserves the automatic defaults while declaring DESC explicitly.

## 3. Query coverage (`PRD.md` §6 + `DATABASE.md` §2)

| Query | Index used |
|---|---|
| `healthRecords` `orderBy('createdAt', 'desc').limit(N)` (+ `startAfter` pagination) | automatic `createdAt` DESC single-field (declared in `fieldOverrides`) |
| `meals` `orderBy('createdAt', 'desc').limit(N)` (history / recent meals) | automatic `createdAt` DESC single-field (declared) |
| `predictions` `orderBy('createdAt', 'desc').limit(N)` (history) | automatic `createdAt` DESC single-field (declared) |
| `medications` `where('active', '==', true/false).orderBy('createdAt', 'desc').limit(N)` (active list / reminders) | composite `active` ASC + `createdAt` DESC |
| `medications` `orderBy('active', 'asc').orderBy('createdAt', 'desc').limit(N)` | same composite `active` ASC + `createdAt` DESC |
| `waterDays` / `activityDays` / `dailySummaries` / `doses` date ranges (charts, export, history) | automatic `__name__` index (document-id order = dateId order) |
| `insights` by `weekId` | direct document read; no index |
| profile / daily summary direct reads; `fcmTokens` own-token reads | direct document reads / default indexing |

Note: the emulator rejects **descending** `__name__` scans
(`FAILED_PRECONDITION: Firestore does not support descending key scans`), so
`dateId`-range queries use ascending document-id order with bounds and reverse
in memory where newest-first display is needed. No descending key index is
declared.

## 4. Verification evidence

Raw outputs: `docs/reports/phase-03/evidence/03-03/index-plan.txt` and
`docs/reports/phase-03/evidence/03-03/seed-verify-with-indexes.txt`.

| Check | Command / method | Result |
|---|---|---|
| Emulator starts with indexes config | `firebase emulators:exec --only firestore,auth --project demo-fitguard "node seed/seed-emulator.mjs && node seed/verify-emulator.mjs"` (with `firebase.json` pointing at `firestore.indexes.json`) | **exit 0**; no config/JSON errors; seed + verify OK (16 documents, 16 fresh server timestamps) — evidence `seed-verify-with-indexes.txt` |
| Index config static checks + query plans | Temporary probe (`firebase/seed/_index-plan.mjs`, removed afterwards) run in `emulators:exec` after seeding; parsed `firestore.indexes.json` + ran representative queries + fetched emulator `:indexUsage` report | **exit 0**, `INDEX PLAN OK: 0 failure(s)` — evidence `index-plan.txt`. Config checks: medications composite declared with `active ASC + createdAt DESC`; no single-field entries under `indexes`; `healthRecords`/`meals`/`predictions` `createdAt` `fieldOverrides` declared with `COLLECTION` DESC and ASC+CONTAINS preserved (**12 ok**). Queries served: healthRecords/meals/predictions `createdAt desc` (2 docs each), medications `active == true/false` + `createdAt desc` (1/0 docs), medications `active asc + createdAt desc` (1 doc), dailySummaries `__name__ asc` (1 doc) — **7/7 query ok**. `:indexUsage` reported exactly one non-automatic index: `medications` `[active ASC, createdAt DESC, __name__ DESC]`, `queryScope COLLECTION`, `queries=3`; plan assertions **5 ok** |
| Seed + verify under rules + indexes | `firebase emulators:exec ... seed-emulator && verify-emulator` | exit 0 (`VERIFY OK — 16 documents checked, 16 server timestamps fresh`) |
| Schema constant tests | `cd firebase && npm test` | **5 tests, 5 pass, 0 fail** |
| Temporary probe removed | `Remove-Item seed/_index-plan.mjs`; `Get-ChildItem seed -Name` | only committed seed files remain; `firestore-debug.log` deleted |
| No secrets introduced | new/changed files contain only config/docs; no credentials, keys or env values; no dependency changes | clean |
| No `*-old/` folder referenced or read | `Select-String` over changed files; no `*-old/` path was read | no source reference (mentions of the rule in reports are not folder references) |
| Docs updated first | `DATABASE.md` §2 contracted before `firestore.indexes.json`; no collection/route/env-var renamed | done |

## 5. Notes / deferred

- Prompt 03-04 adds committed Rules unit tests; prompt 09-03 deploys
  `firestore.rules` + `firestore.indexes.json` to `fitguard-prod`.
- Emulator limitation: descending `__name__` scans are rejected; date-range
  queries use ascending document-id order (documented in `firebase/README.md`).
- `medications` direction chosen as `active` ASC + `createdAt` DESC per the
  documented query shapes; if a later UI needs `orderBy('active', 'desc')`
  first, add a composite index doc-first.

## 6. Files changed by this pass

| File | Change |
|---|---|
| `DATABASE.md` | §2: directions, single-field `fieldOverrides` note, dateId/no-custom-index note |
| `firebase/firestore.indexes.json` | new: medications composite + healthRecords/meals/predictions single-field `fieldOverrides` |
| `firebase/firebase.json` | added `"indexes": "firestore.indexes.json"` under `firestore` |
| `firebase/README.md` | files table update + "Firestore indexes (prompt 03-03)" section |
| `docs/reports/phase-03/03-03-write-firestore-indexes.md` | this report |
| `docs/reports/phase-03/evidence/03-03/index-plan.txt` | static config + query-plan + `:indexUsage` output (exit 0) |
| `docs/reports/phase-03/evidence/03-03/seed-verify-with-indexes.txt` | seed + verify with rules/indexes config loaded (exit 0) |

## Verify-before-done checklist

- [x] **Indexes cover healthRecords/meals/predictions by `createdAt` desc; medications `active`+`createdAt`** — declared in `firestore.indexes.json`; verified by config checks and served queries.
- [x] **Every future query in PRD §6 satisfiable by these indexes + pagination** — coverage table in §3; dateId collections covered by automatic `__name__` index; all history queries paginated per `DATABASE.md` §2.
- [x] **Emulator applies indexes cleanly; query plans match expectations** — emulator start exit 0; `:indexUsage` matched declared medications composite exactly; query probe exit 0 with 0 failures.
- [x] **No secrets introduced; no `*-old/` folder referenced or read** — evidence above.
- [x] **Docs updated first if any name/contract changed** — `DATABASE.md` §2 updated before index file; no names/contracts renamed.
