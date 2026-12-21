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
- Java 17 toolchain.
- Declared LiteRT-LM Android dependency 0.19.1 and MediaPipe Tasks GenAI 0.10.35.
- Declared Vosk Android dependency 0.3.75 and JNA 5.18.1.
- README describes approximately 60 tools and a local-first voice assistant.
- MIT license file exists; retain its notice and review all bundled third-party/model licenses separately.

## Not yet established

- Current clean build result and CI state.
- Exact source-tree/module inventory and actual implementation status of each advertised tool.
- Runtime compatibility and inference performance on Xiaomi Mi 10T / Android 12.
- Release APK availability and successful installation.
- Accessibility, wake-word, notification and Home Assistant end-to-end test results.

## Current phase

**Phase 0 — Source baseline and reproducible build.**

No build or runtime success is claimed until the baseline is executed and its logs/results are inspected.
