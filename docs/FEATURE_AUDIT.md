# NOVA AI — Feature Audit

This register must be completed from source inspection and device tests. README descriptions are not verification evidence.

| Capability | Source location | Android permission/API constraints | Status | Test evidence / issue |
|---|---|---|---|---|
| Wake word (Vosk) | To inspect | Microphone; foreground service/background limits | Not yet verified | |
| Voice ID | To inspect | Microphone; local biometric-like voiceprint handling | Not yet verified | |
| Speech-to-text | To inspect | Microphone / recognizer availability | Not yet verified | |
| Text-to-speech | To inspect | TTS engine availability | Not yet verified | |
| LiteRT-LM inference | To inspect | Model/runtime/device acceleration compatibility | Not yet verified | |
| Quick commands / multi-command parsing | To inspect | Per-tool permissions | Not yet verified | |
| Calls / dialler | To inspect | Dialler hand-off or call permissions | Not yet verified | |
| SMS / messaging | To inspect | SMS role/permissions and app hand-offs | Not yet verified | |
| WhatsApp hand-off | To inspect | Installed app and supported intents | Not yet verified | |
| Notification read/reply | To inspect | Notification listener access; app reply actions vary | Not yet verified | |
| Volume / media | To inspect | Audio APIs and media-session access | Not yet verified | |
| Wi-Fi / Bluetooth / airplane mode | To inspect | Android-version restrictions; often settings-panel hand-off | Not yet verified | |
| Flashlight / brightness / DND | To inspect | Camera/notification policy permissions and API restrictions | Not yet verified | |
| Apps / app launch | To inspect | Package visibility and intents | Not yet verified | |
| Accessibility screen read/tap/scroll | To inspect | User-enabled accessibility service; secure-window limits | Not yet verified | |
| Screenshot / screen capture | To inspect | MediaProjection consent and Android restrictions | Not yet verified | |
| Maps / navigation | To inspect | Maps app and location permissions as needed | Not yet verified | |
| Web search / browser | To inspect | Network and provider availability | Not yet verified | |
| Calendar / reminders / alarms / timers | To inspect | Calendar/notification/exact-alarm constraints | Not yet verified | |
| Weather / location | To inspect | Network and location permissions as needed | Not yet verified | |
| Camera / selfie | To inspect | Camera permission and foreground behavior | Not yet verified | |
| Memory / notes / personal index | To inspect | Local data security, deletion and migrations | Not yet verified | |
| Home Assistant | To inspect | User-configured endpoint, TLS and credentials | Not yet verified | |

## Status definitions

- **Verified:** source path inspected and successful test evidence recorded on the target device.
- **Partial:** implementation exists but behavior, edge cases or target-device compatibility is incomplete.
- **Blocked:** implementation depends on Android/OEM restrictions, missing credentials, hardware or external service.
- **Missing:** no implementation found after source search.
- **Not yet verified:** not audited yet.

Record the exact Android version, device, app version, permissions, test steps and observed result for every verified capability.
