# Sample game design

## REQ-01 Initial scene

The first playable frame is entirely opaque black. There is no HUD, audio,
input binding or simulation yet. The operating system controls exit.
Desktop covers the primary display at its current mode. Android fills the
activity window, hides system bars and resumes after backgrounding. iOS fills its
window, in landscape, and resumes the same way. A web page is filled by the frame.
The game never requests a video mode switch. The desktop window title is the
localized game title. The state lives in
[FirstScene](../game/src/main/java/com/b3dgs/sample/scene/FirstScene.java): it counts
the update steps and the simulated seconds, and draws an empty frame.

## Launch

[Game.java](../game/src/main/java/com/b3dgs/sample/Game.java) gives the launchers
of the engine all they need, the same on every platform:

- `Game.createOptions()`, the `LaunchOptions`: the title of the strings in the
  language of the system, the display request (`FULL_WINDOW`), the update rate,
  and the resources of the game (`context.getOptions().shaders()` in a scene,
  where the renderer reads the shaders of the custom filters too).
- `Game.create(context)`, the `GameFactory`: the first scene, from the
  `GameContext`, which holds the platform, the renderer, the frame to draw
  (`getWiring().getCommands()`), the devices, the sound output and the saves.

The launcher opens and closes all of these, and the first scene gives the frame
the size of the surface when it is entered. The launch gives no name to the
saves, which then stay in memory: a game that saves adds
`withStorage("<name>")` to the options.
Desktop starts with the `DesktopLauncher` of the engine, which draws with OpenGL
where it is available and with AWT otherwise; the argument `--awt` of the JAR
takes AWT. Android extends the `GameActivity` of the engine, and iOS its `GameApplication`. A web page starts with the
`WebLauncher` of the engine: it has no class path, so its launcher gives `Game.createOptions(resources)` the files
beside the page, and asks for no full screen, which stays with the browser. The engine sets the language of the browser
once the options are made: the title of the page is the English one, and the texts a scene loads are in the language of
the player. `GameTest` launches the game without a window, with `GameLaunch`
on the headless platform of `lionengine-test-support`.

## Packages

Each module has its own package tree under `com.b3dgs.sample`, one package per
responsibility, each with its `package-info.java`; a test is in the package of
the class it tests. The shared logic of the `game` module:

| Package | Role | May call |
|---|---|---|
| `com.b3dgs.sample` | `Game`, what the launchers and the editor call: update rate, resources, launch options, first scene. It holds no rule of the game | All the packages below |
| `com.b3dgs.sample.scene` | The scenes: their state and the frame they draw. `FirstScene` | The engine |
| `com.b3dgs.sample.strings` | The texts the player sees: `Strings` | The engine |

Add a package for each new subject (for example `world`, `view`, `input`,
`audio`, `save`) with its row here; no package calls the root one. The resources
are in the folder of the root package (`Game.RESOURCES`), the strings files in
its folder `strings/`.
The other modules have one or two classes and one package each, `desktop`,
`editor`, `android`, `ios` and `web`: split one by the same rule when it grows, for example
the playtest hooks of `editor` from its actions and trait factories.

## Update rate

`Game.RATE` in [Game.java](../game/src/main/java/com/b3dgs/sample/Game.java) is
the one place that sets the fixed steps per second (60). The loop takes it
from the launch options, the engine defaults otherwise (no frame rate cap:
the display paces the frames). `GameTest` runs the logic on a simulated clock
at `Game.RATE` and at 50. The playtest hook gives the editor the same rate
(`getUpdateRate`), so a playtest script counts the steps of the game.

## First scene check

[first-scene-check.json](../game/src/test/resources/first-scene-check.json) is
the one acceptance check of the first frame, version 2, named `black-screen`:

- `aspect` (optional): the `width` and `height` ratio of the logical frame. The
  readers look for the largest centered rectangle of that aspect in the capture.
  The black screen gives none: its frame is the whole display.
- `regions`: one or several, each with a `name`; its place `x`, `y`, `width` and
  `height` in fractions of the frame, from the top left; and the share of its
  pixels within `tolerance` of `color` on each channel, which must be between
  `coverage` and `most` (both 1.0 for the one region of the black screen; a
  scene that must not stay black lowers `most`).

The desktop screen test (`-DscreenTest=true`) and
[check-android.py](../scripts/check-android.py) read it, and
[check-web.py](../scripts/check-web.py) and [check-ios.py](../scripts/check-ios.py) read it with the code of the
second. On iOS, the camera housing and the home indicator may hide
1.5 % of the screen, which the check leaves aside in each region. To replace it,
give the new scene a name, a description, its aspect when it has one, and the
regions that tell it from a wrong frame. A check these fields cannot express
changes the two readers, and their tests: `DesktopTest` and
[test_check_android.py](../scripts/test_check_android.py).

## Strings

One strings file per language (`en`, `fr`, `es`, `de`, `pt`, `it`) in
`game/src/main/resources/<package path>/strings/`, format `lionengine.strings`,
loaded by `Strings.load` with the engine `StringTableLoader` from the class
path, or from the files of the web page. English is the reference and the fallback. `StringsTest`
checks identical keys and placeholders with `StringTable.findProblems`, both ways,
and that every character is in `Strings.FONT_CHARACTERS`. The engine ships no font and no character set (the
agent pack says so), so the character set is the game's own choice: the one the
bitmap font must have, in cell order, printable ASCII then the letters of these
languages. The game draws no text yet.
The font itself is TO BE DEFINED.

## Assets

Every file under `game/src/main/resources` (and `desktop/src/main/resources` or
`android/src/main/assets` once they exist) has an entry in the `provenance.json`
of its folder: author, source, SPDX license and tools. Unlike the engine's
folder-wide `lionengine.provenance`, entries are per file (format
`game.provenance`), so a missing or unused entry is visible.
[check-assets.py](../scripts/check-assets.py) checks the entries, lowercase
hyphenated names and size limits per type, then validates the data files with
the editor; build it first with `mvn -q -DskipTests package`. The icons of the
desktop application, once the game has its own, live in
`desktop/src/main/package` under the same rules.
Provenance files and playtest scripts are development data: they are left out
of the desktop jar (shade filters of desktop/pom.xml), of the APK (packaging
block of android/build.gradle.kts), of the iOS application (resources of ios/build.gradle.kts) and of the web page
(`webAssets` of web/build.gradle.kts), and [check-apk.py](../scripts/check-apk.py) and
[check-web.py](../scripts/check-web.py) refuse a package or a page that holds one.

## Editor

The `editor` module is the engine editor with the extensions of this game,
never shipped: `java -jar editor/target/sample-editor.jar` opens its window, or
runs a command (`validate`, `serve`, `playtest`, `render`; `help` lists them). The root `.mcp.json` declares the agent server
`editor` on the game data; it needs `mvn -q -DskipTests package` first.
The playtest hook runs the initial scene, named `first-scene` in a script, and
reads the probes `steps` and `time`. Scripts live in `playtests/` beside the
game data, each with its provenance; `EditorTest` validates every data file
and runs the script `first-scene.json`; a new script gets its own test.

## Starting a new game

Replace REQ-01 with the desired scene and its observable acceptance checks.
Record controls, update rules, save format and asset ownership here as needed.
Keep undecided items marked TO BE DEFINED. Document consequential choices
with alternatives and test evidence in docs/decisions/, a folder the first one creates.

## TO BE DEFINED

- The bitmap font, and where the player chooses the language.
- The level format, and the playtest hook on a level instead of the initial
  scene.
