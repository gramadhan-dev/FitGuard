# FitGuard — Database (Firebase / Firestore)

MySQL is fully replaced by **Cloud Firestore** (default database, one per
Firebase project — the free Spark quota applies to exactly one database per
project). Firebase Auth owns identities; there is no user/password table.

Projects: `fitguard-dev`, `fitguard-prod` (separate Spark quotas).
Local development and all tests run against the **Emulator Suite** first.

## 1. Structure (all health data lives under the owner)

```
users/{uid}                                  ← Auth user id = document id
  profile {                                  (map) name, birthYear, sex,
                                                   heightCm, weightKg,
                                                   diabetesStatus
                                                   ('type1'|'type2'|'none'|'unknown'),
                                                   goals {waterMl, steps},
                                                   prefs {largeText, language, notifEnabled}
                                             }
  healthRecords/{autoId}                     glucoseMgDl:int, systolic:int,
                                                   diastolic:int, note?:string,
                                                   createdAt:timestamp
  medications/{autoId}                       name, doseType, quantity:int,
                                                   scheduleTimes:string[] ('HH:mm'),
                                                   active:bool, createdAt
    doses/{dateId}                           dateId='YYYY-MM-DD';
                                                   taken:string[] times,
                                                   missed:string[] times,
                                                   utcOffsetMinutes:int, updatedAt
  meals/{autoId}                             type ('breakfast'|'lunch'|'dinner'|'snack'),
                                                   foodName, calories:int,
                                                   portion:float, portionUnit, createdAt
  waterDays/{dateId}                         totalMl:int, entries derived per day,
                                                   utcOffsetMinutes:int, updatedAt
  activityDays/{dateId}                      steps:int, calories:int,
                                                   weightKg?:float,
                                                   exercises:[{name, minutes}],
                                                   source ('manual'|'healthConnect'),
                                                   utcOffsetMinutes:int, updatedAt
  dailySummaries/{dateId}                    glucoseLast?, glucoseAvg?,
                                                   waterMl, steps, mealsCount,
                                                   dosesTaken, dosesDue,
                                                   utcOffsetMinutes:int, updatedAt
  predictions/{autoId}                       inputs{age, glucose, systolic,
                                                   diastolic, bmi, pregnancies?,
                                                   familyHistory:bool},
                                                   imputed:string[] ('pregnancies'),
                                                   probability:float, label:string,
                                                   modelVersion:string, createdAt
                                                   (written ONLY by backend Admin SDK)
  insights/{weekId}                          (v1, phase 6) on-device-generated
                                                   insight text, cached for display:
                                                   text:string, generatedAt:timestamp;
                                                   optional — dailySummaries stay
                                                   the source of truth
  fcmTokens/{tokenId}                        token, platform, updatedAt
  deletionMarker {                           (map, optional — account-deletion state
                                                   machine) state ('requested'|
                                                   'deleting'|'failed'|'completed'),
                                                   requestedAt:timestamp, updatedAt }

adminAuditLogs/{autoId}                      (root-level, backend-only) actorUid,
                                                   action, target, result, at —
                                                   never health payloads; written
                                                   only by the backend Admin SDK,
                                                   all clients denied by Rules
```

Notes:

- `profile` and `deletionMarker` are **map fields on the `users/{uid}`
  document** — Firestore paths alternate collection/document, so a document
  cannot sit directly under another document. Everything else indented under
  `users/{uid}` is a subcollection (`profile.weightKg` in the notes below
  still means the map field on the user document).
- **Per-day documents** (`waterDays`, `activityDays`, `doses`) replace
  per-event documents for high-frequency logs — fewer writes, bounded
  deletion, cheap history.
- `dailySummaries` are maintained by the **client** via Firestore
  transactions; a reconciliation recompute runs when opening a day that may
  be stale (offline gap/second device). Single primary device assumed for
  the pilot; drift is documented, not hidden.
- `profile.weightKg` is the current weight used for BMI; `activityDays.weightKg`
  is the per-day value written by manual entry or the Health Connect import
  (`PRD.md` §6.2).
- All timestamps are Firestore `serverTimestamp()` on write; `dateId`
  (`YYYY-MM-DD`) uses the device-local date (Indonesia: no DST; every
  `dateId`-keyed document also stores `utcOffsetMinutes:int`, minutes east of
  UTC — e.g. `420` for WIB). `dateId` format lives in code constants; the
  `weekId` format is defined when phase 06 implements `insights`.
- No document ever stores passwords, tokens, or secrets.

## 2. Indexes (commit `firestore.indexes.json`)

- `healthRecords` by `createdAt` desc; `meals` by `createdAt` desc;
  `predictions` by `createdAt` desc — automatic collection-scope single-field
  descending indexes, declared explicitly in `fieldOverrides` so the
  dependency is reviewable (Firestore rejects single-field entries under
  `indexes`; all three default modes are kept enabled).
- `medications` by `active` + `createdAt`: composite `active` ASC +
  `createdAt` DESC, serving `where('active', '==', true/false)` +
  `orderBy('createdAt', 'desc')` (active list newest-first) and
  `orderBy('active', 'asc').orderBy('createdAt', 'desc')`.
- `dateId`-keyed collections (`waterDays`, `activityDays`, `dailySummaries`,
  `medications/{id}/doses`) and `insights` are read by document id or
  `__name__` range queries (date order = document-id order); covered by
  Firestore's automatic document-id index — no custom index.
- Queries must be paginated (`limit` + startAfter) — never whole-collection
  listeners on history.

## 3. Security Rules are the database's first line of defence

(Full policy in `SECURITY.md`.) Default-deny; owner-only access
`request.auth.uid == uid`; health-data writes require a verified email
(`request.auth.token.email_verified == true`); field presence/type/range
validation mirroring the API schemas and rejecting unknown fields; all
timestamps are server timestamps (`request.resource.data.<field> ==
request.time`, immutable `createdAt`); predictions are **read-only for
clients and writable only via the backend** (Admin SDK bypasses Rules, so
the backend enforces ownership itself after token verification);
`fcmTokens` writable only for own tokens; the root-level `adminAuditLogs`
collection is denied to every client (backend-only).

Rules-enforced bounds on client-writable data (mirrored from the onboarding
validation and API schemas; `firestore.rules` is the last line):

- `profile`: `birthYear` 1900..current year, `heightCm` 50..250,
  `weightKg` 10..500, `goals.waterMl` 100..20000, `goals.steps`
  100..100000; closed enums `sex`, `diabetesStatus`, `prefs.language`.
- `healthRecords`: `glucoseMgDl` 20..600, `systolic` 60..300,
  `diastolic` 30..200 with `systolic > diastolic`, `note` ≤500 chars.
- `meals`: `calories` 0..10000, `portion` >0 and ≤100, string caps
  (`foodName` ≤200, `portionUnit` ≤30), closed `type` enum.
- Per-day docs: ids match `dateId` (`YYYY-MM-DD`); `utcOffsetMinutes`
  −840..840; `totalMl` ≤50000; `steps` ≤200000; activity `calories`
  ≤50000, optional `weightKg` 10..500, `exercises` ≤10 items of
  `{name ≤100, minutes 1..1440}`; `doses.taken`/`missed` and
  `medications.scheduleTimes` are `HH:mm` lists (≤24); `quantity` 1..10000;
  `dosesDue`/`dosesTaken`/`mealsCount` ≤100.
- `predictions` input ranges (`age`, `glucose`, `systolic`, `diastolic`,
  `bmi`, `pregnancies`) are owned by the backend schema in `API.md`
  (phase 05) — Rules never accept client writes to predictions.
- `deletionMarker`: closed `state` enum (`requested|deleting|failed|
  completed`), `requestedAt` preserved on state updates, `updatedAt`
  server-timestamped; the `users/{uid}` document may only be deleted once a
  marker exists (marker-first account deletion).

## 4. Quota budget (Spark — design, don't discover)

Spark limits (re-verify at build time): 1 GiB stored · 50k reads/day ·
20k writes/day · 20k deletes/day · 10 GiB/mo egress, per project.
Design budget: ≈30 reads and 25–40 writes per active user/day (daily
summaries + per-day docs make this possible) → pilot ≈200–500 DAU.
Exceeding a quota disables that product until reset — the app queues
offline with capped backoff and shows a local-only banner
(`TESTING.md` §Per-feature minimums).
Storage growth is modelled in the plan; when 1 GiB approaches, rollup =
compact old detailed logs into monthly archive docs (batched, spread over
days to respect the delete quota).

## 5. Backup, export, deletion

- **User export:** client-side CSV generation from own subcollections.
- **Account deletion:** marker-first state machine, batched resumable
  deletion of every subcollection, then Auth user deletion after
  re-authentication. No Admin-SDK key lives in CI for routine backups.
- **Server backup:** out of v1 scope (native export-to-GCS needs Blaze).

## 6. Environments & migrations

Schema changes are doc-first: update this file → update Rules/indexes →
update emulator seed → run Rules tests (`TESTING.md`). No production data
migration tooling exists on Spark; pilot data is disposable by design.
