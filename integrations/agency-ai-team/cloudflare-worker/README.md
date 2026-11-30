# Agency AI Team Cloud API

Cloudflare Worker backend for the Android app. This source is not deployed automatically.

## Configure and deploy

### Option A — GitHub Actions from your phone (recommended)

1. In Cloudflare, create an API token with permission to deploy Workers, and copy your Cloudflare Account ID.
2. In your GitHub repository, open **Settings → Secrets and variables → Actions → New repository secret**.
3. Add these two secrets:
   - `CLOUDFLARE_API_TOKEN`
   - `CLOUDFLARE_ACCOUNT_ID`
4. Open **Actions → Deploy Agency AI Worker → Run workflow**. This workflow is manual-only; pushes and pull requests do not deploy anything.
5. After the first deployment, open Cloudflare **Workers & Pages → agency-ai-team-api → Settings → Variables and Secrets** and add these as encrypted secrets:
   - `GEMINI_API_KEY`: key from Google AI Studio with access to Gemini 2.5 Flash.
   - `APP_ACCESS_TOKEN`: a long random value. Do not reuse your GitHub token or Google API key.
6. Check `https://YOUR-WORKER.workers.dev/health`. It reports whether the required secrets are configured.
7. In the Android app, open Settings, enter the Worker URL and the exact same App Access Token, then save and test.

### Option B — Wrangler CLI

From this folder, authenticate with `wrangler login`, add `GEMINI_API_KEY` and `APP_ACCESS_TOKEN` using `wrangler secret put`, then run `wrangler deploy`. Never commit secrets.

## API
- `GET /health`: public health/configuration status; does not expose secret values.
- `POST /api/chat`: bearer-token protected. Accepts `{ "message": "...", "agent": "Mobile App Builder" }`.
- The Worker asks Gemini for structured JSON containing a reply and optional complete file-change proposals. It validates and limits proposals before returning them.
- The app places proposals in its Approval Center. The Worker itself never accesses GitHub and cannot commit, push, or merge.

## Security notes
The app stores the Worker token encrypted with Android Keystore, but a static shared token included in a mobile client can still be extracted by a determined attacker. Keep this as a personal-use prototype and rotate the token if the APK is shared. Before public distribution, replace shared bearer-token authentication with per-user sign-in and short-lived server-issued tokens.

GitHub credentials are not sent to this Worker. The Android app stores the user's fine-grained GitHub token locally and only uses it after the user approves a file proposal. Approved changes go to a new branch and a pull request; they are never merged automatically.

## Free-tier notes
Cloudflare and Google control their free quotas, model access, and rate limits; these can change. This project does not promise unlimited free use.
