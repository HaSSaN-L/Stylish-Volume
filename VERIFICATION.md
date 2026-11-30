# Version 0.8.10 checks

- assembleDebug, testDebugUnitTest and lintDebug passed on final source.
- 160 tests passed with no failures, errors or skips.
- Lint: 0 errors, 25 warnings. Details are in the checks asset.
- APK: app.volumestyles, versionCode 18, versionName 0.8.10.
- APK signature verified and matches v0.8.9 for in-place updates.
- APK SHA-256: 7C296A9D10D395AD5C80951762BAAA50F754EBA84626DEC964527FF069EA2D8D
- Blur sizing tests cover full panel/icon minimum width, negative legacy values, independent new widths, strength preservation and viewport width limits.
- Outer padding is horizontal only; backdrop height and vertical position match the control window. Native blur remains in a non-touchable backdrop below controls.
- Vertical track height no longer shrinks for extra blur width. Side-surround touch dismissal and normal control input are retained.
- All five bundled license assets were verified in the APK.
- No connected phone. Actual border alignment, blur bounds, rotation and input require device testing.