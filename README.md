# DevKit for Android

The `dev` branch contains the free Kotlin and Jetpack Compose app. The Flutter release is preserved on `flutter-version`. All three console tabs are available without a purchase or subscription.

- **Home** shows the device, Wi-Fi address, debugging settings and ADB connection command. Tap the device details for diagnostics.
- **Logcat** shows the logs Android makes available to this app. Choose the minimum severity, filter by text, pause, copy or clear the visible stream.
- **Tools** opens browsable deep links, keeps DevKit awake in the foreground and shows device and network reports. Offline utilities include DP/PX conversion, JSON formatting and minification, Base64, URL components, Unix timestamps and UUIDs. The Android settings shortcuts open Developer Options, Display, Text & display size and App Info for manual changes.
- **Setup** opens from the header badge. Skip optional permissions to continue using system shortcuts.

The Tools tab needs no ADB grants. Stay Awake lasts while DevKit is visible and leaves the system timeout unchanged. Deep Link Tester sends the entered URI to Android only when you tap Open Link. The receiving app or browser may access the network.

The optional Home screen direct mode requires a separate Android permission. It allows the app to change system settings. Grant it only on a device you manage and only if you want direct control. Turning off debugging can disconnect an active development session.

## Build and test

Use JDK 17 and the Android SDK with platform 37. Set `ANDROID_HOME` or configure `sdk.dir` in a local, untracked `local.properties`.

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

The debug APK is generated in `app/build/outputs/apk/debug/`. The minimum Android API level is 24.

The native and Flutter apps share the package name `com.andikatp.devkit`. Use separate emulators or a separate test application ID when comparing the two builds to avoid replacing an existing installation.

## Current limitations

The connect command uses port 5555. For wireless debugging, check the device's current port. Automatic pairing and dynamic port discovery are pending. Android version, device policy and granted permissions determine which system settings the app can change.
