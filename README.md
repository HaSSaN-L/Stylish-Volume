# Stylish Volume

An original native Android app with ten reference-based panel themes and automatic per-app media volume through Shizuku / Sui. Minimum Android version: 8 (API 26). Android 13+ supports Shizuku/root; Android 8–12 requires root and is experimental. This is a sideloadable prototype, not a store release.

## Install and enable

1. Install VolumeStyles-0.2.0-debug.apk on your phone.
2. Install Shizuku from https://shizuku.rikka.app/download/ and start it using wireless debugging or root. Root users can use Sui instead: https://github.com/RikkaApps/Sui.
3. Open Stylish Volume and select Connect Shizuku / Sui. Approve its access request.
4. Allow the floating panel when prompted by its setup button.
5. Optionally enable Stylish Volume buttons in Android Accessibility settings to open the custom panel with volume keys. For a sideloaded app Android may first require App info > menu > Allow restricted settings.
6. Enable Automatic app mixer once. Start media in another app. Its slider appears automatically, without adding it to a list. Adjust it directly from the floating panel or the live mixer.

Stylish Volume supports root through Shizuku's root startup mode or Sui; it does not contain a separate direct-su backend. Non-root Shizuku usually needs restarting after reboot. Reopen Stylish Volume after restarting it. The app deliberately does not start itself at boot.

## Included

- Midnight, Paper, Aurora, One UI inspired, Pixel inspired, Oxygen inspired, and Material You panel styles.
- Automatic discovery of active media/game players, grouped by Android UID.
- Native player volume multipliers, without audio capture or a replay pipeline.
- Saved app levels, resolved by package name on each connection.
- System media volume slider and per-app relative sliders, 0-100%.
- Optional volume-key accessibility service with no screen-content retrieval.
- Persistent foreground notification with a Turn off action.
- Best-effort reset to a neutral multiplier when disabled. A privileged-service watchdog resets touched players after about ten seconds without a client heartbeat, provided that service remains alive.
- No app network permission, ads, account, analytics, or audio recording.

## Practical limits

- This is not guaranteed universal support. It relies on hidden Android APIs that manufacturers and Android updates can change. Android 8–12 is an experimental root-only path; Android 7 and earlier are excluded.
- A successful native API call cannot prove the audio hardware/player honors it. Unsupported player proxies and API failures are surfaced where detectable; physical listening tests are still required.
- Detection and reapplication run about every 700 milliseconds. New playback can briefly use its prior level before the saved multiplier is applied. This is not an immediate-start mute guarantee.
- These are multipliers relative to the shared system media volume. They do not boost above the system volume or override the source app's own gain.
- This does not force simultaneous playback or bypass Android audio-focus rules. Another app may still pause when a second app starts audio.
- Apps that share a UID share one slider/level. Work-profile and other Android-user audio is not modified.
- Calls, alarms, notifications, and accessibility audio are excluded from per-app control. Volume-key handling yields during calls/communication mode.
- Switching the feature off clears our active attenuation but retains saved preferences. Abruptly killing Shizuku/root processes may prevent cleanup. If needed, restart the source app's playback.
- Manufacturer battery management can stop the app. The interface shows connection failures and retries while the foreground service remains running.
- A foreground notification, overlay access, and optional accessibility access are disclosed in setup. Store publication would need separate review of foreground-service, package-visibility, and accessibility policies.

## Build

Open this project in Android Studio with Java 17 and Android SDK 35, or run:

    gradlew.bat assembleDebug lintDebug

The project uses Android Gradle Plugin 8.9.2, Gradle 8.11.1, and Shizuku API/provider 13.1.5. No third-party app source was copied. The audio approach is informed by Android's platform sources and the published architecture of VolumeManager.

References:
- https://github.com/RikkaApps/Shizuku-API
- https://github.com/yume-chan/VolumeManager#how-does-it-work
- https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/media/java/android/media/AudioPlaybackConfiguration.java
- https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/media/java/android/media/PlayerProxy.java

## Device acceptance checklist

Not executed here: no connected Android device was available.

- Enable Shizuku using wireless debugging, grant permission, and enable the mixer.
- Play media; confirm the app appears without manual selection. Stop it; confirm it disappears.
- Lower its slider; confirm listening volume changes while the system media slider stays unchanged.
- Where two apps permit simultaneous playback, verify independent gains with both playing.
- Restart a source app and verify its saved level returns within the polling interval.
- Test all three styles, floating-panel dismissal, long lists, rotation, large text, and volume keys.
- Confirm a voice call keeps normal volume handling and excluded audio is not attenuated.
- Disable the feature and confirm touched players return to a neutral multiplier.
- Kill only the client app and confirm the living privileged service's watchdog restores gain after about ten seconds.
- Stop Shizuku; confirm connection loss is visible. Restart it and confirm reconnection.
- Repeat with root-started Shizuku or Sui, Bluetooth, wired audio, and manufacturer-specific Android builds.
## Version 0.2.0

Material You is the default. Monet wallpaper colors work on Android 12+, with automatic light/dark colors and an optional wallpaper-color switch. Older Android uses fallback colors.

New original OS-inspired controls: One UI vertical capsules, Pixel thick horizontal tracks, Oxygen slim vertical controls, and Material You large horizontal tracks. These are not manufacturer components.

Muted STARTED players remain visible. Saved app levels of 0% retain a recovery slider even when no player exists. Raising a saved level applies when playback is available. System media volume 0 retains previously detected apps until the media stream is unmuted.

Holding a volume rocker repeats every 75 ms after a 350 ms initial delay. Native repeat events do not add duplicate changes. Releasing the key or interrupting accessibility cancels repetition.

Install this APK over version 0.1.0. The signing certificate is checked during packaging. The privileged service version is bumped so the old audio service is replaced.

Audio regression tests cover zero-gain visibility/unmute, system-muted started players, paused muted recovery, released players, profile isolation, independent levels, and reset. Phone testing of audio, visual layout, Monet, and the physical volume rocker is still required.
## Version 0.3.0

- Floating panel opens with one main slider. Use + to expand and - to collapse.
- Horizontal compact width: 280dp; vertical compact width: 96dp. Expanded controls scroll.
- Slider direction is independent from panel style. Choose Horizontal or Vertical in the app.
- Choose the main stream: Media, Ring, Notifications, Alarm, System, or Call. The volume rocker follows this choice while the custom panel service is active and the device is not in a call.
- Expanded panel includes every system stream plus detected app sliders. Some manufacturers link ring and notification streams.
- Sound mode is at the top: the compact button cycles Sound/Vibrate/Silent; expanded mode has separate buttons.
- Android may require Do Not Disturb access for silent/ring transitions. Grant this through the optional setup button. Failed changes are explained rather than crashing.
- Paused players with nonzero gain stay controllable. A session roster retains up to 24 recent apps even when their player disappears. It clears when the mixer service restarts.
- Existing zero-volume recovery controls and per-app saved levels remain.
- Install over 0.2.0. Runtime testing on a physical phone remains required.
## Version 0.4.0

- Horizontal style cards with drawn, non-interactive previews and a selected border.
- Sourced Android 11, Android 12 and Android 15 slider geometries from Volume++; One UI community pill geometry from SuperShade. See THIRD_PARTY_NOTICES.md and the in-app Style references button. No unofficial APKs or OEM assets are used.
- Compact, Balanced and Large size presets.
- Left/right docking, vertical screen percentage, and distance from edge. The outer panel scrolls when needed and is measured/clamped to available screen size.
- Individual extra system-stream visibility switches. The selected main stream cannot be hidden.
- Optional Off / Light / Strong haptics, rate-limited and respecting the system touch-vibration setting.
- Expand/collapse and close actions are together in the bottom footer.
- Guided first-launch setup. Granted permission buttons are disabled, with actual access rechecked while the app is visible. Revoked access re-enables the relevant button.
- Permission setup covers notifications, Shizuku/Sui, overlay, accessibility volume buttons, and optional Do Not Disturb policy access. It never silently grants elevated access.
- Existing per-app levels, paused-app retention, selected main stream, and physical rocker handling are retained.
- Physical-phone checks are still required for appearance, accessibility permission lifecycle, vibration hardware, positioning across rotation, and manufacturer-specific controls.
OxygenOS remains a separate reference-based inspired style. Its native renderer is not reproduced by the open-source hooks; the approximation is documented in THIRD_PARTY_NOTICES.md.
Two further sourced visual adaptations: Nothing dots (Amply screenshot reference) and HyperOS glass (Blurify visual reference only; its noncommercial renderer is not reused). The glass style is painted; it does not sample/capture background screens.
## Version 0.5.0
Rebrand the application, notification, accessibility and setup as Stylish Volume. Package identity, saved preferences and update signer are retained. Build/lint and 26 tests passed.