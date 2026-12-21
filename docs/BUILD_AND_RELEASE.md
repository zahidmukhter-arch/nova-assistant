# NOVA AI — Build and Release Guide

## Environment

- JDK: 17 (the project compiles Java and Kotlin to JVM 17).
- Gradle wrapper: 8.14.3.
- Android compile SDK: 36.
- Android build tools: 35.0.0.
- Platform tools: current SDK repository version.
- Default APK ABI: arm64-v8a. For an x86_64 emulator, pass `-Pabis=x86_64`.

## Reproducible local build

From the repository root:

```bash
chmod +x gradlew
./gradlew --version
./gradlew testDebugUnitTest lintDebug --stacktrace
./gradlew assembleDebug assembleRelease --stacktrace
```

Install the debug APK on a connected device only after the build succeeds:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell monkey -p app.nova.assistant 1
```

Capture device/API details and app logs with every test report:

```bash
adb shell getprop ro.product.model
adb shell getprop ro.build.version.release
adb shell getprop ro.build.version.sdk
adb logcat -d -s AndroidRuntime:E Nova:D llm:D agent:D
```

## CI

`.github/workflows/build.yml` is configured for pushes to `nova-adaptive-foundation`, pull requests targeting `main` or the feature branch, and manual dispatch. It validates the Gradle wrapper, runs unit tests and lint, builds debug and release APKs, and uploads both artifacts.

The first observed CI run failed before Gradle because the Android setup action attempted to install the obsolete SDK package `tools`. The workflow now locates `sdkmanager` under `$ANDROID_HOME/cmdline-tools` and calls it by absolute path. The first two CI attempts failed before Gradle: the setup action requested an obsolete `tools` package, and the runner did not expose `sdkmanager` on PATH. A successful run after the latest path-discovery fix is still required before treating CI as green.

## Signing and release safety

The current Gradle release build is configured to use the local debug signing key for personal sideloading. This is not a production signing arrangement. Do not publish that APK as a production release. A production release needs a protected signing key, secret management, signing/verification steps and a documented key backup/rotation policy.

## Release checklist

- [ ] CI green on the exact release commit.
- [ ] Unit tests and lint pass.
- [ ] Debug and release APK artifacts exist and are non-empty.
- [ ] Release APK signature verified.
- [ ] Install/launch smoke test completed on Xiaomi Mi 10T / Android 12.
- [ ] Microphone permission, foreground notification and wake service tested.
- [ ] Model load, one generation, cancellation and unload tested.
- [ ] Core quick commands and confirmation flows tested.
- [ ] No secrets or personal data in logs/artifacts.
- [ ] Third-party and model licenses reviewed.
- [ ] Version and release notes updated.

No item should be checked until its evidence is recorded.
