# Web

Keep the browser launcher here, over the one of the engine. The sources of `game` are compiled by TeaVM: a class of the
JDK it lacks fails `webPage`, and the game then uses another one, with the same behavior on the other platforms.
A page has no thread, no socket, no folder and no class path: what needs one stays in the other launchers.
Check a change with `./web/gradlew -p web webPage`, then `python3 scripts/check-web.py`, and look at the page.
