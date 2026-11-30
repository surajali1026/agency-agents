# Agency AI Team — Android App

Native Android client built with Kotlin and Jetpack Compose.

## Build
Requires JDK 17 and Android SDK platform 35. From this folder run:

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## App features
- Chat with selectable specialist roles through the Cloudflare Worker.
- Android Keystore-backed AES-GCM encrypted storage for Worker and GitHub credentials.
- GitHub repository metadata lookup (public repo without a token; private repo with a token).
- Structured file-change proposals from the AI, stored in a local Approval Center.
- Approving a proposal creates a separate branch, commits the file, and opens a pull request. It does not write to the default branch or merge the PR.
- Rejecting a proposal prevents the app from submitting it to GitHub.

## Configure the app
1. Deploy the Worker described in `../cloudflare-worker/README.md`.
2. Open Settings in the app and enter the HTTPS Worker URL and the same App Access Token configured on the Worker.
3. For private repository access and approved PR creation, add a fine-grained GitHub token scoped only to the target repository:
   - Metadata: Read
   - Contents: Read and write
   - Pull requests: Read and write
4. Set the repository as `owner/name`, then save securely.

Credentials are encrypted locally with an Android Keystore AES-GCM key. This is suitable for a personal prototype, not a public multi-user release: a static Worker bearer token embedded in a mobile client can be extracted by a determined attacker. A production release should replace it with per-user authentication and short-lived tokens.

## Current limitations
- Specialist selection loads the matching Agency agent playbook from the repository's public main branch; it is not yet a parallel autonomous multi-agent runtime.
- The AI can propose complete file content, but it cannot inspect repository source automatically yet. Review the full proposal before approving.
- Approval creates a branch and pull request only. Review and merge the PR manually.
- Cloudflare Worker deployment and secret setup are manual; no cloud service is deployed by this repository commit.
- No API keys, PATs, or secrets are committed.
