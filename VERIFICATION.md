# Version 0.8.0 verification

- Final assembleDebug, testDebugUnitTest and lintDebug passed.
- 69 tests passed, with no failures, errors or skips.
- Lint: 0 errors, 20 warnings. Diagnostics retain compatibility/localization/programmatic-view warnings.
- APK identity: app.volumestyles, versionCode 8, versionName 0.8.0.
- APK signature verified and matches v0.7.0 for in-place updates.
- APK SHA-256: C2FA5797297478F2B5945768818D6B6D0C4A29C2B4C9D8B9DAB4D6F662F35D5E
- Regression cases cover exactly one recent app, no polling/time expiry, history seeding after service restart, concurrent audio grouping, blur strength 0-80, edge bounds, removed styles and distinct fill/rail profiles.
- Existing native-audio tests still cover muted STARTED playback, pause recovery, shared audio players and independent gain restoration.
- Button/slider alignment uses the same main-column width for all vertical sizes. Expanded app/system controls reserve equal icon slots.
- Seven selectable styles retain stable IDs; old Midnight/Paper/Aurora selections fall back to Android 12 / Monet.
- Blur strength applies live without closing the preview. Hardware acceleration, availability callbacks, translucent surfaces and a dim fallback are configured.
- Android can still suspend blur during power saving or certain video playback. The app reports this and reapplies blur when available; it cannot override system restrictions.
- OxygenOS/Xiaomi primary screenshots and Volume++ reference images were visually reviewed. OEM-inspired styles remain adaptations rather than exact OEM components.
- No Android device is connected. Visual alignment, actual audio switching, real service lifecycle, sound-mode changes, blur availability and touch/haptic behavior still require phone testing.
- Six focused commits separate audio behavior, style/button rendering, alignment/placement, blur handling, regression coverage and release documentation.