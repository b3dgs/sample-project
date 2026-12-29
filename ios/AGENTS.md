# iOS

Keep only the application here, on the `GameApplication` of the engine: it owns the window, the devices, the sound, the
saves and the lifecycle. RoboVM compiles the sources of `game` ahead of time, over a class library at the level of
Android 12: `iosCheck` fails on a class or a method it lacks, on any system.
Check a change with `./ios/gradlew -p ios iosCheck`; the application itself needs a Mac: start
[ios.yml](../.github/workflows/ios.yml) on the branch and look at the picture of the simulator it keeps.
Never commit a signature, a certificate or a provisioning profile.
