"""Install the desktop package of this system, start the game it installed, then uninstall it.

Usage (after scripts/package-desktop.py --installer; under a display, xvfb-run on Linux):
    python3 -I scripts/check-installer.py --name <Name> [--seconds 10]

The game must still run after the given seconds. It changes the machine while it runs: use it on a build server or a
machine made for it. Linux needs the rights of sudo; Windows installs for the current user. On macOS the application is
copied from the disk image to a temporary folder instead of Applications, and its AWT launcher is the one started: a
hosted Mac has no OpenGL graphics card, and the OpenGL launcher cannot fall back to AWT there (AWT hangs on the first
thread).
"""
import os
from pathlib import Path
import platform
import re
import shutil
import subprocess
import sys
import tempfile
import time


def run(*command):
    """Run a command that must succeed."""
    subprocess.run([str(part) for part in command], check=True)


def deb_package(name):
    """Return the Debian package name jpackage makes from the name of the application."""
    return re.sub(r"[^a-z0-9+.-]", "", re.sub(r"\s+", "-", name.lower()))


def install(system, name, folder):
    """Install the package of a system; return the launcher of the game and the call that uninstalls it."""
    if system == "Windows":
        package = Path(f"{name}-Windows.msi").resolve()
        run("msiexec", "/i", package, "/qn", "/norestart")
        launcher = Path(os.environ["LOCALAPPDATA"]) / name / f"{name}.exe"
        return launcher, lambda: run("msiexec", "/x", package, "/qn", "/norestart")
    if system == "Linux":
        package = deb_package(name)
        # A server without desktop has no menu folder, and the installation of the menu entry fails without one.
        run("sudo", "mkdir", "-p", "/usr/share/desktop-directories")
        run("sudo", "apt-get", "install", "-y", Path(f"{name}-Linux.deb").resolve())
        return Path("/opt") / package / "bin" / name, lambda: run("sudo", "apt-get", "remove", "-y", package)
    mount = Path(folder) / "mount"
    run("hdiutil", "attach", f"{name}-macOS.dmg", "-nobrowse", "-readonly", "-mountpoint", mount)
    try:
        # ditto keeps the links, the rights and the signature of the bundle.
        run("ditto", mount / f"{name}.app", Path(folder) / f"{name}.app")
    finally:
        run("hdiutil", "detach", mount, "-force")
    return Path(folder) / f"{name}.app" / "Contents" / "MacOS" / f"{name}-AWT", lambda: None


def stays_open(launcher, seconds):
    """Start the game; tell whether it still runs after the given seconds, then stop it."""
    game = subprocess.Popen([str(launcher)])
    try:
        time.sleep(seconds)
        if game.poll() is not None:
            print(f"{launcher} ended by itself with {game.returncode}")
            return False
        return True
    finally:
        if game.poll() is None:
            if platform.system() == "Windows":
                # The launcher runs the game in a child process.
                subprocess.run(["taskkill", "/F", "/T", "/PID", str(game.pid)], check=False)
            else:
                game.terminate()
            game.wait(30)


def main(name, seconds):
    """Install, start and uninstall."""
    folder = tempfile.mkdtemp()
    try:
        launcher, uninstall = install(platform.system(), name, folder)
        try:
            if not launcher.is_file():
                print(f"The package installed no {launcher}")
                return 1
            opened = stays_open(launcher, seconds)
        finally:
            uninstall()
        if platform.system() != "Darwin" and launcher.exists():
            print(f"{launcher} is still there after the uninstallation")
            return 1
    finally:
        shutil.rmtree(folder, ignore_errors=True)
    if opened:
        print(f"{name} was installed, ran {seconds} seconds and was uninstalled")
    return 0 if opened else 1


if __name__ == "__main__":
    flags = dict(zip(sys.argv[1::2], sys.argv[2::2]))
    if "--name" not in flags:
        raise SystemExit("Missing --name")
    sys.exit(main(flags["--name"], int(flags.get("--seconds", "10"))))
