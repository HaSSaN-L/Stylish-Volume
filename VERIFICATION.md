# Version 0.8.6 checks

- assembleDebug, testDebugUnitTest and lintDebug passed on final source.
- 134 tests passed with no failures, errors or skips.
- Lint: 0 errors, 25 warnings. Details are in the checks asset.
- APK: app.volumestyles, versionCode 14, versionName 0.8.6.
- APK signature verified and matches v0.8.5 for in-place updates.
- APK SHA-256: 518D4DD6FC3B88CA9FE6436985987C71EE64A2C6F366F00972172B1AA099C630
- Android fallback tests check neutral fill/track channels. One UI tests check shared fill/accent roles and consistent icon contrast.
- Blur scope tests cover master off, default compact/expanded behavior, expanded-only state changes and removal of compact blur/frosted fallback.
- All five bundled license assets were verified in the APK.
- No connected phone. Palette appearance, blur transitions and audio behavior still require device testing.