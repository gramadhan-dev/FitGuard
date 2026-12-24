# Phase 01 · Prompt 01-03 — Firebase Spark projects report

**Prompt executed:** `prompts/phase-01-foundation/03-setup-firebase-spark-projects.md`
**Date:** 2026-12-21
**Account used (CLI):** `gramadhan.dev@gmail.com` (firebase-tools 15.37.0, gcloud SDK)

## Result: PASS (both projects, Spark, no billing)

| Item | fitguard-dev | fitguard-prod | Evidence |
|---|---|---|---|
| Project created (`firebase projects:create`) | ✅ `972457442285` | ✅ `1054532034422` | `firebase projects:list`; `GET firebase.googleapis.com/v1beta1/projects/<id>` → `state: ACTIVE` |
| Billing disabled (Spark) | ✅ `billingEnabled: false`, `billingAccountName: ''` | ✅ `billingEnabled: false`, `billingAccountName: ''` | `gcloud billing projects describe <id>` (re-checked 2026-12-21 after Auth setup) |
| Cloud Firestore default DB `(default)` | ✅ `asia-southeast2`, Standard, Native, PESSIMISTIC | ✅ `asia-southeast2`, Standard, Native, PESSIMISTIC | `firebase firestore:databases:create "(default)" --location asia-southeast2`; `GET firestore.googleapis.com/v1/projects/<id>/databases` |
| Hosting default site | `fitguard-dev.web.app` (auto-created) | `fitguard-prod.web.app` (auto-created) | `GET firebasehosting.googleapis.com/v1beta1/projects/<id>/sites` |
| Authentication: Email/Password | ✅ `signIn.email.enabled: true`, `passwordRequired: true` | ✅ `signIn.email.enabled: true`, `passwordRequired: true` | `GET identitytoolkit.googleapis.com/admin/v2/projects/<id>/config` → 200 |
| Authentication: Google | ✅ `google.com` enabled, OAuth client + secret present | ✅ `google.com` enabled, OAuth client + secret present | `GET .../defaultSupportedIdpConfigs` → only `google.com` enabled; `config.signIn` shows only `email: true` |
| Cloud Storage / Functions / Run / Build | none | none | `gcloud services list --enabled` has no `cloudfunctions`/`run`/`cloudbuild`/`artifactregistry`; `gcloud storage buckets list` → 0 buckets |
| `.firebaserc` | written | written | `firebase/.firebaserc` (`default`+`dev` → `fitguard-dev`, `prod` → `fitguard-prod`) |
| README updated | ✅ | ✅ | `firebase/README.md` — project ids, numbers, region, quota re-check date, Auth status |

## Commands that created state

1. `firebase projects:create fitguard-dev --display-name "FitGuard Dev"` (no billing linked)
2. `firebase projects:create fitguard-prod --display-name "FitGuard Prod"`
3. `gcloud services enable firestore.googleapis.com identitytoolkit.googleapis.com --project fitguard-dev`
   `gcloud services enable firestore.googleapis.com identitytoolkit.googleapis.com firebasehosting.googleapis.com --project fitguard-prod`
   (enabling the Firebase APIs does **not** link billing; verified `billingEnabled: false` afterwards)
4. `firebase firestore:databases:create "(default)" --location asia-southeast2 --project fitguard-dev`
5. `firebase firestore:databases:create "(default)" --location asia-southeast2 --project fitguard-prod`

Region rationale: `asia-southeast2` (Jakarta) is the closest Firestore location
to Indonesian pilot users; single-region keeps us inside the per-project Spark
no-cost quota; the choice is permanent once the database exists.

## Spark quotas — re-verified 2026-12-21

Fetched https://firebase.google.com/pricing on 2026-12-21. No-cost (Spark) limits:

- **Cloud Firestore (Standard edition):** 1 GiB stored · 50K reads/day ·
  20K writes/day · 20K deletes/day · 10 GiB/month egress — **matches
  `DATABASE.md` §4 exactly**, no doc change needed.
- **Authentication:** 50K MAU. Phone Auth is Blaze-only.
- **Hosting:** 10 GB stored · 360 MB/day transfer.
- **Remote Config:** 100K fetch requests/day per project.
- **FCM, Crashlytics, Analytics, App Check:** no-cost on Spark.
- **Cloud Functions / Cloud Storage / Cloud Run / Cloud Build:** not available on
  Spark (Blaze-only) — excluded by design.

## Authentication setup — console click, verified after

New Spark projects have no Identity Toolkit config, and creating it via API
requires billing. Probes before the console step:

- `GET identitytoolkit.googleapis.com/admin/v2/projects/<id>/config` → `404 CONFIGURATION_NOT_FOUND`
- `PATCH .../config?updateMask=signIn.email.enabled,...` → `404 CONFIGURATION_NOT_FOUND`
- `POST identitytoolkit.googleapis.com/v2/projects/<id>/identityPlatform:initializeAuth` →
  `400 BILLING_NOT_ENABLED : Identity Platform feature requires billing to be enabled.`

So the owner enabled Auth once in the console per project (no card, Spark kept):
Authentication → **Get started** → **Email/Password → Enable → Save** →
**Google → Enable → support email → Save**.

Verified afterwards via the Identity Toolkit Admin API on 2026-12-21:

| Check | fitguard-dev | fitguard-prod |
|---|---|---|
| `config` HTTP status | 200 | 200 |
| `signIn.email` | `{enabled: true, passwordRequired: true}` | `{enabled: true, passwordRequired: true}` |
| `defaultSupportedIdpConfigs` enabled | `google.com` only (clientId + secret present) | `google.com` only (clientId + secret present) |
| `authorizedDomains` | `localhost`, `fitguard-dev.firebaseapp.com`, `fitguard-dev.web.app` | `localhost`, `fitguard-prod.firebaseapp.com`, `fitguard-prod.web.app` |
| Billing after setup | `billingEnabled: false` | `billingEnabled: false` |
| Anonymous / Phone providers | not enabled | not enabled |

No secret values are reproduced in this report (provider secrets stay in Firebase).

## Verify-before-done checklist

| Criterion | Status |
|---|---|
| Console/settings list shows Spark plan on both projects | ✅ `billingEnabled: false` on both; no Blaze-only APIs enabled; 0 storage buckets; Auth enabled through the console on Spark without a payment method |
| No deployment step so far requires a card or billing account | ✅ every step ran without billing; the only billing-gated call (`initializeAuth`) was **not** used |
| No secrets introduced | ✅ none (`.firebaserc` has project ids only; no service-account keys or client secrets in the repo) |
| No `*-old/` folder referenced or read | ✅ |
| Docs updated first if any name/contract changed | n/a — no collection/route/env-var change; `firebase/README.md` updated with project ids, region, quota date, Auth status |
