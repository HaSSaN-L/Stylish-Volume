# Version 0.8.11 checks

- assembleDebug, testDebugUnitTest and lintDebug passed on final source.
- 162 tests passed with no failures, errors or skips.
- Lint: 0 errors, 25 warnings. Details are in the checks asset.
- APK: app.volumestyles, versionCode 19, versionName 0.8.11.
- APK signature verified and matches v0.8.10 for in-place updates.
- APK SHA-256: 797CC2308C59BAE5EB07410966A010B2D5C98BB92E439BFC63CDC56C2222A1F1
- New geometry checks cover visible button/rail widths inside larger layout columns, extra width and clamping to the window.
- The backdrop follows the union of visible slider rails, button faces/labels and app icons, plus a small border. It updates before drawing, including rail scrolling.
- Extra width is limited to 0-16 dp per side. Height, independent strengths and touch targets remain unchanged.
- All five bundled license assets were verified in the APK.
- No connected phone. Actual visual borders, scrolling, blur bounds and touch routing require device testing.