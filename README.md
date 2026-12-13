# Box Standby

A minimal Android TV app with one large **STANDBY** button. The button asks an Accessibility
Service to perform Android's `GLOBAL_ACTION_LOCK_SCREEN` action.

Target: **Xiaomi TV Box 3rd Generation, Android TV 14 (SDK 34)**. The app has no internet
permission, ads, analytics or third-party dependencies.

## Important behaviour note

`GLOBAL_ACTION_LOCK_SCREEN` is the strongest standby-like action available to a normal app, but it
is **not guaranteed to be genuine standby**. Some TV firmware enters standby, while others only
lock, dim or show an ambient screen. True sleep requires the privileged
`PowerManager.goToSleep()` permission, which a normal app does not have.

Verified on the target device, a **Xiaomi TV Box 3rd Generation (MiTV-AFMU0, Android TV 14)**:
pressing STANDBY powered the box off into standby. Behaviour can still differ on other TV firmware.
If a device only locks the screen, use its power button/remote, or a privileged/Shizuku-backed
approach instead.

## Build

Requires JDK 17 and the Android SDK (SDK 34).

```sh
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. It is debug-signed, for testing
only.

## Enable the accessibility service

Either open **Settings > Accessibility** on the box and enable **Box Standby action**, or use ADB:

```sh
adb shell settings put secure enabled_accessibility_services com.boxstandby.tv/.StandbyAccessibilityService
adb shell settings put secure accessibility_enabled 1
```

If the toggle turns itself back off, Android is applying *restricted settings* to a sideloaded app. Allow it first:

- On the box: **Settings > Apps > Box Standby > ⋮ > Allow restricted settings**, or
- Over ADB:

```sh
adb shell appops set com.boxstandby.tv ACCESS_RESTRICTED_SETTINGS allow
```

Then enable the accessibility service again. Reinstalling the APK can reset this.

## Use

Open Box Standby and press **OK** on the STANDBY button.

## Limitations

- The lock-screen action may not equal deep standby on this firmware.
- HDMI-CEC wake depends on the box, TV and cable.
- The app is useful only after the accessibility service is enabled.
