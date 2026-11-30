# Prototype 0.8.2 verification

- Final assembleDebug, testDebugUnitTest and lintDebug passed.
- 110 tests passed, with no failures, errors or skips.
- Lint: 0 errors, 21 warnings; remaining warnings are included in the diagnostics asset.
- APK: app.volumestyles, versionCode 10, versionName 0.8.2.
- APK signature verified and matches v0.8.1 for in-place updates.
- APK SHA-256: 0E35275254D42D1AB19A078C6215D6C0D5F34A781B5AA5AE5E42C9FC9C8B976A
- Input policy tests cover ACTION_OUTSIDE, down events beyond each edge, owned drags, ignored padding, cross-axis scrolling and exact painted endpoints.
- Recent-position tests verify First moves only the recent app to the first expanded position, with the main slider still pinned before it; Default preserves ordering.
- Audio-mode tests cover cellular/communication and redirected modes, normal/ringing/screening exclusions, temporary Call main selection and restoration of the configured main stream.
- Total-position tests verify distinct app-grid levels, real native-level caps, endpoint inclusion, fixed streams, nonzero call minima, off-grid monotonic key adjustment and normal Android behavior when disabled.
- Mode icons crossfade/scale for 140 ms; expanded selected-mode pulse uses 70/80 ms phases. General/system animation settings are respected.
- Collapse is below the sliders; landscape layout reserves footer space.
- The call detector polls Android audio mode independently of Shizuku connectivity, without requesting phone-state permission.
- All five existing license/notice assets were verified in the APK. Original code remains MIT; third-party terms are retained.
- No phone is connected. Outside-touch routing through Android, real slider gestures/scrolling, carrier/VoIP/Bluetooth call routing and mode-animation appearance still require device testing.
- This remains a 0.x test prerelease; 1.0 is reserved for the first user release.