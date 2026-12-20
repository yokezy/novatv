# Implementation status — 0.3.0

## Implemented in the repository
- Separate Android application targets for mobile and Android TV.
- Shared device and maintenance-plan domain models.
- Conservative, read-only package safety policy with unit tests.
- Mobile NSD discovery for _adb-tls-pairing, _adb-tls-connect, and legacy _adb._tcp advertisements.
- Android 11+ ADB wireless pairing using the Kadb Android client (com.flyfishxu:kadb-android:1.3.0).
- ADB host certificate/private-key persistence encrypted with AES-GCM; the AES key is held in Android Keystore.
- Authenticated ADB TLS connection and read-only third-party package inventory using pm list packages -3.
- TV-side local read-only facts: manufacturer, model, Android release/API, installed package count, and app data partition capacity/availability.
- Remote-friendly TV navigation and a dark editorial visual foundation.

## Not implemented yet
- Device identity verification against a trusted per-device profile and build fingerprint.
- Complete remote device snapshot and app metadata inventory.
- Safe disable/enable execution, operation journal, post-action verification, and restore.
- Vendor-specific protected package profiles and maintenance planner.
- Automated device-farm testing, release signing, and Play distribution.

## Validation status
The ADB client integration is now in the source tree. The Android CI build and unit tests must pass before this revision is considered build-verified. A real Android TV / Google TV pairing and TLS session still requires hardware testing; a successful CI build alone does not prove interoperability with every vendor firmware.

## Important platform boundary
An ordinary Android TV application cannot silently acquire system privileges or clear another app's private cache. ADB commands require an explicitly paired host identity and an authenticated session. The current remote operation is read-only package listing only.
