# Run: engine pack with the editor and the default font
Mode: sequential
Branch: claude/engine-pack-editor

Start when the engine change request `docs/engine-requests/editor-and-font-in-agent-pack.md` (issue in `b3dgs/lionengine`) is closed and engine `main` has a green build with the new pack.

Shared header: You work unattended in your own worktree on claude/engine-pack-editor. AGENTS.md is binding. Read only the files you need, edit only "Files you may edit", run the stated checks and the build of the changed modules (mvn -B -q verify), send long output to a file, commit in English with the trailers given, never push. Report in at most 30 lines: per item done, partial or gap, commands with results, commit hash.

## E1: engine pin and pack
Model: Sonnet. Effort: medium (known steps of the engine-batch skill). Depends on: nothing.
Files you may edit: `scripts/engine.env`, `.claude/skills/lionengine/**`, `game/src/test/**`, `docs/game.md`, `docs/engine-requests/**`.

- Set `ENGINE_REF` in scripts/engine.env to the engine commit that closes the issue, run `bash scripts/install-engine.sh` and `python3 -I scripts/engine-pack.py`.
- Check that the pack now has `api/lionengine-editor.txt`, editor notes, the task "Give a game its editor launcher" and the default font with its character set; report what is still missing.
- Replace the character set chosen by the game in the strings test with the one of the engine's default font; update the font lines of docs/game.md.
- Delete the draft in docs/engine-requests when the pack covers it.

Acceptance: `mvn -B -q verify`, `python3 -I scripts/check-docs.py` and `python3 -I scripts/engine-pack.py --check` pass.

## E2: editor module from the pack
Model: Opus. Effort: high (the editor launcher every game copies). Depends on: E1.
Files you may edit: `editor/**`, `.mcp.json`, `scripts/check-assets.py`, `docs/game.md`.

- Compare the editor launcher, playtest hook and their test with the pack's editor notes, task and example; follow the pack where they differ, using only what it lists.
- Keep `validate`, `serve` and the playtest test working.

Acceptance: `mvn -B -q verify`, `python3 -I scripts/check-assets.py` (editor jar built) and the `serve` server answering through `.mcp.json`.
