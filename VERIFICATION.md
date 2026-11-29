# Build verification

- assembleDebug: passed.
- lintDebug: passed with 0 errors and 7 warnings (private Android API use and English-only UI text formatting).
- APK signature: verified, APK Signature Scheme v2, one debug signer.
- Package: app.volumestyles, version 0.1.0.
- Minimum Android API: 26. Target Android API: 35.
- APK permissions inspected: no internet or audio-recording permission.
- APK SHA-256: 35528F129ABC75BE7ACD4E5527F9224A2E7B002B8FED0E5764D02F87BBC8FC6B
- Runtime, audio, and visual device testing: NOT executed; no Android device was connected.
- Broad package visibility is required to identify arbitrary active audio apps. Its lint policy diagnostic is suppressed only on that permission, with the reason documented in AndroidManifest.xml. This prototype is for sideloading; store approval has not been assessed.

See README.md for setup, compatibility limits, and the device acceptance checklist. Root is supported through root-started Shizuku or Sui. Android 8–12 support is experimental; hidden audio APIs and manufacturer builds require physical-device verification.