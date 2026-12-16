# LionEngine game starter

[![Build](https://github.com/b3dgs/sample-project/actions/workflows/build.yml/badge.svg)](https://github.com/b3dgs/sample-project/actions/workflows/build.yml)

One Java 21 game loop, two launchers. The initial scene is a **black screen**
at the current display resolution. Desktop opens a borderless AWT window on
the primary monitor. Use the system close shortcut to quit. Android uses
OpenGL ES 2 and the current activity bounds, hides system bars and handles
pause and resume through LionEngine.

## Quick start

Install a JDK 21 or 25 and Maven 3.9. Run commands from this repository.
Both builds use LionEngine 11.0.0-SNAPSHOT from the local Maven repository.
Install its modules from the same source revision as CI, in a sibling
directory. Skip cloning if already present.

```sh
git clone https://github.com/b3dgs/lionengine.git ../lionengine
git -C ../lionengine checkout --detach f5debb1d98741f051070a4d0e39550d0724dc126
mvn -q -f ../lionengine/pom.xml install -DskipTests -Dcheckstyle.skip -Dmaven.javadoc.skip \
    -Dmaven.source.skip -Djacoco.skip -pl lionengine-runtime,lionengine-render-awt,lionengine-render-opengl -am
mvn clean verify
java -jar desktop/target/sample.jar
```

Once the engine publishes its snapshots, the same build resolves them from
Central's snapshot repository and the install step becomes optional.

## Layout

| Path | Content |
|---|---|
| [pom.xml](pom.xml) | Maven aggregator, child of [b3dgs-parent](https://github.com/b3dgs/b3dgs-parent) |
| [game](game) | `sample-game`: shared game logic and its headless tests |
| [desktop](desktop) | `sample-desktop`: AWT launcher, its display test and the executable JAR |
| [android](android) | Gradle application: Android launcher, compiled with the sources of `game` |
| [.claude/skills/lionengine](.claude/skills/lionengine/SKILL.md) | LionEngine agent pack of the pinned revision: what a coding agent reads to use the engine API |

Checkstyle runs in every build with the [b3dgs-buildtools](https://github.com/b3dgs/b3dgs-buildtools)
rules and license header: in the Maven `validate` phase for `game` and `desktop`,
and before the Gradle build for `android`. A violation fails the build.

## Engine agent pack

Coding agents learn the engine API from the copy of the engine's
`docs/agent-pack` in [.claude/skills/lionengine](.claude/skills/lionengine/SKILL.md),
not from an engine checkout. It lists the tasks with their module, types and
example, the notes of each area and the public signatures of every module.
The copy belongs to the revision pinned in
[setup-build](.github/actions/setup-build/action.yml). After changing that
revision, refresh the copy. The script downloads only the pack, or reads it
from a checkout at the pinned revision with `--engine`.

```sh
python3 -I scripts/engine-pack.py
python3 -I scripts/engine-pack.py --check --engine ../lionengine
```

The documentation check compares the recorded revision with the pin, and the
build compares every file with the engine it installs.

## Android

Install Android SDK Platform 37.2, Build Tools 36.0.0 and platform-tools.
Set ANDROID_HOME or use android/local.properties. Connect an API 26+ device
or emulator. The engine's Java modules come from the local Maven repository
as above. Its Android platform frontend is a source module of the engine's
Gradle build, so the checkout is needed as well. Only the frontend Java and
icon resources are imported. The game has no network or storage permissions.

```sh
./android/gradlew -p android assembleDebug lintDebug
adb install -r android/build/outputs/apk/debug/sample-debug.apk
adb shell am start -n com.b3dgs.sample/.android.GameActivity
```

Use android/gradlew.bat on Windows. Set `-PengineDir=/absolute/path/to/lionengine`
to change the checkout.

## Verify the initial scene

- Run `xvfb-run -a mvn -DscreenTest=true verify` on Linux.
  This checks window bounds, every pixel and shutdown on an isolated screen.
- With Python 3, Pillow, adb and a dedicated unlocked emulator, run
  `python3 scripts/check-android.py` after assembling. It installs the APK
  and checks the focused display on launch and after returning from Home.
- [GitHub Actions](.github/workflows/build.yml) builds on Linux, Windows and
  macOS with JDK 21 and 25, runs Android lint and emulator checks and uploads
  the executable JAR and debug APK. The debug APK is for testing only.

## Make it your own

1. Rename the Maven coordinates, modules and JAR, Java packages and source paths,
   Gradle namespace, application ID, root project, manifest label and icon.
   Update the entry point, smoke tests, workflow paths and badge accordingly.
2. Describe the first scene in [docs/game.md](docs/game.md). Edit
   [Game.java](game/src/main/java/com/b3dgs/sample/Game.java) to update state
   and draw. Increase the command capacity as needed. Keep platform setup in
   [Desktop](desktop/src/main/java/com/b3dgs/sample/desktop/Desktop.java) and
   [GameActivity](android/src/main/java/com/b3dgs/sample/android/GameActivity.java).
3. Adapt [AGENTS.md](AGENTS.md), module guidance and the five shared skills.
   Keep the lionengine skill as copied: it is the engine's own description.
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
