# Phase 01 · Prompt 01-05 — Node.js + TypeScript backend scaffold report

**Prompt executed:** `prompts/phase-01-foundation/05-node-backend-scaffold.md`
**Date:** 2026-12-21
**Result:** PASS — `npm run build` passes; `GET /health` returns
`{ status: "ok", modelLoaded: false, modelVersion: "unavailable" }`; security
headers + CORS allowlist active; env-only config fails fast; secrets scan clean.

## Toolchain (installed 2026-12-21)

| Piece | Version | Notes |
|---|---|---|
| Node.js / npm | 22.23.4 / 12.2.3 | ESM (`"type": "module"`), `engines.node >= 22.9.0` |
| Express | 5.3.0 | |
| helmet | 9.0.0 | |
| cors | 2.8.6 | |
| TypeScript | 6.0.3 | pinned `^6.0.3`: latest 7.1.2 is outside `typescript-eslint` peer range (`>=4.8.4 <6.1.0`) |
| tsx | 4.23.16 | dev runner |
| ESLint / typescript-eslint | 10.17.0 / 8.76.0 | flat config, `recommendedTypeChecked` + `stylisticTypeChecked` |
| Prettier / eslint-config-prettier | 3.10.3 / 10.2.0 | |
| @types/node / @types/express / @types/cors | 22.20.8 / 5.0.6 / 2.8.19 | |

`npm install`: 179 packages, **0 vulnerabilities** (`npm audit --omit=dev`: 0).

## What was created (`backend/`)

- `package.json`, `package-lock.json`, `tsconfig.json` (strict,
  `noUncheckedIndexedAccess`, `verbatimModuleSyntax`, NodeNext, `src` → `dist`),
  `eslint.config.mjs`, `.prettierrc.json`, `.prettierignore`.
- `src/config/env.ts` — env-only `loadConfig()`: validates `NODE_ENV`, `PORT`,
  `ALLOWED_ORIGINS` (required, origin-only, `*` rejected), `MODEL_DIR`
  (resolved absolute), `FIREBASE_SERVICE_ACCOUNT_JSON` (shape-validated:
  `project_id`, `client_email`, `private_key`; required in production unless
  `GOOGLE_APPLICATION_CREDENTIALS` is set). Throws `ConfigError` with one clear
  message; `index.ts` prints it and exits `1` before binding a port.
- `src/lib/logger.ts` — structured logger; `debug` only when
  `NODE_ENV=development`, `info` suppressed in `test`, `warn`/`error` always.
- `src/errors/ApiError.ts` — typed `ApiError(status, code, message)`.
- `src/middleware/errorHandler.ts` — central error middleware rendering the
  `API.md` envelope `{ "error": { "code", "message" } }`; stack traces go to
  server log only; maps malformed JSON → `400 invalid_json`, >32 kB body →
  `413 payload_too_large`, unknown → `500 internal_error`.
- `src/middleware/notFound.ts` — 404 `not_found` envelope.
- `src/middleware/requestLogger.ts` — development-only log of method, path,
  status, duration (no query strings, headers, bodies, tokens).
- `src/routes/health.ts` — public `GET /health` (`API.md` shape).
- `src/app.ts` — `createApp(config, logger)`: `x-powered-by` disabled, helmet
  headers, CORS allowlist, `express.json({ limit: '32kb' })`, request logger,
  health route, 404, error handler.
- `src/index.ts` — entrypoint: load config → app → HTTP server, startup log,
  warning when no Firebase credentials in dev/test, graceful shutdown on
  `SIGINT`/`SIGTERM` with 10 s force timeout.
- `backend/README.md` updated (layout, env vars, scripts, behaviour, deferred
  items).

No collection/route/env-var names were changed: `API.md` already defines
`GET /health` and the error envelope; root `.env.example` already lists the
exact variable names. No doc contract change needed.

## Build & static checks

Run from `backend/`:

| Command | Exit | Evidence |
|---|---|---|
| `npm run typecheck` (`tsc --noEmit`) | 0 | no output |
| `npm run build` (`tsc --project tsconfig.json`) | 0 | `dist/index.js`, `dist/app.js`, `dist/config/env.js`, … |
| `npm run lint` (`eslint src`) | 0 | no findings |
| `npm run format:check` (`prettier --check .`) | 0 | "All matched files use Prettier code style!" |

## Runtime verification (curl.exe against `node dist/index.js`)

Dev run: `NODE_ENV=development`, `PORT=8080`, `ALLOWED_ORIGINS=http://localhost:3000`.

| Check | Result |
|---|---|
| `GET /health` | `200` · `{"status":"ok","modelLoaded":false,"modelVersion":"unavailable"}` |
| Security headers | `Content-Security-Policy: default-src 'none'; …; frame-ancestors 'none'`, `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`, `Cross-Origin-Opener-Policy: same-origin`, `Cross-Origin-Resource-Policy: same-origin`, `X-Permitted-Cross-Domain-Policies: none`, `X-XSS-Protection: 0`; no `X-Powered-By`; **no** HSTS in dev |
| CORS allowed origin (`Origin: http://localhost:3000`) | `Access-Control-Allow-Origin: http://localhost:3000`, `Vary: Origin`, `Access-Control-Allow-Credentials: true` |
| CORS disallowed origin (`Origin: http://evil.example`) | `200` with **no** `Access-Control-Allow-*` header (not reflected) |
| Preflight allowed origin (`OPTIONS`) | `204`, `Allow-Origin: http://localhost:3000`, `Allow-Methods: GET,POST`, `Allow-Headers: Authorization,Content-Type`, `Max-Age: 600` |
| `GET /nope` | `404` · `{"error":{"code":"not_found","message":"Not found."}}` |
| `POST /health` with `{bad` | `400` · `{"error":{"code":"invalid_json","message":"Request body is not valid JSON."}}` |
| Server log (dev) | `DEBUG Request {"method":"GET","path":"/health","status":200,"durationMs":11}` (debug only in dev); warning that no Firebase credentials are set |

Fail-fast (process exits `1` with one message, no port bound):

| Condition | Message |
|---|---|
| `ALLOWED_ORIGINS` unset | `Invalid configuration: ALLOWED_ORIGINS is required (comma-separated origin allowlist, never "*").` |
| `ALLOWED_ORIGINS=*` | `Invalid configuration: ALLOWED_ORIGINS must not contain "*" (explicit allowlist only).` |
| `NODE_ENV=production` without `FIREBASE_SERVICE_ACCOUNT_JSON` / `GOOGLE_APPLICATION_CREDENTIALS` | `Invalid configuration: FIREBASE_SERVICE_ACCOUNT_JSON is required when NODE_ENV=production (or mount a credentials file via GOOGLE_APPLICATION_CREDENTIALS).` |

Production behaviour (`NODE_ENV=production` on port 8081, dummy shape-valid
service-account JSON): `GET /health` `200` with
`Strict-Transport-Security: max-age=31536000; includeSubDomains`; stdout shows
only `INFO FitGuard backend listening` — **no** debug request lines. With
`GOOGLE_APPLICATION_CREDENTIALS` set instead of the inline JSON, the server
also starts (verified on port 8082).

## Secrets scan

gitleaks `8.30.1` (downloaded to a temp dir, not committed):

- `gitleaks dir . --max-target-megabytes 2` over the **working directory**
  reported 2 findings, both `gcp-api-key` in `google-services.json` files:
  `android/app/google-services.json` (gitignored, local-only, by design) and
  `fitguard-app-old/app/google-services.json` (excluded `*-old/` folder, never
  read or tracked). Neither is in git.
- `gitleaks dir` over a temp copy of the **git-tracked/index files only**
  (see below): **0 leaks** (`leaks found: 0`).
- `git diff --cached --name-only` checked for `.env`, `*.jks`, `*.keystore`,
  `service-account*.json`, `google-services.json`, `local.properties`,
  `node_modules/`, `dist/`: none staged.

## Verify-before-done checklist

| Criterion | Status |
|---|---|
| `npm run build` passes | ✅ exit 0, `dist/` emitted |
| `GET /health` returns ok with `modelLoaded:false` | ✅ `{"status":"ok","modelLoaded":false,"modelVersion":"unavailable"}` |
| No secrets in repo (gitleaks clean) | ✅ 0 leaks over tracked/index files; only untracked local `google-services.json` and excluded `*-old/` copy flagged in full-dir scan |
| Security headers + CORS allowlist middleware now | ✅ helmet headers on every response; allowlist from `ALLOWED_ORIGINS`, no wildcard, disallowed origin gets no CORS header |
| Debug/verbose strictly behind `NODE_ENV=development` | ✅ debug request logs only in dev; production emits no debug lines; HSTS only in production |
| Env-only config, fail fast with clear message | ✅ all five named vars parsed in `src/config/env.ts`; exit 1 tests above |
| No `*-old/` folder referenced or read | ✅ |
| Docs updated first if any name/contract changed | n/a — no route/env/collection change; `backend/README.md` documents behaviour; `.env.example` unchanged (names already match) |
| No secrets introduced | ✅ |

## Notes for later prompts

- Rate limiting (`429` + `Retry-After`), auth middleware
  (`requireAuth`/`requireAdmin`), zod body validation, and the
  `routes → controllers → services → repositories` business layers are not
  part of this scaffold; they arrive with `/api/v1/predict` (phase 05) and
  the phase-07 hardening audit.
- `MODEL_DIR` is parsed and resolved now; TF.js model loading and the
  `modelLoaded`/`modelVersion` health values are wired in phase 05.
- `FIREBASE_SERVICE_ACCOUNT_JSON` is shape-validated only; Firebase Admin SDK
  initialization happens where protected routes are added.
