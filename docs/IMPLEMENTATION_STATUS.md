# Implementation status — 0.5.0

## Implemented
- Separate Android application targets for mobile and Android TV.
- Shared device and maintenance-plan domain models.
- Conservative, read-only package safety policy with unit tests.
- Mobile NSD discovery for ADB pairing and TLS connection advertisements.
- Android 11+ wireless ADB pairing using the Kadb Android client.
- ADB host certificate/private-key persistence encrypted with AES-GCM; the AES key is held in Android Keystore.
- Authenticated ADB TLS transport.
- Read-only third-party package inventory: package name, APK path, version name/code, target SDK, and install/update timestamps when provided by the device's package manager.
- Read-only detection of default home/launcher activities, current input method, enabled accessibility services, active device-admin components, and permission-controller activity where exposed by the firmware.
- Detected special roles are visibly marked in the mobile inventory; detection is advisory and never authorizes a package action.
- TV-side local read-only facts: manufacturer, model, Android release/API, installed package count, and app data partition capacity/availability.
- Remote-friendly TV navigation and a dark editorial visual foundation.
- Mobile parser and special-role detection unit tests are part of the CI build.

## Not implemented yet
- Friendly application labels and icons from APK resources.
- Reliable per-application storage usage and cache breakdown.
- Device identity verification against a trusted per-device profile and build fingerprint.
- Complete vendor-independent special-role detection; some firmware hides or formats role data differently.
- Safe disable/enable execution, operation journal, post-action verification, and restore.
- Vendor-specific protected package profiles and maintenance planner.
- Automated device-farm testing, release signing, and Play distribution.

## Validation
Version 0.4.0 built both APKs and passed its configured GitHub Actions build and unit tests. Version 0.5.0 adds fixed, read-only role probes and parser tests; its CI result must pass before this revision is considered build-verified. A real Android TV / Google TV session is still required to validate role output across vendor firmware.

## Platform boundary
An ordinary Android TV application cannot silently acquire system privileges or clear another app's private cache. ADB commands require an explicitly paired host identity and an authenticated session. The current remote operation remains read-only.
