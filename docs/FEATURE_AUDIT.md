# NOVA AI — Feature Audit

Audit status: **initial source inspection only**. No device tests or verified build have been performed. README capability claims are not test evidence.

| Capability | Source inspected | Preliminary status | Findings / next verification |
|---|---|---|---|
| App shell / navigation | `ui/MainActivity.kt`, `ui/AssistActivity.kt` | Implemented; adaptive UX not verified | MainActivity uses a Compose Scaffold, TopAppBar and screen stack. Test compact/large widths, font scaling, rotation, insets and accessibility. |
| Theme | `ui/theme/Theme.kt` | Partial | Dynamic Material You colors on Android 12+; static light/dark schemes below API 31. No evidence yet of responsive layout adaptation. |
| App initialization | `NovaApp.kt` | Implemented; lifecycle not verified | Creates memory, speech, LLM, tools, agent, popup and Home Assistant managers. Separate `:llm` process returns early from app initialization. Test process restart and dependency ordering. |
| Wake word / listener | `service/ListenerService.kt`, `NovaApp.kt` | Implemented; device behavior not verified | Microphone foreground service, Vosk model download, wake engine, battery/screen/call conditions. Validate Android 12 foreground start and reboot behavior. |
| Voice ID | Imported by `NovaApp.kt`; implementation not yet inspected | Not yet verified | Inspect enrollment, matching thresholds, false accept/reject and local voiceprint deletion. |
| Speech-to-text / TTS | Speech packages referenced by `NovaApp.kt` | Not yet verified | Inspect offline fallback, recognizer availability, cancellation and TTS engine failure paths. |
| LiteRT-LM / MediaPipe inference | `llm/LlmManager.kt`, `llm/LlmService.kt`, Gradle dependencies | Implemented; runtime not verified | Local model isolated in `:llm` process; single-thread dispatcher and mutex. Benchmark model load, generation, memory, GPU fallback and process death on target phone. |
| Remote model backend | `llm/LlmManager.kt`, `core/Settings.kt` | Implemented; security review required | Remote URL/model/key settings exist. Remote key is stored in ordinary SharedPreferences and is passed through a Bundle to the model process. Review secret storage and IPC exposure. |
| Agent / quick commands | `agent/Agent.kt` | Partial audit | Pending confirmations, slot filling, quick-command parsing and compound requests are present. Full tool execution matrix still required. |
| Tool registry / individual tools | `tools/Tool.kt`, `tools/*Tools.kt`, `tools/WebSearch.kt`, `agent/Agent.kt` | Source inventory complete; runtime unverified | `ToolRegistry.all` composes 64 unique `Tool` declarations across 12 tool groups (including the assistant control tools). The README's “about 60” is an approximate count. See `TOOL_REGISTRY_AUDIT.md` for the exact names and source mapping. Every action still needs behavior/permission/confirmation testing on-device. |
| Home Assistant | `home/HomeAssistant.kt` | Implemented; security review required | REST API, OAuth/token flow, entity cache and Assist fallback. Supports HTTP local URLs; validate HTTPS, auth, TLS and sensitive-action confirmations. |
| Memory / notes / history | `core/MemoryStore.kt` | Implemented; privacy issue identified | Facts, notes and history stored as JSON in ordinary SharedPreferences. Add encrypted storage/migration review and verify deletion semantics. |
| Settings | `core/Settings.kt` | Implemented; privacy review required | Numerous controls exist, including remote keys, HF token and Home Assistant tokens in preferences. Verify migration and protect credentials. |
| Accessibility / notification listener | Manifest + accessibility XML | Declared; runtime not verified | User-enabled services are declared. Verify service metadata, least-privilege behavior, secure-window restrictions and notification reply compatibility. |
| Manifest / permissions | `app/src/main/AndroidManifest.xml` | Review required | Broad permission surface includes SMS, call log, contacts, location, overlay, package visibility and accessibility. Verify each permission is necessary and requested just in time. |
| Network security | Manifest + `res/xml/network_security_config.xml` | Security concern identified | Cleartext traffic is permitted globally to support local HTTP endpoints; user-installed CAs are trusted globally. Scope exceptions to configured local hosts or prefer HTTPS and explicit trust controls. |
| CI / build | `gradle-wrapper.properties`, `.github/workflows/build.yml` | Manual workflow only; build unverified | Wrapper uses Gradle 8.14.3. Workflow is `workflow_dispatch` only, uses JDK 21, installs SDK 36/build-tools 35 and runs `assembleRelease`. No automatic PR/push validation or test/lint steps found in inspected workflow. |
| Android 12 compatibility | Manifest, theme and service source | Not yet verified | Xiaomi Mi 10T target validation is still required; Android 12/API 31 dynamic theme and microphone foreground-service behavior need device tests. |

## Priority findings (source-level; not yet reproduced at runtime)

1. **Credential storage:** remote API key, Hugging Face token and Home Assistant tokens appear to be preference-backed strings. Review encrypted storage, backup policy, logs and migration.
2. **Network trust scope:** global cleartext allowance and trust of user CAs expand the trust boundary. Design a local-server-only policy or use HTTPS with explicit configuration.
3. **Permission surface:** audit each manifest permission against a real feature and request it only at point of use. Some device controls are restricted on modern Android and must degrade to Settings panels.
4. **Tool runtime parity is unproven:** source inspection confirms 64 unique registered tool declarations, but this does not prove each action works across Android versions/OEMs or that every permission/confirmation path is correct.
5. **Adaptive UI is unproven:** Compose and dynamic colors are present, but responsive layouts and accessibility must be tested and improved.

## Status definitions

- **Verified:** source inspected and successful test evidence recorded on the target device.
- **Partial:** implementation exists but behavior, edge cases or target-device compatibility is incomplete.
- **Blocked:** implementation depends on Android/OEM restrictions, missing credentials, hardware or external service.
- **Missing:** no implementation found after source search.
- **Not yet verified:** not audited yet.

Record device, Android version, app version, permissions, steps and observed result for every verified capability.
