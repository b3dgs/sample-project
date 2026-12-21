"""Unit tests of scripts/check-apk.py: python3 -I scripts/test_check_apk.py"""
import contextlib
import importlib.util
import io
from pathlib import Path
import tempfile
import unittest
import zipfile

SPEC = importlib.util.spec_from_file_location("check_apk", Path(__file__).resolve().parent / "check-apk.py")
APK = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(APK)


class CheckApkTest(unittest.TestCase):
    """A package with and without development files."""

    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.package = Path(self.temp.name) / "game.apk"

    def tearDown(self):
        self.temp.cleanup()

    def pack(self, names):
        with zipfile.ZipFile(self.package, "w") as zipped:
            for name in names:
                zipped.writestr(name, b"{}")

    def run_main(self):
        with contextlib.redirect_stdout(io.StringIO()):
            return APK.main([str(self.package)])

    def test_clean(self):
        """A package of the game, with its data, passes."""
        self.pack(["classes.dex", "com/example/game/strings/en.json", "res/mipmap-mdpi/icon.png"])
        self.assertEqual(([], 0), (APK.check_package(self.package)[1], self.run_main()))

    def test_development_files(self):
        """A provenance file or a playtest fails, at any depth."""
        self.pack(["com/example/game/strings/provenance.json", "com/example/game/playtests/first/one.json", "en.json"])
        entries, problems = APK.check_package(self.package)
        self.assertEqual((3, 2), (len(entries), len(problems)))
        self.assertEqual(1, self.run_main())

    def test_no_package(self):
        """Without a package the check fails instead of passing for nothing."""
        with contextlib.redirect_stdout(io.StringIO()):
            self.assertEqual(2, APK.main([]))


if __name__ == "__main__":
    unittest.main()
