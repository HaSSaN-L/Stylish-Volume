# Stylish Volume

A customizable Android volume panel with optional automatic per-app volume control.

[Download v0.9.3 APK](https://github.com/HaSSaN-L/Stylish-Volume/releases/download/v0.9.3/Stylish-Volume-0.9.3-debug.apk) · [Releases](https://github.com/HaSSaN-L/Stylish-Volume/releases) · [Changelog](CHANGELOG.md) · [Contributing](CONTRIBUTING.md)

Current version: **0.9.3 (beta)**.

![Stylish Volume icon and example themed colors](artwork/icon-preview.png)

## Features

- Seven panel styles inspired by One UI, Android 11/12/15, OxygenOS, Nothing, and HyperOS.
- Compact controls that expand to show media, ring, notification, alarm, system, call, and app volumes.
- Optional per-app volume: automatically detects playing apps and keeps one recent app visible. Saved levels return when you re-enable the feature.
- Current volume numbers inside sliders, customizable volume positions, and a selectable main control.
- Horizontal or vertical sliders with adjustable size, screen side, position, and control order.
- Independent app and panel themes, AMOLED options, wallpaper colors, and a themed launcher icon.
- Separate compact/extended blur switches, widths, strengths, previews, and reset controls; optional haptics and animations.
- Local crash and issue logs with copy, share, and clear controls.

The top switch turns the app on or off. Turning it off stops the panel and mixer, restores app gain, and keeps your settings.

## Install and set up

1. Download the APK from [Releases](https://github.com/HaSSaN-L/Stylish-Volume/releases) and install it.
2. Open Stylish Volume and follow the setup prompts for the floating panel, notifications, and volume-button handling.
3. For per-app volume, start [Shizuku](https://shizuku.rikka.app/guide/setup/) or [Sui](https://github.com/RikkaApps/Sui), grant Stylish Volume access, and enable **Volume controls → Per-app volume**.
4. Enable Stylish Volume, play media, and press a volume button. Expand the panel to access additional controls.

For system sliders alone, turn **Per-app volume** off; Shizuku is not required.

On some Android versions, sideloaded apps require **App info → Allow restricted settings** before accessibility can be enabled. Do Not Disturb access is optional and may be needed for Sound/Vibrate/Silent changes. Non-root Shizuku generally needs restarting after a reboot.

Install updates over the existing app to retain settings. Published APKs currently use debug signing.

## Compatibility

| Feature | Requirements |
| --- | --- |
| Custom volume panel | Android 8.0+ / API 26+ |
| Per-app volume without root | Android 13+ with Shizuku; device support varies |
| Per-app volume on Android 8–12 | Root-started Shizuku or Sui; experimental |
| App/panel wallpaper colors | Android 12+ |
| Themed launcher icon | Android 13+ and a compatible launcher with Themed icons enabled |
| Native background blur | Android 12+ with device/system support; a local frosted fallback is used when unavailable |

Per-app volume relies on hidden Android audio APIs, which can vary by manufacturer and Android version. It adjusts app gain relative to shared media volume; it does not override audio focus or force apps to play together. Apps sharing an Android UID share a level.

Saved levels are reapplied periodically, so a saved mute is not a guarantee of silence at the instant playback starts. Some devices also link ring and notification volume. OEM-inspired styles are independent adaptations.

## Report an issue

Open an [issue](https://github.com/HaSSaN-L/Stylish-Volume/issues) with your app version, phone model, Android version, and steps to reproduce.

For crashes, audio problems, or blur issues, open **Diagnostics → Copy logs / Share logs**. Java crash details are saved for the next launch; Android 11+ process-exit information is included when available. Review the log before posting it publicly. Screenshots help with visual issues.

## Privacy and permissions

The app has no internet or audio-recording permission, ads, accounts, or analytics. Settings and diagnostic logs stay on the phone. Logs are shared only when you choose to copy or share them through Android.

Overlay access displays the panel. Accessibility handles volume keys without reading screen contents. Notifications show the running service, and optional Do Not Disturb access supports sound-mode changes. Package visibility maps active audio apps to their names and icons. Shizuku/Sui supplies privileged access only for per-app mixing.

## Build from source

Requirements: **Java 17**, **Android SDK 35**, and the SDK location configured in `ANDROID_HOME` or an untracked `local.properties` file. The Gradle wrapper downloads the required Gradle version.

```sh
./gradlew assembleDebug testDebugUnitTest lintDebug
```

Windows:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`. Signing keys, credentials, SDK paths, caches, and build outputs must stay outside Git. See [Contributing](CONTRIBUTING.md) for development and bug-report guidance.

## License and credits

Original Stylish Volume code is licensed under the [MIT License](LICENSE).
Third-party components and reference adaptations retain their own licenses;
see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
Full bundled license texts are available in **About → Open-source licenses**.
