# Agency AI Team — Android App

Native Android client built with Kotlin and Jetpack Compose.

## Build
Requires JDK 17 and Android SDK platform 35. From this folder run:

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Current implementation
- Native app shell: Chat, AI Team, GitHub, Approvals.
- GitHub screen reads public repository metadata via GitHub REST API.
- Chat currently stores messages locally; it does not call an AI model yet.
- GitHub write access/OAuth and cloud execution are not enabled yet.
- No secrets or API keys are committed.

Cloud backend and authenticated AI calls are a separate next phase. Never commit API keys or personal access tokens.
