# Agency AI Team Cloud API

This is an optional Cloudflare Workers backend starter. It is not deployed by this commit.

## Free-first setup

1. Create a Cloudflare account and install Wrangler.
2. From this folder, authenticate with `wrangler login`.
3. Add secrets locally through Wrangler (never commit them):

```bash
wrangler secret put GEMINI_API_KEY
wrangler secret put APP_ACCESS_TOKEN
```

4. Deploy only after reviewing the Worker and confirming the secrets:

```bash
wrangler deploy
```

5. Check `https://YOUR-WORKER.workers.dev/health`.

The `/api/chat` route requires `Authorization: Bearer <APP_ACCESS_TOKEN>`.
The Android client still needs secure token storage and a Cloud API settings screen before it can call this route. Do not put either secret in source code, GitHub commits, screenshots, or chat messages.

Free quotas and model availability are controlled by Cloudflare and Google and can change. This repository does not assume unlimited free usage.
