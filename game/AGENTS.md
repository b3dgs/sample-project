# Shared game
Keep Java free of Android, iOS, browser, AWT and backend types. Use the platform and renderer contracts.
Take the platform, the renderer, the devices, the sound and the saves from the `GameContext` of the launcher.
Allocate persistent state once, update in fixed steps, then add commands to the buffer of the context, already cleared.
Exercise every launcher after changing the launch options. Keep each game rule covered by a headless test here.
