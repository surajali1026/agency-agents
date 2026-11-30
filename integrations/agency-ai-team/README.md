# Agency AI Team — Android + Cloud Integration

This folder contains the personal Android AI development-team app and its optional Cloudflare Worker backend. It is kept under `integrations/` so it does not alter the repository's canonical AI-agent division catalog.

- `android-app/`: Kotlin + Jetpack Compose Android client.
- `cloudflare-worker/`: Gemini-backed Cloudflare Worker API.
- `../../.github/workflows/android-apk.yml`: APK build and Worker dry-run validation.
- `../../.github/workflows/deploy-cloudflare-worker.yml`: manual-only Cloudflare deployment.

Start with [Android app setup](android-app/README.md) and [Cloud Worker setup](cloudflare-worker/README.md).

No Cloudflare service is deployed automatically. GitHub changes from the app are approval-gated, committed to a new branch, and opened as a pull request; the app never merges the PR.
