# NOVA TV

NOVA TV is an Android companion and TV experience for understanding, maintaining, and managing Android TV / Google TV devices. The TV target now includes an early NOVA Home launcher preview.

## Current development build: 0.11.0

### Implemented
- Separate Android mobile companion and Android TV application targets.
- NSD/mDNS discovery of ADB pairing and connection services.
- Android 11+ wireless ADB pairing through the Kadb protocol client.
- ADB host identity encrypted with AES-GCM and protected by Android Keystore.
- Authenticated ADB TLS connection.
- Read-only inventory of third-party packages, including package name, version name/code, target Android API, install/update timestamps when exposed by firmware, and APK path.
- Read-only detection of active launcher/home activities, the current keyboard, enabled accessibility services, device administrators, and permission-controller activity when exposed by firmware.
- Special roles are marked in the inventory so critical apps are not mistaken for ordinary user apps.
- TV-side local read-only device facts.
- NOVA Home preview: Android HOME intent support, installed-app discovery and launching, real application icons, visible remote-control focus states, profile-scoped favorites and compact-card preference; restrained monochrome NOVA Home visual refresh, editorial home composition, top navigation and horizontal app rail, profile creation/switching/deletion, shortcuts to device Wi-Fi/display/sound/storage/app settings, and APK selection handed off to Android's package installer.
- Conservative shared package-safety policy and parser tests.

### NOVA Home preview boundaries
NOVA Home is an ordinary application/launcher running on the device's existing Android firmware. It can become the selected home app if the device exposes the standard Android home-app selection flow. The current profiles separate NOVA preferences and favorites only; they do not isolate other apps' data or create Android OS users. APK installation is delegated to Android's system installer and requires the user's confirmation. No silent install, system privilege escalation, or access to other apps' private data is implemented.

### Current limitations
The mobile companion can pair with a TV and inspect third-party package metadata and selected system roles. Role visibility depends on Android version and vendor firmware; undetected roles are not evidence that an app is safe. NOVA does not yet disable, uninstall, clear data/cache, or change settings on remote devices. Reliable per-app storage usage is not yet collected. NOVA Home is an early launcher preview and still needs physical-device testing, directional-navigation review, APK-provider compatibility checks, and broader device compatibility work. This is a development build, not a finished maintenance utility or a full operating system.

## Install on a phone or TV

A debug APK is built automatically by GitHub Actions after each push.

1. Open the repository's **Actions** tab.
2. Open the latest successful **Android APK build** run.
3. Download the `nova-tv-debug-apks` artifact.
4. Extract the ZIP. Install `mobile-debug.apk` on an Android phone and `tv-debug.apk` on an Android TV / Google TV device.

Android may ask you to allow installation from the browser or file manager.

## First wireless connection

This feature requires Android 11+ on the TV and Wireless debugging support from its manufacturer.

1. Connect the phone and TV to the same local network.
2. On the TV, open Developer options and enable **Wireless debugging**.
3. Choose **Pair device with pairing code** on the TV.
4. In NOVA, search for devices. Enter the six-digit code in the pairing service card and press **Сопрячь устройство**.
5. After pairing, use the TLS connection service card and press **Подключить и проверить приложения**.

The pairing port and connection port are different; NOVA discovers them as separate services. NOVA does not use the legacy unencrypted ADB TCP endpoint for remote commands. The ADB identity is encrypted locally with AES-GCM; its encryption key is held by Android Keystore.

## NOVA Home preview

- The TV app registers both TV launcher and standard Android HOME entry points.
- Installed launchable apps appear in the Apps section. Select a card to launch it.
- Use the star control to save an app to the current profile's favorites.
- Create and switch between NOVA profiles. Each profile has its own favorites.
- Choose **Установить APK** to select a package file and pass it to the Android system installer. Confirm installation in the Android dialog.
- If the device offers a default home-app picker, select NOVA Home to use it as the home screen. The exact menu path varies by manufacturer.

## Modules
- `app/mobile` — companion, NSD discovery, ADB TLS pairing, encrypted host identity, read-only remote package inventory and role probes.
- `app/tv` — NOVA Home launcher preview and local device facts.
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
NOVA follows a read-only-first approach. It must show a proposed plan before any mutation, protect critical system packages, verify device identity, journal changes, and provide recovery. The current ADB integration only reads package metadata and role information. See `docs/SECURITY_MODEL.md`, `docs/ADB_INTEGRATION.md`, and `docs/NOVA_OS_VISION.md`.

## License
No license has been assigned yet. Third-party code, assets, fonts, and trademarks must be reviewed before reuse.
