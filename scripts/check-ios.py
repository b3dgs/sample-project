"""Run the game in an iOS simulator, on macOS with Xcode, and check its first scene at launch and after a return.

Usage: python3 scripts/check-ios.py [--save <folder>]

The application is written by "./ios/gradlew -p ios iosSimulatorApp", in ios/build/ios/<architecture>/. The script
boots the first iPhone of the newest iOS installed, starts the game, compares the screen with the first scene check
(game/src/test/resources/first-scene-check.json, read as scripts/check-android.py does), opens another application, whose
screen must fail the check, comes back to the game, which must be the same process, then compares the screen again. --save keeps the pictures and
the log of the game.
The simulator gives the picture of a phone held upright: the frame of a game played on its side is turned back.
Needs Pillow. Exit code: 0 when the check passed, 1 when it failed, 2 without application.
"""
import argparse
import importlib.util
import json
import os
from pathlib import Path
import plistlib
import re
import subprocess
import sys
import tempfile
import time

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
SPEC = importlib.util.spec_from_file_location("check_android", ROOT / "scripts" / "check-android.py")
SCENE = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(SCENE)

APPLICATIONS = ROOT / "ios" / "build" / "ios"
OTHER_APPLICATION = "com.apple.Preferences"
# A simulator starts slowly on a hosted Mac, and the first launch of an application is the longest.
TRIES = 60
# The share of the screen that the camera housing of the phone and the home indicator cover, wherever they are.
COVERED = 0.015


def simctl(*args):
    """Run a command of the simulator and return its output."""
    return subprocess.run(["xcrun", "simctl", *args], check=True, stdout=subprocess.PIPE, timeout=600).stdout


def newest_iphone(listed):
    """Return the identifier of the first iPhone of the newest iOS in the devices simctl lists."""
    runtimes = {name: [device for device in devices if "iPhone" in device["name"]]
                for name, devices in listed["devices"].items() if ".iOS-" in name}
    runtimes = {name: devices for name, devices in runtimes.items() if devices}
    if not runtimes:
        raise RuntimeError("No iPhone simulator is installed")
    newest = max(runtimes, key=lambda name: [int(part) for part in re.findall(r"\d+", name)])
    return runtimes[newest][0]["udid"]


def upright(image, orientations):
    """Return the picture as the player sees it: turned on its side for a game that is only played so."""
    if image.height > image.width and all("Landscape" in name for name in orientations):
        return image.transpose(Image.Transpose.ROTATE_90)
    return image


def passes(shares):
    """Tell whether each region passes, what the phone covers left aside: all of it may be over one region."""
    return SCENE.passes([({**region, "coverage": region["coverage"] - COVERED / (region["width"] * region["height"])},
                          share) for region, share in shares])


def launch(device, bundle):
    """Start an application, or bring it to the front, and return its process."""
    return int(simctl("launch", device, bundle).decode("utf-8").rsplit(":", 1)[1])


def capture(device, info, check, picture):
    """Save the screen and return its size as the player sees it, with the share of each region of the check."""
    simctl("io", device, "screenshot", "--mask=ignored", str(picture))
    with Image.open(picture) as image:
        frame = upright(image.convert("RGB"), info.get("UISupportedInterfaceOrientations", ()))
    return frame.size, SCENE.shares_of(frame, check)


def check_screen(device, process, info, check, picture):
    """Wait until the screen passes the first scene check, the process running all along."""
    text = "none"
    for _ in range(TRIES):
        time.sleep(1)
        try:
            os.kill(process, 0)
        except ProcessLookupError:
            raise RuntimeError(f"The game ended, last coverage {text}") from None
        size, shares = capture(device, info, check, picture)
        text = ", ".join(f"{region['name']} {share:.4f}" for region, share in shares)
        if passes(shares):
            print(f"First scene {check['name']}", size, f"coverage {text}", flush=True)
            return
    raise RuntimeError(f"First scene check {check['name']} failed: {check['description']} Coverage {text}")


def check_game(application, folder):
    """Check the first scene of an application at launch and after a return."""
    check = json.loads((ROOT / SCENE.CHECK).read_text(encoding="utf-8"))
    info = plistlib.loads((application / "Info.plist").read_bytes())
    device = newest_iphone(json.loads(simctl("list", "devices", "available", "--json")))
    subprocess.run(["xcrun", "simctl", "boot", device], check=False, stderr=subprocess.DEVNULL)
    simctl("bootstatus", device, "-b")
    try:
        simctl("install", device, str(application))
        process = launch(device, info["CFBundleIdentifier"])
        check_screen(device, process, info, check, folder / "launch.png")
        launch(device, OTHER_APPLICATION)
        time.sleep(5)
        if passes(capture(device, info, check, folder / "other.png")[1]):
            raise RuntimeError("Another application passes the first scene check: the screen proves nothing")
        if launch(device, info["CFBundleIdentifier"]) != process:
            raise RuntimeError("The game did not go on after another application")
        # The change of application is animated.
        time.sleep(5)
        check_screen(device, process, info, check, folder / "return.png")
    finally:
        log = simctl("spawn", device, "log", "show", "--last", "10m", "--style", "compact", "--predicate",
                     f'process == "{info["CFBundleExecutable"]}"')
        (folder / "game.log").write_bytes(log)
        simctl("shutdown", device)


def main(arguments):
    """Check the application built for the simulator; return the exit code."""
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--save", help="folder of the pictures and of the log")
    options = parser.parse_args(arguments)
    application = next(iter(sorted(APPLICATIONS.glob("[ax]*-simulator/*.app"))), None)
    if application is None:
        print(f"No application in {APPLICATIONS}: ./ios/gradlew -p ios iosSimulatorApp")
        return 2
    with tempfile.TemporaryDirectory() as temporary:
        folder = Path(options.save or temporary)
        folder.mkdir(parents=True, exist_ok=True)
        try:
            check_game(application, folder)
        except RuntimeError as failure:
            print(f"FAILED: {failure}")
            return 1
    print("OK")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
