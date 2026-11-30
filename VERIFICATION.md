# Version 0.9.2 checks

- assembleDebug, testDebugUnitTest and lintDebug passed on final source.
- 187 tests passed with no failures, errors or skips.
- Lint: 0 errors, 35 warnings. Details are in the checks asset.
- APK: app.volumestyles, versionCode 23, versionName 0.9.2.
- APK signature verified and matches v0.9.1 for in-place updates.
- APK SHA-256: C76A728146DE842FF8D5F2DD89A47BBF162D14C1DB69DA687323A8B0E8D4147E
- Diagnostic-store tests cover crash persistence/recovery markers, acknowledgement, bounded stacks/reports, event rotation, deduplication, clock changes and non-destructive clearing.
- Share-policy tests reject traversal, malformed filenames and all write/append modes. Report URIs grant read-only access to generated files only.
- AAPT confirms diagnostics application/provider components. No network, logcat or storage permission was added.
- Reports are generated off the UI thread and exported through the native clipboard/share sheet. No paid SDK or upload service is involved.
- Android 11+ process-exit summaries are included when available; this does not guarantee capture of every native crash or system kill.
- All five bundled license assets were verified in the APK.
- No connected phone. Actual crash-handler delegation, recovery UI, clipboard and receiving-app share flows require device testing.