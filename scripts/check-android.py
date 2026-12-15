"""Install the debug game on a dedicated emulator and check launch and resume."""
from io import BytesIO
from pathlib import Path
import subprocess
import time

from PIL import Image


def adb(*args):
    return subprocess.check_output(["adb", *args], timeout=240)


def check_frame():
    for _ in range(30):
        time.sleep(1)
        if b"com.b3dgs.sample/" not in adb("shell", "dumpsys", "window", "windows").split(
                b"mCurrentFocus=")[-1].splitlines()[0]:
            continue
        image = Image.open(BytesIO(adb("exec-out", "screencap", "-p"))).convert("RGB")
        if image.getbbox() is None:
            print("Black display", image.size)
            return
    raise RuntimeError("The game did not fill the display with black")


apk, = Path("android/build/outputs/apk/debug").glob("*.apk")
adb("install", "-r", str(apk))
adb("shell", "input", "keyevent", "KEYCODE_WAKEUP")
adb("shell", "wm", "dismiss-keyguard")
# A new device shows a system hint over the first immersive window, which would take the focus.
adb("shell", "settings", "put", "secure", "immersive_mode_confirmations", "confirmed")
for _ in range(2):
    adb("shell", "am", "start", "-W", "-n", "com.b3dgs.sample/.android.GameActivity")
    check_frame()
    adb("shell", "input", "keyevent", "KEYCODE_HOME")
    time.sleep(2)
