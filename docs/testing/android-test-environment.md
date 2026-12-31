# Android test environment

This document describes the reproducible environment for validating STUDY MASTER AI.
It does not authorize or trigger a build. The GitHub Actions workflow is manual-only.

## Required toolchain

| Component | Required version |
|---|---|
| JDK | 17 |
| Android Gradle Plugin | 8.11.1 (project configuration) |
| Gradle | 8.13 |
| Android compile SDK | 36 |
| Android build tools | 36.0.0 |
| Emulator image | API 35, Google APIs, x86_64 |
| Java/Kotlin bytecode target | 17 |
| Application minimum SDK | 24 |

Gradle 8.13 is selected to match the project's Android Gradle Plugin 8.11.1 configuration.
Do not upgrade one independently without checking the Android Gradle Plugin compatibility matrix.

## GitHub Actions

Workflow: `.github/workflows/android-local-data-instrumentation.yml`

- Runs only when a maintainer manually selects **Run workflow**.
- Checks out the selected branch, installs JDK 17 and Android SDK 36.
- Runs JVM unit tests, then Android instrumentation tests on an API 35 emulator.
- Uploads test reports for 14 days.
- Does not publish an APK, upload to a preview service, or require paid external services.
- A successful workflow run is evidence for the selected commit only; it is not a substitute for physical-device acceptance testing.

To run it: open the repository's **Actions** tab, select **Android local data verification**, choose `work/local-first-data-architecture` (or another explicitly reviewed branch), and press **Run workflow**. Do not run it until the project owner authorizes execution.

## Local Android Studio environment

1. Install Android Studio and a JDK 17 distribution.
2. In SDK Manager, install Android SDK Platform 36, Android SDK Build-Tools 36.0.0, and Android SDK Platform-Tools.
3. Create an emulator using an API 35 Google APIs x86_64 system image, or connect a physical Android device with USB debugging enabled.
4. Install Gradle 8.13 and ensure `gradle --version` reports Gradle 8.13 and JVM 17.
5. Open the repository root in Android Studio and allow Gradle sync only after build execution is authorized.
6. Run the following commands only after authorization:

```bash
gradle --no-daemon :app:testDebugUnitTest
gradle --no-daemon :app:connectedDebugAndroidTest
```

For a connected physical device, confirm it is listed by `adb devices` before the instrumentation command.

## Gradle Wrapper status

The branch currently has no checked-in Gradle Wrapper scripts or wrapper JAR. The workflow therefore installs and invokes the pinned Gradle 8.13 distribution directly. A Gradle Wrapper should be added only through a controlled, verified generation step using Gradle 8.13; do not create placeholder scripts or an invalid JAR. Until then, local contributors must use the pinned Gradle 8.13 installation described above.

## Validation limits

- No Gradle task, CI workflow, emulator, or APK build is run as part of adding this documentation.
- Emulator tests do not verify all hardware-specific behavior. Final acceptance still requires a physical Android device.
- Tests that depend on actual downloadable book sources, network interruption, low storage, or long-running background work need separate controlled test cases.
- Report failures as failures; do not mark a test as passed merely because the workflow file exists.
