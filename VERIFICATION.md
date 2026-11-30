# Version 0.8.12 checks

- assembleDebug, testDebugUnitTest and lintDebug passed on final source.
- 173 tests passed with no failures, errors or skips.
- Lint: 0 errors, 27 warnings. Details are in the checks asset.
- APK: app.volumestyles, versionCode 20, versionName 0.8.12.
- APK signature verified and matches v0.8.11 for in-place updates.
- APK SHA-256: 20D8F837A1699A45DAC5C049DB8BCC556F6EEB9F331FDFB9D940DEC949505E14
- Strength tests check changing native radius, changing frost alpha on supported/suspended devices, and off/clamp behavior.
- Preview tests cover compact/extended isolation, drag state, release, and cleanup. Live dragging skips transition restarts and invalidates the backdrop.
- Reset tests verify current/legacy blur keys clear, defaults return, repeated reset is safe, and app levels/style/haptics are preserved.
- Preview buttons have equal full-width layouts and force a temporary scope without changing saved switches.
- All five bundled license assets were verified in the APK.
- No connected phone. Real blur softness, temporary previews and native window behavior still require device testing.