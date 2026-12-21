# Orchestration runs

One file per orchestration run, written from [the run template](../templates/orchestration-run.md) and named after the run (`<date>-<topic>.md`). Check it before starting batches in parallel:

```sh
python3 -I scripts/dispatch-check.py docs/batches/<run>.md
```

Add a row when a run starts and update its state when each batch is merged. States: planned, running, review, merged, dropped.

| Run | Batch | Model | State | Pull request |
|---|---|---|---|---|
| `2026-12-17-agent-base` | S1 engine pin and builds | Sonnet, medium | merged | [#6](https://github.com/b3dgs/sample-project/pull/6) |
| `2026-12-17-agent-base` | S2 what agents need | Sonnet, medium | merged | [#6](https://github.com/b3dgs/sample-project/pull/6) |
| `2026-12-17-agent-base` | S3 what a game needs | Opus, high | merged | [#6](https://github.com/b3dgs/sample-project/pull/6) |
| `2026-12-17-agent-base` | S4 proof | Haiku, low | merged | [#6](https://github.com/b3dgs/sample-project/pull/6) |
| [`engine-pack-editor`](engine-pack-editor.md) | E1 engine pin and pack | Sonnet, medium | merged | [#8](https://github.com/b3dgs/sample-project/pull/8) |
| [`engine-pack-editor`](engine-pack-editor.md) | E2 editor module from the pack | Opus, high | merged | [#8](https://github.com/b3dgs/sample-project/pull/8) |
