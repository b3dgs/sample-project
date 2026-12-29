"""Unit tests of scripts/check-web.py, with Pillow: python3 scripts/test_check_web.py"""
import base64
import importlib.util
from io import BytesIO
from pathlib import Path
import tempfile
import unittest
import zipfile

from PIL import Image

SPEC = importlib.util.spec_from_file_location("check_web", Path(__file__).with_name("check-web.py"))
check_web = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(check_web)


CHECK = {"name": "sky", "description": "A blue sky.",
         "regions": [{"name": "display", "x": 0.0, "y": 0.0, "width": 1.0, "height": 1.0, "color": "#0000FF",
                      "tolerance": 0, "coverage": 1.0, "most": 1.0}]}


def picture(color):
    """Return a picture of one color as a page sends it."""
    output = BytesIO()
    Image.new("RGB", (16, 9), color).save(output, "PNG")
    return base64.b64encode(output.getvalue()).decode("ascii")


def result(**changes):
    """Return the result of a page that shows the first scene, with changes."""
    return {"started": True, "seconds": 1.0, "frames": 200, "errors": [], "picture": picture("blue"), **changes}


class CheckWebTest(unittest.TestCase):
    """The verdict on a page and on its files."""

    def test_page_that_plays(self):
        self.assertEqual([], check_web.judge(result(), CHECK))

    def test_page_that_fails(self):
        self.assertEqual(1, len(check_web.judge(None, CHECK)))
        self.assertEqual(["the game did not start"], check_web.judge(result(started=False, frames=0), CHECK))
        self.assertEqual(["the game drew no frame"], check_web.judge(result(frames=0), CHECK))
        self.assertEqual(["an error: lost"], check_web.judge(result(errors=["lost"]), CHECK))

    def test_wrong_scene(self):
        problems = check_web.judge(result(picture=picture("red")), CHECK)
        self.assertEqual(["first scene check sky failed: A blue sky. Coverage display 0.000"], problems)

    def test_development_files(self):
        with tempfile.TemporaryDirectory() as folder:
            page = Path(folder)
            (page / "assets" / "playtests").mkdir(parents=True)
            (page / "assets" / "sea.png").write_text("")
            self.assertEqual([], check_web.development_files(page))
            (page / "assets" / "playtests" / "walk.json").write_text("")
            with zipfile.ZipFile(page / "assets" / "game.zip", "w") as zipped:
                zipped.writestr("ui/provenance.json", "")
                zipped.writestr("ui/menu.json", "")
            self.assertEqual(["assets/game.zip/ui/provenance.json", "assets/playtests/walk.json"],
                             check_web.development_files(page))

    def test_without_page(self):
        with tempfile.TemporaryDirectory() as folder:
            self.assertEqual(2, check_web.main(["--page", folder, "--browser", "none"]))


if __name__ == "__main__":
    unittest.main()
