# Version 0.7.0 verification

- assembleDebug, testDebugUnitTest, lintDebug: passed on the final source.
- 55 tests passed with no failures, errors or skipped tests.
- Lint: 0 errors, 20 warnings. Remaining warnings include hidden audio APIs, programmatic view constructors, localization, fixed physical-edge positioning, and service lifecycle references. See the attached diagnostics.
- APK: app.volumestyles, versionCode 7, versionName 0.7.0.
- APK signature verified and matches v0.6.0 for in-place updates.
- APK SHA-256: 17CB75C9D79E12FDD11EBB59A07FA710FDB80094359192B2F303F3B370656672
- Active-app tests reproduce YouTube-to-Facebook placement, legacy migration, future apps, simultaneous playback, pause fallback, duplicate filtering and slot movement.
- Audio bridge tests verify muted STARTED players remain active, PAUSED players are distinct, shared-player activity aggregates, gains are independent and restore correctly.
- Theme tests verify System/Light/Dark/AMOLED behavior and independence from all panel styles.
- Separate pages retain the current page/scroll position through preference changes. Top enable switch remains visible on every page.
- No Android device is connected. Phone visual/touch, permission lifecycle, app switching, sound modes, actual audio control, haptics and blur availability remain unverified on hardware.
- Blur is Android 12+ only, off by default, and falls back automatically when disabled by the system. Animations follow the system setting.