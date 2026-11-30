# Version 0.8.8 checks

- assembleDebug, testDebugUnitTest and lintDebug passed on final source.
- 157 tests passed with no failures, errors or skips.
- Lint: 0 errors, 25 warnings. Details are in the checks asset.
- APK: app.volumestyles, versionCode 16, versionName 0.8.8.
- APK signature verified and matches v0.8.7 for in-place updates.
- APK SHA-256: BABF334954F15A0162026B29C02819B1023BADAE20A2D78269F8426C715CCA3A
- Blur sizing tests cover independent strengths and areas, previous-strength defaults, saved-value clamping, zero-strength surroundings and disabled states.
- Geometry tests cover padding that preserves control width, landscape/tiny-screen bounds, and tap dismissal without intercepting ongoing drags.
- Shared strength is preserved as the fallback for each new independent strength. New extra-area defaults are zero.
- All five bundled license assets were verified in the APK.
- No connected phone. Actual blur size/softness, window measurement, transitions and touch appearance still require device testing.