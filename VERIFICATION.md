# Version 0.9 checks

- assembleDebug, testDebugUnitTest and lintDebug passed on final source.
- 173 tests passed with no failures, errors or skips.
- Lint: 0 errors, 30 warnings. Details are in the checks asset.
- APK: app.volumestyles, versionCode 21, versionName 0.9.
- APK signature verified and matches v0.8.12 for in-place updates.
- APK SHA-256: 1AEAD3D8DED1E3B52120B8F66967BA7CF282C0585D5E979803BAFB299A74ADE5
- Native vector artwork rendered at 32, 48 and 64 px with regular, circle and illustrative themed previews.
- Foreground geometry was checked against the circular 66 dp safe zone: maximum glyph radius 31.40 dp is below the 33 dp limit.
- AAPT confirmed compiled Android 13+ monochrome layers for both regular and round launcher icons. API 26 adaptive resources are bundled, with vector fallbacks retained in source.
- The notification variant is monochrome. Themed colors are launcher-controlled and require compatible launcher/system settings.
- All five bundled license assets were verified in the APK.
- No connected phone. Actual launcher masks, launcher cache refresh and wallpaper palette behavior still require device testing.