# Version 0.8.9 checks

- assembleDebug, testDebugUnitTest and lintDebug passed on final source.
- 160 tests passed with no failures, errors or skips.
- Lint: 0 errors, 25 warnings. Details are in the checks asset.
- APK: app.volumestyles, versionCode 17, versionName 0.8.9.
- APK signature verified and matches v0.8.8 for in-place updates.
- APK SHA-256: E1D829D73C3F5566688DC7BCD87A7228AEC02D594EA498F842CB2D4B1A648615
- New geometry tests cover independently saved negative areas, zero extra control padding, shrinking only visual bounds and positive dimensions for very narrow windows.
- Native background blur is applied to a separate non-touchable backdrop shown before the transparent controls window. Both windows close together on dismissal.
- Positive-area sizing, independent strengths and existing blur settings are retained.
- All five bundled license assets were verified in the APK.
- No connected phone. Backdrop ordering, true blur bounds, transitions, rotation and touch routing require physical-device testing.