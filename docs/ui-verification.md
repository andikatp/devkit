# Free Android console verification

The following scores describe the initial layout pass, before changes to wireless setup, permissions and Tools. The source reference was Flutter commit `8c47211`. Both debug apps ran on the same Android 17 emulator at 1080 × 2400, 420 dpi, en-US, system light mode and 1.0 font scale. No optional grants were enabled. The Flutter comparison build used a temporary application ID and the installed NDK. The Tools reference came from a temporary copy with the purchase sheet, paid banner and navigation badge removed. The original checkout was unchanged. The reference Tools title still showed a Pro label, omitted from Kotlin.

| Screen | Before | After |
|---|---:|---:|
| Dashboard | 45.62% | 98.06% |
| Logcat | 51.15% | 94.64% |
| Tools (earlier layout) | 51.73% | 95.69% |
| Permissions, basic | 53.97% | 96.87% |
| Permissions, advanced | No previous step | 95.19% |

The score is 100 × (1 − mean absolute RGB channel difference / 255) over full screenshots. The status bar, live logs and varying glow are included. Scores are not a measure of functional coverage. None reached 99%. Screenshots and log content are kept local.

## Scope and remaining differences

- Dashboard now uses a three-tab shell, device header, state rows and command card. The Kotlin diagnostics dialog, fixed port, static glows and single ping differ from Flutter. Automatic pairing and first-run onboarding are pending.
- Logcat uses a live text stream, minimum severity filters, search, pause, auto-scroll, copy and clear. Log lines and wrapping vary by process. The filter matches text, including tag and PID. Regular expressions are not supported.
- Tools opens directly without payment. The permission notice uses different guidance. Android settings shortcuts handle actions such as demo mode and dark theme. Additional scale and overlay controls remain available below the Flutter controls.
- The permissions sheet preserves the current tab. Card text, icons, checklist and confirmation dialog differ. Direct grants, device-wide setting changes, older Android releases and alternative font sizes were not tested.

The debug APK built from a clean export of the Git tree. All 19 existing unit tests passed. Manual checks covered tab navigation, opening Tools without payment, Logcat pause and severity filtering, setup step changes, skip confirmation and returning to the Dashboard.

Final debug lint completed with 0 errors and 40 warnings.


## Tools update

The Tools tab now intentionally diverges from the earlier Flutter screenshot. Its previous similarity score does not describe the current screen. Restricted switches were replaced with offline tools and explicit Android settings shortcuts. No privileged grants were made during verification.

On the same emulator, the Deep Link Tester opened Chrome for an HTTPS link and reported a missing handler for an unregistered custom scheme. Stay Awake acquired the foreground window hold, kept it across tab switches and released it when switched off. The system timeout and plugged-in setting remained unchanged. The emulator already had a long timeout, so verification checked the window hold rather than waiting for the display to sleep.

Device and network reports rendered. Manual checks included 24 dp producing 63 px at 420 dpi, formatting sample JSON, encoding Base64 and URL text, converting Unix seconds, and generating a UUID. Developer Options, Display, Text & display size and App Info opened Android settings. Settings availability can vary on other devices.

## Wireless setup and release verification

The wireless guide replaces the fixed-port card. On the Android 17 emulator, both launch points opened the guide. Switching between QR, terminal, Connect and Help worked. The Connect tab survived a trip to Developer Options while the entered address cleared. Port 70000 was rejected. A documentation-only IPv4 endpoint with port 38123 generated the expected command and copy feedback. No real computer pairing or network connection was attempted.

The debug and unsigned release builds completed. All 19 existing unit tests passed and debug lint reported 0 errors and 49 warnings. R8 emitted mappings for the app package. A temporary release variant using a separate application ID and local debug signing launched and navigated through the console on the emulator. It was removed after verification. This check covered release configuration and functionality, not penetration testing or resistance to code recovery.
