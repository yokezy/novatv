# Roadmap

## Foundation — implemented
- [x] Android TV application target
- [x] Shared domain contracts
- [x] Initial visual direction and TV navigation
- [x] NSD discovery of advertised ADB services
- [x] Read-only local TV device facts
- [x] Architecture and safety notes

## Authenticated connectivity — implemented
- [x] ADB TLS pairing flow and encrypted key persistence
- [x] Authenticated ADB transport/session
- [x] Remote read-only third-party package inventory

## Package safety intelligence — in progress
- [x] Detect default home/launcher activities when exposed by firmware
- [x] Detect current input method and enabled accessibility services
- [x] Detect active device-admin components when exposed by firmware
- [x] Detect permission-controller activity when exposed by firmware
- [x] Surface detected special roles in the mobile inventory
- [ ] Verify device identity against a trusted per-device profile and build fingerprint
- [x] Collect friendly application labels and render application icons in NOVA Home
- [ ] Validate role detection across major TV vendors and Android versions

## Planning
- [x] Conservative protected-package policy foundation
- [ ] Verified model/build capability profiles
- [ ] Human-readable proposed plan and risk explanation

## Safe maintenance
- [ ] Reversible disable/enable operations
- [ ] Operation journal and post-action verification
- [ ] Restore point and recovery instructions
- [ ] Automated tests for policy and planner

## NOVA Home — preview implemented; device validation pending
- [x] Register a standard Android HOME entry point alongside TV launcher entry points
- [x] Build a dark, remote-oriented home shell with Home, Apps, Profiles and Settings sections
- [x] Discover installed launchable apps and launch them
- [x] Add profile creation, switching and deletion
- [x] Store profile-scoped favorites separately
- [x] Disclose that stock-firmware profiles do not isolate other apps' data
- [x] Select an APK and hand it to Android's system package installer for user-confirmed installation
- [x] Extract and render actual application icons
- [x] Add visible focus-state feedback to app cards for TV remote navigation
- [x] Add app-library filters for all apps, favorites, user-installed apps and launchable system apps
- [x] Add alphabetical app sorting in both directions and search by label/package
- [x] Show installed application version details in the app-management panel
- [x] Hide and restore apps in the NOVA library without uninstalling them, separately per profile
- [x] Add a hidden-apps filter to the app library
- [x] Detect Sber / Salute TV, Android TV / Google TV and generic Android at runtime and show platform / ABI diagnostics.\n- [x] Report Leanback, touchscreen, Wi-Fi, Bluetooth and Ethernet feature flags, plus visible Android HOME handlers.\n- [x] Improve app-library search, category counts, active category labels and icon sizing.
- [x] Discover and launch both regular Android apps and TV-only apps that expose `LEANBACK_LAUNCHER`.
- [x] Keep one universal APK; CI inspects native `.so` payloads and requires `armeabi-v7a` whenever native libraries are packaged.
- [ ] Validate installation and launch on Sber Salute TV devices, starting with the 2000-series and newer.
- [ ] Refine app metadata and directional focus behavior across physical devices
- [x] Persist a profile-specific compact/standard app-card density preference
- [x] Introduce a restrained monochrome visual system with neutral surfaces and precise focus states
- [x] Replace the fixed sidebar with horizontal top navigation
- [x] Add an editorial split hero and horizontal favorites rail
- [x] Persist profile-specific recent application launch history (last 12 apps)
- [x] Show recently opened and recently installed apps on the Home screen
- [ ] Connect a real film/series catalogue provider for new releases and recommendations
- [ ] Integrate supported media services for watch-progress / continue-watching data
- [x] Add Home widget visibility preferences for Favorites, Recent apps, Recently installed apps, and Device status
- [x] Add launcher-wide app/package search entry point
- [x] Move Home widget visibility and backdrop preferences into each individual NOVA profile
- [ ] Connect a real film/series catalogue provider for unified content search
- [x] Persist profile-specific Home backdrop and widget visibility
- [ ] Persist additional profile-specific appearance and behavior settings
- [ ] Add user-created app categories with profile-specific membership and ordering
- [ ] Implement PIN-protected child profile restrictions and app allow-lists
- [x] Add settings shortcuts for Android HOME selection and default-app settings where exposed by firmware.
- [ ] Validate default-home selection and directional focus on physical TV devices, including whether Sber firmware allows third-party HOME role selection.
- [ ] Add APK package/signature metadata review before installer hand-off
- [x] Add standard Android settings hand-offs for Wi-Fi, display, sound, storage, apps and general settings
- [x] Refresh installed-app inventory and device facts when NOVA Home returns to the foreground
- [x] Open Android's application-details screen from an app card
- [x] Request uninstall for non-system apps through Android's confirmation flow
- [x] Keep system apps out of NOVA's uninstall action
- [x] Handle the remote Back button by returning from inner sections to Home
- [ ] Add real device capability reporting and manufacturer-specific settings hand-offs

## NOVA OS — AOSP platform track
- [ ] Select and acquire a development TV box/reference board with unlockable bootloader and maintained BSP
- [ ] Document exact board revision, boot chain, kernel and vendor components
- [ ] Produce a repeatable AOSP engineering build for the selected target
- [ ] Validate remote, display, audio, network, codecs, sleep/wake and recovery
- [ ] Implement system-level settings and privileged NOVA services
- [ ] Implement true Android OS users/profiles and verify data separation
- [ ] Implement signed OTA updates, integrity checks and rollback
- [ ] Complete device-specific security and compatibility validation

## Product release
- [ ] Full remote navigation and focus-state audit
- [ ] Motion and accessibility review
- [ ] Localization and compatibility testing
- [ ] Release signing, privacy review, and store preparation

## NOVA OS release gate
NOVA OS must not be described as a complete operating system until a named physical target has a repeatable AOSP build, verified boot and recovery, working core hardware/media functions, true OS-level profile separation, trusted APK installation, and a signed update/rollback path. See [NOVA OS Vision](NOVA_OS_VISION.md).


## NOVA Home 0.27.0
- [x] Move Home widget visibility and backdrop preferences to the active NOVA profile, with migration fallback to existing global preferences.
- [x] Add direct Android HOME/default-app settings shortcuts when exposed by firmware.
- [x] Clarify child-profile limitations until PIN-based restrictions are implemented.
- [ ] Validate the new profile switching behavior and HOME settings route on physical Sber/Android TV devices.


## Sber 2000-series expansion — 0.28.0
- [x] Expand compatibility target to Sber / Salute TV 2000-series model-code families and later models.
- [x] Recognize SDX-style model identifiers in runtime platform detection.
- [x] Keep `armeabi-v7a` in the universal APK and retain CI ABI verification.
- [ ] Validate installation and first launch on representative Sber 2000-series models.
- [ ] Validate remote navigation, package discovery, app launch and default HOME behavior per firmware.
