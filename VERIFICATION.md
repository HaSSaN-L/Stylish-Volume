# Prototype 0.8.1 verification

- Final assembleDebug, testDebugUnitTest and lintDebug passed.
- 89 tests passed with no failures, errors or skips.
- Lint: 0 errors, 22 warnings. Diagnostics include programmatic-view, localization, legacy-display and hidden-audio-API warnings.
- APK: app.volumestyles, versionCode 9, versionName 0.8.1.
- APK signature verified and matches v0.8.0 for in-place updates.
- APK SHA-256: CA95EF2F49C2781520818C53CF9FC987467B243348504C6CDE0456FEBB333947
- New tests cover asymmetric icon centering, labeled button/ripple centers, fractional density, physical-edge arrows, measured-track side alignment, optional/local blur policy, reversible interpolation and portrait/landscape safe placement.
- Display metrics use an overlay WindowContext, current WindowMetrics, system bars/cutouts and display/configuration callbacks. Vertical height adapts without overwriting saved preferences.
- A translucent floating Dialog hosts the application-overlay window. Background blur is restricted to the rounded window bounds through Window.setBackgroundBlurRadius; whole-screen blur/dim flags are cleared.
- Blur changes animate over 180 ms and dismissal over 120 ms, with optional blur animation and general/system animation checks.
- Google Material volume_up, volume_off and vibration paths were imported from upstream GitHub and converted to 24-unit Android vectors. Geometry is unchanged; attribution and Apache-2.0 text are bundled.
- APK archive checked for all five notice/license assets: original MIT, Volume++ MIT, Shizuku MIT, Apache-2.0 and third-party notices.
- THIRD_PARTY_NOTICES.md was reduced to included components; obsolete visual-reference prose was removed. About exposes the complete bundled licenses.
- No phone is connected. Actual native blur appearance, overlay/Dialog lifecycle, cutout/rotation behavior, touches and icon appearance still need device testing.
- This remains a private 0.x prototype prerelease. Version 1.0 is reserved for the first user release.