# FitGuard — API Contract

Two surfaces, one rule: **the client never talks to a database it doesn't
have permission for, and the backend never trusts the client.**

1. **Client ↔ Firebase (direct):** Auth + Firestore under Security Rules
   (`DATABASE.md`, `SECURITY.md`). Covers all CRUD for logs, profile,
   medications, tokens.
2. **Client ↔ Node backend (HTTPS/JSON):** only what client-direct cannot
   do — prediction inference and privileged operations. This file defines
   that surface. Base path `/api/v1`. All responses JSON.

## Conventions

- Auth: `Authorization: Bearer <Firebase ID token>` on every protected
  route. Backend verifies with Admin SDK `verifyIdToken` (checks signature,
  expiry, issuer). No token → `401`. Valid token, wrong owner/role → `403`.
- Errors: `{ "error": { "code": string, "message": string } }` — human
  message, machine code, **never** stack traces or internal details.
- Validation: every body is schema-validated and sanitized server-side
  (types, ranges, string lengths, unknown fields rejected) regardless of
  client validation (`SECURITY.md`).
- Rate limiting: per-user + per-IP token buckets (stricter on `/predict`
  and any auth-adjacent route). Exceeded → `429` with `Retry-After`.
- CORS: explicit origin allowlist from env (`ALLOWED_ORIGINS`), no wildcard.
- Versioning: `/api/v1` prefix; breaking changes bump the major segment.

## Endpoints

### `GET /health` (public, no auth)
Liveness/readiness probe. Returns `{ status: "ok", modelLoaded: bool,
modelVersion: string }`. No sensitive data. Used by deploy smoke tests.

### `POST /api/v1/predict` (auth: user; rate-limited strictly)
The only ML endpoint. Body (all numbers, ranges enforced):

```json
{ "age": 45, "glucose": 132, "systolic": 128, "diastolic": 82,
  "bmi": 27.4, "pregnancies": 2, "familyHistory": true }
```

`pregnancies` optional (omit = imputed median, recorded as imputed in the
saved record). Server: verify token → validate/sanitize → scale with
`scaler.json` → TF.js inference → write `users/{uid}/predictions/{id}` via
Admin SDK (inputs, probability, label, modelVersion, imputed flags) →
respond:

```json
{ "probability": 0.63, "label": "higher", "modelVersion": "pima-subset-1.0.0",
  "disclaimer": "screening_estimate_not_diagnosis" }
```

- Model unavailable/not loaded → `503` (client queues and retries later).
- Users who indicated a diagnosis at onboarding: client hides the feature;
  backend independently rejects with `422` code `already_diagnosed` if the
  profile says so (defense in depth — backend reads the profile doc via
  Admin SDK to check).

### `GET /api/v1/me` (auth: user; protected probe)
Verifies the caller's Firebase ID token via Admin SDK `verifyIdToken`
(signature, expiry, issuer, audience) and returns the caller's own uid:
`{ "uid": "<uid from verified token>" }`. The uid is derived **only** from
the verified token — body/query/header-supplied ids are ignored, so another
user's identity cannot be probed. Missing, malformed, expired, or forged
token → `401` with error code `unauthenticated` (generic message; the token
and verifier internals are never echoed or logged). If the backend has no
Firebase Admin credentials (development/test only) → `503` code
`auth_unavailable`. Route ownership/role checks that can yield `403`
`forbidden` arrive with the reserved routes below.

### `POST /api/v1/me/...` — reserved (phase 2)
Privileged operations are added here only (e.g. caregiver-link creation,
deletion execution). Each new route requires: token verification, ownership
or admin-claim check, schema validation, rate limit, and a Rules/Admin
traceability note in this file **before** shipping.

### Admin routes — `/api/v1/admin/*` (auth: admin claim ONLY)
Protected by **both** a valid ID token **and** the `admin:true` custom
claim on that token. Candidates: `GET /admin/model` (loaded model version,
artifact hash), `POST /admin/claims` (grant/revoke non-admin claims —
never self-grant). Every admin call is audit-logged (who, when, what,
result — never health payloads) to the root-level `adminAuditLogs`
collection (`DATABASE.md` §1), writable only by the Admin SDK.
There is no admin UI in v1; admin is exercised via a secured CLI/script
with the operator's own credentials.

## Authentication flow (client)

1. Sign up/in with Firebase Auth (email/password or Google).
2. Email verification required before health-data writes (Rules + backend).
3. Client attaches the current ID token to backend calls; on `401` it
   force-refreshes the token once, then asks the user to sign in again.
4. Password reset/change flows are Firebase Auth built-ins — the app and
   backend **never** handle, store, or log passwords.

## External services

| Service | Used for | Keys/env |
|---|---|---|
| Firebase Auth/Firestore | identity + data | client config is public-by-design; protection = Rules + App Check (dev) |
| Firebase Admin SDK (backend only) | token verification, privileged writes | `FIREBASE_SERVICE_ACCOUNT_JSON` / `GOOGLE_APPLICATION_CREDENTIALS` — server secret, never in git/APK/log |
| TF.js model artifact | inference | `MODEL_DIR` path; `model.json`+weights+`scaler.json`, versioned |
| FCM | push receive (v1) | server key only if/when a sender is built (phase 2) |

## What the API must never do

Expose other users' data · accept a userId from the body instead of the
token · echo raw errors · skip validation "because the app already checked"
· run without rate limiting · serve traffic with debug endpoints enabled.
