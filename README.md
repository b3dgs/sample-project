# LionEngine game starter

[![Build](https://github.com/b3dgs/sample-project/actions/workflows/build.yml/badge.svg)](https://github.com/b3dgs/sample-project/actions/workflows/build.yml)

One Java 21 game loop, two launchers. The initial scene is a **black screen**
at the current display resolution. Desktop opens a borderless AWT window on
the primary monitor. Use the system close shortcut to quit. Android uses
OpenGL ES 2 and the current activity bounds, hides system bars and handles
pause and resume through LionEngine.

## Quick start

Install a JDK 21 or 25 and Maven 3.9. Run commands from this repository.
Both builds request LionEngine 11.0.0-SNAPSHOT from Central's snapshot repository
by default. Snapshots can expire. For a reproducible build use the same
source revision as CI, in a sibling directory. Skip cloning if already present.

```sh
git clone --branch rewrite/v11 https://github.com/b3dgs/lionengine.git ../lionengine
git -C ../lionengine checkout --detach cac8423f95cd0d4f8cb3be0b8e101b1ff72b8323
mvn -DengineSources clean verify
java -jar target/sample.jar
```

With available snapshots, Desktop needs only `mvn -U clean verify` and the
same launch command. Use a clean build when switching sources.
For another checkout location add `-DengineDir=/absolute/path/to/lionengine`.

## Android

Install Android SDK Platform 37.2, Build Tools 36.0.0 and platform-tools.
Set ANDROID_HOME or use android/local.properties. Connect an API 26+ device
or emulator. The Android platform frontend is a source module in the engine's
Gradle build, so the checkout above is needed even with Maven snapshots.
Only its frontend Java and icon resources are imported. The game has no
network or storage permissions.

```sh
./android/gradlew -p android -PengineSources assembleDebug lintDebug
adb install -r android/build/outputs/apk/debug/sample-debug.apk
adb shell am start -n com.b3dgs.sample/.GameActivity
```

Use android/gradlew.bat on Windows. Set `-PengineDir=/absolute/path/to/lionengine`
to change the checkout. Omit `-PengineSources` for Maven snapshots of the Java modules.

## Verify the initial scene

- Run `xvfb-run -a mvn -DengineSources -DscreenTest=true verify` on Linux.
  This checks window bounds, every pixel and shutdown on an isolated screen.
- With Python 3, Pillow, adb and a dedicated unlocked emulator, run
  `python3 scripts/check-android.py` after assembling. It installs the APK
  and checks the focused display on launch and after returning from Home.
- [GitHub Actions](.github/workflows/build.yml) builds on Linux, Windows and
  macOS with JDK 21 and 25, runs Android lint and emulator checks and uploads
  the executable JAR and debug APK. The debug APK is for testing only.

## Make it your own

1. Rename the Maven coordinates and JAR, Java packages and source paths,
   Gradle namespace, application ID, root project, manifest label and icon.
   Update the entry point, smoke tests, workflow paths and badge accordingly.
2. Describe the first scene in [docs/game.md](docs/game.md). Edit
   [Game.java](game/src/main/java/com/b3dgs/sample/Game.java) to update state
   and draw. Increase the command capacity as needed. Keep platform setup in
   [Desktop](desktop/src/main/java/com/b3dgs/sample/Desktop.java) and
   [GameActivity](android/src/main/java/com/b3dgs/sample/GameActivity.java).
3. Adapt [AGENTS.md](AGENTS.md), module guidance and the five shared skills.
   Replace the initial black-frame assertions with the new scene contract.
   Review the [GPL license](LICENSE) before distributing a derivative.

## Optional workflows

Under Actions, run the desktop or Android packaging workflow to build
unsigned desktop app images or a debug APK and unsigned release bundle.
The macOS capture and desktop startup benchmark are manual diagnostics.
The benchmark measures time until AWT reports a visible window, sampled at
100 ms intervals. The documentation site and agent decision packet workflows
produce review artifacts without publishing a site or posting to an issue.

Branch updates and merges are manual, restricted to same-repository
`codex/`, `claude/` and `packet/` branches targeting main. The merge job checks
approval, build status, docs and the exact head commit. It requires a repository
that allows workflow writes and squash merges. No unattended merges are enabled.
