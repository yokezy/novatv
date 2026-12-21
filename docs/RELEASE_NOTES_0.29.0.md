# NOVA Home 0.29.0 — global feature update

This development release groups the first integrated slices of the approved 18-feature programme.

## Added

- Maintenance Center: read-only storage and memory health assessment, app inventory count, refresh and links to Android's own storage/application settings.
- Privacy Center: read-only inventory of granted dangerous permissions for installed apps, with direct hand-off to each app's Android permission settings. NOVA does not access private app data or revoke permissions.
- Network diagnostics: active transport, validated-internet state, local interface addresses and metered-network state.
- Device passport: device identity, Android/API level, display, hardware and ABI information.
- Universal Search: installed apps, NOVA profiles and in-app destinations.
- Settings backup: versioned JSON export, typed preference preservation, SHA-256 integrity verification, restore preview and explicit confirmation.
- Capability matrix: all 18 directions are reported honestly against stock Android limitations and future NOVA OS requirements.
- Pull requests now run the model unit tests and TV APK build.

## Safety and scope

The maintenance scan does not kill processes, delete caches or claim to clean RAM. The backup covers NOVA-owned SharedPreferences only; it does not back up Android system settings or third-party application data. Network validation uses Android's network capabilities and does not measure internet throughput. The feature branch is not yet merged into main, and physical TV validation is still required.

## Build identity

- Application version: 0.29.0
- Version code: 34
- Minimum Android API: 26
- Build target: Android TV / Google TV and compatible Android TV devices
