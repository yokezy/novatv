# Implementation status — 0.4.0

## Implemented
- Separate Android application targets for mobile and Android TV.
- Shared device and maintenance-plan domain models.
- Conservative, read-only package safety policy with unit tests.
- Mobile NSD discovery for ADB pairing and TLS connection advertisements.
- Android 11+ wireless ADB pairing using the Kadb Android client.
- ADB host certificate/private-key persistence encrypted with AES-GCM; the AES key is held in Android Keystore.
- Authenticated ADB TLS transport.
- Read-only third-party package inventory: package name, APK path, version name/code, target SDK, and install/update timestamps when provided by the device's package manager.
- TV-side local read-only facts: manufacturer, model, Android release/API, installed package count, and app data partition capacity/availability.
- Remote-friendly TV navigation and a dark editorial visual foundation.
- Mobile parser unit tests are part of the CI build.

## Not implemented yet
- Friendly application labels and icons from APK resources.
- Reliable per-application storage usage and cache breakdown.
- Device identity verification against a trusted per-device profile and build fingerprint.
- Complete remote device snapshot and special-role detection (launcher, keyboard, accessibility, administrator).
- Safe disable/enable execution, operation journal, post-action verification, and restore.
- Vendor-specific protected package profiles and maintenance planner.
- Automated device-farm testing, release signing, and Play distribution.

## Validation
The previous 0.3.0 source revision built both APKs successfully in GitHub Actions. This 0.4.0 revision adds package metadata parsing and unit tests; its CI result must pass before this revision is considered build-verified. A real Android TV / Google TV pairing and inventory session still requires hardware testing across vendor firmware.

## Platform boundary
An ordinary Android TV application cannot silently acquire system privileges or clear another app's private cache. ADB commands require an explicitly paired host identity and an authenticated session. The current remote operation remains read-only.
