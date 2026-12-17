# Editor
The engine editor with the extensions of this game: a development tool, never shipped.
No launcher, Android or jpackage input depends on it. Keep only registration here:
the resource root, actions, trait factories, formats and the playtest hook of the game.
Build `editor/target/sample-editor.jar` with `mvn -q -DskipTests package`, then run
`java -jar editor/target/sample-editor.jar validate|serve|playtest|help` from the root.
The root .mcp.json serves the game data to agents with `serve`: save, then show the diff.
Keep a test that validates every data file and one per playtest script.
