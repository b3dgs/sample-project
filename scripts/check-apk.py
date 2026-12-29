"""Check that a package of the game holds no development file (asset provenance, playtest scripts).

Usage: python3 -I scripts/check-apk.py <file.apk|file.aab|file.jar|file.zip>...

The development data lives beside the game data and stays out of what is shipped: the shade filters of desktop/pom.xml,
the packaging block of android/build.gradle.kts and the resources of ios/build.gradle.kts leave it out. A package fails when one of its entries is a
provenance.json or is under a folder named "playtests". Exit code 0 when every package passes, 1 when one fails,
2 without package.
"""
import sys
import zipfile

DEVELOPMENT_FILES = ("provenance.json",)
DEVELOPMENT_FOLDERS = ("playtests",)


def check_package(package):
    """Return the entries of a package and its problems: the entries that are development files."""
    problems = []
    with zipfile.ZipFile(package) as zipped:
        entries = [info.filename for info in zipped.infolist() if not info.is_dir()]
    for entry in entries:
        *folders, name = entry.split("/")
        if name in DEVELOPMENT_FILES or set(folders) & set(DEVELOPMENT_FOLDERS):
            problems.append(f"{package}: {entry} is a development file")
    return entries, problems


def main(packages):
    """Check each package; return the exit code."""
    if not packages:
        print("Usage: check-apk.py <package>...")
        return 2
    problems = []
    for package in packages:
        entries, found = check_package(package)
        print(f"{package}: {len(entries)} entries, {len(found)} problem(s)")
        problems += found
    for problem in problems:
        print(problem)
    print("FAILED" if problems else "OK")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
