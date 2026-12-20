# NOVA TV

NOVA TV is an Android companion and TV experience for understanding, maintaining, and managing Android TV / Google TV devices.

## Current build: 0.2.0

### Implemented
- Android mobile companion and Android TV application targets.
- Mobile discovery of advertised ADB services over local network service discovery (NSD/mDNS).
- TV-side read-only device facts: manufacturer, model, Android version/API, installed package count, and app data partition storage.
- Remote-friendly TV navigation and a dark editorial visual language.
- Shared Kotlin domain models and architecture/security documentation.

### Important limitations
Discovery is not ADB pairing. This version does not yet authenticate an ADB session, execute shell commands, disable packages, clear caches, or restore changes. The TV app is an ordinary application and does not have system privileges. No APK has been published from this repository yet.

## Modules
- `app/mobile` — companion and ADB service discovery.
- `app/tv` — TV dashboard and local read-only diagnostics.
- `core/model` — shared device and maintenance contracts.

## Build
Requirements: JDK 17, Android SDK 35, Gradle 8.9.

```bash
gradle wrapper --gradle-version 8.9
./gradlew :app:mobile:assembleDebug
./gradlew :app:tv:assembleDebug
```

The Gradle wrapper JAR is not committed in this repository yet. Generate it using the command above.

## Safety
NOVA follows a read-only-first approach. It must show a proposed plan before any mutation, protect critical system packages, verify device identity, journal changes, and provide recovery. See `docs/SECURITY_MODEL.md`.

## License
No license has been assigned yet. Third-party code, assets, fonts, and trademarks must be reviewed before reuse.
