"""Install the debug game on a dedicated emulator and check the first scene on launch and resume.

The first scene check is game/src/test/resources/first-scene-check.json, the one the desktop screen test reads.
The frame is the whole screen, or the largest centered rectangle of its "aspect" when the check gives one. In each of
its "regions" (fractions of the frame, from the top left), the share of the pixels within "tolerance" of "color" (per
channel) must be between "coverage" and "most".
"""
from io import BytesIO
from pathlib import Path
import json
import math
import re
import subprocess
import time

from PIL import Image

CHECK = Path("game/src/test/resources/first-scene-check.json")
BUILD = Path("android/build.gradle.kts")


def adb(*args):
    return subprocess.check_output(["adb", *args], timeout=240)


def coverage(image, color, tolerance):
    """Return the share of the pixels of an RGB image within the tolerance of the color on each channel."""
    bands = [band.point(lambda value, c=c: 255 if abs(value - c) <= tolerance else 0)
             for band, c in zip(image.split(), color)]
    matching = bands[0]
    for band in bands[1:]:
        matching = Image.composite(band, matching, matching)
    return matching.histogram()[255] / (image.width * image.height)


def frame_of(size, aspect):
    """Return the bounds (left, top, right, bottom) of the largest centered rectangle of the aspect in a size.

    Without aspect, the bounds are the whole size."""
    if aspect is None:
        return 0, 0, size[0], size[1]
    width = min(size[0], round(size[1] * aspect["width"] / aspect["height"]))
    height = min(size[1], round(size[0] * aspect["height"] / aspect["width"]))
    left, top = (size[0] - width) // 2, (size[1] - height) // 2
    return left, top, left + width, top + height


def shares_of(image, check):
    """Return the regions of the check, one at least, with the share of their pixels close to their color."""
    if not check["regions"]:
        raise ValueError(f"First scene check {check['name']} has no region")
    frame = image.crop(frame_of(image.size, check.get("aspect")))
    shares = []
    for region in check["regions"]:
        area = frame.crop((math.ceil(region["x"] * frame.width), math.ceil(region["y"] * frame.height),
                           math.floor((region["x"] + region["width"]) * frame.width),
                           math.floor((region["y"] + region["height"]) * frame.height)))
        color = tuple(int(region["color"][i:i + 2], 16) for i in (1, 3, 5))
        shares.append((region, coverage(area, color, region["tolerance"])))
    return shares


def passes(shares):
    """Tell whether the share of each region is between its least and largest coverage."""
    return all(region["coverage"] <= share <= region["most"] for region, share in shares)


def check_frame(application, check):
    text = "none"
    for _ in range(30):
        time.sleep(1)
        if f"{application}/".encode() not in adb("shell", "dumpsys", "window", "windows").split(
                b"mCurrentFocus=")[-1].splitlines()[0]:
            continue
        image = Image.open(BytesIO(adb("exec-out", "screencap", "-p"))).convert("RGB")
        shares = shares_of(image, check)
        text = ", ".join(f"{region['name']} {share:.3f}" for region, share in shares)
        if passes(shares):
            print(f"First scene {check['name']}", image.size, f"coverage {text}")
            return
    raise RuntimeError(f"First scene check {check['name']} failed: {check['description']} Coverage {text}")


def main():
    check = json.loads(CHECK.read_text(encoding="utf-8"))
    application = re.search(r'applicationId = "([^"]+)"', BUILD.read_text(encoding="utf-8"))[1]
    apk, = Path("android/build/outputs/apk/debug").glob("*.apk")
    adb("install", "-r", str(apk))
    adb("shell", "input", "keyevent", "KEYCODE_WAKEUP")
    adb("shell", "wm", "dismiss-keyguard")
    # A new device shows a system hint over the first immersive window, which would take the focus.
    adb("shell", "settings", "put", "secure", "immersive_mode_confirmations", "confirmed")
    for _ in range(2):
        adb("shell", "am", "start", "-W", "-n", f"{application}/.android.GameActivity")
        check_frame(application, check)
        adb("shell", "input", "keyevent", "KEYCODE_HOME")
        time.sleep(2)


if __name__ == "__main__":
    main()
