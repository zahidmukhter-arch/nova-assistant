#!/usr/bin/env python3
"""Fail CI if NOVA's declared tool inventory and ToolRegistry wiring drift."""

from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
TOOLS_DIR = ROOT / "app/src/main/java/app/nova/assistant/tools"

EXPECTED = {
    "open_app", "web_search", "open_url", "play_media", "navigate", "show_map",
    "take_photo", "copy_to_clipboard", "device_battery",
    "set_timer", "cancel_timer", "timer_status", "set_alarm", "dismiss_alarm",
    "show_alarms", "next_alarm", "set_reminder", "list_reminders", "cancel_reminder",
    "call", "call_back", "send_text", "send_app_message", "read_texts", "recent_calls",
    "compose_email", "find_contact",
    "flashlight", "volume", "media_control", "brightness", "do_not_disturb",
    "ringer_mode", "toggle_setting", "open_settings", "battery_status",
    "home_control", "home_status", "home_assist",
    "get_time", "get_date", "calculate", "weather", "where_am_i",
    "calendar_events", "add_calendar_event",
    "remember", "forget", "list_memories", "save_note", "list_notes",
    "read_notifications", "reply_notification", "clear_notifications",
    "system_action", "read_screen", "tap", "type_text", "scroll", "tap_quick_setting",
    "search_phone", "news", "stop_listening", "end_conversation",
}

DECLARATION = re.compile(r'\bTool\s*\(\s*"([^"]+)"')
found = {}
for source in sorted(TOOLS_DIR.glob("*.kt")):
    text = source.read_text(encoding="utf-8")
    for name in DECLARATION.findall(text):
        found.setdefault(name, []).append(source.name)

duplicates = {name: files for name, files in found.items() if len(files) > 1}
actual = set(found)
missing = sorted(EXPECTED - actual)
unexpected = sorted(actual - EXPECTED)

tool_source = (TOOLS_DIR / "Tool.kt").read_text(encoding="utf-8")
registry_start = tool_source.find("val all: List<Tool> by lazy")
registry_end = tool_source.find("private val byName", registry_start)
registry = tool_source[registry_start:registry_end] if registry_start >= 0 and registry_end >= 0 else ""
required_groups = (
    "ClockTools.tools", "CommTools.tools", "NotificationTools.tools",
    "DeviceTools.tools", "AppTools.tools", "ScreenTools.tools",
    "InfoTools.tools", "MemoryTools.tools", "HomeTools.tools",
    "BluetoothTools.tools", "SearchTools.tools", "ControlTools.tools",
)
missing_groups = [group for group in required_groups if group not in registry]
search_source = (TOOLS_DIR / "SearchTools.kt").read_text(encoding="utf-8")
if "News.tool" not in search_source:
    missing_groups.append("News.tool via SearchTools")

if duplicates or missing or unexpected or missing_groups or len(actual) != 64:
    print("Tool registry verification FAILED")
    print(f"Declared: {len(actual)}; expected: 64")
    if duplicates:
        print(f"Duplicate names: {duplicates}")
    if missing:
        print(f"Missing names: {missing}")
    if unexpected:
        print(f"Unexpected names: {unexpected}")
    if missing_groups:
        print(f"Registry wiring missing: {missing_groups}")
    sys.exit(1)

print("Tool registry verification PASSED")
print(f"{len(actual)} unique tool declarations; all expected names and registry groups are present.")
