# Stylish Volume

A native Android volume panel with automatic per-app mixing, visual style previews and compact controls.

Prototype / debug builds. Previously named **Volume Styles**. Install updates over the previous app to keep settings.

[Latest APK](https://github.com/HaSSaN-L/Stylish-Volume/releases/latest) | [All releases](https://github.com/HaSSaN-L/Stylish-Volume/releases) | [Changelog](CHANGELOG.md) | [Style sources](THIRD_PARTY_NOTICES.md)

## Features

- Automatically discovers media apps through Shizuku, root-started Shizuku or Sui.
- Saved per-app relative volume. Show every playing app and only one recent app; the recent control has no timeout and survives service restarts until another app replaces it.
- Persistent top enable/disable switch. Turning it off stops the panel and mixer, restores app gain, and keeps preferences.
- Compact main slider with one bottom expand/collapse icon. Tap outside to dismiss; there is no bottom close button or outer collapsed-card background.
- Expanded media, ring, notification, alarm, system, call and app sliders.
- Choose the main stream and the stream adjusted by volume keys.
- Sound, Vibrate and Silent controls with guarded permission handling.
- Seven panel styles: One UI inspired, Android 15, Android 11, Android 12 / Monet, OxygenOS inspired, Nothing dots and HyperOS glass inspired. Midnight, Paper and Aurora have been removed; old selections fall back to Android 12 / Monet.
- Style-specific mode and expand buttons share the main slider's column. Previews show both the slider and its buttons.
- Distinct slider geometry: slim One UI rail, Android 11 line/thumb, Android 12 capsule over a stick, Android 15 full pill track, flat-filled OxygenOS, Nothing dots and a broad translucent HyperOS rail.
- Independent app themes: System, Light, Dark, Pure Black and Nothing (AMOLED black, white text and red accents).
- Separate app/panel wallpaper-color switches on Android 12+, with fallback palettes on older versions.
- Optional soft expanded-panel surface and native background blur on supported Android 12+ devices. Adjust blur continuously from 0-80 dp with a live preview. Android can disable blur during power saving or some video playback; live status and a dim fallback handle that case. Blur is off by default.
- Subtle optional opening/expansion animations that respect Android's animation setting.
- Horizontal or vertical controls; Compact, Balanced and Large width presets, plus independent 96-320 dp vertical slider height.
- Left/right placement, vertical position and 0-64 dp distance from the edge. Narrower vertical panels sit closer to the edge by default.
- Individual extra system-slider switches and saved ordering with up/down arrows. The main slider stays first. One playing app uses the Active audio app slot; multiple playing apps group immediately after the main slider. No package-by-package setup is needed.
- An explicit haptics on/off switch with separate Light/Strong intensity; feedback is rate-limited and respects touch-vibration settings.
- Guided first-launch setup with live, disabled Granted buttons.
- Separate pages for app appearance, panel style, layout, controls, feedback, permissions and the live mixer.

## Installation

1. Download the latest Stylish-Volume APK from [Releases](https://github.com/HaSSaN-L/Stylish-Volume/releases).
2. Install it over an existing version to retain preferences.
3. Start [Shizuku](https://shizuku.rikka.app/download/) through wireless debugging or root, or use [Sui](https://github.com/RikkaApps/Sui).
4. Open Stylish Volume and complete audio, overlay and volume-button setup.
5. Android may require **App info > Allow restricted settings** before enabling accessibility on a sideloaded app.
6. Optionally grant Do Not Disturb policy access for sound-mode transitions.
7. Enable the mixer, play media and press a volume key. Expand for app controls.

On non-root devices Shizuku generally needs restarting after reboot. Reopen Stylish Volume afterwards.

## Compatibility

| Item | Support |
| --- | --- |
| Minimum Android | Android 8 / API 26 |
| Non-root independent app volume | Android 13+ through Shizuku |
| Android 8-12 app mixing | Experimental; root required |
| Wallpaper colors | Android 12+ |
| Compile / target SDK | Android 15 / API 35 |
| Active calls | Normal Android key handling takes priority |

Hidden Android audio APIs can change across manufacturers and Android versions. No universal device compatibility is claimed.

App sliders multiply gain relative to shared media volume. They do not force simultaneous playback or bypass audio focus. Apps sharing a UID share a level. Discovery/reapplication runs about every 700 ms, so saved mute is not an immediate-start silence guarantee.

Some phones link ring and notification volume. The glass style is painted; optional system blur is a separate effect and can be unavailable on some devices or in power-saving mode. No screenshots are captured. OEM-inspired styles are adaptations with [documented references and limits](THIRD_PARTY_NOTICES.md).

## Privacy and permissions

No internet or audio-recording permission, ads, account or analytics. Settings stay on the phone. Overlay, accessibility, notifications and optional sound-mode access are explained during setup. Shizuku/Sui is needed for privileged app mixing.

## Build

Use Java 17 and Android SDK 35:

    ./gradlew assembleDebug testDebugUnitTest lintDebug

Windows:

    .\gradlew.bat assembleDebug testDebugUnitTest lintDebug

The APK is produced under app/build/outputs/apk/debug/.

Build tools: Android Gradle Plugin 8.9.2, Gradle 8.11.1, Shizuku API/provider 13.1.5.

These are debug-signed prototypes. Signing keys, credentials, local SDK paths and build caches are excluded. Production signing and store distribution have not been set up.

## Releases and validation

| Version | Main change | Recorded checks |
| --- | --- | --- |
| [0.1.0](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.1.0) | Initial automatic mixer and custom panel | Build/lint; user confirmed operation with root-started Shizuku |
| [0.2.0](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.2.0) | Material You, mute recovery, held keys | Build/lint and 6 tests |
| [0.3.0](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.3.0) | Compact panel, system controls, pause retention | Build/lint and 14 tests |
| [0.4.0](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.4.0) | Style references, previews, customization, setup | Build/lint and 26 tests |
| [0.5.0](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.5.0) | Stylish Volume branding and compatible update | Build/lint and 26 tests |
| [0.6.0](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.6.0) | Clear floating panel, ordering, main-control clarity, haptic toggle and custom height | Build/lint and 36 tests |
| [0.7.0](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.7.0) | Settings pages, independent AMOLED themes, active-app slot, icon controls, blur and motion | Build/lint and 55 tests |
| [0.8.0](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.8.0) | Themed aligned buttons, one persistent recent app, grouped active apps, distinct rails and live blur | Build/lint and 69 tests |

Each release includes an APK, SHA-256 checksum, source snapshot and available diagnostics. Recent versions still need physical-phone checks for appearance, permission lifecycle, rotation, haptics and manufacturer behavior.

## History and credits

No original Git commits existed in the workspace. The initial v0.1.0-v0.5.0 source archives were imported as one commit per version, with matching annotated tags. Later versions use normal development commits. Commits and releases were created during publication, without backdating. The historical APKs and source snapshots remain unchanged; older versions retain the Volume Styles name.

A separate documentation commit adds this README and changelog. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for reference projects, adaptations and retained notices.
