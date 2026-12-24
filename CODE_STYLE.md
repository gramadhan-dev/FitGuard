# FitGuard — Code Style

Applies to all code written from scratch for this rebuild. Consistency
beats cleverness; when in doubt, match the surrounding code and these docs.

## Kotlin / Android (Jetpack Compose)

- Official Kotlin style; 4-space indent; trailing commas; `ktlint` clean.
- Single-activity Compose app. **UI never touches Firebase directly** —
  composables call ViewModels; ViewModels call repositories; repositories
  own Firestore/Auth/Backend/Health Connect.
- State: immutable `UiState` data classes via `StateFlow`; one-shot events
  via `SharedFlow`/effects, never via mutable state hacks.
- Navigation: typed routes (Navigation Compose typesafe destinations);
  four bottom-nav destinations only (`DESIGN_SYSTEM.md`).
- Coroutines only; no `GlobalScope`; inject dispatchers in tests.
- Errors: sealed `Result`/`UiError` types mapped to plain-language messages
  (`DESIGN_SYSTEM.md` §7). No raw exception text to the UI, ever.
- Naming: `...Screen`, `...ViewModel`, `...Repository`, `...Dao`(n/a v1);
  Firestore field names exactly as in `DATABASE.md` (camelCase).
- Strings: all user-facing text in `strings.xml` (id default, en
  translation) — no hardcoded UI copy, so language switching works.
- No password/token logging. No `println` in shipped code (Timber/lint
  guard). Release: minify + shrink resources on, debug off.

## TypeScript / Node backend

- `strict: true`, `noImplicitAny`; `any` requires a one-line justification
  comment. ESLint + Prettier configs committed; CI enforces both.
- Layering: `routes → controllers → services → repositories(Admin SDK)`.
  Routes parse nothing business-logic-y; controllers never touch Firestore.
- Validation with a schema library (zod or equivalent) at the route
  boundary; typed DTOs in/out; unknown fields rejected (`API.md`).
- Errors: typed `ApiError(code, status)`; central error middleware renders
  the standard error body; stack traces go to server logs only.
- Auth middleware (`requireAuth`, `requireAdmin`) is the **only** place
  tokens are verified; no route handler reads tokens ad hoc.
- TF.js: model loads once at startup into a `PredictionService`; handlers
  call `predict(input): Promise<PredictionResult>`; load failure ⇒ startup
  fails fast (`/health` reports `modelLoaded:false`).
- No secrets in code/config files; config is env-only (`SECURITY.md` §1).
  Async/await throughout; no floating promises.

## Python / ML pipeline

- One training script + `requirements.txt` lock; notebooks only for EDA,
  never the sole copy of the pipeline.
- Deterministic seeds; dataset version + cleaning steps logged;
  export script emits `model.json`, weights, `scaler.json`, model card.
- No patient-identifiable data beyond the public Pima CSV; never commit
  raw exports from production Firestore into the ML workspace.

## Shared rules

- Names must match the root docs. Renaming a collection, field, route, or
  token requires a doc PR first, code second.
- Small functions, early returns, no dead code, no commented-out blocks.
- Every public function has a test or a documented reason it doesn't
  (`TESTING.md`). New dependencies need a stated reason in the PR/prompt
  report; unused packages are removed in the same change that orphans them.
- Commits: imperative mood, one objective per commit, referencing the
  prompt file executed (e.g. `prompts/phase-03/04-medication-reminders`).
