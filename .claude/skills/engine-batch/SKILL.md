---
name: engine-batch
description: Update LionEngine dependencies or use a new engine capability.
---

# engine-batch

1. Check the pinned examples and identify the smallest module exposing the API.
2. Align Maven, Gradle and the CI checkout. Keep platform classes out of game.
3. Build from a clean tree with snapshots and with engine sources. Report resolution failures separately.
