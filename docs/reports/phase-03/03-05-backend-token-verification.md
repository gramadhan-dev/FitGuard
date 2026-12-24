# Phase 03 · Prompt 03-05 — Backend token verification report

**Prompt executed:** `prompts/phase-03-firebase-data-security/05-backend-token-verification.md`
**Date:** 2026-12-24
**Objective:** Implement `requireAuth` middleware (Admin SDK
`verifyIdToken`) and wire it to a protected probe route.

## Verdict

**PASS** — `requireAuth` verifies Firebase ID tokens through the Admin SDK
and derives `request.auth.uid` exclusively from the verified token. The
protected probe `GET /api/v1/me` returns only that token-derived uid; valid
tokens pass, and missing/malformed/expired/forged tokens return typed `401
unauthenticated` errors. Integration tests run against the Firebase Auth
Emulator via `firebase emulators:exec` and pass **7/7**. Typecheck, ESLint
(with tests), Prettier check, build, and `npm audit --audit-level=high`
(0 vulnerabilities) all pass. No secrets introduced; no other folder
referenced or read.

---

## 1. Contract & docs updated first

The new route and emulator-only env names were documented before code:

| Doc | Change |
|---|---|
| `API.md` | Added `GET /api/v1/me` protected token-verification probe contract: `{ uid }` derived only from verified token; client-supplied ids ignored; `401 unauthenticated` for missing/malformed/expired/forged tokens; `503 auth_unavailable` when credentials absent in dev/test; `403 forbidden` remains for ownership/role routes |
| `.env.example` | Added commented local/test-only `FIREBASE_AUTH_EMULATOR_HOST` + `GCLOUD_PROJECT` entries (dummy values only; no secrets) |
| `SECURITY.md` §1 | Noted emulator wiring is local/test-only and rejected/ignored in production |
| `backend/README.md` | Layout, env table, scripts, Auth integration test coverage, current behaviour, and deferred items updated |

## 2. What was implemented (`backend/`)

| Path | Purpose |
|---|---|
| `src/middleware/requireAuth.ts` | `createRequireAuth(auth)`: parses `Authorization: Bearer <token>`, calls `auth.verifyIdToken(token)`, sets `request.auth = { uid }`; missing/malformed/expired/forged/invalid tokens → `401` `ApiError.unauthenticated` with `WWW-Authenticate: Bearer`. Only token verifier in the backend. Never logs/echoes tokens or verifier errors; fails closed `503 auth_unavailable` if auth is not configured |
| `src/lib/firebaseAdmin.ts` | `createFirebaseAdminAuth(config, env)`: initializes Admin SDK from env-only `FIREBASE_SERVICE_ACCOUNT_JSON` (inline JSON, never logged) or `GOOGLE_APPLICATION_CREDENTIALS` application default; allows Auth emulator only outside production (requires `GCLOUD_PROJECT`); parses service-account JSON into a typed object without exposing raw values in errors |
| `src/routes/me.ts` | `GET /api/v1/me` protected probe returning `{ uid }` from `request.auth`; ignores query/body/headers entirely |
| `src/config/env.ts` | Added `firebaseAuthEmulatorHost` config field; validates `host:port`; rejects `FIREBASE_AUTH_EMULATOR_HOST` when `NODE_ENV=production` |
| `src/errors/ApiError.ts` | Added typed `unauthenticated` (401) and `serviceUnavailable` (503) helpers |
| `src/app.ts` | Wires Admin auth → `requireAuth` → `createMeRouter` alongside existing middleware/routes |
| `src/index.ts` | Catches `ConfigError`/initialization failures and exits `1` without printing error stacks or credential values |
| `test/auth.test.ts` | 7 `node:test` + `supertest` integration tests against Auth Emulator (valid, missing/malformed, expired, forged/wrong-project/malformed, cross-user probe, 503 fail-closed, env production rejection) |
| `tsconfig.json`, `tsconfig.build.json`, `package.json` | Typecheck/lint now include `test/`; build uses `tsconfig.build.json` (src → dist); added `test` script; added `firebase-admin` runtime dep and `supertest` + `@types/supertest` devDeps |
| `package-lock.json` | Updated lockfile (verified with `npm ci`) |
| `.github/workflows/backend.yml` | New GitHub Actions workflow: Node 22 + Java 21 + `firebase-tools@15.37.0`; `npm ci`, `npm audit --audit-level=high`, typecheck, lint, format check, build, `npm test` on push/PR (no secrets) |

## 3. Test coverage (7 tests)

| Test | What it proves |
|---|---|
| valid ID token | Real Auth Emulator ID token (minted via Admin SDK custom-token sign-in, no passwords) → `200 { uid }` only; security headers present; token/email not echoed |
| missing/malformed Authorization | No header, wrong scheme, empty/multiple Bearer tokens → `401 unauthenticated`, `WWW-Authenticate: Bearer`, standard error envelope, no stack/internal detail |
| expired token | Valid token payload with expired `exp`/`iat` → `401 unauthenticated` |
| forged/wrong-project/malformed | Attacker-key HS256 token, wrong-project issuer/audience token, malformed/truncated JWT → `401 unauthenticated`; token not reflected |
| cross-user probe | User A token with `uid`/`userId` query, `X-User-Id`/`X-Forwarded-User` headers and body all targeting user B still returns `{ uid: userA }`; user B returns B; `/api/v1/me/<B>` → `404` |
| unconfigured auth | No credentials/emulator → protected route fails closed with `503 auth_unavailable` |
| env production guard | `NODE_ENV=production` + `FIREBASE_AUTH_EMULATOR_HOST` → `ConfigError`; malformed emulator host rejected; invalid service-account JSON error does not echo secret content |

Emulator note: the Auth Emulator accepts `alg: none` tokens and skips
signature checks by design. Tests therefore prove expiry and claim/issuer/audience
rejection through the real Admin SDK verifier and use an attacker-signed
`HS256` token for the forged-token rejection path; in production the Admin
SDK additionally enforces the RS256 signature/key ID requirement.

## 4. Verification evidence

Raw output: `docs/reports/phase-03/evidence/03-05/backend-auth-tests.txt`.

| Check | Command | Result |
|---|---|---|
| Typecheck (`src` + `test`) | `cd backend && npm run typecheck` | **exit 0** — evidence |
| ESLint (`src` + `test`) | `cd backend && npm run lint` | **exit 0** — evidence |
| Prettier check | `cd backend && npm run format:check` | **exit 0** — all matched files formatted |
| Build | `cd backend && npm run build` (`tsc --project tsconfig.build.json`) | **exit 0** — evidence |
| Auth integration tests | `cd backend && npm test` (`firebase emulators:exec --config ../firebase/firebase.json --only auth --project demo-fitguard "node --import tsx --test test/auth.test.ts"`) | **exit 0** — `# tests 7 / # pass 7 / # fail 0`; emulator started/stopped cleanly — evidence |
| Dependency audit | `cd backend && npm audit --audit-level=high` | **exit 0** — `found 0 vulnerabilities` — evidence |
| Lockfile install | `cd backend && npm ci --no-fund --no-audit` | **exit 0** — lockfile in sync; 326 packages installed, 0 `EBADENGINE` warnings (Node 22.23.4) |
| Resolved `@firebase/util` tree | `cd backend && npm ls @firebase/util` | **exit 0** — only `@firebase/util@1.15.3` in tree (npm `overrides` pin), no invalid/duplicate 1.15.4 copy |
| CI workflow syntax | `js-yaml` parse of `.github/workflows/backend.yml` and `firestore-rules.yml` | valid YAML — `backend` job with 11 steps |
| Hosted GitHub Actions run | GitHub Actions `Backend` workflow run [#1](https://github.com/gramadhan-dev/FitGuard/actions/runs/51496178033) on commit `6dff5bb` | **success** — all steps passed (`npm ci`, audit, typecheck, lint, format check, build, Auth integration tests 7/7) |
| No secrets introduced | scan changed files for keys/tokens/service-account values; `.env.example` names/placeholders only; no `.env` created | clean |
| No other folder referenced/read | `Select-String -Pattern "-old"` over changed source/config/docs | no matches |
| Exposed files / hygiene | `git status --porcelain --untracked-files=all`; debug-log scan in `backend/` and `firebase/` | only intended files; no debug logs left; `dist/`, `node_modules/` ignored |

**CI verified on GitHub:** after the repository was pushed, GitHub Actions run
`Backend #1` ([run 51496178033](https://github.com/gramadhan-dev/FitGuard/actions/runs/51496178033))
completed with conclusion **success** on commit `6dff5bb`; every step passed
(`npm ci`, `npm audit --audit-level=high`, typecheck, lint, format check, build,
Auth integration tests 7/7). The `Firestore Rules` workflow was also green on
the same commit.

## 5. Notes / deferred

- **Typed 401/403:** the probe has no target user or role selector, so
  identity failures are typed `401 unauthenticated`; cross-user probing is
  impossible because client-supplied ids are ignored and the token uid is
  returned. Ownership/role checks producing `403 forbidden` belong to the
  reserved routes / `requireAdmin` work in phase 05.
- **Credential handling:** credentials come only from env/config
  (`FIREBASE_SERVICE_ACCOUNT_JSON` or mounted `GOOGLE_APPLICATION_CREDENTIALS`),
  or the local Auth emulator. No credential value is logged; startup errors
  use generic/field-only messages.
- **Resolved `EBADENGINE` warning:** `firebase-admin@14.7.0` →
  `@firebase/database-types@1.0.23` (types-only) pinned `@firebase/util@1.15.4`
  (`engines.node >=24.12.0`). Because the project stays on Node 22,
  `backend/package.json` adds `"overrides": { "@firebase/util": "1.15.3" }`,
  matching the version already used elsewhere in the tree. Clean reinstall,
  `npm ci`, `npm ls @firebase/util`, typecheck, lint, format, build, tests and
  audit all pass with 0 `EBADENGINE` warnings. Revisit when upstream supports
  Node 22 without the override.
- No collection/route/env name existing contract changed beyond the newly
  documented `GET /api/v1/me` and local emulator env names; docs updated
  first.

## 6. Files changed by this pass

| File | Change |
|---|---|
| `backend/src/middleware/requireAuth.ts` | new: Admin SDK token verification middleware |
| `backend/src/lib/firebaseAdmin.ts` | new: env-only Admin SDK init (inline JSON / ADC / local emulator) |
| `backend/src/routes/me.ts` | new: protected `GET /api/v1/me` probe |
| `backend/src/config/env.ts` | emulator host parsing + production rejection |
| `backend/src/errors/ApiError.ts` | `unauthenticated` + `serviceUnavailable` typed errors |
| `backend/src/app.ts`, `backend/src/index.ts` | wire auth/probe router; fail-fast app init handling |
| `backend/test/auth.test.ts` | new: 7 Auth Emulator integration tests |
| `backend/package.json`, `backend/package-lock.json` | deps/scripts; `@firebase/util` override to `1.15.3` for Node 22; `npm ci` verified |
| `backend/tsconfig.json`, `backend/tsconfig.build.json` | include tests in typecheck/lint; separate build config |
| `backend/README.md` | updated docs |
| `.github/workflows/backend.yml` | new: backend CI workflow |
| `API.md`, `SECURITY.md`, `.env.example` | updated first (route + local emulator env names) |
| `docs/reports/phase-03/03-05-backend-token-verification.md` | this report |
| `docs/reports/phase-03/evidence/03-05/backend-auth-tests.txt` | typecheck/lint/format/build/test/audit evidence |

## Verify-before-done checklist

- [x] **Backend derives uid ONLY from the verified token; expired/forged/missing → typed 401/403 errors** — `requireAuth` sets `request.auth.uid` from Admin SDK `verifyIdToken`; probe ignores all client-supplied ids; missing/malformed/expired/forged tokens return typed `401 unauthenticated`; no resource/role selector here (403 ownership checks deferred to phase 05).
- [x] **Service-account credentials from env only; never logged** — `firebaseAdmin.ts` reads config from env only; error messages/field names only; no log statements include credentials or tokens.
- [x] **Integration tests: valid token passes; expired/forged/missing fail; cross-user probe impossible** — 7/7 green against Auth Emulator; evidence attached.
- [x] **No secrets introduced; no other folder referenced or read** — scan clean; no `.env`/keys/service accounts; no `*-old/` references.
- [x] **Docs updated first if any name/contract changed** — `API.md`, `.env.example`, `SECURITY.md` updated before code; `backend/README.md` updated after.
