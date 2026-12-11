# Contributing to Keyboard

Thanks for your interest. Keyboard is an Android keyboard written in Kotlin and Jetpack Compose.

By participating, you agree to follow the [Code of Conduct](CODE_OF_CONDUCT.md).

## Before you start

- Small bugs and typos: open a pull request directly.
- New features or larger changes: open an [issue](https://github.com/DamMinhChien/Keyboard/issues/new/choose) to discuss it first, so no work is wasted.

## Workflow

1. Fork the repository and create a branch from `dev`.
2. Make your change and run the checks below.
3. Open a pull request against **`dev`**. `main` only receives merges from `dev`, and release tags are only created from `main`.

## Setup

You need JDK 21 and the Android SDK (compileSdk is defined in `gradle/libs.versions.toml`).
Library versions live in `gradle/libs.versions.toml`; do not hard-code them in `build.gradle.kts`.

```powershell
git config core.hooksPath .githooks   # enables the commit-message and static-analysis hooks
./gradlew :androidApp:assembleDebug
./gradlew :core:testAndroidHostTest :androidApp:testDebugUnitTest
./gradlew detekt
```

## Commit messages

Use a [Conventional Commits](https://www.conventionalcommits.org) prefix: `feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `build:`, `ci:`, `chore:`.
The description may be in English or Vietnamese (the project history is mostly Vietnamese).
The `.githooks/commit-msg` hook rejects messages without a valid prefix.

## Project structure

| Module | Role |
|---|---|
| `core/` | Pure Kotlin logic (Telex/VNI, layouts, settings, clipboard). Unit tested. |
| `shared/` | Shared Compose UI. |
| `androidApp/` | The Android app and its `InputMethodService`. |
| `site/` | Landing page (plain HTML), deployed to GitHub Pages from `main`. |

## Never commit

Secrets, keystores, `.env`, `local.properties`.
