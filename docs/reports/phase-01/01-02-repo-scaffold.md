# Phase 01 · Prompt 01-02 — Repo scaffold report

**Prompt executed:** `prompts/phase-01-foundation/02-create-repo-scaffold.md`
**Date:** 2026-12-21

## What was created

| Path | Content |
|---|---|
| `android/README.md` | Placeholder only (Kotlin/Compose app; built in prompt 01-04) |
| `backend/README.md` | Placeholder only (Node+TS service; built in prompt 01-05) |
| `ml/README.md` | Placeholder only (Python/Keras training pipeline; phase 05) |
| `firebase/README.md` | Placeholder only (Spark config/Rules/indexes/Hosting; 01-03, 03, 09) |
| `firebase/public/.gitkeep` | Keeps the Hosting public dir in git (empty) |
| `.gitignore` | Root ignore rules (below) |
| `.env.example` | Backend env names only, dummy values |

No application code, no dependency manifests, no `firebase.json` / Rules /
indexes yet — those belong to prompts 01-03/01-04/01-05 and phase 03.

## `.gitignore` coverage

| Required by prompt | Pattern(s) | Probe result |
|---|---|---|
| `.env` | `.env`, `.env.*`, `!.env.example`, `.env.local`, `.env.*.local` | `.env`, `.env.production`, `backend/.env` ignored; `.env.example` **not** ignored |
| keystores | `*.jks`, `*.keystore`, `*.p12`, `*.pfx`, `*.pem` | `android/app/release.jks` ignored |
| service-account JSON | `service-account*.json`, `*service-account*.json`, `application_default_credentials.json` | `firebase/service-account.json` ignored |
| Firebase client config (policy, prompt 01-04) | `google-services.json` | `android/app/google-services.json` ignored |
| Android build outputs | `build/`, `.gradle/`, `local.properties`, `*.apk`, `*.aab`, `*.ap_`, `*.dex`, `captures/`, `.cxx/` | `android/app/build/.../app-debug.apk` ignored |
| Backend build outputs | `node_modules/`, `dist/`, `coverage/`, `*.tsbuildinfo`, `.eslintcache` | `backend/node_modules/x/index.js`, `backend/dist/index.js` ignored |
| Python / ML | `__pycache__/`, `*.py[cod]`, `.venv/`, `venv/`, `.pytest_cache/`, `.ipynb_checkpoints/` | — |
| Firebase CLI | `.firebase/`, `firebase-debug.log*`, `ui-debug.log*` | `firebase/.firebase/hosting.txt` ignored |
| dataset exports / backups | `exports/`, `backups/`, `ml/data/exports/`, `*.export.json`, `*.export.csv`, `*.backup` | `exports/users.json`, `ml/data/exports/health.csv` ignored |

Files that must stay trackable were probed and are **not** ignored:
`.env.example`, `firebase/.firebaserc`, `firebase/firestore.rules`,
`firebase/firestore.indexes.json`, `android/app/src/main/AndroidManifest.xml`,
`backend/package.json`.

## `.env.example` (backend only)

Names match the canonical inventory in `SECURITY.md` §1 (and prompt 01-05):

- `PORT=8080`, `NODE_ENV=development`
- `ALLOWED_ORIGINS=http://localhost:3000` (dummy, explicit allowlist)
- `MODEL_DIR=./model`
- `FIREBASE_SERVICE_ACCOUNT_JSON=REPLACE_WITH_SERVICE_ACCOUNT_JSON` (placeholder, not key-shaped)
- `GOOGLE_APPLICATION_CREDENTIALS` (commented alternative path)

Android needs no secret env vars (Firebase client config only), as stated in
the file header.

## Git baseline

- `git init -b main` — the workspace was not a git repository yet, and the
  prompt's verify step requires `git status`.
- Legacy `*-old/` folders (≈364 MB) are excluded via **`.git/info/exclude`**
  (workspace-local, not committed) so no `git add -A` can stage them and no
  `*-old` string enters a tracked file.
- 101 files staged (9 root docs, `.gitignore`, `.env.example`, 4 placeholder
  READMEs, `firebase/public/.gitkeep`, 82 prompt files, 2 report/spec docs).
  **No secret-like file staged** (0 matches for `.env*`/`.jks`/`.keystore`/
  `service-account*.json`/`google-services.json`/`.pem`/`.p12`).
- **No commit created:** no `user.name`/`user.email` is configured in this
  environment. Set an identity and commit with e.g.
  `git commit -m "chore: fresh repo scaffold (prompts/phase-01-foundation/02-create-repo-scaffold)"`.

## Verification evidence

| Check | Result |
|---|---|
| Folder tree (`android/ backend/ ml/ firebase/ firebase/public/`) matches ARCHITECTURE components and the prompt list | pass |
| Placeholder READMEs only — no code files in the new folders | pass (4 READMEs + 1 empty `.gitkeep`) |
| `git status` shows no secret-like files staged | pass (0) |
| Ignore probes (13 secret/build/export paths ignored, 6 keep-tracked paths not ignored) | pass |
| No secrets introduced | pass — `.env.example` has placeholder values only |
| No `*-old/` folder referenced or read | pass — none opened; excluded from git locally |
| Docs updated first if any name/contract changed | n/a — no collection, route, or env-var name changed (all 6 env names already in `SECURITY.md` §1) |
