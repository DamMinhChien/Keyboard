<div align="center">

[Tiếng Việt](README.md) | **English**

# Keyboard

**An Android & iOS keyboard for typing Vietnamese, with glowing LED themes, working fully offline.**

[![Download Android APK](https://img.shields.io/badge/%E2%AC%87%20DOWNLOAD%20APK%20(ANDROID)-28a745?style=for-the-badge&logo=android&logoColor=white)](https://github.com/DamMinhChien/Keyboard/releases/latest)
[![Download iOS IPA](https://img.shields.io/badge/%EF%A3%BF%20DOWNLOAD%20IPA%20(iOS)-000000?style=for-the-badge&logo=apple&logoColor=white)](https://github.com/DamMinhChien/Keyboard/actions/workflows/ios-ci.yml)

Click **Download APK** for Android (under Assets `.apk`) or **Download IPA** for iOS (under Artifacts `.ipa`). See [install steps](#install) below.

[![Android CI](https://github.com/DamMinhChien/Keyboard/actions/workflows/ci.yml/badge.svg)](https://github.com/DamMinhChien/Keyboard/actions/workflows/ci.yml)
[![iOS CI](https://github.com/DamMinhChien/Keyboard/actions/workflows/ios-ci.yml/badge.svg)](https://github.com/DamMinhChien/Keyboard/actions/workflows/ios-ci.yml)
[![Release](https://img.shields.io/github/v/release/DamMinhChien/Keyboard?sort=semver&color=28a745)](https://github.com/DamMinhChien/Keyboard/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Android 9+](https://img.shields.io/badge/Android-9%2B-3DDC84?logo=android&logoColor=white)
![iOS 16+](https://img.shields.io/badge/iOS-16%2B-000000?logo=apple&logoColor=white)
![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin&logoColor=white)

[Website](https://keyboard.devtoools.tech/) ·
[Features](#features) ·
[Install](#install) ·
[Contact](https://keyboard.devtoools.tech/#lien-he) ·
[Build](#build-from-source) ·
[Contribute](#contributing)

</div>

Keyboard is an open-source multiplatform keyboard for Android & iOS written in Kotlin Multiplatform, Jetpack Compose, and Swift.
It types Vietnamese smoothly with Telex/VNI, leaves English words alone (typing `android` does not turn into `anđoi`),
and adds glowing LED themes, emoji, stickers, an encrypted clipboard and swipe typing.
No ads, no account, and it never collects what you type.

## Features

**Typing Vietnamese**
- Telex and VNI, with a globe key to switch to English quickly.
- Detects words that are not Vietnamese syllables and keeps them as typed; can be turned off in Settings.
- Engine based on [VietIME](https://github.com/tenextractor/VietIME) (MIT).

**Look**
- 8 built-in themes (Black, White, Midnight RGB, RGB Circle, CyberGlow, RGB Smoke, Frost Ice, RGB Ninja)
  with border, glow and smoke effects.
- Custom themes: pick your own colors and background image.
- Unicode fonts for typed text, adjustable keyboard height, one-handed mode, three layouts: QWERTY, AZERTY, Dvorak.

**Extras**
- Searchable emoji, stickers and "My" GIFs.
- Clipboard with pinning, configurable retention, and AES-256-GCM encryption on the device.
- Swipe typing and English word suggestions, voice input through the system service.
- Sound, vibration, key preview bubbles, double space to period, auto-capitalization.
- In-app update check (see [Updates](#updates)).

## Install

### Android
1. Download `keyboard-<version>.apk` from the [Releases](https://github.com/DamMinhChien/Keyboard/releases/latest) page.
2. Open the file and allow installing apps from this source if Android asks.
3. Open the Keyboard app and follow two steps: **Enable keyboard**, then **Choose as the main keyboard**.

Requires Android 9 (API 28) or later.

### iOS
1. Download **`Keyboard.ipa`** under **Artifacts** from the [latest iOS CI build](https://github.com/DamMinhChien/Keyboard/actions/workflows/ios-ci.yml).
2. Sideload onto your iPhone using AltStore, SideStore, or Sideloadly.
3. Open **iOS Settings > General > Keyboard > Keyboards > Add New Keyboard… > Keyboard**.

Requires iOS 16.0 or later.

### Verify the download

Every release includes a `.sha256` file. You can check the file and its signature with `apksigner`
(part of the Android SDK build-tools):

```powershell
Get-FileHash keyboard-1.0.0.apk -Algorithm SHA256
apksigner verify --print-certs keyboard-1.0.0.apk
```

SHA-256 fingerprint of the signing certificate (the same for every release):

```
6A:C1:1B:AE:D4:70:5F:12:CC:7B:2F:7B:19:1A:0A:C0:BA:5E:3F:17:47:B4:E7:63:F2:5B:FB:F5:45:BC:C5:1C
```

### Updates

When you open the app it asks GitHub Releases whether a newer version exists (at most once a day),
or you can tap **Settings, Updates, Check for updates**. If there is a new version, a dialog shows the notes and a **Download** button.
Turn off the automatic check in the same section. If you also turn on **Notify me when a new version is out** (off by default),
the app additionally checks in the background about every 12 hours and shows a notification. The keyboard itself never uses the network; only the app part calls
`api.github.com`, and it sends no personal data.

## Privacy

Full text: [privacy policy page](https://keyboard.devtoools.tech/privacy.html).

- What you type is never collected, stored or sent.
- The network permission is used only to check for new releases (see above); there are no analytics or ads. The notification permission is used only to announce a new version, and only if you turn it on.
- The clipboard is stored on the device, encrypted, and unpinned items are deleted after the time you choose.
- The microphone permission is used only when you tap voice input; the audio is handled by the system speech service.

## Build from source

You need JDK 21 and the Android SDK (compileSdk as in `gradle/libs.versions.toml`).

```powershell
./gradlew :androidApp:assembleDebug
```

The APK is in `androidApp/build/outputs/apk/debug/`. Enable the keyboard with adb:

```powershell
adb shell ime enable com.damminhchien.keyboard/.ime.KeyboardService
adb shell ime set com.damminhchien.keyboard/.ime.KeyboardService
```

| Task | Command |
|---|---|
| Unit tests | `./gradlew :core:testAndroidHostTest :androidApp:testDebugUnitTest` |
| Static analysis | `./gradlew detekt` |
| Signed build | `./gradlew :androidApp:assembleRelease` (needs `.env`, see below) |

### Project structure

| Module | Role |
|---|---|
| `core/` | Pure Kotlin Multiplatform logic: Telex/VNI, syllable check, key layouts, settings, themes, clipboard, version check. Unit tested. |
| `shared/` | Shared Compose UI: keyboard, emoji panel, settings screen. |
| `androidApp/` | The Android app: `InputMethodService`, activities, permissions, update check. |
| `iosApp/` | The iOS keyboard (Swift/SwiftUI + KMP Bridge), see [iOS guide](iosApp/README.md) and [iOS CI/CD lessons learned](iosApp/LESSONS_LEARNED.md). |

### Signing a release

Copy `.env.example` to `.env` and fill in the keystore details (`.env` and `keystore/` are in `.gitignore`).
Without `.env` the release build is not signed.

## Releasing a new version

Releases run automatically on GitHub Actions when you push a tag:

Branch convention: work on `dev`, `main` only receives merges from `dev`, and tags are created only from `main`.

1. On `dev`, edit `android-versionName` (and raise `android-versionCode`) in `gradle/libs.versions.toml`, for example `1.0.1`, and commit.
2. Merge `dev` into `main`, switch to `main`, tag the same version and push it:

   ```powershell
   git checkout main
   git merge dev
   git push origin main
   git tag v1.0.1
   git push origin v1.0.1
   ```
3. The [`release.yml`](.github/workflows/release.yml) workflow checks that the tag's commit is on `main` and that the tag matches `versionName`, runs detekt and tests,
   builds the APK, signs it with the keystore from secrets, and creates a GitHub Release with the APK, its SHA-256 and generated notes.
   Tags with a suffix (`v1.1.0-beta.1`) are marked as pre-releases.

Set four secrets under **Settings, Secrets and variables, Actions** of the repository:
`KEYSTORE_BASE64` (the keystore encoded in base64), `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
The [`ci.yml`](.github/workflows/ci.yml) workflow runs detekt, tests and a debug build on every push and pull request.

## Contributing

Issues and pull requests are welcome.

1. Fork and branch from `dev`.
2. Keep `./gradlew detekt` and the tests green (the `.githooks/pre-commit` hook runs detekt on commit).
3. Write commits in Vietnamese using Conventional Commits (`feat:`, `fix:`, `chore:`...). Enable the hooks with
   `git config core.hooksPath .githooks`.
4. Open a pull request against `dev`.

## License and credits

Released under the [MIT](LICENSE) license, copyright 2026 Đàm Minh Chiến.

Thanks to the open-source projects behind Keyboard:
[VietIME](https://github.com/tenextractor/VietIME) (Vietnamese typing engine),
[Jetpack Compose](https://developer.android.com/jetpack/compose),
[Koin](https://insert-koin.io/), [Voyager](https://github.com/adrielcafe/voyager),
[kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization),
[multiplatform-settings](https://github.com/russhwolf/multiplatform-settings).
