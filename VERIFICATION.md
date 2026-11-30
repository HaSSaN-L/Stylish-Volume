# Version 0.8.7 checks

- assembleDebug, testDebugUnitTest and lintDebug passed on final source.
- 148 tests passed with no failures, errors or skips.
- Lint: 0 errors, 25 warnings. Details are in the checks asset.
- APK: app.volumestyles, versionCode 15, versionName 0.8.7.
- APK signature verified and matches v0.8.6 for in-place updates.
- APK SHA-256: 21BC50ACE900FF9464C7948EE5A993B78A9E3DB19B7798987DE11851F5691E7C
- Independent blur tests cover all four choices, old preference defaults, override persistence and removal of disabled-state blur/frosted fallback.
- Per-app volume tests cover the saved off/on preference and retaining app levels.
- Mixer session tests cover restoring gains once, reapplying saved levels, snapshot failure cleanup and retrying restoration failures.
- When mixing is off the service skips detection/binding and the app can enable system panels without Shizuku. Guided setup skips per-app audio access in this mode.
- All five bundled license assets were verified in the APK.
- No connected phone. Actual gain restoration, toggles, blur transitions and sound still require device testing.