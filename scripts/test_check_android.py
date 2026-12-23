"""Unit tests of scripts/check-android.py, with Pillow: python3 scripts/test_check_android.py"""
import contextlib
import importlib.util
from io import BytesIO, StringIO
import json
from pathlib import Path
import unittest
from unittest import mock

from PIL import Image, ImageDraw

SCRIPTS = Path(__file__).resolve().parent
SPEC = importlib.util.spec_from_file_location("check_android", SCRIPTS / "check-android.py")
ANDROID = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(ANDROID)

BLUE = (0, 0, 255)
GREEN = (0, 255, 0)
SKY = {"name": "sky", "x": 0.0, "y": 0.0, "width": 1.0, "height": 0.5, "color": "#0000F0", "tolerance": 15,
       "coverage": 0.9, "most": 1.0}
GROUND = {"name": "ground", "x": 0.0, "y": 0.5, "width": 1.0, "height": 0.5, "color": "#00FF00", "tolerance": 0,
          "coverage": 0.4, "most": 0.6}
CHECK = {"name": "field", "description": "A sky over a ground.", "aspect": {"width": 2, "height": 1},
         "regions": [SKY, GROUND]}
APPLICATION = "com.example.game"


def field(ground):
    """Draw the sky and a ground of a width, between the black bars of a square screen."""
    image = Image.new("RGB", (20, 20))
    draw = ImageDraw.Draw(image)
    draw.rectangle((0, 5, 19, 9), BLUE)
    draw.rectangle((0, 10, ground - 1, 14), GREEN)
    return image


class CheckAndroidTest(unittest.TestCase):
    """The regions of a capture, and the wait for the first scene."""

    def test_coverage(self):
        """The share of the pixels within the tolerance on every channel."""
        self.assertAlmostEqual(0.25, ANDROID.coverage(field(20), GREEN, 0))
        self.assertEqual(0, ANDROID.coverage(field(20), (0, 250, 0), 4))
        self.assertAlmostEqual(0.25, ANDROID.coverage(field(20), (0, 250, 0), 5))

    def test_frame(self):
        """The frame is centered in the screen, the whole screen without aspect."""
        self.assertEqual((0, 5, 20, 15), ANDROID.frame_of((20, 20), CHECK["aspect"]))
        self.assertEqual((10, 0, 30, 10), ANDROID.frame_of((40, 10), CHECK["aspect"]))
        self.assertEqual((0, 0, 40, 10), ANDROID.frame_of((40, 10), None))

    def test_regions(self):
        """Each region is read in its place of the frame, with its color."""
        shares = ANDROID.shares_of(field(10), CHECK)
        self.assertEqual([("sky", 1.0), ("ground", 0.5)], [(region["name"], share) for region, share in shares])
        self.assertTrue(ANDROID.passes(shares))

    def test_one_failed_region_fails(self):
        """Too many or too few pixels in one region is enough to fail."""
        self.assertFalse(ANDROID.passes(ANDROID.shares_of(field(20), CHECK)))
        self.assertFalse(ANDROID.passes(ANDROID.shares_of(field(1), CHECK)))
        self.assertFalse(ANDROID.passes(ANDROID.shares_of(field(10).rotate(180), CHECK)))

    def test_no_region(self):
        """A check without region is refused: any capture would pass it."""
        with self.assertRaisesRegex(ValueError, "no region"):
            ANDROID.shares_of(field(10), {**CHECK, "regions": []})

    def test_check_of_the_game(self):
        """The check of the game can be read, and a frame of a color none of its regions has fails it."""
        check = json.loads((SCRIPTS.parent / ANDROID.CHECK).read_text(encoding="utf-8"))
        self.assertFalse(ANDROID.passes(ANDROID.shares_of(Image.new("RGB", (64, 36), (255, 0, 255)), check)))

    def run_check(self, focus, image):
        """Check the first scene on a device with a focused window and a capture; return the output."""
        capture = BytesIO()
        image.save(capture, "PNG")

        def adb(*args):
            return capture.getvalue() if args[0] == "exec-out" else f"a\n  mCurrentFocus=Window{{{focus}}}\nb".encode()

        output = StringIO()
        with mock.patch.object(ANDROID, "adb", adb), mock.patch.object(ANDROID.time, "sleep"), \
                contextlib.redirect_stdout(output):
            ANDROID.check_frame(APPLICATION, CHECK)
        return output.getvalue()

    def test_first_scene(self):
        """The focused game with the regions of the check passes, with the coverage of each."""
        output = self.run_check(f"1 u0 {APPLICATION}/.GameActivity", field(10))
        self.assertIn("sky 1.000, ground 0.500", output)

    def test_wrong_scene(self):
        """A wrong frame fails with the coverage of each region."""
        with self.assertRaisesRegex(RuntimeError, "field failed.*ground 1.000"):
            self.run_check(f"1 u0 {APPLICATION}/.GameActivity", field(20))

    def test_not_focused(self):
        """The right picture behind another window fails: it is not looked at."""
        with self.assertRaisesRegex(RuntimeError, "Coverage none"):
            self.run_check("1 u0 com.android.launcher/.Home", field(10))


if __name__ == "__main__":
    unittest.main()
