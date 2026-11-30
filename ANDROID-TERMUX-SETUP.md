# Android + Termux setup (approval-first)

This repository contains agent instructions; it is not itself an Android app or an AI model. On Android, use Termux as the shell, OpenCode as the coding agent, and this repository as the Agency agent source.

## What you need
- An Android phone with an ARM64 (aarch64) CPU.
- Termux from its official F-Droid or GitHub distribution (avoid obsolete Play Store builds).
- Internet access and a GitHub account.
- OpenCode for Termux. The upstream OpenCode CLI's normal Linux binaries are not Android binaries; use the Android-specific build below.

## 1. Install Termux packages

Open Termux and run:

```sh
pkg update && pkg upgrade
pkg install git curl unzip ripgrep
```

Check the CPU architecture:

```sh
uname -m
```

Continue only if it prints `aarch64`. If it prints something else, stop and choose a compatible build.

## 2. Install OpenCode for Termux

Open the Android-specific build project and download its latest **aarch64 standalone ZIP** from its Releases page:

- https://github.com/guysoft/opencode-termux/releases/latest

Follow that project's current README exactly. The standalone ZIP currently contains a wrapper, the main binary, and shared libraries; all files must be placed in the documented Termux paths. Do not use the normal Linux x64/ARM64 OpenCode binary on Android.

After installation, verify:

```sh
opencode2 --version
```

If the release you installed exposes `opencode` instead, use that command consistently. The Android build project documents separate stable v1 and pre-release v2 commands.

## 3. Clone this Agency repository

```sh
cd ~
git clone https://github.com/surajali1026/agency-agents.git
cd agency-agents
```

Generate OpenCode-compatible agent files and install a focused app-building team:

```sh
./scripts/convert.sh --tool opencode
./scripts/install.sh --tool opencode --agent mobile-app-builder,ai-engineer,ui-designer,backend-architect,devops-automator,code-reviewer,evidence-collector
```

If the installer says an agent slug is unknown, run `./scripts/install.sh --list agents` and use the exact slug shown. Do not install every agent; start with this small team.

## 4. Enable approval-first controls

This repository includes `opencode.jsonc` and `AGENTS.md`. Keep these files in the project root when you use OpenCode in this workspace. The configuration asks before file edits, shell commands, specialist delegation, external-directory access, and web requests. It blocks Git pushes and destructive shell patterns.

When you create a separate app repository, copy `AGENTS.md` and `opencode.jsonc` into that app's root, then install the selected agents from this repository into the app project:

```sh
/path/to/agency-agents/scripts/install.sh --tool opencode --agent mobile-app-builder,ai-engineer,ui-designer,backend-architect,devops-automator,code-reviewer,evidence-collector
```

Review every approval prompt. Choose **Allow once** for one-time actions. Avoid **Allow always** for broad shell commands or file access.

## 5. Start the team

From the app project's root:

```sh
opencode2
```

Example request:

> First inspect the repository without changing files. Use the Mobile App Builder and UI Designer to propose an Android app plan. List the files, build steps, risks, free dependencies, and tests. Do not edit anything until I approve the plan.

Invoke a specialist when useful, for example:

```text
@mobile-app-builder inspect this Android project and propose a native Kotlin/Jetpack Compose implementation plan. Do not edit files.
```

## Important free-budget notes
- The Agency agent files are free to use under the repository's MIT license.
- OpenCode itself is open source, but model access and usage limits depend on the selected provider/model. Some free models are temporary or rate-limited; check the provider's current terms in OpenCode.
- Never assume "free" means unlimited.
- Do not paste private keys, signing credentials, personal data, or production secrets into a free model.
- A build on the phone may be constrained by RAM and storage. If Android Gradle builds are too heavy, use a free CI option only after checking its current quotas and asking before enabling it.

## What is not done automatically
This guide does not install software on your phone, sign into GitHub, create an API key, or build an APK. Those steps require action on the Android device and, where applicable, your explicit approval.
