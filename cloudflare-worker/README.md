# Agency AI Team Cloud API

Cloudflare Worker backend for the Android app. This source is not deployed automatically.

## Configure and deploy

1. Create a Cloudflare account and install Wrangler.
2. From this folder, authenticate:

```bash
wrangler login
```

3. Add secrets locally through Wrangler. Never commit them:

```bash
wrangler secret put GEMINI_API_KEY
wrangler secret put APP_ACCESS_TOKEN
```

- `GEMINI_API_KEY`: key from Google AI Studio with access to Gemini 2.5 Flash.
- `APP_ACCESS_TOKEN`: generate a long random value and enter the exact same value in the Android app's Settings. Do not reuse your GitHub token or Google API key.

4. Deploy only when you are ready:

```bash
wrangler deploy
```

5. Check `https://YOUR-WORKER.workers.dev/health`. It reports whether required secrets are configured.
6. In the Android app, open Settings, enter the Worker URL and App Access Token, then save and test.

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
