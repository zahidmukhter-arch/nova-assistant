# NOVA AI — Device Compatibility Register

## Target device

- Device: Xiaomi Mi 10T
- Android: 12 (API 31)
- Architecture: ARM64
- RAM: 8 GB
- App namespace: `app.nova.assistant`

## Source-confirmed configuration

| Item | Current source setting | Implication |
|---|---|---|
| Minimum SDK | 26 | Android 8.0+ is declared as the minimum. |
| Target SDK | 35 | Runtime permission and background-service behavior must be validated against modern Android rules. |
| Compile SDK | 36 | Build requires Android 36 platform package. |
| Native ABI filter | arm64-v8a by default | Target phone architecture is included by default. |
| Java/Kotlin target | 17 | CI must use JDK 17. |
| Microphone listener | Foreground service type `microphone` | Android 12 background-start and microphone foreground-service restrictions require explicit testing. |
| Accessibility | Declared service | User must enable it in Android Settings; secure windows and protected content remain inaccessible. |
| Dynamic colors | Android 12+ | Material You colors are used on API 31+, but this does not prove adaptive layout behavior. |
| LLM process | Separate `:llm` process | Model process death/rebind/reload must be tested independently from listener and UI. |

## Test matrix

| Test | Android 12 / Mi 10T status | Evidence required |
|---|---|---|
| Install, upgrade and launch | Not tested | APK install output and first-launch log |
| Microphone runtime permission | Not tested | Allow, deny, revoke and re-grant |
| Foreground listener start/stop | Not tested | Notification, service lifecycle and repeated start/stop |
| Wake word with screen on/off | Not tested | False wake and true wake test recordings/logs |
| Reboot auto-start | Not tested | Reboot result and notification state |
| Battery saver / OEM restrictions | Not tested | Long-running observation and recovery |
| Offline STT and TTS | Not tested | Airplane-mode end-to-end test |
| LiteRT-LM cold/warm load | Not tested | Model, load duration, first-token latency |
| LLM process killed/restarted | Not tested | Recovery without killing main assistant |
| Peak memory / thermal throttling | Not tested | Repeated generation benchmark |
| Accessibility actions | Not tested | Explicit opt-in and supported target app |
| Notification read/reply | Not tested | Notification listener and reply-action test |
| Home Assistant | Not tested | TLS/auth/entity read and safe service call |
| Font scaling / rotation / insets | Not tested | Screenshots and interaction review |

## Known platform constraints to account for

- Android 12 restricts starting foreground services from the background in many circumstances; microphone foreground services also have while-in-use permission constraints.
- Exact alarms, notification posting, Bluetooth scanning/connection, package visibility and settings toggles have API-specific restrictions and may require user hand-off to Settings.
- Accessibility services must be user-enabled and must not be represented as unrestricted access to every app or secure screen.
- OEM battery management can terminate long-running services even when the app uses a foreground service; recovery must be observable and user-configurable.

## Verification policy

This register intentionally begins with **Not tested**. Change a status only after testing the exact build on the target device and recording app version, Android API, permission state, steps, result and relevant logs.
