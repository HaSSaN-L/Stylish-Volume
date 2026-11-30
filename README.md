# Stylish Volume

A native Android volume panel with automatic per-app mixing, visual style previews and compact controls.

Prototype / debug builds. Previously named **Volume Styles**. Install updates over the previous app to keep settings.

[Current test build](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.9.2) | [All releases](https://github.com/HaSSaN-L/Stylish-Volume/releases) | [Changelog](CHANGELOG.md) | [Third-party notices](THIRD_PARTY_NOTICES.md)

All 0.x builds are prototypes. **1.0 is reserved for the first user release and has not been released.**

## Features

![Approved icon and themed examples](artwork/icon-preview.png)

- Approved adaptive app icon: two white slider bars, a red accent and a speaker above them. Includes a monochrome layer for Android 13+ [Themed icons](https://developer.android.com/develop/ui/compose/system/icon_design_adaptive) on supported launchers. Enable Themed icons in Wallpaper & style to follow your wallpaper palette; otherwise the normal icon stays black, white and red. Notification artwork also follows the new design.

- Optional Per-app volume switch in Volume controls. When enabled, automatically discovers media apps through Shizuku, root-started Shizuku or Sui. Turning it off restores player gains, hides app sliders and keeps saved app levels; system sliders keep working without Shizuku. Existing installations keep per-app volume enabled until changed.
- Saved per-app relative volume. Show every playing app and only one recent app; the recent control has no timeout and survives service restarts until another app replaces it.
- Persistent top enable/disable switch. Turning it off stops the panel and mixer, restores app gain, and keeps preferences.
- Expand sits below the main slider and points inward (left on the right edge, right on the left edge). When expanded, Collapse shares the bottom playback-status row, sits at the physical screen edge and points outward. Tap elsewhere to dismiss.
- Volume responds to taps on the track or thumb and deliberate drags. Labels and empty padding do not change the level, and cross-axis swipes can scroll the panel.
- Expanded media, ring, notification, alarm, system, call and app sliders. Current numbers appear inside the slider tracks instead of outside: native system levels and app volume from 0-100. Thin line and dotted styles use an in-slider value badge. Stream/app icons remain with the labels; values stay accessible.
- Choose the main stream and the stream adjusted by volume keys.
- Automatically show Call as the main control during cellular/VoIP audio-call modes, then restore the saved main stream. Volume keys target the call stream during the call; no phone-state permission is needed.
- Choose 2-101 total slider positions, including both endpoints. App sliders use the chosen count; system sliders cap it to their real native levels. Volume buttons follow this grid. Turn custom positions off for normal Android levels.
- Sound-mode changes use a short icon fade/scale, with a small selected-mode pulse. General/system animation settings are respected.
- Sound, Vibrate and Silent controls with guarded permission handling.
- Seven panel styles: One UI inspired, Android 15, Android 11, Android 12, OxygenOS inspired, Nothing dots and HyperOS glass inspired. Midnight, Paper and Aurora have been removed; old selections fall back to Android 12.
- Style-specific mode and expand buttons share the main slider's column. Previews show both the slider and its buttons.
- Distinct Ring (ringing phone) and Notifications (bell) icons, plus official Google Material mode icons use a consistent 24-unit viewport, centered within each style's face and ripple mask.
- Distinct slider geometry: slim One UI rail, Android 11 line/thumb, Android 12 capsule over a stick, Android 15 full pill track, flat-filled OxygenOS, Nothing dots and a broad translucent HyperOS rail.
- Independent app themes: System, Light, Dark, Pure Black and Nothing (AMOLED black, white text and red fallback accents).
- Separate app/panel wallpaper-color switches on Android 12+, including Nothing app accents and every panel style. With panel wallpaper colors off, Android 11/12/15 use neutral light/dark palettes and One UI shares consistent slider, value and button colors. Fills, rails and glass tint use Android Wallpaper & style colors and refresh when the system palette changes; older versions use fallback palettes.
- Optional rounded local blur on supported Android 12+ devices. Independent Blur panel and Blur extended panel switches, widths and strengths. Width adds 0-16 dp on each side. Minimum follows the visible slider rails and icon faces rather than empty layout columns, with a small border. It follows visible controls during rail scrolling; height and control sizes stay fixed. Strength adjusts softness from 0-80 dp. Each control has matching live preview. Strength updates immediately while dragging and changes both native radius and frost opacity. Two full-width buttons preview compact or extended blur temporarily even when saved switches are off; hide or normal volume-key use clears the override. Reset all blur settings restores both switches off, widths 0, strengths 16 and animation on, clearing old blur keys without touching other settings. Existing positive area choices become extra width; negative choices stop at the new minimum. Shared Animate blur respects system animation settings. Unsupported blur uses a local frosted fallback; the rest of the screen stays clear.
- Subtle optional opening/expansion animations that respect Android's animation setting.
- Horizontal or vertical controls; Compact, Balanced and Large width presets, plus independent 96-320 dp vertical slider height.
- Left/right placement, vertical position and 0-64 dp distance from the edge. Narrower vertical panels sit closer to the edge by default.
- Adaptive placement uses current display bounds, system bars and cutouts. Rotation/resizing reclamps the window and shortens vertical tracks as needed without overwriting your saved height.
- Individual extra system-slider switches and saved ordering with up/down arrows. The main slider stays first. One playing app uses the Active audio app slot; multiple playing apps group immediately after the main slider. No package-by-package setup is needed.
- Recent app position: Default follows normal ordering; First places the single recent app immediately after the main slider, ahead of other expanded controls.
- An explicit haptics on/off switch with Light, Medium and Strong intensity; feedback is rate-limited and respects touch-vibration settings. Existing Light/Strong preferences are preserved.
- Diagnostics page with Copy logs, Share logs and Clear logs. Java crash details survive restarts; the next launch opens a crash notice and keeps the panel off to avoid repeated crashes. Reports include device/app information, selected settings, recent app errors and Android 11+ process-exit history where available. Logs are bounded and stored privately; sharing uses the Android share sheet with a read-only text attachment. No automatic upload, account, paid service, storage permission, saved app-volume list or full system logcat collection.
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
| Active calls | Automatic Call main slider and call-stream key adjustments in Android cellular/communication audio modes |

Hidden Android audio APIs can change across manufacturers and Android versions. No universal device compatibility is claimed.

App sliders multiply gain relative to shared media volume. They do not force simultaneous playback or bypass audio focus. Apps sharing a UID share a level. Discovery/reapplication runs about every 700 ms, so saved mute is not an immediate-start silence guarantee.

Some phones link ring and notification volume. The glass style is painted; optional system blur is a separate effect and can be unavailable on some devices or in power-saving mode. No screenshots are captured. OEM-inspired styles are independent adaptations rather than OEM components.

## License

Original Stylish Volume code is available under the [MIT License](LICENSE).
Bundled third-party components retain their own terms; see the concise
[third-party notices](THIRD_PARTY_NOTICES.md). Full license texts are included in
the APK under **About > Open-source licenses**.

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
| [0.8.1](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.8.1) | Material mode icons, optional animated panel-only blur, side collapse, adaptive landscape and licensing | Build/lint and 89 tests |
| [0.8.2](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.8.2) | Outside dismissal, deliberate slider input, recent position, bottom collapse, auto call control and step size | Build/lint and 110 tests |
| [0.9.2](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.9.2) | Persistent crash and issue logs with copy and share | Build/lint and 187 tests |
| [0.9.1](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.9.1) | Current volume numbers inside every slider style | Build/lint and 173 tests |
| [0.9](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.9) | Approved launcher icon with Monet themed-icon support | Build/lint and 173 tests |
| [0.8.12](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.8.12) | Live strength updates, working previews and blur reset | Build/lint and 173 tests |
| [0.8.11](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.8.11) | Narrower blur around visible sliders and icons | Build/lint and 162 tests |
| [0.8.10](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.8.10) | Width-only blur adjustment with a panel/icon border minimum | Build/lint and 160 tests |
| [0.8.9](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.8.9) | Negative blur areas for a tighter backdrop without clipping controls | Build/lint and 160 tests |
| [0.8.8](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.8.8) | Separate blur area sizes and strengths with local previews | Build/lint and 157 tests |
| [0.8.7](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.8.7) | Independent blur switches and optional per-app volume | Build/lint and 148 tests |
| [0.8.6](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.8.6) | Neutral Android palettes, consistent One UI colors and expanded-only blur | Build/lint and 134 tests |
| [0.8.5](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.8.5) | Inward expand arrow and bottom status-row collapse | Build/lint and 127 tests |
| [0.8.4](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.8.4) | Edge-side collapse arrow, working wallpaper palettes and distinct alert icons | Build/lint and 127 tests |
| [0.8.3](https://github.com/HaSSaN-L/Stylish-Volume/releases/tag/v0.8.3) | Consistent footer arrows, track alignment and Medium haptics | Build/lint and 117 tests |

Each release includes an APK, SHA-256 checksum, source snapshot and available diagnostics. Recent versions still need physical-phone checks for appearance, permission lifecycle, rotation, haptics and manufacturer behavior.

## History and credits

No original Git commits existed in the workspace. The initial v0.1.0-v0.5.0 source archives were imported as one commit per version, with matching annotated tags. Later versions use normal development commits. Commits and releases were created during publication, without backdating. The historical APKs and source snapshots remain unchanged; older versions retain the Volume Styles name.

A separate documentation commit adds this README and changelog. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for reference projects, adaptations and retained notices.
