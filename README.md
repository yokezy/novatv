# NOVA TV

NOVA TV is an Android companion and TV experience for understanding, maintaining, and managing Android TV / Google TV devices.

## Current build: 0.2.0

### Implemented
- Android mobile companion and Android TV application targets.
- Mobile discovery of advertised ADB services over local network service discovery (NSD/mDNS).
- TV-side read-only device facts: manufacturer, model, Android version/API, installed package count, and app data partition storage.
- Remote-friendly TV navigation and a dark editorial visual language.
- Shared Kotlin domain models and architecture/security documentation.
- Conservative read-only package safety gate with unit tests; it never executes changes.

### Important limitations
Discovery is not ADB pairing. This version does not yet authenticate an ADB session, execute shell commands, disable packages, clear caches, or restore changes. The TV app is an ordinary application and does not have system privileges. Treat this as an early test build, not a finished maintenance utility.

## Install on a phone

A debug APK is built automatically by GitHub Actions after each push.

1. Open the repository's **Actions** tab.
2. Open the latest successful **Android APK build** run.
3. Download the `nova-tv-debug-apks` artifact.
4. Extract the ZIP and install `app-mobile-debug.apk` on an Android phone. Android may ask you to allow installation from the browser or file manager.

The same artifact contains `app-tv-debug.apk` for Android TV / Google TV.

## Modules
- `app/mobile` — companion and ADB service discovery.
- `app/tv` — TV dashboard and local read-only diagnostics.
- `core/model` — shared device and maintenance contracts.

## Local build
Requirements: JDK 17, Android SDK 35, Gradle 8.9.

```bash
gradle wrapper --gradle-version 8.9
./gradlew :app:mobile:assembleDebug
./gradlew :app:tv:assembleDebug
```

## Safety
NOVA follows a read-only-first approach. It must show a proposed plan before any mutation, protect critical system packages, verify device identity, journal changes, and provide recovery. See `docs/SECURITY_MODEL.md`.

## License
No license has been assigned yet. Third-party code, assets, fonts, and trademarks must be reviewed before reuse.
