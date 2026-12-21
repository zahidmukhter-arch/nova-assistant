# NOVA AI — Development Roadmap

## Project identity

- Product: NOVA AI Android Assistant
- Source repository: `zahidmukhter-arch/nova-assistant`
- Development branch: `nova-adaptive-foundation`
- Base: existing Nova Android source on `main`
- Application namespace/application ID: `app.nova.assistant` (preserve unless a deliberate migration is approved)
- Platform: native Android, Kotlin, Jetpack Compose
- Minimum SDK: 26; current source targets SDK 35 and compiles with SDK 36
- Java/Kotlin toolchain: Java 17; Kotlin 2.3.x as declared by source
- Primary validation device: Xiaomi Mi 10T, Android 12, ARM64, 8 GB RAM
- Relationship to JARVIS: separate product and repository. Do not import JARVIS code or modify JARVIS-ANDROID as part of this project.

## Development rules

1. Use the existing Nova source as the implementation foundation. Audit before replacing; preserve working features and existing user data.
2. Work on this feature branch. Do not push unfinished work directly to `main`.
3. Keep the existing MIT license and copyright notice in redistributed copies. Audit third-party libraries, model weights, voice assets and bundled resources for their own licenses and notices; do not assume the app's MIT license covers them.
4. Treat the README's approximately 60 tools as a feature inventory, not proof that every tool works on every Android version. Verify each capability on-device and document permission, API-level and OEM restrictions.
5. Never claim a build, test, APK install or runtime capability succeeded until its output/device result has been inspected.
6. Protect privacy: explicit permissions, transparent microphone foreground notification, local-first processing, secure credential storage, and confirmation for sensitive actions (calls/messages, purchases, door locks, destructive actions).
7. Preserve user settings and data through schema migrations and backup/restore tests.

## Product direction

Build a dependable personal assistant with local-first intelligence, optional cloud reasoning, fast deterministic commands, conversational context, voice interaction, phone tools and smart-home integration.

The interface direction is **adaptive**: retain Nova's recognizable assistant identity while providing responsive layouts, accessible controls, light/dark appearance support, compact and expanded surfaces, and consistent behavior across phone sizes. Do not sacrifice task completion or readability for visual effects.

## Phased roadmap and exit criteria

### Phase 0 — Source baseline and reproducible build
- Inventory repository tree, modules, manifests, permissions, services, assets, models, native libraries and dependency versions.
- Record current branch/commit and inspect existing CI/build workflows.
- Build the untouched baseline; capture exact failures and warnings.
- Verify Android 12 compatibility and ARM64 packaging on the Xiaomi Mi 10T.
- Establish a feature register for all documented tools with source file, permission, API requirement, status and test evidence.

**Exit:** clean baseline build or a reproducible, itemized blocker list; no source changes that conceal baseline failures.

### Phase 1 — Reliability and app lifecycle
- Audit startup, foreground microphone service, wake-word lifecycle, audio focus, TTS, cancellation and background restrictions.
- Prevent duplicate listeners, leaked service instances, repeated model initialization and stale callbacks.
- Add structured logs, crash diagnostics and graceful recovery.
- Validate permission denial, revocation, reboot, process death, battery saver and app upgrade paths.

**Exit:** repeatable start/stop/restart behavior and no known lifecycle blocker on Android 12.

### Phase 2 — AI runtime and response quality
- Verify LiteRT-LM model compatibility, download/import integrity, model storage, memory use and device acceleration.
- Measure cold start, warm start, first-token latency, tokens/second, peak memory and thermal behavior.
- Keep quick commands deterministic and fast; route complex questions to the configured local model and optional cloud provider.
- Add explicit offline/online state, cancellation, timeout, retry and fallback behavior.
- Evaluate response quality with a fixed test set; avoid claiming accuracy improvements without measured results.

**Exit:** benchmark report on target hardware, stable model load/unload, and graceful offline/cloud failure handling.

### Phase 3 — Tool engine and Android capability parity
- Build a central typed tool registry with input validation, capability/permission checks, result schemas and audit logs.
- Audit each documented Nova tool and classify: verified, partial, blocked by Android/OEM, or not implemented.
- Test calls, messaging hand-offs, notifications, settings panels, media, apps, calendar, maps, screen interaction, camera, web and Home Assistant individually.
- Require user confirmation for sensitive or irreversible actions.
- Make unsupported actions explain their limitation rather than silently pretending success.

**Exit:** feature matrix with reproducible test evidence; critical tools pass on target device.

### Phase 4 — Adaptive interface
- Audit current Compose screens and navigation before redesign.
- Define design tokens, typography, spacing, motion and reusable components.
- Support compact phone layouts, expanded layouts, system font scaling, touch target sizing, screen readers and light/dark themes.
- Provide consistent assistant home, conversation, listening/working states, tool confirmations, settings and diagnostics.
- Preserve fast access to voice and text interaction; test keyboard, rotation, insets and process recreation.

**Exit:** screenshot and interaction review on target device, no clipped or inaccessible primary flows.

### Phase 5 — Memory, privacy and integrations
- Verify memory/index data model, retention, deletion and migration behavior.
- Store credentials securely; redact secrets from logs.
- Verify Home Assistant authentication, TLS and confirmation for locks/doors.
- Test notification, calendar, contacts and media permissions with least privilege.
- Document all network destinations and local/cloud processing boundaries.

**Exit:** privacy review and integration tests; data deletion and permission revocation work correctly.

### Phase 6 — QA, release and maintenance
- Add unit tests for parsers, quick commands, tool routing, memory and state transitions.
- Add instrumentation tests for core navigation, permissions, service lifecycle and tool confirmations.
- Run lint, dependency/license review, debug and release builds, APK install/launch and smoke tests.
- Produce versioned APK and release notes only after artifact and device verification.
- Keep a known-issues list and regression checklist.

**Exit:** reproducible build, passing critical tests, verified APK installation and release checklist signed off.

## Required project artifacts

- `docs/DEVELOPMENT_ROADMAP.md` — this roadmap.
- `docs/FEATURE_AUDIT.md` — per-tool inventory and verification evidence.
- `docs/DEVICE_COMPATIBILITY.md` — API/device restrictions and test results.
- `docs/BUILD_AND_RELEASE.md` — reproducible build and APK validation steps.
- `docs/ARCHITECTURE.md` — module boundaries, AI routing and tool execution.

## Immediate next actions

1. Enumerate the complete source tree and inspect the manifest, services, Compose entry points, AI runtime, tool registry and CI workflows.
2. Capture the current baseline commit and build/test state.
3. Create the feature audit from actual source files; reconcile it against the README's approximately 60-tool claim.
4. Fix only verified blockers, in small reviewable commits, then proceed through the phases above.
