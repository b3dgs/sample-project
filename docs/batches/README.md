# Batches

What is still to do, and how a session starts it. What the project is today is in [game.md](../game.md) and the
[README](../../README.md); what was done, and how, is in git and the merged pull requests, never here.

## What to start

Nothing is waiting: the template has no open batch. A new game starts with "Make it your own" of the [README](../../README.md).

A batch that waits has a row here, and its block, written from [the batch template](../templates/batch.md), in a file of this folder:

| Order | Batch | Orchestrator | Paste | After |
|---|---|---|---|---|

## Who does what

The orchestrator starts each batch as a subagent with the model and effort of its block, by the
[model routing](../agent-workflow.md#model-routing). It writes no code itself, except to join the batches. A batch that proves harder
than its model stops and goes one model up.

## What the orchestrator does

1. Reads this page, the block of the batch and `docs/game.md`.
2. Writes the run file here (`<topic>.md`), from [the run template](../templates/orchestration-run.md), when the batch is cut in several
   blocks. Before blocks run in parallel, checks it: `python3 -I scripts/dispatch-check.py docs/batches/<topic>.md`.
3. Merges one batch at a time, in the order of the file, and builds after each. Sends a gap to the next batch that can close it.
4. At the end: full build, checks of the scripts, one pull request, whose text holds a report per batch and the gaps.
5. Brings the documents to the present state in that pull request: `docs/game.md` and the pages concerned say what is true now, without
   the name of a batch nor a date. The batches done leave their file and the table above (the file goes when none is left in it). The
   run removes its own run file in its last commit, once what the next sessions need is in those documents: a gap or a remark of the
   owner not done goes to the batch that owns it, or to `docs/game.md`.
