# FitGuard — Security Policy & Audit Checklist

This file is mandatory reading before any phase. Every prompt in `prompts/`
references the section(s) it must satisfy. A phase is not done until its
consistency check (§9) passes.

## 1. Secrets & API keys — hide them, always

- **Never commit:** `.env`, service-account JSON, keystores, tokens,
  `google-services.json` *values* copied into docs, or screenshots of keys.
  `.gitignore` must cover all of these; `.env.example` lists variable
  **names only**, with dummy placeholders.
- **Check environment variables:** the app needs only public Firebase client
  config (protected by Rules/App Check, not secrecy). The backend needs
  real secrets, supplied via host/CI env:
  `FIREBASE_SERVICE_ACCOUNT_JSON` (or `GOOGLE_APPLICATION_CREDENTIALS` file
  mounted by the host), `ALLOWED_ORIGINS`, `MODEL_DIR`, `PORT`, `NODE_ENV`.
  Local/test emulator wiring (`FIREBASE_AUTH_EMULATOR_HOST`, `GCLOUD_PROJECT`)
  is never a secret and is rejected/ignored in production.
- **Check Git for leaked secrets** before every phase gate: run a secret
  scanner (e.g. gitleaks) over history; if a secret ever lands in git,
  treat it as compromised — rotate it, don't just delete the file.
- Logs must never print tokens, service-account content, or full request
  bodies containing health data. Log ids and codes, not payloads.

## 2. Authentication — proper, delegated, verified

- **Firebase Auth only.** Email/password + Google. The app and backend
  **never** receive, store, transmit to our servers, or log passwords.
- **Hash passwords properly:** hashing is Firebase Auth's job (bcrypt,
  server-side). Our code must not implement password storage or hashing;
  if a review finds a password field anywhere except Firebase's own UI SDK
  inputs, it is a release blocker.
- Email verification required before health-data writes (client UX + Rules
  + backend checks where relevant).
- Backend verifies the Firebase ID token on **every** protected route
  (`verifyIdToken`, expiry + issuer checked). Password-reset/change use
  Firebase built-in flows only.

## 3. Authorization — check user access on every request

- Users access **only** `users/{ownUid}/…` (Firestore Rules). The backend
  derives `uid` from the verified token — never from client-supplied ids.
- **Protect admin routes:** `…/admin/*` requires a valid token **and** the
  `admin:true` custom claim; claims are granted only by the backend Admin
  SDK with an operator credential; every admin action is audit-logged.
  Admins get **no** automatic access to user health records.
- **Check user access** in Rules tests: cross-user read/write must fail;
  unauthenticated access must fail; expired-token backend calls must fail.

## 4. Input handling — sanitize forms, validate twice

- Client validates for UX; backend validates again for safety (type, range,
  length, enum, unknown-field rejection) on **every** endpoint, including
  `/predict`. Firestore Rules mirror the same ranges as the last line.
- Strings: trim, length caps, strip control characters; never render raw
  user input as HTML; never interpolate input into queries/paths unchecked.
- Numbers: reject NaN/Infinity/out-of-range (e.g. glucose 20–600 mg/dL)
  with a typed `400` — see `API.md` schemas.

## 5. API hardening

- **Rate limiting** on all backend routes; strictest on `/predict` and any
  auth-adjacent route (per-user + per-IP, `429` + `Retry-After`).
- **CORS:** explicit allowlist from `ALLOWED_ORIGINS`; never `*`, never
  reflect arbitrary origins; credentials only for listed origins.
- **Security headers** on every response (helmet or equivalent):
  `Content-Security-Policy` (restrictive), `X-Content-Type-Options: nosniff`,
  `X-Frame-Options: DENY`/frame-ancestors, `Referrer-Policy`, HSTS in
  production (HTTPS only), `Cross-Origin-*` sane defaults.
- **Secure endpoints:** TLS everywhere outside local dev; request body size
  caps; no directory listing; generic error bodies (no stack traces,
  SQL/driver messages, or file paths to clients).

## 6. Debug & release hygiene

- **Turn off debug mode** in release: backend `NODE_ENV=production` (no
  verbose error bodies, no debug routes, no source maps served); Android
  release build signed, debuggable=false, no test endpoints compiled in.
- **Check for exposed files** before deploy: `.env`, `*.keystore`,
  `service-account*.json`, backups/exports, `.git/`, node_modules drafts,
  ML datasets — none may be web-copyable or committed.

## 7. Database security (Firestore)

- Rules default-deny; owner-only paths; server-timestamp-only `createdAt`;
  predictions writable only via Admin SDK; validate field sets on create.
- Indexes committed in `firestore.indexes.json`; emulator tests for Rules
  and queries are part of CI (`TESTING.md`).
- App Check: debug provider in development; production enforcement only
  when distributed via Google Play (pilot is sideloaded — owner decision;
  Rules remain the guard either way).

## 8. Dependencies & supply chain

- **Update dependencies** on a schedule (monthly prompt): Android
  (Gradle/Firebase BoM), npm (backend), Python (ML env lockfile).
- **Remove unused packages** in the same pass (unused = not imported by
  shipped code; verify with build/dependency analysis, not opinion).
- Run `npm audit` / Gradle dependency checks; critical/high findings block
  the phase gate. Pin versions; commit lockfiles.

## 9. Phase consistency / full security audit (gate checklist)

Run at every phase gate; in full before any deployment:

- [ ] Secrets scan clean (gitleaks over working tree + history); `.env.example` current
- [ ] Env vars inventoried: names in docs, values only in host/CI secrets
- [ ] Admin routes: token + claim enforced, audit log tested
- [ ] Auth: no password handling anywhere in our code; token verification tested (valid/expired/forged)
- [ ] User access: cross-user access tests fail as expected (Rules + backend)
- [ ] Input sanitization: schema tests for every endpoint + form
- [ ] Rate limiting: limit trips return 429 (tested)
- [ ] CORS: only allowlisted origins succeed
- [ ] Security headers present on sampled responses (check with curl)
- [ ] Debug off: production build flags verified
- [ ] Dependencies updated; unused packages removed; audit clean (no critical/high)
- [ ] Exposed-files scan clean (repo + deploy artifact)
- [ ] Firestore Rules: default-deny, owner-only, validation ranges (emulator tests pass)
- [ ] **Full security audit signed off** with evidence attached to the phase report — "make no mistakes" means *evidence*, not assertions.

## 10. Incident basics

On suspected compromise: rotate the exposed secret immediately, revoke
sessions if needed (Admin SDK `revokeRefreshTokens`), check audit logs,
and document. Health-data breaches affecting users follow applicable law
(Indonesia UU PDP) — when in doubt, escalate to the project owner/human
lead immediately rather than improvising.
