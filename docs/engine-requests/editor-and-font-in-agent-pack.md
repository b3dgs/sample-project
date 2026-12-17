# Engine change request: the editor and the default font in the agent pack

Draft of an issue for `b3dgs/lionengine`, template "Engine change request".
Title: **Agent pack: add lionengine-editor and the default font**

**Game need**
A game repository gives its agents the engine's agent pack (`docs/agent-pack`) as their only source for the engine API. A game needs its own editor launcher, to run `validate` on its data in CI, `serve` (the MCP agent server) and playtest scripts through a playtest hook. The pack has no api file and no area notes for `lionengine-editor`, and no task line for it. The game also draws text in six languages and must test that every character of its strings is in its font, but the pack names no default bitmap font nor its character set.

Expected in the pack:
- `api/lionengine-editor.txt`: `EditorLauncher`, `EditorExtension`, `EditorRegistry`, `PlaytestGame`, `PlaytestRun`, `PlaytestProbe`, `PlaytestContext`.
- Area notes: the launcher of a game, the commands `validate`, `serve`, `playtest` and their exit codes, the playtest script format, the 1/60 s step.
- `tasks.md`: "Give a game its editor launcher" with module, types and example.
- The default bitmap font of the engine, if any, and its character set.

**Triggering code**
The game template's `editor` module (`Editor.java`, `FirstScenePlaytest.java`, `EditorTest.java`) and `StringsTest.FONT_CHARACTERS`. They were written from `docs/features/editor-command-line.md`, `editor-agents.md`, `playtest-bots.md`, ADR-0342 and `lionengine-showcase-editor`, read in an engine checkout, which the game rules forbid for the API.

**Workaround**
The editor launcher was built from the engine sources above. The font character set is a choice of the game (printable ASCII plus the letters of English, French, Spanish, German, Portuguese and Italian), recorded in its `docs/game.md`.

**Engine version**
11.0.0-SNAPSHOT at `8e1b9e915106ae0a30af6dc62f683a506bacd03a`.
