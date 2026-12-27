# Android
Keep only the activity here, on the `GameActivity` of the engine: it owns the view, the devices, the sound, the saves
and the lifecycle, so write no `onCreate`, `onPause` or `onResume`. Respect API 26, use desugaring and guard newer APIs.
Test rotation, resume and Back.
Use the checked-in wrapper and keep SDK paths out of version control.
