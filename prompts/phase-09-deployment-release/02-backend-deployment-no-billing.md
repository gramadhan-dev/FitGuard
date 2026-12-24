# Prompt 09-02 — Deploy the Node backend on a no-billing target

**Phase:** phase-09-deployment-release · **Objective (single):** Choose and document a free hosting target that needs no billing account (candidates: Render Free Docker — sleeps ~15 min; Oracle Always Free VM — card verification + ops). GCP Cloud Run/Functions are forbidden without billing.

## Read first
- `ARCHITECTURE.md deployment constraints`
- `API.md`
- `SECURITY.md §1 env vars`

## Do
1. Set prod env (secrets via host), NODE_ENV=production, ALLOWED_ORIGINS, MODEL_DIR with the TF.js artifact.
2. Record cold-start/load behaviour honestly in the deployment runbook (thesis evidence).


## Verify before claiming done
- Public /health shows modelLoaded:true + version; predict smoke test passes with a test account; headers/CORS verified live.
- [ ] No secrets introduced; no *-old/ folder referenced or read.
- [ ] Docs updated first if any name/contract changed (collections, routes, env vars).

## Security reminders (SECURITY.md)
- Hide API keys (env/CI secrets only) · verify tokens, protect admin routes,
  check user access · sanitize all input · rate-limit sensitive endpoints ·
  CORS allowlist only · security headers on · debug off in release ·
  dependencies current, unused packages removed · no exposed files ·
  passwords handled only by Firebase Auth.
