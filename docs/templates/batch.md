# Template: batch block

One batch of an orchestration run. Copy it, fill the angle brackets, delete empty lines. Keep it short: every line costs tokens at each read. "Files you may edit" is checked by `scripts/dispatch-check.py`: comma-separated paths or globs, backticks optional.

```text
## <id>: <title>
Model: <Sonnet | Opus | Haiku>. Effort: <low | medium | high> (<one reason>, docs/agent-workflow.md "Model routing"). Depends on: <batch ids | nothing>.
Files you may edit: `<folder>/**`, `<file>`.

- <task, with the exact files to read>
- <task>

Owns across systems: <cases that span two systems this batch answers for, e.g. "player on a moving platform", "sound of a pickup" | none>.

Acceptance: <observable result: a test name, a command that ends OK>. A change of the play adds an expectation to the playtest of the scene
(a sound, a pose or a contact seen at least once). A change of the display shows each scene on each target (desktop, Android) and in each
display mode of the game in a screenshot named in the report.
```

Three checks, each for a case that otherwise falls between two batches:
1. **One owner per case across systems.** Player and object, pickup and sound, actor and scenery: the block that touches either side names
   the case in "Owns across systems" and tests it; the orchestrator gives each such case to exactly one block.
2. **Playtests check what happens, not only how far.** Besides the steps run and the end reached, the playtest of a scene expects at least
   once the effects and poses its route meets, through the probes of the playtest hook of the game.
3. **Every display mode is looked at.** A display change is checked by a screenshot of each scene in each mode, not only of the play.
