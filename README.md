# NOVA TV

NOVA TV is an Android companion and TV experience for understanding, maintaining, and managing Android TV / Google TV devices.

## Current development build: 0.5.0

### Implemented
- Separate Android mobile companion and Android TV application targets.
- NSD/mDNS discovery of ADB pairing and connection services.
- Android 11+ wireless ADB pairing through the Kadb protocol client.
- ADB host identity encrypted with AES-GCM and protected by Android Keystore.
- Authenticated ADB TLS connection.
- Read-only inventory of third-party packages, including package name, version name/code, target Android API, install/update timestamps when exposed by firmware, and APK path.
- Read-only detection of active launcher/home activities, the current keyboard, enabled accessibility services, device administrators, and permission-controller activity when exposed by firmware.
- Special roles are marked in the inventory so critical apps are not mistaken for ordinary user apps.
- TV-side local read-only facts: manufacturer, model, Android version/API, installed package count, and app data partition storage.
- Conservative shared package-safety policy and parser tests.

### Current limitations
The mobile companion can pair with a TV and inspect third-party package metadata and selected system roles. Role visibility depends on the Android version and vendor firmware; undetected roles are not evidence that an app is safe. NOVA does not yet disable, uninstall, clear data/cache, or change settings on remote devices. Friendly app labels/icons and reliable per-app storage usage are not yet collected. The TV app remains an ordinary application without system privileges. This is a development build, not a finished maintenance utility.

## Install on a phone

A debug APK is built automatically by GitHub Actions after each push.

1. Open the repository's **Actions** tab.
2. Open the latest successful **Android APK build** run.
3. Download the `nova-tv-debug-apks` artifact.
4. Extract the ZIP and install `app-mobile-debug.apk` on an Android phone. Android may ask you to allow installation from the browser or file manager.

The same artifact contains `app-tv-debug.apk` for Android TV / Google TV.

## First wireless connection

This feature requires Android 11+ on the TV and Wireless debugging support from its manufacturer.

1. Connect the phone and TV to the same local network.
2. On the TV, open Developer options and enable **Wireless debugging**.
3. Choose **Pair device with pairing code** on the TV.
4. In NOVA, search for devices. Enter the six-digit code in the pairing service card and press **Сопрячь устройство**.
5. After pairing, use the TLS connection service card and press **Подключить и проверить приложения**.

The pairing port and connection port are different; NOVA discovers them as separate services. NOVA does not use the legacy unencrypted ADB TCP endpoint for remote commands. The ADB identity is encrypted locally with AES-GCM; its encryption key is held by Android Keystore.

## Modules
- `app/mobile` — companion, NSD discovery, ADB TLS pairing, encrypted host identity, read-only remote package inventory and role probes.
- `app/tv` — TV dashboard and local read-only diagnostics.
- `core/model` — shared device and maintenance contracts.

## Local build
Requirements: JDK 17, Android SDK 36, Gradle 8.13.

```bash
gradle wrapper --gradle-version 8.13
./gradlew :core:model:testDebugUnitTest :app:mobile:testDebugUnitTest
./gradlew :app:mobile:assembleDebug
./gradlew :app:tv:assembleDebug
```

## Safety
NOVA follows a read-only-first approach. It must show a proposed plan before any mutation, protect critical system packages, verify device identity, journal changes, and provide recovery. The current ADB integration only reads package metadata and role information. See `docs/SECURITY_MODEL.md` and `docs/ADB_INTEGRATION.md`.

## License
No license has been assigned yet. Third-party code, assets, fonts, and trademarks must be reviewed before reuse.
