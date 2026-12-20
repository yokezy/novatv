# Implementation status — NOVA 0.16.0 (validation pending)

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
- NOVA Home launcher preview registered for standard Android HOME and Android TV launcher entry points.
- Installed launchable app discovery, real application-icon rendering, and launch from the Apps section.
- Refresh the installed-app catalog and device facts whenever NOVA Home returns to the foreground, so newly installed or removed apps are reflected without restarting the launcher.
- Visible focus-state feedback on TV app cards for directional remote navigation.
- System settings hand-off shortcuts for Wi-Fi, display, sound, internal storage, app settings and general settings; unsupported intents are reported without crashing.
- NOVA app-scoped profiles with creation, switching, deletion, separately stored favorites, and a per-profile compact/standard app-card density preference.
- APK file selection handed off to Android's package installer; installation remains subject to Android's own user confirmation and install-source policy.
- App management actions in NOVA Home: open Android app details for an installed launchable app, or request uninstall for non-system apps through Android's own confirmation UI. System apps are explicitly excluded from the uninstall action.
- NOVA OS AOSP product boundary, profile-isolation model, APK trust flow, hardware requirements and delivery gates documented in `docs/NOVA_OS_VISION.md`.

## Mobile companion — visual alignment in progress
- Mobile navigation now mirrors NOVA Home's four top-level sections: Home, Apps, Profiles and Settings, using the same monochrome palette, restrained surfaces and typography.
- The mobile Apps section presents the remote read-only package inventory; an explicit empty state guides the user to pair a TV first.
- Android Back returns from an inner mobile section to Home. Wireless ADB discovery, pairing, TLS connection and package inventory remain in place.
- The mobile Profiles section currently explains the device identity boundary; profile synchronization is not implemented and is not represented as available.
- NOVA 0.15.0 compilation and APK artifact validation are pending GitHub Actions.

## Not implemented yet
- Complete app metadata extraction and reliable per-application storage usage.
- Profile-specific settings beyond favorites.
- APK signing-certificate/package metadata inspection before installer hand-off.
- Reliable per-application storage usage and cache breakdown.
- Device identity verification against a trusted per-device profile and build fingerprint.
- Complete vendor-independent special-role detection; some firmware hides or formats role data differently.
- Safe disable/enable execution, operation journal, post-action verification, and restore.
- Vendor-specific protected package profiles and maintenance planner.
- Automated device-farm testing, release signing, and Play distribution.
- AOSP device build, privileged NOVA services, OS-level profiles, signed OTA and recovery.

## Validation
Version 0.5.0 passed GitHub Actions run [50665514821](https://github.com/yokezy/novatv/actions/runs/50665514821): mobile and TV debug APK build and artifact upload succeeded.
Version 0.6.0 introduced the first NOVA Home launcher/profile/APK-installer hand-off implementation. Version 0.7.0 added application icons and visible focus feedback. Version 0.8.0 adds device-settings hand-off shortcuts. Version 0.9.0 adds a profile-specific compact-card preference. Version 0.10.0 introduced a restrained monochrome visual system. Version 0.11.0 replaces the fixed left rail with a horizontal top navigation, adds an editorial split hero with live device facts, and presents favorites in a horizontal app rail. Version 0.12.0 adds Back-button navigation from inner sections to Home and passed GitHub Actions run [50671021817](https://github.com/yokezy/novatv/actions/runs/50671021817). Version 0.13.0 refreshes the installed-app catalog and device facts on activity resume; its CI build is pending. The mobile visual-alignment work is being built as NOVA 0.15.0; earlier 0.14.0 build attempts failed during Kotlin compilation and were superseded by corrective commits. NOVA 0.16.0 adds app details and system-confirmed uninstall hand-off; its CI build must pass before APKs are distributed. Physical Android TV / Google TV and phone testing is still required, especially for default-home selection, directional navigation, package visibility, ADB pairing and APK installer behavior.

## Platform boundary
An ordinary Android TV application cannot silently acquire system privileges or clear another app's private cache. ADB commands require an explicitly paired host identity and an authenticated session. The current remote maintenance operation remains read-only.

NOVA Home profiles on stock firmware separate only NOVA's own preferences; they do not create separate Android users or isolate installed apps' private data. APK installation is delegated to the Android system installer and requires user confirmation.

NOVA OS is a future AOSP-based firmware target, not a feature that can be enabled inside the current app. See `docs/NOVA_OS_VISION.md` and `docs/ROADMAP.md`.
