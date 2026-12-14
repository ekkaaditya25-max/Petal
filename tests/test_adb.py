"""Run with python3 tests/test_adb.py. No phone, server, permission or network required."""
from pathlib import Path
import json
import runpy
import tempfile
import unittest
from unittest.mock import patch

api = runpy.run_path(str(Path(__file__).parents[1] / "tools/petal-adb.py"))
Device, operate = api["Device"], api["operate"]


class Fake(Device):
    def __init__(self):
        self.tag = "test"
        self.values = {"status_bar_show_battery_percent": "null", "clock_seconds": "0",
                       "animator_duration_scale": "1.0"}
        self.calls = []
        self.block = False

    def shell(self, *args):
        self.calls.append(args)
        if args[:3] != ("settings", "--user", "0"):
            raise AssertionError(args)
        verb, area, key, *tail = args[3:]
        if verb == "get":
            return self.values[key]
        if self.block:
            return ""
        if verb == "delete":
            self.values[key] = "null"
        elif verb == "put":
            self.values[key], = tail
        else:
            raise AssertionError(args)
        return ""


class Tests(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.path = Path(directory.name)
        self.device = Fake()
        self.backup = self.path / "test.json"

    def apply(self, **fields):
        operate(self.device, self.path, "apply", fields)

    def restore(self):
        operate(self.device, self.path, "restore", {})

    def test_status_read_only(self):
        operate(self.device, self.path, "status", {})
        self.assertTrue(all(a[3] == "get" for a in self.device.calls))
        self.assertFalse(self.backup.exists())

    def test_reset_to_absent_and_prior_values(self):
        before = self.device.values.copy()
        self.apply(battery="on", seconds="on", speed="0.5")
        self.apply(speed="1.5")
        self.assertTrue(self.backup.is_file())
        self.restore()
        self.assertEqual(before, self.device.values)
        self.assertFalse(self.backup.exists())

    def test_outside_edit_preserved(self):
        self.apply(speed="0.5")
        self.device.values["animator_duration_scale"] = "2"
        with self.assertRaisesRegex(ValueError, "Skipped"):
            self.restore()
        self.assertEqual("2", self.device.read("speed"))
        self.assertTrue(self.backup.exists())

    def test_unconfirmed_write_retains_backup(self):
        self.device.block = True
        with self.assertRaisesRegex(ValueError, "not confirmed"):
            self.apply(seconds="on")
        self.assertTrue(self.backup.is_file())
        self.restore()
        self.assertFalse(self.backup.exists())

    def test_backup_validation(self):
        for field, data in (("speed", "not numeric"), ("bad key", "0"), ("battery", "2")):
            self.backup.write_text(json.dumps({field: [data, "0", "1"]}))
            with self.assertRaises(ValueError):
                self.restore()
        self.assertFalse(self.device.calls)

    def test_primary_profile_and_device_binding(self):
        with patch.dict(Device.__init__.__globals__, {"adb": lambda *args: "other" if args[0] == "get-serialno" else "10"}):
            with self.assertRaises(ValueError):
                Device()
        self.apply(seconds="on")
        self.device.tag = "other"
        self.restore()
        self.assertEqual(self.device.read("seconds"), "1")


if __name__ == "__main__":
    unittest.main()
