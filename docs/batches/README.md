# Orchestration runs

One file per orchestration run, written from [the run template](../templates/orchestration-run.md) and named after the run (`<date>-<topic>.md`). Check it before starting batches in parallel:

```sh
python3 -I scripts/dispatch-check.py docs/batches/<run>.md
```

Add a row when a run starts and update its state when each batch is merged. States: planned, running, review, merged, dropped.

| Run | Batch | Model | State | Pull request |
|---|---|---|---|---|
