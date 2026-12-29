# LionEngine game starter

[![Build](https://img.shields.io/github/actions/workflow/status/b3dgs/sample-project/build.yml?branch=main&label=build&logo=github)](https://github.com/b3dgs/sample-project/actions/workflows/build.yml?query=branch%3Amain)
[![Version](https://img.shields.io/badge/dynamic/xml?url=https%3A%2F%2Fraw.githubusercontent.com%2Fb3dgs%2Fsample-project%2Fmain%2Fpom.xml&query=%2F*%5Blocal-name%28%29%3D%27project%27%5D%2F*%5Blocal-name%28%29%3D%27version%27%5D&label=version&color=yellow)](https://github.com/b3dgs/sample-project/releases)
[![Java](https://img.shields.io/badge/Java-21%2B-orange?logo=openjdk&logoColor=white)](#quick-start)
[![Platforms](https://img.shields.io/badge/platforms-Windows%20%7C%20Linux%20%7C%20macOS%20%7C%20Android%20%7C%20iOS%20%7C%20Web-blue)](#layout)
[![License](https://img.shields.io/github/license/b3dgs/sample-project)](LICENSE)

[![Quality gate](https://img.shields.io/sonar/quality_gate/b3dgs_sample-project?server=https%3A%2F%2Fsonarcloud.io&logo=sonarqubecloud)](https://sonarcloud.io/summary/overall?id=b3dgs_sample-project)
[![Coverage](https://img.shields.io/sonar/coverage/b3dgs_sample-project?server=https%3A%2F%2Fsonarcloud.io&logo=sonarqubecloud)](https://sonarcloud.io/component_measures?id=b3dgs_sample-project&metric=coverage)
[![Tests](https://img.shields.io/sonar/tests/b3dgs_sample-project?server=https%3A%2F%2Fsonarcloud.io&logo=sonarqubecloud)](https://sonarcloud.io/component_measures?id=b3dgs_sample-project&metric=tests)

One Java 21 game, four launchers: desktop, Android, iOS and web browser. The initial scene is a **black screen**
at the current display resolution. Desktop opens a borderless window on
the primary monitor, drawn with OpenGL, or by AWT where OpenGL cannot start
(the log says why) or with the argument `--awt`. Use the system close shortcut to quit. Android uses
OpenGL ES 2 in the activity window, hides system bars and handles
pause and resume. iOS does the same in its window, and a web page draws with
WebGL in the browser. The launchers of LionEngine do this on each: they create
the window, the renderer, the input devices, the sound output and the saves.

## Quick start

Install a JDK 21 or 25 and Maven 3.9. Run commands from this repository.
Every build uses LionEngine 11.0.0-SNAPSHOT from the local Maven repository,
and takes the versions of its modules from `lionengine-bom`, imported once in
[pom.xml](pom.xml) and in the `build.gradle.kts` of [android](android/build.gradle.kts),
[ios](ios/build.gradle.kts) and [web](web/build.gradle.kts):
a new engine module is named without a version.
The script installs the whole engine from the revision pinned in
[engine.env](scripts/engine.env): it clones or updates the checkout in the
sibling directory `../lionengine` (or the directory given as argument) and
skips the installation when the installed engine is already the pinned one.
It never moves a checkout that is on a branch or holds changed files, where
somebody works: give it another folder then (`bash scripts/install-engine.sh .engine`).

```sh
bash scripts/install-engine.sh
mvn clean verify
java -jar desktop/target/sample.jar
mvn -q -DskipTests package           # builds the editor launcher as well
java -jar editor/target/sample-editor.jar validate game/src/main/resources
python3 -I scripts/check-assets.py   # checks the game assets
python3 -I scripts/check-sonar.py    # SonarCloud check before the first push of a pull request (AGENTS.md)
```

The JAR holds the natives of every desktop system. On a Java 24 or later runtime, the options
`--enable-native-access=ALL-UNNAMED --sun-misc-unsafe-memory-access=allow` before `-jar` remove
the warnings of the JDK about LWJGL. On macOS, OpenGL needs `-XstartOnFirstThread`: the window is an AWT one without it.

[scripts/setup-session.sh](scripts/setup-session.sh) is the SessionStart hook of cloud sessions: it prepares the JDK, the proxy and the pinned engine.

Once the engine publishes its snapshots, the same build resolves them from
Central's snapshot repository and the install step becomes optional.

## Layout

| Path | Content |
|---|---|
| [pom.xml](pom.xml) | Maven aggregator, child of [b3dgs-parent](https://github.com/b3dgs/b3dgs-parent) |
| [.mvn/maven.config](.mvn/maven.config) | Maven options of every run: 8 tries of a download instead of 3, Maven Central answering 429 to the CI at times (`aether.connector.http.retryHandler.count` is the name Maven 3.9 reads, `aether.transport.http.retryHandler.count` the one of Maven 4) |
| [game](game) | `sample-game`: shared game logic and its headless tests, in several packages ([docs/game.md](docs/game.md#packages)) |
| [desktop](desktop) | `sample-desktop`: OpenGL launcher with AWT as its fallback, its display test and the executable JAR |
| [android](android) | Gradle application: Android launcher, compiled with the sources of `game` |
| [ios](ios) | Gradle application: iOS launcher, compiled ahead of time with the sources of `game` by [RoboVM](https://github.com/MobiVM/robovm) |
| [web](web) | Gradle application: the game in a web page, WebAssembly with a JavaScript build for older browsers, compiled with the sources of `game` by [TeaVM](https://teavm.org) |
| [editor](editor) | `sample-editor`: editor launcher of the game data (window, `validate`, `serve`, `playtest`...), never shipped |
| [.claude/skills/lionengine](.claude/skills/lionengine/SKILL.md) | LionEngine agent pack of the pinned revision: what a coding agent reads to use the engine API |

Checkstyle runs in every build with the [b3dgs-buildtools](https://github.com/b3dgs/b3dgs-buildtools)
rules and license header: in the Maven `validate` phase for `game`, `desktop` and
`editor`, and before the Gradle build for `android`, `ios` and `web`. A violation fails the build.

[.mcp.json](.mcp.json) starts the editor agent server (`serve`), which needs the editor jar built first.

## Engine agent pack

Coding agents learn the engine API from the copy of the engine's
`docs/agent-pack` in [.claude/skills/lionengine](.claude/skills/lionengine/SKILL.md),
not from an engine checkout. It lists the tasks with their module, types and
example, the notes of each area and the public signatures of every module.
The copy belongs to the revision pinned in
[engine.env](scripts/engine.env). After changing that revision, refresh the copy. The script downloads only the pack, or reads it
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
as above. Its Android launcher, platform, input and audio are source modules of the engine's
Gradle build, so the checkout made by `scripts/install-engine.sh` is needed as well. Only their Java and the
icon resources are imported. The game has no network or storage permissions.

```sh
./android/gradlew -p android assembleDebug lintDebug
adb install -r android/build/outputs/apk/debug/sample-debug.apk
adb shell am start -n com.b3dgs.sample/.android.GameActivity
```

Use android/gradlew.bat on Windows. Set `-PengineDir=/absolute/path/to/lionengine`
to change the checkout.

## iOS

The build needs the checkout made by `scripts/install-engine.sh`, as Android does. On any system, `iosCheck` compiles
the game and fails on a class or a method the class library of RoboVM lacks. The application itself needs macOS with Xcode:

```sh
./ios/gradlew -p ios iosCheck                  # any system
./ios/gradlew -p ios iosSimulatorApp           # a Mac: ios/build/ios/<architecture>/<Name>.app
python3 scripts/check-ios.py                   # a Mac, with Pillow: the first scene in an iPhone simulator
./ios/gradlew -p ios iosDeviceApp -Pios.identity="<signing identity>"
```

Without a Mac, start the workflow [ios.yml](.github/workflows/ios.yml) by hand: it builds the application on a Mac of
GitHub, runs that check and keeps the pictures and the application of the simulator. An iPhone or an iPad takes
only a signed application, which needs an Apple developer account: signing and the App Store package are not set up here,
and the game is not tried on a device. [Info.plist](ios/Info.plist) holds the name, the bundle identifier, the version and
the orientations, landscape only. The application has no icon yet.

## Web

The page needs the same checkout, and no other tool than the JDK.

```sh
./web/gradlew -p web webPage
python3 -m http.server 8080 -d web/build/web   # then open http://localhost:8080
python3 scripts/check-web.py                   # with Pillow: the first scene in Chrome, in both builds
```

The folder `web/build/web` is the whole game: any static server gives it, a file opened from the disk does not work.
The browser keeps the saves, for its address. The sound starts at the first key or press, and the full screen is the one
of the browser. `?build=js` or `?build=wasm` chooses the build. The page is checked in Chrome only: Safari, Firefox and a
phone are not tried.

## Desktop packages

[package-desktop.py](scripts/package-desktop.py) makes, for the system and the architecture of the machine that
runs it, the application with its own Java runtime, and with `--installer` its installer. The runtime is the one of the
JDK of the `PATH`, with only the modules the game uses. Use a JDK 25, as the build workflow does: the game stays compiled
for Java 21, and the launcher gives LWJGL the options such a runtime needs, so that the JDK prints no warning.

```sh
python3 -I scripts/package-desktop.py --name "<Name>" --jar desktop/target/sample.jar --installer
```

| System | Application | Installer | The installer needs on the build machine |
|---|---|---|---|
| Windows | `<Name>-Windows.zip` | `<Name>-Windows.msi`, for the current user, with menu and desktop shortcuts | [WiX Toolset](https://github.com/wixtoolset/wix3) 3 |
| Linux | `<Name>-Linux.tar.gz` | `<Name>-Linux.deb`, for the distribution release that made it or a later one | `dpkg-deb` and `fakeroot` |
| macOS | `<Name>-macOS.tar.gz` | `<Name>-macOS.dmg` | nothing |

Nothing is signed: Windows SmartScreen and macOS Gatekeeper ask the player to confirm the first start. Signing needs a
certificate of the publisher, and for macOS an Apple developer account. On macOS the application starts with OpenGL; its
second launcher, `<Name>.app/Contents/MacOS/<Name>-AWT`, starts without it. macOS refuses a version that starts with 0.
[check-installer.py](scripts/check-installer.py) installs the package, starts the game and uninstalls it, as the long build does.

## Verify the initial scene

The first scene check is [first-scene-check.json](game/src/test/resources/first-scene-check.json).
- Run `xvfb-run -a mvn -DscreenTest=true verify` on Linux.
  This checks the size of the frame, every pixel of the screen and shutdown on an isolated screen,
  with OpenGL (skipped where it cannot start) and with AWT.
- With Python 3, Pillow, adb and a dedicated unlocked emulator, run
  `python3 scripts/check-android.py` after assembling. It installs the APK
  and checks the focused display on launch and after returning from Home.
- `python3 scripts/check-web.py` and `python3 scripts/check-ios.py` do it in a browser ([Web](#web)) and in an iPhone
  simulator ([iOS](#ios)).
- [GitHub Actions](.github/workflows/build.yml) runs one of two builds, or none. The engine is
  installed once per run and cached by its revision. A pull request that changes only
  documents ([no-build-paths.txt](.github/no-build-paths.txt): what no build step reads)
  starts **no build**: [docs-check.yml](.github/workflows/docs-check.yml) checks it, as it
  checks every pull request. The **short** build, for every other pull request and for
  main after a merge, runs on Linux with JDK 21: compilation, checkstyle,
  headless tests, data checks, the Android and iOS compilations and the web page run in Chrome. Both builds send the
  [SonarCloud analysis](https://sonarcloud.io/summary/overall?id=b3dgs_sample-project)
  from Linux with JDK 21 when the secret `SONAR_TOKEN` is available (not for
  pull requests from forks): a failed quality gate fails the build. The **long** build
  adds JDK 25 on Linux, Windows with JDK 21, the screen test, Android lint and the
  emulator check, and packages the Windows and Linux applications with their own
  minimal Java 25 runtime and their installers ([Desktop packages](#desktop-packages)) and the Android APK
  and bundle (the debug APK is for testing only) and the web page, in the jobs that built them;
  [check-apk.py](scripts/check-apk.py) refuses a package that holds a file that is
  not shipped. Once the game has generators of its assets with tests
  (`scripts/test_generate_*.py`, with Pillow), the job `generators` runs them in the
  long build and in a short one that changes a generator or its test; without such a
  test the job is skipped. The long build runs when a path of
  [long-build-paths.txt](.github/long-build-paths.txt) changes, when the pull
  request has the label `full-build`, by hand, for a tag, and daily when main
  changed more than documents since the last long build. macOS, with its application and its disk image, is on demand only: run the build
  workflow by hand with the `macos` input now and then, for example before a
  release (its hosted runners are often unavailable). The `required` check passes when the
  planned build passed. Require the checks `required` and `docs` on main; the packaging of the
  applications and the APK is in the long build, not in separate workflows.

## Make it your own

1. Run `python3 -I scripts/rename-project.py <name> <package> "<Title>" [--repository OWNER/REPO]`
   (for example `stellar-rush com.example.stellar "Stellar Rush"`). It renames the Maven
   coordinates, modules and JARs, Java packages and source paths, Gradle namespace, application
   ID and root projects, manifest label, iOS bundle identifier and names, title of the web page, strings title, workflows, badges and the SonarCloud
   organization and project key (`OWNER` and `OWNER_REPO`, as SonarCloud names an imported
   repository). Add the icons by hand, the template has none: `desktop/src/main/package/icon.png`
   (Linux), `icon.ico` (Windows) and `icon.icns` (macOS) for the desktop application, each with its provenance entry,
   and Android resources named by `android:icon` of the manifest, which names the icon of the
   engine until then. The iOS application and the web page have none until the game gives its own.
   Change by hand too the vendor of the desktop packages, `--vendor` in
   [build.yml](.github/workflows/build.yml), and, when the game is not of the same author, the
   copyright of the license headers and the contact of `CODE_OF_CONDUCT.md`, `CONTRIBUTING.md`
   and `.github/ISSUE_TEMPLATE/`.
2. Describe the first scene in [docs/game.md](docs/game.md). Edit
   [FirstScene.java](game/src/main/java/com/b3dgs/sample/scene/FirstScene.java) to update state
   and draw; [Game.java](game/src/main/java/com/b3dgs/sample/Game.java) holds the update rate, the
   options of the launch and the first scene ([docs/game.md](docs/game.md#launch)). Keep what only
   one platform needs in
   [Desktop](desktop/src/main/java/com/b3dgs/sample/desktop/Desktop.java),
   [GameActivity](android/src/main/java/com/b3dgs/sample/android/GameActivity.java),
   [GameApplication](ios/src/main/java/com/b3dgs/sample/ios/GameApplication.java) and
   [Web](web/src/main/java/com/b3dgs/sample/web/Web.java).
3. Adapt [AGENTS.md](AGENTS.md), module guidance and the six shared skills.
   Keep the lionengine skill as copied: it is the engine's own description.
   Replace the first scene check game/src/test/resources/first-scene-check.json (see docs/game.md).
   Review the [GPL license](LICENSE) before distributing a derivative. An
   [additional permission](LICENSE-EXCEPTION.md) covers an application store such as the App Store, for a game whose source is public.

## Optional workflows

The macOS capture, with the macOS package and disk image, the iOS simulator check and the desktop startup benchmark are manual diagnostics.
The benchmark measures time until the first scene covers the screen, with OpenGL
and with AWT, sampled at 100 ms intervals. The documentation site and agent decision packet workflows
produce review artifacts without publishing a site or posting to an issue.

Once the checks `required` and `docs` pass, the merge workflow squash-merges a
same-repository `codex/`, `claude/` or `packet/` branch targeting main, opened by
an account of its list. A pull request of anyone else, of a fork or a draft is
never merged by itself. A repository admin can also start the workflow by hand;
branch updates are manual. The repository must allow workflow writes and squash
merges.
