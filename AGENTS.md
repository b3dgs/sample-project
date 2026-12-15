# Working on Sample

Read [README.md](README.md) for the build and [the game design](docs/game.md) for scope.
Keep code, identifiers, comments, commits and documentation in English. Follow the
nearest AGENTS.md as well. Claude Code imports this file through CLAUDE.md.
Other tools can follow the same Markdown checklists directly.

## Engine contract

Use Java 21 and LionEngine 11.0.0-SNAPSHOT, at the revision pinned in
.github/actions/setup-build/action.yml. Everything about the engine API is in
the [lionengine](.claude/skills/lionengine/SKILL.md) skill, the agent pack of
that revision: rules, tasks with their module, types and example, notes by
area, public signatures and the guide. Read it before any code that calls the
engine. Do not clone or browse the engine repository to learn its API. Read one
engine example file only when the pack names it and its notes fall short.
Use only what the pack lists and avoid APIs from older releases. Never edit the
pack or an engine checkout. Report a missing capability with a reproducer and
version before proposing a workaround. When upgrading, update both build files
and the CI revision, then run `python3 -I scripts/engine-pack.py` in the same
change. The build fails while the pack and the pin disagree.

## Layout and style

The Maven modules are game (shared logic) and desktop (AWT launcher). The android
Gradle build compiles the sources of game with its own launcher. Keep sources in
src/main/java and tests in src/test/java of the module they belong to, one package
per module with its package-info.java. Checkstyle fails every build: write a
Javadoc block with a summary sentence, @param, @return and @throws on each class,
method, constructor and field, as the existing sources do, and keep the license
header unchanged.

## Workflow

1. Read the relevant design requirement and inspect the working tree. Preserve
   unrelated edits. Record unresolved design choices in docs/game.md.
2. Keep state in the shared update step. Use seconds, meters, Y up, degrees,
   seeded randomness and action-based input. Convert to pixels when rendering.
3. For new assets use lowercase hyphenated names and record author, source,
   SPDX license and generation tools in provenance.json. Keep player text in
   localized strings files and test matching keys and placeholders.
4. Run Maven verification and the display check for desktop changes. Build,
   lint and launch the APK for Android changes. Shared changes need both.
   Report commands, actual results, skipped checks and remaining risks.
5. For a new game, replace the sample identity and design, then adapt the
   tests with the initial scene. Keep a headless test for each game rule.

## Skills

- [project-orchestration](.claude/skills/project-orchestration/SKILL.md) for planning.
- [lionengine](.claude/skills/lionengine/SKILL.md) for the engine API.
- [engine-batch](.claude/skills/engine-batch/SKILL.md) for engine integration.
- [showcase-creation](.claude/skills/showcase-creation/SKILL.md) for a new game.
- [graphics-improvement](.claude/skills/graphics-improvement/SKILL.md) for rendering.
- [ci-improvement](.claude/skills/ci-improvement/SKILL.md) for build automation.
