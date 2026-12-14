#!/usr/bin/env python3
"""Petal appearance helper for an already authorised Android device. Python 3.9+."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile

SWITCH = {"off": "0", "on": "1"}
FIELDS = {
    "battery": ("system", "status_bar_show_battery_percent", SWITCH),
    "seconds": ("secure", "clock_seconds", SWITCH),
    "speed": ("global", "animator_duration_scale", {"0.5": "0.5", "1": "1", "1.5": "1.5"}),
}


def check(field, value):
    if isinstance(value, str):
        if value == "null" or value in ("0", "1"):
            return value
        if field == "speed" and re.fullmatch(r"(?:[0-9]|10)(?:\.[0-9]{1,6})?", value) and float(value) <= 10:
            return value
    raise ValueError(f"Unrecognised {field} setting. No write attempted for this value.")


def equal(field, x, y):
    return x == y or (field == "speed" and "null" not in (x, y) and float(x) == float(y))


def adb(*args):
    result = subprocess.run(["adb", *args], check=True, text=True, capture_output=True, timeout=12)
    return result.stdout.strip()


class Device:
    def __init__(self):
        # Pin even an implicit single-device connection to a single target for the whole run.
        self.serial = adb("get-serialno")
        if not self.serial or self.serial == "unknown":
            raise ValueError("Connect one authorised device.")
        if self.shell("am", "get-current-user") != "0":
            raise ValueError("Only the Android owner profile is supported.")
        self.tag = hashlib.sha256(self.serial.encode()).hexdigest()

    def shell(self, *args):
        return adb("-s", self.serial, "shell", *args)

    def read(self, field):
        area, name, _ = FIELDS[field]
        return check(field, self.shell("settings", "--user", "0", "get", area, name))

    def write(self, field, value):
        area, name, _ = FIELDS[field]
        check(field, value)
        if value == "null":
            self.shell("settings", "--user", "0", "delete", area, name)
        else:
            self.shell("settings", "--user", "0", "put", area, name, value)
        if not equal(field, self.read(field), value):
            raise ValueError(f"{field} was not confirmed by Android. Keep the backup for restore.")


def save(path, records):
    path.parent.mkdir(mode=0o700, parents=True, exist_ok=True)
    with tempfile.NamedTemporaryFile(mode="w", dir=path.parent, delete=False) as out:
        json.dump(records, out)
        out.flush()
        os.fsync(out.fileno())
    os.replace(out.name, path)


def operate(device, directory, action, updates):
    if action == "status":
        for field in FIELDS:
            print(f"{field} = {device.read(field)}")
        return
    if action not in ("apply", "restore"):
        raise ValueError("Unknown action")
    path = directory / (device.tag + ".json")
    records = json.loads(path.read_text()) if path.is_file() else {}
    if not isinstance(records, dict) or not set(records).issubset(FIELDS):
        raise ValueError("Unexpected backup format.")
    for field, values in records.items():
        if not isinstance(values, list) or len(values) != 3:
            raise ValueError("Invalid backup entry.")
        for value in values:
            check(field, value)
    if action == "restore" and not records:
        print("No ADB backup for this connection. Use the original connection and computer.")
        return
    skipped = []
    for field, (_, _, options) in FIELDS.items():
        if field not in (records if action == "restore" else updates):
            continue
        current = device.read(field)
        original, last, previous = records.get(field, [current] * 3)
        if not any(equal(field, current, v) for v in (original, last, previous)):
            skipped.append(field)
            continue
        target = original if action == "restore" else options[updates[field]]
        if not equal(field, current, target):
            records[field] = [original, target, current]
            save(path, records)
            device.write(field, target)
        if equal(field, target, original):
            records.pop(field, None)
        else:
            records[field] = [original, target, target]
        save(path, records)
        print(f"{field} = {target} (verified)")
    if not records and path.is_file():
        path.unlink()
    if skipped:
        raise ValueError("Changed outside Petal. Skipped " + ", ".join(skipped))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    commands = parser.add_subparsers(dest="action", required=True)
    commands.add_parser("status")
    commands.add_parser("restore")
    apply = commands.add_parser("apply")
    for field, (_, _, choices) in FIELDS.items():
        apply.add_argument("--" + field, choices=choices)
    args = vars(parser.parse_args())
    action = args.pop("action")
    updates = {k: v for k, v in args.items() if v is not None}
    if action == "apply" and not updates:
        parser.error("Specify --battery, --seconds or --speed.")
    try:
        operate(Device(), Path.home() / ".petal-appearance", action, updates)
    except (OSError, subprocess.SubprocessError):
        parser.exit(1, "Check ADB, device authorisation and local backup access. Keep your backup.\n")
    except ValueError as error:
        parser.exit(1, f"{error}\n")


if __name__ == "__main__":
    main()
