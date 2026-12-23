# Implementation status — NOVA Home 0.36.0 (CI build pending; physical device validation pending)

## Implemented
- Android TV application target with a shared domain-model module.
- Shared device and maintenance-plan domain models.
- Conservative, read-only package safety policy with unit tests.
- Android 11+ wireless ADB pairing using the Kadb Android client.
- TV-side local read-only facts: manufacturer, model, Android release/API, installed package count, screen resolution, hardware platform, RAM and app data partition capacity/availability.
- NOVA Home launcher preview registered for standard Android HOME and Android TV launcher entry points.
- Installed app discovery through both standard Android `LAUNCHER` and TV-specific `LEANBACK_LAUNCHER` activities, with the matching activity used for launch; real application-icon rendering.
- NOVA Home app-library filters for all launchable apps, profile favorites, user-installed apps, launchable system apps and hidden apps; alphabetical sorting in both directions and search by label or package name.
- Profile-scoped app hiding and restoration without uninstalling the app from Android; the app-management panel also shows package name, app type and installed version.
- Refresh the installed-app catalog and device facts whenever NOVA Home returns to the foreground, so newly installed or removed apps are reflected without restarting the launcher.
- Detect the runtime platform family (Sber / Salute TV, Android TV / Google TV, or generic Android) from firmware identity and Leanback feature flags; show supported ABIs in Settings.
- Discover and launch TV-only applications that expose `LEANBACK_LAUNCHER` without a standard `LAUNCHER` activity, in addition to regular Android apps.
- Keep one shared APK target; inspect packaged native libraries during CI and require `armeabi-v7a` whenever native `.so` files are present.
- Visible focus-state feedback on TV app cards for directional remote navigation; larger cards and icons, higher-resolution launcher-activity icon extraction, and direct one-press favorite toggling.
- Home-screen visual refresh: a wide graphite welcome hero personalized with the active profile, a direct route into the app library, and larger centered favorite-app tiles with clear focus borders; the device diagnostics card remains available in Settings rather than occupying the hero.
- System settings hand-off shortcuts for Wi-Fi, display, sound, internal storage, app settings and general settings; unsupported intents are reported without crashing.
- NOVA app-scoped profiles with creation, switching, deletion, primary/child profile type, editable age and gender, user-selected profile photo, separately stored favorites, and a per-profile compact/standard app-card density preference.
- APK file selection handed off to Android's package installer; installation remains subject to Android's own user confirmation and install-source policy.
- App management actions in NOVA Home: open Android app details for an installed launchable app, or request uninstall for non-system apps through Android's own confirmation UI. System apps are explicitly excluded from the uninstall action.
- NOVA OS AOSP product boundary, profile-isolation model, APK trust flow, hardware requirements and delivery gates documented in `docs/NOVA_OS_VISION.md`.

## Not implemented yet
- Complete app metadata extraction and reliable per-application storage usage.
- User-created application categories and a full parental-control policy (age restrictions, PIN and app allow-list).
- APK signing-certificate/package metadata inspection before installer hand-off.
- Reliable per-application storage usage and cache breakdown.
- Device identity verification against a trusted per-device profile and build fingerprint.
- Complete vendor-independent special-role detection; some firmware hides or formats role data differently.
- Safe disable/enable execution, operation journal, post-action verification, and restore.
- Vendor-specific protected package profiles and maintenance planner.
- Automated device-farm testing, release signing, and Play distribution.
- AOSP device build, privileged NOVA services, OS-level profiles, signed OTA and recovery.

## Validation
Version 0.5.0 passed GitHub Actions run [50665514821](https://github.com/yokezy/novatv/actions/runs/50665514821): mobile and TV debug APK build and artifact upload succeeded. Version 0.6.0 introduced the first NOVA Home launcher/profile/APK-installer hand-off implementation. Version 0.7.0 added application icons and visible focus feedback. Version 0.8.0 adds device-settings hand-off shortcuts. Version 0.9.0 adds a profile-specific compact-card preference. Version 0.10.0 introduced a restrained monochrome visual system. Version 0.11.0 replaces the fixed left rail with a horizontal top navigation, adds an editorial split hero with live device facts, and presents favorites in a horizontal app rail. Version 0.12.0 adds Back-button navigation from inner sections to Home and passed GitHub Actions run [50671021817](https://github.com/yokezy/novatv/actions/runs/50671021817). Version 0.13.0 refreshes the installed-app catalog and device facts on activity resume. The mobile visual-alignment work was explored in NOVA 0.15.0; earlier 0.14.0 build attempts failed during Kotlin compilation and were superseded by corrective commits. NOVA 0.16.0 adds app details and system-confirmed uninstall hand-off. NOVA TV 0.17.0 adds app-library filters and sorting. NOVA TV 0.18.0 adds profile-scoped app hiding/restoration and version details; its TV-only CI build passed in run [50730566662](https://github.com/yokezy/novatv/actions/runs/50730566662). NOVA TV 0.19.0 adds platform detection, ABI diagnostics and TV-only `LEANBACK_LAUNCHER` discovery/launch; the CI build passed and the APK contains `armeabi-v7a`, `arm64-v8a`, `x86` and `x86_64`. Version 0.19.1 corrects the Settings description to report the actual APK ABI payload. Version 0.20.0 adds NOVA-first device identity, redesigned app-library sizing, primary/child profiles with editable metadata and custom photos, expanded hardware diagnostics, and the refreshed profile-aware Home hero/favorite tiles. Physical testing on Sber Salute TV (starting with the 2000-series and newer), Android TV / Google TV and TV boxes remains required, especially for default-home selection, directional navigation, package visibility, settings hand-offs and APK installation.

## Sber / Salute TV compatibility
The Sber developer help for Salute TV states that third-party APKs must be Android TV / Smart TV adapted and identifies `armeabi-v7a` as the device architecture requirement. The CI pipeline inspects the actual APK: if it contains native `.so` libraries, it requires the Sber-documented `armeabi-v7a` ABI; if it contains none, the package is ABI-independent. This does not by itself prove runtime compatibility: vendor firmware may restrict package visibility, HOME-role selection, system settings intents or file-picker availability. Sber's official app cabinet (`apps.sber.ru/my`) or USB route is the fallback installation path. Physical testing on each supported device generation remains a release gate.

## Platform boundary
An ordinary Android TV application cannot silently acquire system privileges or clear another app's private cache. ADB commands require an explicitly paired host identity and an authenticated session. The current maintenance engine does not perform privileged system mutations; app management is delegated to Android's own settings and confirmation screens.

NOVA Home profiles on stock firmware separate only NOVA's own preferences; they do not create separate Android users or isolate installed apps' private data. APK installation is delegated to the Android system installer and requires user confirmation.

NOVA OS is a future AOSP-based firmware target, not a feature that can be enabled inside the current app. See `docs/NOVA_OS_VISION.md` and `docs/ROADMAP.md`.


## Home discovery update — 0.21.0
- Added profile-scoped recent launch history (up to 12 apps) and a Home rail for recently opened apps.
- Added a recently installed apps rail based on Android package first-install timestamps.
- Added an explicit catalogue empty state for film/series releases; no fabricated content or third-party watch history is displayed without a provider integration.
- Refreshed the welcome hero and favorite app tiles to match the approved NOVA visual direction.
- CI build and physical TV validation are required before calling this release device-ready.


## Ambient Home scenes — 0.22.0
- Added four built-in ambient backdrop palettes (Graphite, Dawn, Mist, Night) inspired by the layered scene concept in tvOS Launcher.
- Backdrop selection is saved locally and restored on next launch; the mountain composition adapts to the selected palette.
- This is an original Compose implementation; third-party APK artwork, fonts, icons, and code are not copied.
- CI build and TV remote/focus validation are pending.


## Remote quick control center — 0.23.0
- Added a TV remote shortcut: Menu or F1 toggles the NOVA quick control center while the launcher is active.
- Added quick links to Wi-Fi, display, sound and Android settings; unsupported intents are reported instead of crashing.
- Added live RAM and internal-storage summaries to the panel.
- This panel cannot overlay other applications yet; global overlay/remote interception requires platform permissions or system-level integration and is not claimed.
- Build and remote-key validation pending.


## NOVA Home personalization update — 0.24.0
- Added a launcher-wide search entry point for installed applications and package identifiers, with direct launch from results.
- Added persisted Home widget visibility preferences for Favorites, Recent apps, Recently installed apps, and Device status.
- Added live RAM and storage summary cards to the Home screen when the device widget is enabled.
- Widget preferences are stored locally on the device; they are not isolated per NOVA profile in this release.
- Search across streaming catalogues and inside third-party applications is not available until provider integrations exist.
- Build, automated tests, and physical remote/focus validation pending.


## Device compatibility diagnostics — 0.25.0
- Added a Settings report for firmware-exposed Leanback, touchscreen, Wi-Fi, Bluetooth and Ethernet feature flags.
- Added a read-only list of Android HOME activity handlers visible to NOVA. This does not claim that the firmware permits selecting a third-party launcher.
- Updated the Sber compatibility guide and corrected stale documentation about the APK's native-library/ABI packaging.
- Physical validation remains required on real Sber 5000-series devices and other target firmware.


## App library refinement — 0.26.0
- Expanded the app-library search field to full content width and clarified its placeholder.
- Added live counts to all category filters and a clear active-category heading.
- Increased launcher icon size and app-card height for TV-distance readability.
- Sber default Home selection is documented as firmware-dependent; no blanket claim that Sber prohibits third-party launchers is made.
- Build and physical remote/focus validation pending.


## Profile personalization and HOME setup — 0.27.0
- Moved Home widget visibility and backdrop selection to profile-scoped preference keys; existing global preferences are used as migration defaults so current installations retain their previous layout.
- Added direct shortcuts to Android's HOME selection and default-app settings where the firmware exposes those screens; unsupported vendor routes remain a device-specific validation item.
- Updated the in-app version label and release metadata to 0.27.0.
- Clarified that NOVA child profiles are labels/preferences only and do not yet enforce app restrictions or system-level access control.
- CI build and physical remote/focus/default-HOME validation pending.


## Sber 2000-series compatibility target — 0.28.0
- Expanded the documented target from Sber 5000-series onward to Sber / Salute TV devices in the 2000-series model-code family and later.
- Added runtime recognition for Sber SDX-style model codes when vendor build strings do not explicitly contain Sber or Salute identifiers.
- Kept the APK minimum Android API at 26 and retained ABI coverage for `armeabi-v7a`, `arm64-v8a`, `x86` and `x86_64`; CI validates the packaged ABI payload.
- Physical-device installation, remote-control, app-launch and HOME-role validation remains outstanding for each specific 2000-series model / firmware combination.


## NOVA Home 0.28.0 — Sber 2000-series compatibility expansion
- Expanded runtime recognition to Sber / Salute TV SDX model identifiers, including the 2000-series target.
- Retained a universal APK and CI architecture check for `armeabi-v7a` when native libraries are packaged.
- GitHub Actions build passed in run [50873336885](https://github.com/yokezy/novatv/actions/runs/50873336885); physical testing remains outstanding.
- This software-side recognition does not certify every model or firmware revision. Installation, remote navigation, app discovery, launch and default HOME selection still require checks on representative devices.


## NOVA Home 0.28.1 — non-blocking startup
- Initial device facts now use a lightweight placeholder while installed-app inventory and device diagnostics load on `Dispatchers.IO`.
- This avoids running the installed-package count query synchronously during initial Compose composition.
- The foreground refresh remains asynchronous and continues to update the inventory when NOVA returns from another app.
- CI validation is required before distributing this patch.


## NOVA Home 0.28.2 — accurate recent-app history
- `launchApp` now reports whether Android actually accepted the launch request.
- Per-profile recent history is updated only after a successful `startActivity`; failed or stale launch targets no longer appear as recently used.
- Launch failures remain visible through the existing status message.
- CI validation is required before distributing this patch.


## Startup refresh guard — 0.28.3
- Prevent the initial activity resume event from starting a second package inventory scan while the first asynchronous inventory and device-facts load is still running.
- Keep foreground refresh behavior for later returns to NOVA Home, so newly installed or removed applications continue to appear without restarting the launcher.
- Initial loading and subsequent refreshes remain on the IO dispatcher; physical startup-time and remote-navigation checks are still required on target TVs.


## Profile photo decoding — 0.28.4
- Move avatar image decoding off the Compose UI thread to the IO dispatcher.
- Read image bounds first and downsample large photos to a maximum 256-pixel edge before decoding the bitmap used by the profile avatar.
- Keep the existing fallback initials visible while a photo is loading or if its URI cannot be decoded.
- This reduces transient memory pressure and avoids synchronous image decoding during composition; physical validation on target TVs remains pending.
- CI distribution filename for this release: `NOVA-Home-0.28.4-Universal.apk`.


## Release candidate 0.34.0 — remote navigation and recent-app selection
- The avatar navigation trigger now uses the shared TV focus surface and retains its circular shape, so its focus ring and selected state are consistent with the rest of the remote-driven interface.
- Recent-app selection is extracted into a platform-neutral policy: it respects the profile's most-recent-first order, ignores packages no longer installed, and skips apps hidden in the active profile. The selection logic has dedicated unit tests.
- Version metadata and the CI distribution filename are aligned at 0.34.0 / versionCode 39.
- GitHub Actions must pass the core model unit tests and TV APK build before this release candidate is distributed.
- This remains a debug APK. No physical television has yet been validated in this work session; firmware-specific HOME selection and device compatibility remain release gates.


## Device-family identification accuracy
- Runtime platform identification is extracted into a pure classifier with unit tests for vendor identity, SDX-style model identifiers, Leanback fallback and generic Android fallback.
- The Settings label no longer describes an SDX model match as proof of compatibility. It explicitly states that firmware-specific compatibility still requires device testing.
- This distinction is intentional: identifying a model family is not the same as validating installation, HOME-role selection, app discovery or remote behavior.


## Release candidate 0.35.0 — honest profile capability messaging
- The profile screen now explicitly warns that a child profile on stock Android is only a separate NOVA preference profile. It does not block app launches, Android settings or switching launchers.
- Removed the guest-mode wording from profile search metadata because a true temporary guest profile is not implemented yet.
- Version metadata and CI distribution filename are aligned at 0.35.0 / versionCode 40.


## Release candidate 0.36.0 — capability accuracy and diagnostics
- Added `NOT_IMPLEMENTED` to the capability state model. Stock Android no longer reports the update catalogue, NOVA voice routing, child restrictions, guest sessions, notification inbox or active-build NOVA Connect as available.
- A device speech-recognition service is not treated as an implemented NOVA voice feature. A child-profile label is not described as an active parental-control system.
- Maintenance assessment clamps reported free storage and RAM to the valid total range and prevents negative application counts in its output.
- Regression tests cover the corrected capability states and inconsistent resource metrics.
- Release version: 0.36.0 / versionCode 41. CI build and physical-device validation are pending.
