# Phase 01 · Prompt 01-90 — Phase 01 consistency check report

**Prompt executed:** `prompts/phase-01-foundation/90-phase-consistency-check.md`
**Date:** 2026-12-22 (checks run 2026-12-21 evening → 2026-12-22)
**Scope:** re-verify phase-01 outputs (`01-01` … `01-05`) against all root docs
and the `SECURITY.md` §9 subset relevant at this gate (secrets, env vars,
exposed files, CORS, headers, debug flags, dependency audit).

## Verdict

**PASS** — after **one real defect was found and fixed** (debug keystore SHA-1
had been recorded on the `fitguard-prod` Android app despite the `409` error
seen in prompt 01-04; removed and docs corrected). Everything else re-ran
clean. No unresolved contradictions remain; no secrets tracked; no `*-old/`
folder read or referenced.

---

## 1. Prompt 01 checks re-run

| # | Original prompt | Re-run evidence | Status |
|---|---|---|---|
| 01-01 | Root docs consistency | Root docs untouched since 01-01; spot-checked names below (`§2`); encoding scan on edited docs clean; no new collection/route/env names introduced by 01-03/04/05 | ✅ |
| 01-02 | Repo scaffold | `git ls-files` = 149 files (pre-report) staged, `git status` non-add entries = 0; `.gitignore` probes (`§5`); `.env.example` names = 6 canonical names; `*-old/` still excluded via `.git/info/exclude` | ✅ |
| 01-03 | Firebase Spark projects | Live re-check on 2026-12-21/22: both projects `billingEnabled: false`; Firestore `(default)` `asia-southeast2` `FIRESTORE_NATIVE` `PESSIMISTIC`; Auth config 200 with `email.enabled=true`, `passwordRequired=true`, only `google.com` IdP; Hosting sites `fitguard-dev.web.app` / `fitguard-prod.web.app`; 0 storage buckets, 0 Pub/Sub topics/subscriptions, 0 BigQuery datasets, no `cloudfunctions`/`run`/`cloudbuild`/`artifactregistry` APIs | ✅ (after SHA fix, `§4 F1`) |
| 01-04 | Android project scaffold | `.\gradlew.bat assembleDebug --no-daemon --console=plain` → **BUILD SUCCESSFUL** (39 tasks up-to-date, 1m 31s); APK `app-debug.apk` 20,679,461 bytes; `aapt2 dump badging` → `com.fitguard.app`, v0.1.0, minSdk 26, targetSdk 37, launchable `com.fitguard.app.MainActivity`; fresh headless emulator (`fitguard_test`, API 37): install `Success`, cold start `Status: ok`, `topResumedActivity=com.fitguard.app/.MainActivity`, no `AndroidRuntime` errors; UI hierarchy Home/Log/Medication/Profile placeholders all switch; screenshot pixel check: `#F7FAF8` 147,087 · `#FFFFFF` 12,858 · `#0B6E4F` 640 · `#161C1C`-family text, **0** Material 3 purple default hits | ✅ |
| 01-05 | Node/TS backend scaffold | `npm run typecheck` exit 0 · `npm run build` exit 0 · `npm run lint` exit 0 · `npm run format:check` exit 0 · `npm audit` **0 vulnerabilities**; server on `NODE_ENV=development PORT=8080 ALLOWED_ORIGINS=http://localhost:3000`: `GET /health` → `200 {"status":"ok","modelLoaded":false,"modelVersion":"unavailable"}`; CSP `default-src 'none' … frame-ancestors 'none'`, `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`, COOP/CORP present, no `X-Powered-By`, no HSTS in dev; allowed origin echoed in `Access-Control-Allow-Origin`, disallowed origin `http://evil.example` → 0 `Access-Control-Allow-*` headers; `GET /missing` → `404 {"error":{"code":"not_found","message":"Not found."}}` | ✅ |

## 2. Contract / name consistency (docs ↔ code ↔ live state)

| Item | Contract source | Code / live value | Match |
|---|---|---|---|
| Firebase projects | `ARCHITECTURE.md` §Deployment, `DATABASE.md` §1, `firebase/.firebaserc` | `fitguard-dev` (`972457442285`), `fitguard-prod` (`1054532034422`); `.firebaserc` default/dev → dev, prod → prod | ✅ |
| Firestore DB | `DATABASE.md` §1 (default DB only) | `projects/<id>/databases/(default)` · `asia-southeast2` · `FIRESTORE_NATIVE` · `PESSIMISTIC` on both | ✅ |
| Auth providers | `SECURITY.md` §2, `PRD.md` §3.4 | Email/Password (`passwordRequired: true`) + `google.com` only, both projects; authorized domains include `<project>.web.app` / `.firebaseapp.com` / `localhost` | ✅ |
| Android package / app IDs | `android/README.md`, `firebase/README.md` | `com.fitguard.app`; dev app `1:972457442285:android:ab416689703c067c1f85e4`, prod app `1:1054532034422:android:cddfd223cb5e03f403e457` | ✅ |
| SHA-1 fingerprints | `firebase/README.md` (dev = debug SHA-1; prod = release SHA-1 in phase 09) | dev: `37ba783cebc2a6e59496dc3357d0dee3552ed873` (`SHA_1`) only; prod: **0 entries** (fixed, `§4 F1`) | ✅ |
| Env var names | `SECURITY.md` §1, `.env.example` | `PORT`, `NODE_ENV`, `ALLOWED_ORIGINS`, `MODEL_DIR`, `FIREBASE_SERVICE_ACCOUNT_JSON`, `GOOGLE_APPLICATION_CREDENTIALS` — identical in `.env.example` and `backend/src/config/env.ts`; no extra `process.env` read; no values in repo | ✅ |
| Routes | `API.md` (`GET /health` public, `/api/v1/*` later) | only `GET /health` registered; response shape `{status, modelLoaded, modelVersion}` matches `API.md` | ✅ |
| Collections | `DATABASE.md` §1 | no Firestore access in code yet (phase 03/04/05) — nothing to conflict | ✅ n/a |
| Error envelope | `API.md` Conventions | `{ "error": { "code", "message" } }`; no stack traces | ✅ |
| Design tokens | `DESIGN_SYSTEM.md` §2–3 | theme uses `#0B6E4F` primary, `#F7FAF8` background, `#FFFFFF` surface, type scale; no purple defaults (pixel-verified) | ✅ |
| Package tree | `ARCHITECTURE.md` components | `android/`, `backend/`, `ml/` (README placeholder), `firebase/`, `docs/reports/phase-01/`, `prompts/`; no extra top-level dirs tracked | ✅ |

## 3. `SECURITY.md` §9 checklist — phase-01 subset

| §9 item | Phase-01 status | Evidence |
|---|---|---|
| Secrets scan clean (working tree + history); `.env.example` current | ✅ | gitleaks 8.30.1 over a temp copy of all git-tracked/index files → **no leaks found** (`§5`). Full working-dir scan only flags the two untracked `google-services.json` files (gitignored local dev config + excluded `*-old/` copy). Repo has **no commits yet** (git identity unset), so history scan = index scan. `.env.example` lists the 6 canonical names with dummy values only. |
| Env vars inventoried; values only in host/CI secrets | ✅ | `§2` table; backend config validates and never logs `FIREBASE_SERVICE_ACCOUNT_JSON` content; `.env` gitignored and absent |
| Admin routes: token + claim enforced, audit log tested | ⏳ not applicable in phase 01 — no admin routes yet (phase 05 / 07) | — |
| Auth: no password handling; token verification tested | ⏳ not applicable yet — no auth code in phase 01; no password code anywhere | grep: no `password` handling in `android/`/`backend/` source |
| User access / Firestore Rules | ⏳ phase 03 (`firestore.rules` not created yet; listed as planned in `firebase/README.md`) | — |
| Input sanitization / schema tests | ⏳ phase 05/07 (no business endpoints yet); malformed JSON rejected `400 invalid_json`, body cap 32 kB → `413` | curl `{bad` → 400 |
| Rate limiting 429 | ⏳ phase 05/07 (only public `/health` exists) | — |
| CORS: only allowlisted origins succeed | ✅ | allowed origin echoed; `evil.example` gets no ACAO; `ALLOWED_ORIGINS=*` fails config |
| Security headers present (curl) | ✅ | see `§1` row 01-05; HSTS `max-age=31536000; includeSubDomains` only when `NODE_ENV=production` (verified in 01-05) |
| Debug off: production flags verified | ✅ (what exists now) | backend: debug logs only when `NODE_ENV=development`; production run emitted only `INFO listening` + HSTS (01-05); Android: release `isMinifyEnabled = true`, `isShrinkResources = true`, proguard rules present; release build/signing verification is phase 09 |
| Dependencies updated; unused removed; audit clean | ✅ | `npm audit` 0 vulnerabilities; backend deps `express`, `helmet`, `cors` all imported, dev deps used; Android Firebase deps (Auth/Firestore/Messaging/Crashlytics) are declared by prompt 01-04 and consumed from phase 04+ (wiring only, no UI Firebase calls) |
| Exposed-files scan clean (repo + deploy artifact) | ✅ | tracked files contain no `.env`, keystore, service-account JSON, `google-services.json`, `local.properties`, `node_modules/`, `dist/`; working tree only has gitignored `android/app/google-services.json` (local dev config, by policy). No deploy artifact exists yet (phase 09). |
| Firestore Rules emulator tests | ⏳ phase 03 | — |
| Full security audit signed off | this report (phase-01 subset); full audit is the phase-07 gate | — |

## 4. Findings & fixes

| # | Finding | Fix | Verified |
|---|---|---|---|
| F1 | `fitguard-prod` Android app had **1 SHA-1 entry** — the debug keystore fingerprint `37ba783cebc2a6e59496dc3357d0dee3552ed873` (`sha/c6201d5b4b580c47`) — even though prompt 01-04 saw `409 OAuth client already exists in a different project`. The fingerprint record was created before the OAuth client step failed. Docs said prod had none; trusting the debug key on prod is wrong. | Deleted the SHA record from the prod app via Firebase Management API `DELETE /v1beta1/projects/fitguard-prod/androidApps/<appId>/sha/c6201d5b4b580c47` (CLI has no `--force`); re-list → **0 entries**. Corrected the 01-04 report with a correction note and updated `android/README.md` + `firebase/README.md` to state prod must have 0 SHA-1 until phase 09. | `firebase apps:android:sha:list … --project fitguard-prod` → count 0; dev list still has the single debug SHA-1. |
| F2 (observation, no action) | `gcloud services list --enabled` includes `bigquery.googleapis.com`, `pubsub.googleapis.com` and related BigQuery APIs. These are Google-managed default-enabled APIs on Cloud projects, not resources. | Checked resources: **0** BigQuery datasets (API response has no `datasets`), **0** Pub/Sub topics/subscriptions, **0** storage buckets; `billingEnabled: false` on both; no `cloudfunctions`/`run`/`cloudbuild`/`artifactregistry`. Nothing to disable; recorded here for the phase-07 audit. | live API checks 2026-12-21 |
| F3 (doc precision) | `android/README.md` said Google "rejects the same package+SHA-1 pair in a second project" as the reason prod stays clean. The real behaviour: the OAuth client call returns `409`, but the SHA record is still created. | README + `firebase/README.md` reworded to describe the actual behaviour and the gate removal (F1). | docs read back |

No other inconsistency was found. `docs/reports/phase-01/01-05-node-backend-scaffold.md`
mentions `*-old/` only in its checklist ("no `*-old/` folder referenced or
read"); `AGENTS.md` and the dated design spec are the only other tracked files
mentioning `-old` (rule statements / superseded banner). No `*-old/` folder was
read during this pass; `fitguard-app-old/app/google-services.json` was flagged
by the gitleaks working-dir scan only as a skipped/finding path and was not
opened.

## 5. Verification evidence

| Check | Command | Result |
|---|---|---|
| Git status | `git status --porcelain` | 149 entries before this report, all staged (`A`), 0 non-add |
| Git ignore probes (ignored) | `git check-ignore -v .env backend/.env backend/.env.production android/app/release.jks firebase/service-account.json android/app/google-services.json backend/dist/index.js backend/node_modules/x/index.js exports/users.json backups/x.sqlite firebase/firebase-debug.log` | all 11 matched by `.gitignore` rules (`.env*`, `*.jks`, `*service-account*.json`, `google-services.json`, `dist/`, `node_modules/`, `exports/`, `backups/`, `firebase-debug.log*`) |
| Git ignore probes (keep-tracked) | `git check-ignore .env.example firebase/.firebaserc android/app/src/main/AndroidManifest.xml backend/package.json backend/package-lock.json firebase/public/.gitkeep` | empty output (none ignored) |
| Forbidden files in index | `git ls-files` regex for `.env*`, `*.jks`, `*.keystore`, `*.p12`, `*.pfx`, `*.pem`, `service-account*.json`, `google-services.json`, `local.properties`, `node_modules/`, `backend/dist/` | only `.env.example` (allowed) |
| Working-tree exposed files | recursive `Get-ChildItem -Force` excluding `node_modules/build/.gradle/.git/dist/-old` | `.env.example` (allowed) and `android\app\google-services.json` (gitignored, local-only) |
| Backend env names | `Select-String` `env\.[A-Z_]+` in `backend/src` vs `.env.example` | both sets = `ALLOWED_ORIGINS`, `FIREBASE_SERVICE_ACCOUNT_JSON`, `GOOGLE_APPLICATION_CREDENTIALS`, `MODEL_DIR`, `NODE_ENV`, `PORT` |
| Project ids / app ids | `Select-String` over tracked files (excluding prompts/reports/spec) | only `fitguard-dev`/`fitguard-prod`, project numbers `972457442285`/`1054532034422`, app ids `…ab416689703c067c1f85e4`/`…cddfd223cb5e03f403e457` in `ARCHITECTURE.md`, `DATABASE.md`, `firebase/.firebaserc`, `firebase/README.md`, `android/README.md` — no mismatched numbers |
| Firebase live state | `gcloud billing projects describe`; `gcloud firestore databases list`; Identity Toolkit Admin API; `firebase apps:list ANDROID`; `firebase apps:android:sha:list`; Hosting API; `gcloud services list --enabled`; Pub/Sub + BigQuery APIs | see `§1` row 01-03 and `§4` |
| Android build + launch | `.\gradlew.bat assembleDebug --no-daemon --console=plain`; `aapt2 dump badging`; emulator install/start/UI dump/tab taps/screencap pixel histogram | see `§1` row 01-04 |
| Backend build + HTTP | `npm run typecheck/build/lint/format:check`, `npm audit`, `node dist/index.js` + `curl.exe` | see `§1` row 01-05 |
| Secrets scan (tracked/index files) | copy of `git ls-files` to temp dir → `gitleaks dir <tmp> --no-banner --redact` | `scanned ~273,689 bytes`, **`no leaks found`**, exit 0 |
| Secrets scan (full working dir) | `gitleaks dir . --max-target-megabytes 2` | 2 `gcp-api-key` findings, both untracked: `android/app/google-services.json` (gitignored, local-only) and `fitguard-app-old/app/google-services.json` (excluded `*-old/`); expected, not in git |
| Encoding / mojibake on edited docs | node scan for U+FFFD / U+00C2 / U+00E2 on `android/README.md`, `firebase/README.md`, `01-04` report, this report | 0 bad code points |
| `-old` mentions in tracked files | `Select-String '[A-Za-z0-9]+-old'` over `git ls-files` | only `AGENTS.md` (rule), dated design spec (superseded banner), `01-05` report (checklist line) |

## 6. Files changed by this pass

| File | Change |
|---|---|
| `docs/reports/phase-01/01-90-phase-consistency-check.md` | this report |
| `android/README.md` | SHA-1 paragraph corrected: dev-only debug fingerprint, prod 0 SHA-1, gate removal note |
| `firebase/README.md` | prod SHA-1 row + paragraph corrected; warns never to add debug fingerprint to prod |
| `docs/reports/phase-01/01-04-android-scaffold.md` | correction note under the SHA-1 bullet (F1) |
| Firebase live state | deleted stray debug SHA-1 record from `fitguard-prod` Android app (not a repo file) |

No root doc (collection/route/env-var contract) changed; no code changed.

## Verify-before-done checklist

| Criterion | Status |
|---|---|
| Consistency report signed off; failures fixed in docs or scaffold, not ignored | ✅ F1 fixed in live Firebase state + docs; F2 recorded with resource checks; F3 doc precision fixed |
| No secrets introduced | ✅ gitleaks tracked-file scan clean; no forbidden files staged |
| No `*-old/` folder referenced or read | ✅ |
| Docs updated first if any name/contract changed | n/a — no collection/route/env-var name changed; `android/README.md` + `firebase/README.md` + 01-04 report corrected to match live state |
