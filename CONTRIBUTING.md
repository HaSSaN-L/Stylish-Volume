# Contributing

## Report a problem

Open an issue with the app version, phone model, Android version, steps to
reproduce, and expected versus actual behavior. Mention whether per-app volume
is enabled and whether you use Shizuku, root-started Shizuku, or Sui.

For crashes or audio/blur problems, open **Diagnostics** and use **Copy logs**
or **Share logs**. Review the report before posting it publicly. Screenshots or
a short recording help with layout problems.

## Develop

Use Java 17 and Android SDK 35. Build and run the existing checks:

```sh
./gradlew assembleDebug testDebugUnitTest lintDebug
```

On Windows, use `gradlew.bat`. Keep SDK paths, signing keys, local credentials,
logs, and generated APKs out of Git.

Keep changes focused and use descriptive commit titles explaining the change.
Include relevant documentation and version updates with the feature or fix.
Separate unrelated changes into separate commits.

For panel changes, check both orientations, left/right placement, compact and
extended layouts, and light/dark colors. State which devices and Android versions
you tested; a passing build does not replace a device check.

Preserve third-party notices and license headers when adapting existing code.
