import argparse
import re
import subprocess
import time
import xml.etree.ElementTree as ET


class Adb:
    def __init__(self, executable, serial):
        self.executable = executable
        self.serial = serial

    def __call__(self, *args, check=True):
        result = subprocess.run(
            [self.executable, "-s", self.serial, *args],
            capture_output=True,
            text=True,
            timeout=30,
        )
        if check and result.returncode != 0:
            raise RuntimeError(result.stdout + result.stderr)
        return result.stdout

    def click_text(self, text, scroll=False):
        for attempt in range(5 if scroll else 1):
            self("shell", "uiautomator", "dump", "/sdcard/still-grove-test.xml")
            xml = self("exec-out", "cat", "/sdcard/still-grove-test.xml")
            root = ET.fromstring(xml[xml.index("<hierarchy"):xml.rindex("</hierarchy>") + len("</hierarchy>")])
            for node in root.iter("node"):
                if node.attrib.get("text") == text:
                    bounds = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.attrib["bounds"])
                    x1, y1, x2, y2 = map(int, bounds.groups())
                    self("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
                    time.sleep(0.8)
                    return
            if scroll:
                self("shell", "input", "swipe", "360", "1250", "360", "450", "350")
                time.sleep(0.5)
        raise AssertionError(f"Could not find {text!r}")

    def resumed_activity(self):
        output = self("shell", "dumpsys", "activity", "activities")
        match = re.search(r"mResumedActivity: ActivityRecord\{[^ ]+ [^ ]+ ([^ ]+) ", output)
        return match.group(1) if match else ""


def main():
    parser = argparse.ArgumentParser(description="Verify real A21s app blocking without instrumentation")
    parser.add_argument("--adb", default="E:/Android/Sdk/platform-tools/adb.exe")
    parser.add_argument("--serial", default="emulator-5554")
    parser.add_argument("--package", default="app.stillgrove.focus")
    args = parser.parse_args()
    adb = Adb(args.adb, args.serial)
    component = f"{args.package}/{args.package}.blocking.FocusAccessibilityService"

    adb("shell", "pm", "clear", args.package)
    adb("shell", "am", "start", "-n", f"{args.package}/.MainActivity")
    adb("shell", "settings", "delete", "secure", "enabled_accessibility_services")
    adb("shell", "settings", "put", "secure", "accessibility_enabled", "0")
    time.sleep(0.5)
    adb("shell", "settings", "put", "secure", "enabled_accessibility_services", component)
    adb("shell", "settings", "put", "secure", "accessibility_enabled", "1")
    time.sleep(1.5)

    adb.click_text("Start growing", scroll=True)
    adb.click_text("Plant for 25 minutes", scroll=True)
    time.sleep(1)
    adb("shell", "monkey", "-p", "com.android.messaging", "-c", "android.intent.category.LAUNCHER", "1")
    time.sleep(2)
    resumed = adb.resumed_activity()
    if "app.stillgrove.focus/.blocking.BlockedActivity" not in resumed:
        raise AssertionError(f"Messaging was not blocked; resumed activity is {resumed}")
    adb.click_text("Return to my tree")
    resumed = adb.resumed_activity()
    if f"{args.package}/.MainActivity" not in resumed:
        raise AssertionError(f"Could not return to focus; resumed activity is {resumed}")
    print("PASS: Messaging was blocked and Return to my tree restored the active session")


if __name__ == "__main__":
    main()
