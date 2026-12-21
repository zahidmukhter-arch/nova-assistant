# NOVA AI — Project Status

## Current setup

- Source repository: `zahidmukhter-arch/nova-assistant`
- Working branch: `nova-adaptive-foundation`
- Base branch: `main`
- Roadmap: [DEVELOPMENT_ROADMAP.md](DEVELOPMENT_ROADMAP.md)
- Feature register: [FEATURE_AUDIT.md](FEATURE_AUDIT.md)
- Target validation device: Xiaomi Mi 10T, Android 12, ARM64, 8 GB RAM

## Confirmed from repository files

- Native Android project using Kotlin and Jetpack Compose.
- Application ID / namespace: `app.nova.assistant`.
- Minimum SDK 26; compile SDK 36; target SDK 35.
- Java 17 compile toolchain; Gradle wrapper 8.14.3.
- Declared LiteRT-LM Android dependency 0.19.1 and MediaPipe Tasks GenAI 0.10.35.
- Declared Vosk Android dependency 0.3.75 and JNA 5.18.1.
- Main app uses a Compose Scaffold, TopAppBar and screen stack; adaptive behavior remains unverified.
- Local LLM is hosted in a separate `:llm` process through a bound service.
- ListenerService declares a microphone foreground-service type.
- Home Assistant REST/OAuth integration and local SharedPreferences-based memory are present.
- Source audit confirms 64 unique registered tool declarations; `docs/TOOL_REGISTRY_AUDIT.md` records the inventory. CI now checks the 64-name inventory and registry wiring, but there are no authored behavioral unit/instrumentation tests yet.
- MIT license file exists; retain its notice and review all bundled third-party/model licenses separately.

## Initial source-level risks

- Remote API key, Hugging Face token and Home Assistant credentials are preference-backed; secure storage and migration need review.
- Manifest and network security configuration permit cleartext traffic broadly to support local HTTP endpoints; scope this more narrowly.
- Manifest requests a broad permission surface; audit necessity, runtime prompts and Android-version restrictions.
- Updated `.github/workflows/build.yml` to run on pushes to `nova-adaptive-foundation`, pull requests targeting `main` or the feature branch, and manual dispatch. It runs wrapper validation, unit tests, lint, debug/release APK builds and uploads APK artifacts. Two SDK bootstrap failures were diagnosed from job logs: obsolete `tools` package requested by the setup action, then `sdkmanager` missing from PATH. The action was removed; the workflow now discovers the installed SDK manager under `$ANDROID_HOME/cmdline-tools`. The latest correction is committed, but its CI execution and build result remain unverified.
- The source's current theme uses Android dynamic colors on API 31+ and static schemes below API 31; adaptive layout support has not been demonstrated.

## Not yet established

- Target-device install and runtime validation remain outstanding. CI run 50745241429 passed SDK setup, wrapper validation, the (currently test-file-empty) Gradle unit-test task, lint, debug/release APK builds and artifact upload. The workflow now also runs the static 64-tool registry integrity check.
- Complete source-tree and tool-registry inventory.
- Runtime compatibility, inference latency, memory and thermal behavior on Xiaomi Mi 10T / Android 12.
- Release APK availability and successful installation.
- Wake-word, accessibility, notification and Home Assistant end-to-end test results.

## Current phase

**Phase 0 — source baseline and reproducible build.**

No build or runtime success is claimed until the baseline is executed and its logs/results are inspected.
