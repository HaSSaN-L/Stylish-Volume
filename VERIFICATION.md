# Version 0.9.1 checks

- assembleDebug, testDebugUnitTest and lintDebug passed on final source.
- 173 existing tests passed with no failures, errors or skips.
- Lint: 0 errors, 27 warnings. Details are in the checks asset.
- APK: app.volumestyles, versionCode 22, versionName 0.9.1.
- APK signature verified and matches v0.9 for in-place updates.
- APK SHA-256: 922B555071915AEDFAEEBBC8D13783E8BAC72EBC55EDA6D6355DF0A9815CE2E0
- Current values are drawn inside all slider styles; native stream levels and app 0-100 values are supplied separately from slider position indices.
- Thin/dotted tracks use a clamped in-slider badge; badges accept thumb touches. Stream icons move to the existing icon/label slots.
- Numbers use contrasting text with width fitting; accessible value information is retained for Android 8+.
- Existing position-grid, repeat-key, call, recent-app and blur tests remain passing.
- All five bundled license assets were verified in the APK.
- No connected phone. Number placement, readability, gestures and audio still require device testing.