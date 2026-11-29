# Version 0.4.0 verification
- APK build and Android lint completed successfully.
- 26 regression tests passed: audio engine, session roster, geometry, positioning, visibility, haptic timing and all style choices.
- Tests include paused playback with nonzero gain, app/system mute, reset, profile isolation, session retention, duplicate prevention, bounded history, compact widths and stream fallback.
- APK signature verified and matches version 0.2.0. Install over the existing app to retain data.
- SHA-256: A7FD1A0735CBC923FB0B48E9AC5AA281496BDD47AB4C60EDF89F35238DD2E40C
- New features: ten visual style cards; source-referenced geometry; OxygenOS, Nothing dots and glass-inspired options; compact/balanced/large sizing; left/right and height/edge positioning; per-system-slider visibility; optional haptics; bottom expand and close controls; guided first-launch permission setup with disabled Granted buttons.
- Do Not Disturb access is optional setup. Mode changes denied by Android are handled with an explanation.
- Physical-device appearance, first-launch settings flow, permission revocation, touch targets, vibration strength and rotations still need phone testing. No Android device was connected. Glass is a painted visual theme, not background capture/refraction. OEM-inspired styles are adaptations; see THIRD_PARTY_NOTICES.md.
- Reference repositories and adaptations are documented in THIRD_PARTY_NOTICES.md and the in-app Style references screen. The Volume++ MIT license is packaged in assets. No OEM binaries or Blurify renderer/shaders are included. Intentional package-visibility diagnostic suppression remains documented in AndroidManifest.xml.