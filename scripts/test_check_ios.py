"""Unit tests of scripts/check-ios.py, with Pillow and without simulator: python3 scripts/test_check_ios.py"""
import contextlib
import importlib.util
from io import StringIO
from pathlib import Path
import tempfile
import unittest
from unittest import mock

from PIL import Image

SPEC = importlib.util.spec_from_file_location("check_ios", Path(__file__).with_name("check-ios.py"))
IOS = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(IOS)

LANDSCAPE = ["UIInterfaceOrientationLandscapeLeft", "UIInterfaceOrientationLandscapeRight"]
CHECK = {"name": "black", "description": "All black.",
         "regions": [{"name": "display", "x": 0.0, "y": 0.0, "width": 1.0, "height": 1.0, "color": "#000000",
                      "tolerance": 0, "coverage": 1.0, "most": 1.0}]}


def screen(marked=0):
    """Return the black screen of an upright phone with a number of white pixels."""
    image = Image.new("RGB", (100, 200))
    for index in range(marked):
        image.putpixel((index % 100, index // 100), (255, 255, 255))
    return image


class CheckIosTest(unittest.TestCase):
    """The choice of the simulator, the picture and the wait for the first scene."""

    def test_newest_iphone(self):
        """The first iPhone of the newest iOS, whatever the order; no other device."""
        prefix = "com.apple.CoreSimulator.SimRuntime."
        listed = {"devices": {prefix + "iOS-9-3": [{"name": "iPhone 6", "udid": "old"}],
                              prefix + "iOS-26-1": [{"name": "iPad", "udid": "pad"}, {"name": "iPhone 17", "udid": "new"}],
                              prefix + "iOS-26-2": [{"name": "iPad", "udid": "pad"}],
                              prefix + "watchOS-27-0": [{"name": "iPhone watch", "udid": "watch"}]}}
        self.assertEqual("new", IOS.newest_iphone(listed))
        with self.assertRaisesRegex(RuntimeError, "No iPhone"):
            IOS.newest_iphone({"devices": {}})

    def test_upright(self):
        """Only the picture of a game played on its side alone is turned."""
        self.assertEqual((200, 100), IOS.upright(screen(), LANDSCAPE).size)
        self.assertEqual((100, 200), IOS.upright(screen(), [*LANDSCAPE, "UIInterfaceOrientationPortrait"]).size)

    def run_check(self, image, alive=True):
        """Check a screen, the game running or not; return the output."""
        def simctl(*args):
            image.save(args[-1])

        output = StringIO()
        with tempfile.TemporaryDirectory() as folder, mock.patch.object(IOS, "simctl", simctl), \
                mock.patch.object(IOS.time, "sleep"), contextlib.redirect_stdout(output), \
                mock.patch.object(IOS.os, "kill", side_effect=None if alive else ProcessLookupError):
            IOS.check_screen("device", 1, {"UISupportedInterfaceOrientations": LANDSCAPE}, CHECK,
                             Path(folder, "screen.png"))
        return output.getvalue()

    def test_first_scene(self):
        """The first scene passes, the camera housing and the home indicator over it."""
        self.assertIn("coverage display 1.0000", self.run_check(screen()))
        self.assertIn("coverage display 0.9900", self.run_check(screen(200)))

    def test_wrong_scene(self):
        """Any other screen fails, with its coverage."""
        with self.assertRaisesRegex(RuntimeError, "black failed.*display 0.9800"):
            self.run_check(screen(400))

    def test_ended_game(self):
        """A game that ended fails at once, whatever the screen shows."""
        with self.assertRaisesRegex(RuntimeError, "The game ended"):
            self.run_check(screen(), alive=False)

    def test_without_application(self):
        """No application built: nothing to check."""
        with tempfile.TemporaryDirectory() as folder, mock.patch.object(IOS, "APPLICATIONS", Path(folder)), \
                contextlib.redirect_stdout(StringIO()):
            self.assertEqual(2, IOS.main([]))


if __name__ == "__main__":
    unittest.main()
