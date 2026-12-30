# DevKit for Android

The `dev` branch contains the free Kotlin and Jetpack Compose app. The Flutter release is preserved on `flutter-version`. All three console tabs are available without a purchase or subscription.

- **Home** shows the device, Wi-Fi address, debugging settings and wireless setup guide. Tap the device details for diagnostics.
- **Logcat** shows the logs Android makes available to this app. Choose the minimum severity, filter by text, pause, copy or clear the visible stream.
- **Tools** opens browsable deep links, keeps DevKit awake in the foreground and shows device and network reports. Offline utilities include DP/PX conversion, JSON formatting and minification, Base64, URL components, Unix timestamps and UUIDs. The Android settings shortcuts open Developer Options, Display, Text & display size and App Info for manual changes.
- **Setup** opens from the header badge. Direct access is optional and separate from wireless pairing.

The Tools tab needs no ADB grants. Stay Awake lasts while DevKit is visible and leaves the system timeout unchanged. Deep Link Tester sends the entered URI to Android only when you tap Open Link. The receiving app or browser may access the network.

The optional Home screen direct mode requires a separate Android permission. It allows the app to change system settings. Grant it only on a device you manage and only if you want direct control. Turning off debugging can disconnect an active development session.

## Build and test

Use JDK 17 and the Android SDK with platform 37. Set `ANDROID_HOME` or configure `sdk.dir` in a local, untracked `local.properties`.

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

The debug APK is generated in `app/build/outputs/apk/debug/`. The minimum Android API level is 24.

The native and Flutter apps share the package name `com.andikatp.devkit`. Use separate emulators or a separate test application ID when comparing the two builds to avoid replacing an existing installation.

## Wireless debugging

On Android 11 or later, open **Home → Wireless debugging**. Keep the phone and computer on the same trusted Wi-Fi network.

- **Pair** offers Android Studio QR pairing or terminal instructions. Keep the phone’s pairing dialog open. Enter the temporary code only in the computer prompt.
- **Connect** explains how to check for automatic reconnection and build a command from the current IP address and connection port on the main Wireless debugging page. The connection port and temporary pairing port serve different purposes. DevKit checks the address format but cannot verify the device or whether a port is listening.
- **Help** covers expired codes, changing ports and removing trust. Turn off wireless debugging after use.

DevKit does not pair on your behalf or discover other devices. The entered endpoint clears when leaving the guide or pausing the app. Copied text remains subject to Android clipboard behavior. See [Android’s ADB documentation](https://developer.android.com/tools/adb).

## Release safety

The **Analyze & Test** workflow runs on pull requests targeting `dev` or `main`. It runs lint, unit tests and both build variants. There is no separate push trigger.

Release builds use R8 across application code and dependencies. Retain the matching R8 mapping privately for crash reports. Keep signing keys outside the project and sign production releases through a trusted release process. Do not embed private keys, reusable API secrets or authorization decisions in the APK. Obfuscation cannot prevent inspection or repackaging.

Backup and cleartext HTTP are disabled. Raw sockets and links opened in other apps have separate behavior. Logs and tool output can contain sensitive data. Explicit copies are marked sensitive to reduce clipboard previews on supported devices. The marker does not prevent pasting or access by other authorized clipboard readers.
