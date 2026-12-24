# backend/ — FitGuard Node.js + TypeScript backend

Minimal Express 5 + TypeScript scaffold created by
`prompts/phase-01-foundation/05-node-backend-scaffold.md`, extended with
Firebase ID-token verification (`requireAuth`) in
`prompts/phase-03-firebase-data-security/05-backend-token-verification.md`.
It currently exposes `GET /health` and the protected probe `GET /api/v1/me`;
business routes (`POST /api/v1/predict`, admin routes) arrive in later phases.

- Contract: `API.md` · stored shape: `DATABASE.md` · hardening: `SECURITY.md`
- Config is env-only: names are listed in root `.env.example` and `SECURITY.md` §1.
- Holds no passwords and no database of its own — Firestore is the system of record.
- Node >= 22.9 (verified with Node 22.23.4, npm 12.2.3). ESM (`"type": "module"`).

## Layout

```
backend/
├── package.json, package-lock.json
├── tsconfig.json              strict TS, NodeNext ESM (src + test, noEmit checks)
├── tsconfig.build.json        build-only config (src → dist/)
├── eslint.config.mjs          ESLint 10 flat config + typescript-eslint type-checked
├── .prettierrc.json, .prettierignore
├── test/auth.test.ts          node:test + supertest integration tests (Auth emulator)
└── src/
    ├── index.ts               entrypoint: load config (fail fast) → app → listen + graceful shutdown
    ├── app.ts                 Express app: helmet, CORS allowlist, JSON limit, logger, routes, error handler
    ├── config/env.ts          env-only config loader + validation
    ├── lib/logger.ts          structured logger (debug only when NODE_ENV=development)
    ├── lib/firebaseAdmin.ts   Admin SDK init from env-only credentials (or local Auth emulator)
    ├── errors/ApiError.ts     typed ApiError(status, code, message)
    ├── middleware/
    │   ├── requestLogger.ts   dev-only method/path/status log (never bodies/tokens)
    │   ├── requireAuth.ts     the only token verifier: Admin SDK verifyIdToken → request.auth.uid
    │   ├── notFound.ts        404 → standard error envelope
    │   └── errorHandler.ts    central error middleware → `{ error: { code, message } }`
    └── routes/
        ├── health.ts          GET /health
        └── me.ts              GET /api/v1/me (protected token probe, uid from verified token only)
```

## Environment variables (env only — see root `.env.example`)

| Variable                         | Required                   | Behaviour                                                                                                                               |
| -------------------------------- | -------------------------- | --------------------------------------------------------------------------------------------------------------------------------------- |
| `NODE_ENV`                       | no (default `development`) | `development` \| `test` \| `production`. Debug logs only in `development`; production enables HSTS and requires Firebase credentials.   |
| `PORT`                           | no (default `8080`)        | Integer 1–65535.                                                                                                                        |
| `ALLOWED_ORIGINS`                | **yes**                    | Comma-separated origin allowlist (`scheme://host[:port]` only). `*` is rejected. Missing/invalid fails fast.                            |
| `MODEL_DIR`                      | no (default `./model`)     | Resolved to an absolute path; TF.js artifact loading arrives in phase 05.                                                               |
| `FIREBASE_SERVICE_ACCOUNT_JSON`  | production **yes**         | Inline service-account JSON (shape-validated: `project_id`, `client_email`, `private_key`). Never logged. In development/test optional. |
| `GOOGLE_APPLICATION_CREDENTIALS` | production alternative     | Path to a mounted credentials file; satisfies the production credential check when `FIREBASE_SERVICE_ACCOUNT_JSON` is unset.            |
| `FIREBASE_AUTH_EMULATOR_HOST`    | no (local/test only)       | `host:port` for the Auth Emulator; **rejected when `NODE_ENV=production`**. Set automatically by `firebase emulators:exec`.             |
| `GCLOUD_PROJECT`                 | with the emulator          | Project ID used by Admin SDK when `FIREBASE_AUTH_EMULATOR_HOST` is set (e.g. `demo-fitguard`; `emulators:exec` sets it automatically).  |

Fail-fast: `loadConfig()` throws `ConfigError` with one clear message and
`index.ts` exits `1` before binding a port. `.env` is loaded only by the
`dev` script (`node --env-file-if-exists=.env`); never commit it. Inline
service-account JSON stays in `process.env`/config only: it is never written
to disk, logged, or returned in errors.

## Scripts

```powershell
cd backend
npm install
npm run dev          # tsx watch + .env if present
npm run build        # tsc --project tsconfig.build.json → dist/
npm run start        # node dist/index.js
npm run typecheck    # tsc --noEmit (src + test)
npm run lint         # eslint src test
npm test             # Auth integration tests via firebase emulators:exec
npm run format       # prettier --write .
npm run format:check # prettier --check .
```

Local run without a `.env` file (PowerShell):

```powershell
$env:PORT='8080'; $env:NODE_ENV='development'; $env:ALLOWED_ORIGINS='http://localhost:3000'
npm run build; npm run start
curl.exe -s http://localhost:8080/health
# {"status":"ok","modelLoaded":false,"modelVersion":"unavailable"}
```

## Auth integration tests (prompt 03-05)

`npm test` runs `firebase emulators:exec --config ../firebase/firebase.json
--only auth --project demo-fitguard "node --import tsx --test test/auth.test.ts"`.
The emulator supplies `FIREBASE_AUTH_EMULATOR_HOST` and `GCLOUD_PROJECT`;
tests use Admin SDK custom-token sign-in (no passwords, no real credentials
or secrets) and cover:

- valid ID token → `200 { uid }` from the verified token;
- missing/malformed `Authorization` and expired tokens → `401 unauthenticated`;
- forged (`HS256` attacker key), wrong-project, and malformed tokens → `401`;
- cross-user probe impossible: client-supplied `uid`/`userId` query, headers
  and body are ignored; response is always the token owner's uid;
- no Admin credentials/emulator → protected route fails closed with
  `503 auth_unavailable`; `FIREBASE_AUTH_EMULATOR_HOST` is rejected in
  `NODE_ENV=production`.

Requires the global `firebase` CLI (CI pins `firebase-tools@15.37.0` in
`.github/workflows/backend.yml`). Without the emulator, run the app in
development and it still serves `/health`; protected routes return 503 until
credentials/emulator are configured.

## Current behaviour

- `GET /health` (public): `{ "status": "ok", "modelLoaded": false, "modelVersion": "unavailable" }` — no sensitive data (`API.md`).
- `GET /api/v1/me` (protected): requires `Authorization: Bearer <Firebase ID token>`; returns `{ "uid": "<token uid>" }`. Admin SDK `verifyIdToken` checks signature, expiry, issuer and audience; `requireAuth` is the only token verifier. Body/query/header ids are never used. Missing/invalid/expired/forged token → `401` `unauthenticated` with `WWW-Authenticate: Bearer`; auth not configured (development/test only) → `503` `auth_unavailable`. Tokens and verifier error details are never logged or echoed.
- Unknown routes → `404` `{ "error": { "code": "not_found", "message": "Not found." } }`.
- Malformed JSON body → `400` `invalid_json`; body > 32 kB → `413` `payload_too_large`; unexpected errors → `500` `internal_error` with no stack trace (full error goes to server log only).
- Security headers on every response via `helmet`: restrictive CSP (`default-src 'none'`, `frame-ancestors 'none'`), `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`, `Cross-Origin-Opener-Policy`, `Cross-Origin-Resource-Policy`, HSTS (`max-age=31536000; includeSubDomains`) only when `NODE_ENV=production`.
- CORS: explicit allowlist from `ALLOWED_ORIGINS`; allowed origins get `Access-Control-Allow-Origin` + credentials; others get no CORS headers (never reflected). Requests without `Origin` (curl, probes) are allowed through. Methods `GET, POST`; headers `Authorization, Content-Type`.
- Logging: development-only request log (method, path, status, duration); `info`/`warn`/`error` always (except `info` in tests). Never logs tokens, service-account content, or health payloads.
- Firebase Admin credentials: `FIREBASE_SERVICE_ACCOUNT_JSON` (inline env secret) or `GOOGLE_APPLICATION_CREDENTIALS` (mounted file); local/test can use the Auth emulator instead. Credentials are read from env/config only, never from git or the client.

## Dependency note

`backend/package.json` pins `@firebase/util` to `1.15.3` via npm `overrides`
(`firebase-admin@14.7.0` → `@firebase/database-types@1.0.23` pins `1.15.4`,
whose `engines.node` is `>=24.12.0`). The 1.15.3 pin keeps the Node 22
baseline clean with no `EBADENGINE` install warning; `npm ci` and all checks
pass. Revisit when the upstream tree supports Node 22 without the override.

## Deferred to later phases

- `requireAdmin` + admin routes, rate limiting, zod request validation, TF.js
  model loading and `/api/v1/predict` / `/api/v1/me/...` privileged routes —
  phase 05 / phase 07.
- No secrets are stored here; `.env`, `dist/`, and `node_modules/` are gitignored.
