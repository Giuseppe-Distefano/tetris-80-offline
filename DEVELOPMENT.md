# Development, Testing & Build Guide

This document explains how to set up your environment, run the automated test suite, test the app on an Android Emulator, and build a release APK for sideloading.

> This file was renamed from the original quick-start guide and translated to English. For the project overview, see [README.md](README.md). For architecture and game-engine specifications, see [docs/TECHNICAL_DOCS.md](docs/TECHNICAL_DOCS.md).

---

## Prerequisites

No full IDE (such as Android Studio) is required—only the CLI toolchain:

- **Java JDK 21** (`JAVA_HOME` configured)
- **Android SDK** (`ANDROID_HOME` configured) with:
  - `platform-tools` (`adb`)
  - `platforms;android-35`
  - `build-tools;35.0.0`
- *(Optional, for desktop testing)* **Android Emulator** (`emulator`) + an x86_64 Android 15 system image and an AVD (default script name: `tetris_phone`).

Create a local `local.properties` file in the repository root pointing to your Android SDK (this file is gitignored):

```properties
sdk.dir=/path/to/your/Android/Sdk
```

---

## 1. Running the Automated Test Suite

Always run the unit and stress tests before generating a release APK:

```bash
./scripts/run_tests.sh
```

Or directly via Gradle:

```bash
./gradlew testDebugUnitTest --rerun-tasks
```

The suite covers:
- Classic 1980s NES scoring, gravity intervals, and level progression (`ClassicRulesTest`)
- All 7 tetromino geometries, horizontal edge wall-kicks, row compaction, and ghost-piece projection (`RotationAndCollisionTest`)
- 500 ms lock delay, move-reset cap, step-reset on ledge drops, progressive soft-drop speed & points, Hold piece swap/turn-lock, and active gameplay timer (`LockDelayAndTimerTest`, `EngineStressAndEdgeCaseTest`)
- Touch gesture classification: swipe-up Hard Drop, progressive-speed Soft Drop, and combined Soft Drop + lateral slide without lifting the finger (`TouchGestureClassifierTest`)
- Multi-language locale resolution, system default detection, English fallback, and string table completeness across all 12 supported languages (`AppLanguageTest`)
- Interactive 7-step tutorial walkthrough, Skip-to-end, restart, and scoring-step recovery (`TutorialControllerTest`)
- Pro Learning catalog integrity (10×10 animated demo frame geometry) and 12-language lesson completeness (`LearningCatalogTest`)
- 50-game randomized fuzz stress test with mid-game pause and snapshot save/restore round-trips (`EngineStressAndEdgeCaseTest`)
- Atomic saved-game persistence, corrupted JSON recovery, Game-Over-only history recording, emergency background autosave, and deduplicated JSON backup import/export (`PersistenceAndBackupTest`, `GameSessionControllerTest`)

An HTML test report is generated at `app/build/reports/tests/testDebugUnitTest/index.html`.

---

## 2. Testing on an Android Emulator

If you have created an AVD named `tetris_phone` (or pass a custom AVD name as the first argument):

```bash
./scripts/launch_emulator.sh
# Or with a custom AVD name:
./scripts/launch_emulator.sh my_avd_name
```

The script boots the emulator, waits for Android to finish booting, installs the compiled APK (`app-release.apk` if present, otherwise `app-debug.apk`), and launches the app automatically.

---

## 3. Building the Release APK

### Unsigned / Debug-Signed Local Release Build
By default, if no custom keystore is configured, Gradle builds an R8-minified release APK signed with the standard local debug key:

```bash
./gradlew assembleRelease
```

### Custom-Signed Release Build (Recommended for Personal Sideloading)
1. Generate a private keystore locally (never commit `.jks` or `signing.properties`—both are gitignored):
   ```bash
   keytool -genkeypair -v -keystore tetris-release.jks -alias my-key \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Create a local `signing.properties` file in the repository root (or export the equivalent environment variables `TETRIS_KEYSTORE_FILE`, `TETRIS_STORE_PASSWORD`, `TETRIS_KEY_ALIAS`, `TETRIS_KEY_PASSWORD`):
   ```properties
   storeFile=tetris-release.jks
   storePassword=YOUR_STORE_PASSWORD
   keyAlias=my-key
   keyPassword=YOUR_KEY_PASSWORD
   ```
3. Build the signed release APK:
   ```bash
   ./gradlew assembleRelease
   ```

The output APK is located at:
`app/build/outputs/apk/release/app-release.apk`

---

## 4. Installing on an Android Smartphone

- **Over USB (with USB Debugging enabled)**:
  ```bash
  adb install -r app/build/outputs/apk/release/app-release.apk
  ```
- **Manual sideload**: copy `app-release.apk` onto your phone and open it with your file manager.
