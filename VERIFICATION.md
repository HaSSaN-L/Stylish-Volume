# Version 0.3.0 verification
- APK build and Android lint completed successfully.
- 14 regression tests passed: seven audio-engine tests and seven roster/layout/options tests.
- Tests include paused playback with nonzero gain, app/system mute, reset, profile isolation, session retention, duplicate prevention, bounded history, compact widths and stream fallback.
- APK signature verified and matches version 0.2.0. Install over the existing app to retain data.
- SHA-256: 2FBCB845768BCEA5693F7E113C776E228B57959663B1C5FD1944B5719CA18642
- New features: compact expandable panel; independent slider orientation; selectable main stream and rocker target; expanded ring, notification, media, alarm, system and call controls; Sound/Vibrate/Silent mode controls.
- Do Not Disturb access is optional setup. Mode changes denied by Android are handled with an explanation.
- Physical-device layout, mode changes, selected-stream hardware keys and resumed playback still need phone testing.
- Intentional package-visibility diagnostic suppression remains documented in AndroidManifest.xml.