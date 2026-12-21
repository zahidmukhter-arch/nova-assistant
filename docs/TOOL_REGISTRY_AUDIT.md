# NOVA AI — Tool Registry Source Audit

Audit date: 2026-12-21  
Branch: `nova-adaptive-foundation`  
Status: **64 unique tool declarations verified in source; no device execution claimed.**

## Registry composition

The registry is defined in `app/src/main/java/app/nova/assistant/tools/Tool.kt`:

```kotlin
ClockTools.tools + CommTools.tools + NotificationTools.tools + DeviceTools.tools +
AppTools.tools + ScreenTools.tools + InfoTools.tools + MemoryTools.tools +
HomeTools.tools + BluetoothTools.tools + SearchTools.tools + ControlTools.tools
```

The source files contain **64 `Tool` declarations, all with unique names**. The README's “about 60 tools” description is therefore a reasonable rounded claim, not an exact count.

| Source group | Count | Registered names |
|---|---:|---|
| ClockTools | 10 | `set_timer`, `cancel_timer`, `timer_status`, `set_alarm`, `dismiss_alarm`, `show_alarms`, `next_alarm`, `set_reminder`, `list_reminders`, `cancel_reminder` |
| CommTools | 8 | `call`, `call_back`, `send_text`, `send_app_message`, `read_texts`, `recent_calls`, `compose_email`, `find_contact` |
| NotificationTools | 3 | `read_notifications`, `reply_notification`, `clear_notifications` |
| DeviceTools | 9 | `flashlight`, `volume`, `media_control`, `brightness`, `do_not_disturb`, `ringer_mode`, `toggle_setting`, `open_settings`, `battery_status` |
| AppTools | 8 | `open_app`, `web_search`, `open_url`, `play_media`, `navigate`, `show_map`, `take_photo`, `copy_to_clipboard` |
| ScreenTools | 6 | `system_action`, `read_screen`, `tap`, `type_text`, `scroll`, `tap_quick_setting` |
| InfoTools | 7 | `get_time`, `get_date`, `calculate`, `weather`, `where_am_i`, `calendar_events`, `add_calendar_event` |
| MemoryTools | 5 | `remember`, `forget`, `list_memories`, `save_note`, `list_notes` |
| HomeTools | 3 | `home_control`, `home_status`, `home_assist` |
| BluetoothTools | 1 | `device_battery` |
| SearchTools + News | 2 | `search_phone`, `news` |
| ControlTools | 2 | `stop_listening`, `end_conversation` |
| **Total** | **64** | **64 unique names; no duplicate declarations found** |

## Execution path and safeguards observed

- `Agent` checks pending confirmations and awaiting answers before parsing a new request.
- Deterministic `QuickCommands` execute common supported commands before the LLM path.
- Model-generated tool calls are resolved through `ToolRegistry`; unknown or disabled tools return a failure outcome.
- `ToolRegistry.enabled()` hides disabled tools and hides Home Assistant tools when Home Assistant is not configured.
- `ToolRegistry.run()` catches security exceptions and ordinary failures, logs tool execution, and returns a user-facing failure rather than crashing the agent.
- `Args` provides lenient string, number, boolean and list parsing to tolerate common model argument-format mistakes.
- The registry itself does not prove that each tool's internal permission checks, Android API behavior, confirmation policy or external service interaction is correct. Those need per-tool tests.
- `scripts/verify_tool_registry.py` now provides a source-integrity check in CI for the exact 64 names, duplicates and registry group wiring. It is not a behavior test.
- The repository currently contains no `src/test` or `src/androidTest` test files. The Gradle unit-test task passed in CI, but there are no authored behavioral unit/instrumentation tests yet; do not interpret that task's green status as broad feature coverage.

## Important implementation caveats to verify

1. **Android/OEM restrictions:** Wi-Fi, Bluetooth, mobile data, airplane mode, hotspot, location, NFC and other system toggles are restricted on modern Android. Some code paths intentionally open Settings panels or Quick Settings rather than directly changing state. User-facing replies must distinguish “opened settings” from “changed setting.”
2. **Sensitive actions:** calls, SMS/app messages, notification replies, calendar writes, Home Assistant locks/doors and screen automation require explicit intent, correct target resolution and confirmation where appropriate. Test ambiguous contacts and cancellation paths.
3. **Permission timing:** contacts, call log, SMS, calendar, location, microphone, notification access and accessibility access must be requested only when the corresponding feature is used. Test denial, one-time grant, revocation and “don't ask again.”
4. **External data:** web/news/weather and Home Assistant depend on network/service availability. Validate timeouts, malformed responses, offline behavior and source attribution.
5. **Privacy:** screen contents, notifications, texts, call history, calendar events and saved memory can be sensitive. Verify local retention, user-visible access controls, deletion and logs.
6. **Model/tool mismatch:** descriptions and parameter signatures are prompts, not a strict schema validator. Test missing, extra, malformed and contradictory arguments; reject unsafe ambiguity rather than guessing.

## Verification still required

- Unit tests for unique registry names, non-empty descriptions/categories and stable tool lookup aliases.
- Tool-level tests for valid, invalid, missing and adversarial arguments.
- Confirmation tests for outbound communications and sensitive smart-home actions.
- Permission grant/denial/revocation tests.
- Android 12 / Xiaomi MIUI device tests, including background execution and OEM settings panels.
- End-to-end voice and LLM tool-call tests with the actual model and a repeatable test script.

**Do not mark a tool “working” solely because its declaration exists.** This audit establishes registry membership and source locations, not successful device behavior.
