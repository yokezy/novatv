# Building NOVA TV

The TV launcher is included from the pinned CleanYourTV source tree as the Gradle project `:novaLauncher`.

## Requirements

- JDK 17
- Android SDK platform 34
- Android build-tools 34.0.0
- Git with submodule support

## Checkout

```bash
git clone --branch integration/cleanyourtv-foundation --recurse-submodules https://github.com/yokezy/novatv.git
```

For an existing checkout:

```bash
git submodule update --init --recursive
```

## Build the TV launcher

Run from the repository root:

```bash
./third_party/cleanyourtv/launcher/gradlew --no-daemon -p . :novaLauncher:assembleRelease -PlauncherApplicationId=app.nova.tv.launcher
```

The APK is written to:

```
third_party/cleanyourtv/launcher/app/build/outputs/apk/release/app-release.apk
```

The GitHub Actions workflow builds this target and uploads the APK as the `nova-tv-launcher` artifact. The first integration build must pass before this APK is treated as a testable NOVA release.

## Current boundary

This is the upstream CleanYourTV launcher compiled inside the NOVA Gradle build under a NOVA application ID. Its upstream UI branding has not yet been replaced with the approved NOVA visual design. That is the next adaptation stage; remote navigation and device-specific launcher behaviour should remain intact.
