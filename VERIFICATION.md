# Version 0.8.3 checks

- assembleDebug, testDebugUnitTest and lintDebug passed on the final source.
- 117 tests passed with no failures, errors or skips.
- Lint: 0 errors, 22 warnings. Diagnostics are included in the checks asset.
- APK identity: app.volumestyles, versionCode 11, versionName 0.8.3.
- APK signature verified and matches v0.8.2 for in-place updates.
- APK SHA-256: 5D3192C3307CB8ADB5FFFC006072D14835EA5E8E32E4DC48454A9A95DACF65EE
- Footer tests check main-track centering in vertical/horizontal layouts, clamping during rail scrolling and down/up arrow directions.
- Every style now renders an expand arrow rather than a dot menu. The footer follows the actual laid-out main track center.
- Medium haptics uses intermediate amplitude/duration. Tests verify ordering and preservation of old Light/Strong values and the off toggle.
- All five bundled license/notice assets were verified in the APK.
- Existing recent-app, total-position, call-state, blur and gesture tests still pass.
- No phone is connected. Actual footer appearance, rail scrolling and haptic intensity require device testing.
- Recent GitHub release notes were simplified; validation details remain in this source document and the checks asset.