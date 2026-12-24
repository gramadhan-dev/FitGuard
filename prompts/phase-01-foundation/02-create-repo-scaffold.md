# Prompt 01-02 — Create the fresh repo layout

**Phase:** phase-01-foundation · **Objective (single):** Create android/, backend/, ml/, firebase/ folders and empty placeholder READMEs only — no application code yet.

## Read first
- `ARCHITECTURE.md`
- `AGENTS.md`

## Do
1. Create: android/ (Kotlin app), backend/ (Node+TS), ml/ (Python training), firebase/ (config, rules, indexes, hosting public/).
2. Add root .gitignore covering .env, keystores, service-account JSON, build outputs, datasets exports.
3. Add root .env.example for the BACKEND only (names + dummy values); the Android app needs no secret env vars.


## Verify before claiming done
- Folder tree matches ARCHITECTURE.md; git status shows no secret-like files staged.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
