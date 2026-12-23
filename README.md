# NOVA TV

NOVA TV is a television-first project focused on building **NOVA Home**, a premium Android TV / Google TV launcher and, later, the foundation for NOVA OS.

Русская спецификация продукта и плана реализации: [docs/NOVA_PRODUCT_BLUEPRINT_RU.md](docs/NOVA_PRODUCT_BLUEPRINT_RU.md).  
Журнал изменений 0.37.0: [docs/CHANGELOG_0.37.0_RU.md](docs/CHANGELOG_0.37.0_RU.md).

## Current development build: 0.37.0

### Implemented in NOVA Home
- Android TV launcher and standard Android HOME entry points.
- Installed app discovery through both standard Android and TV-specific launch activities, higher-resolution launcher icons, larger app cards and one-press favorites.
- Home, Apps and Cinema top-level sections with remote-control navigation; Profile, Search, Settings and system destinations open from the upper-right avatar panel.
- Profile creation, switching and deletion; primary/child profile labels, per-profile favorites, recent history, hidden apps, widget visibility, Home backdrop, age, gender, custom photo and compact-card preference. Hidden apps stay out of normal library filters and appear in the dedicated Hidden filter.
- Monochrome NOVA visual system, profile-aware welcome hero, larger horizontal favorites rail and remote-friendly focus states.
- Profile-specific recent-app launch history records only successful app launches; a recently-installed apps rail appears on Home.
- A dedicated new-release discovery area that clearly reports when no catalogue provider is configured, rather than inventing titles or watch history.
- TV device information: NOVA identity, model, Android release/API, screen resolution, hardware platform, RAM and storage.
- Read-only Maintenance Center with conservative storage and memory health thresholds, launchable-app inventory, refresh action and hand-off to Android storage/app settings. It does not claim to clean RAM or delete protected caches. The integrated Privacy Center inventories granted dangerous Android permissions per installed app and links to that app's system permission screen; it does not read private data or revoke permissions itself.
- Network diagnostics showing active transport, Android-validated internet connectivity, local interface addresses and metered-network state.
- Settings backup export/import with schema versioning, SHA-256 integrity validation, typed preference preservation and an explicit restore preview/confirmation. The backup covers NOVA-owned preferences only, not Android or third-party app data.
- Universal search across installed apps, NOVA profiles and in-app destinations, including direct navigation to settings and maintenance.
- A stock-Android capability matrix for all 18 approved product directions, clearly distinguishing available, firmware-limited, permission/provider-dependent and future NOVA OS functions.
- NOVA Cinema: local library of up to 100 HTTP/HTTPS links with titles, favorites and deletion; Zona hand-off to a checked Android app package when present, otherwise the Zona web catalogue. No automatic Zona catalogue parsing or built-in player is claimed.
- Device capability diagnostics: Leanback, touchscreen, Wi-Fi, Bluetooth and Ethernet feature flags, plus the HOME activity handlers exposed by the firmware.
- System settings shortcuts for Wi-Fi, display, sound, storage, apps and general settings.
- APK selection handed off to Android's system installer; installation requires user confirmation.
- App details hand-off and uninstall requests for non-system apps through Android's own confirmation UI. System apps are excluded from NOVA's uninstall action.
- Load the initial app inventory and device facts on a background dispatcher, then refresh them off the UI thread when NOVA Home returns to the foreground. The first foreground event is ignored while the initial load is running, preventing a duplicate package scan.
- Runtime platform identification for Sber / Salute TV (including SDX model-code recognition), Android TV / Google TV and generic Android devices; the user-facing device identity remains NOVA.
- Expanded Sber compatibility target to 2000-series model-code families and later Salute TV models. Physical certification remains model- and firmware-specific; the app build target is Android API 26+ with CI-checked `armeabi-v7a`, `arm64-v8a`, `x86` and `x86_64` payloads.
- Discovery and launch of TV-specific `LEANBACK_LAUNCHER` activities, preferred over phone-oriented launch activities when an app exposes both.
- Refined app library with full-width search, live category counts, clearer active-category headings and larger launcher icons.
- One shared APK target for Android TV platforms. The build pipeline inspects packaged native libraries and, if any are present, verifies that Sber's documented `armeabi-v7a` ABI is included.

### Product boundary
NOVA Home is an ordinary launcher running on the device's existing Android firmware. NOVA profiles currently separate NOVA preferences and favorites only; they do not create Android OS users or isolate other apps' private data. APK installation and uninstall are delegated to Android and require system confirmation. No silent install or privilege escalation is implemented.

NOVA OS is a future AOSP-based firmware target, not a feature that can be enabled inside the current app. See [NOVA OS Vision](docs/NOVA_OS_VISION.md).

## Install on a TV
A debug APK is built automatically by GitHub Actions after each push.

1. Open the repository's **Actions** tab.
2. Open the latest successful **Android APK build** run.
3. Download the `nova-tv-debug-apks` artifact.
4. Extract the ZIP and install the TV APK on an Android TV / Google TV device or compatible TV box, including Sber devices running Salute TV from the 2000-series model-code family onward, when the firmware accepts third-party Android TV APKs. Sber's official guidance requires TV-adapted APKs and documents `armeabi-v7a`; NOVA's build checks the actual APK ABI payload before distributing it. On Sber devices, use the official Sber app cabinet or USB installation route if the system file picker or HOME-role selection is unavailable.

Android may ask you to allow installation from the browser or file manager.

## NOVA Home
- Select NOVA Home as the default home app if the device offers Android's home-app picker.
- Open the Apps section to launch installed apps.
- Use the app's management action to open Android app details or request uninstall of a non-system app.
- Create NOVA profiles to keep separate favorites and launcher preferences.
- Choose **Установить APK** to pass a package file to Android's installer and confirm the installation.

## Active modules
- `app/tv` — NOVA Home launcher and TV-side device functions.
- `core/model` — shared device and maintenance domain contracts.

The former mobile companion source is not part of the active Gradle project or build pipeline. Development and release validation are focused on the TV application.

## Local build
Requirements: JDK 17, Android SDK 36, Gradle 8.13.

```bash
gradle wrapper --gradle-version 8.13
./gradlew :core:model:testDebugUnitTest :app:tv:assembleDebug
```

## Safety
NOVA follows a cautious approach. System-level actions are handed off to Android, system apps are excluded from NOVA's uninstall request, and the future maintenance engine must verify device identity, explain risks, journal changes and provide recovery. See [NOVA OS Vision](docs/NOVA_OS_VISION.md) and [Roadmap](docs/ROADMAP.md).

## License
No license has been assigned yet. Third-party code, assets, fonts, and trademarks must be reviewed before reuse.


В версии 0.18.0 добавлены скрытие приложений отдельно для каждого профиля (без удаления с устройства), фильтр скрытых приложений и отображение версии приложения в окне управления.


## Sber / Salute TV

Installation steps, current APK architecture checks and the physical-device validation matrix are documented in [docs/SBER_TV_COMPATIBILITY.md](docs/SBER_TV_COMPATIBILITY.md).

### NOVA Home 0.32.0
- Profile avatars are decoded on an IO dispatcher and downsampled to a maximum 256-pixel edge before display, reducing UI-thread work and memory use for large source photos.


### NOVA Home 0.37.0
- Rebuilt the Home hero around the approved cinematic composition, with a profile-aware welcome, atmospheric original vector artwork and clearer primary/secondary actions.
- Reduced the Home app rail to a compact TV dock proportion with more restrained icon and label hierarchy.
- Bumped the application version to 0.37.0 (version code 42).

### NOVA Home 0.36.0
- Capability reporting distinguishes implemented functionality from planned directions. Update catalogue, voice-command routing, PIN-protected child restrictions, guest sessions, notification inbox and active-build NOVA Connect are marked as not implemented until their actual flows ship.
- Maintenance diagnostics clamp free storage and RAM to valid device totals and prevent negative package counts from appearing.
