# NOVA OS — product and platform direction

## Product definition

NOVA OS is the long-term system platform for compatible Android TV devices. It is not simply a launcher theme or a remote-maintenance application. The intended product combines:
- NOVA Home: the TV-first home screen and application shell.
- NOVA Settings: a consistent settings experience for display, sound, network, storage, accounts, privacy, and device controls.
- NOVA Profiles: multiple user experiences with separate preferences and, where the underlying Android build supports it, OS-level user data separation.
- NOVA Apps: installation and management of APK packages with signature, source, permission, and compatibility checks.
- NOVA System: system services, update mechanism, recovery strategy, and hardware integration based on AOSP.

## Two delivery levels — keep the distinction explicit

### Level 1: NOVA Home on existing Android TV / Google TV

This is an installable application/launcher running on the vendor's existing firmware. It can provide a custom home screen, app catalogue, shortcuts, selected settings entry points, and NOVA-branded profile selection/preferences. Its permissions are limited by the host firmware and Android application sandbox.

An app-level profile in this mode is a NOVA interface/profile, not a separate Android OS user. It cannot promise isolation of app data, independent installed-app sets, or separate system accounts unless the device firmware exposes the required multi-user APIs and policy.

APK installation must use Android's supported package installer flow and user confirmation. A launcher cannot silently grant itself system privileges or freely manage other applications' private data.

### Level 2: NOVA OS firmware based on AOSP

This requires a separately built and signed Android system image for a defined device or hardware family. It may provide true Android users/profiles, system-level settings integration, privileged package management, OTA updates, and deeper resource controls, subject to Android platform rules and hardware/vendor support.

AOSP source alone is not sufficient to boot on arbitrary televisions. Each target needs a compatible bootloader, kernel, device tree, vendor HALs/blobs, graphics/audio/video codecs, Wi-Fi/Bluetooth, remote-control input, suspend/wake, DRM/media certification where required, and a recoverable flashing path. Hardware selection and vendor BSP access are gating requirements.

## Proposed system architecture

Keep product logic independent of a particular TV board wherever possible. Use explicit platform interfaces and device-specific implementations.

- `nova-home`: launcher UI, navigation, focus model, app discovery, home content.
- `nova-profiles`: profile catalogue, avatar, per-profile preferences, parental policy hooks.
- `nova-settings`: settings screens and typed settings contracts.
- `nova-apps`: package catalogue, installer hand-off, installed-app inventory, signature/source metadata.
- `nova-device`: device identity, capabilities, hardware facts, diagnostics.
- `nova-maintenance`: read-only probes, safety policy, plan preview, operation journal, recovery contracts.
- `nova-update`: update metadata, integrity verification, staged update and rollback contracts.
- `nova-platform-api`: interfaces that isolate NOVA product code from Android framework and vendor-specific code.
- `platform/aosp`: future AOSP product configuration, overlays, privileged services, init/SELinux policy and device builds.
- `platform/devices/<vendor>-<board>`: per-device kernel/BSP integration, device tree, HAL configuration and build targets.

Do not put board-specific assumptions in shared product modules. Do not let UI code execute shell commands or perform privileged operations directly.

## Profile model

Represent a profile with a stable ID, display name, avatar, preferences, restrictions, and an explicit isolation level:
- `APP_SCOPED`: NOVA-only preferences on stock firmware. No claim of Android user-data separation.
- `OS_USER`: mapped to a real Android user/profile on a supported NOVA OS build.

The UI must disclose the active isolation level. Never silently downgrade an OS-level profile to app-scoped storage while implying that application data is separate. Profile switching must not expose another user's private app data.

## APK installation and trust

The installer flow must:
1. Accept a package from a trusted source or a user-selected local file.
2. Inspect package name, version, min/target SDK, signing certificate, requested permissions, and ABI compatibility when available.
3. Check whether an installed package would be updated, downgraded, or replaced by a different signer.
4. Show the source and risk summary before installation.
5. Hand off to the platform package installer or a privileged NOVA service only on a controlled AOSP build.
6. Verify the resulting package state and retain an auditable result.

Never bypass signature verification. Never describe arbitrary APK files as safe merely because installation succeeds.

## Security and recovery principles

- Least privilege: launcher and ordinary apps remain unprivileged.
- Separate UI, policy, and execution layers.
- Require explicit confirmation for destructive or privileged changes.
- Maintain an operation journal and verify postconditions.
- Design update and rollback before enabling system-image updates.
- Keep a documented recovery/restore route for every supported device.
- Do not flash an image unless the exact device identity and image compatibility have been verified.
- Keep secrets in platform-backed secure storage; do not log pairing credentials or private keys.

## Delivery sequence

1. Stabilize NOVA TV 0.x: validate ADB pairing on physical devices, improve inventory, establish device identity and capability reporting. Keep remote actions read-only.
2. Extract reusable NOVA product contracts: device, app inventory, profile, settings, capability, and update models. Add tests independent of Android UI.
3. Build NOVA Home for stock Android TV: launcher experience, app discovery, focus/navigation, settings entry points, and clearly labelled app-scoped profiles.
4. Build NOVA Settings and NOVA Apps: safe settings surfaces and supported APK installer hand-off.
5. Select a development target: choose a TV box / reference board with unlockable bootloader, maintained kernel/BSP, working media stack, and a recoverable flashing method.
6. Bring up an AOSP engineering build for that exact target; validate boot, remote, display, audio, networking, codecs, sleep/wake, updates, and recovery.
7. Add OS-level profiles, privileged NOVA services, system settings integration, verified OTA, and production hardening only after the device foundation is stable.

## Exit criteria before calling it NOVA OS

- A named, physically available target device and documented hardware revision.
- Repeatable AOSP build and reproducible image artifacts.
- Verified boot and recovery/rollback procedure.
- Working remote, display, audio, network, media playback, sleep/wake.
- APK install/update/uninstall with signature and permission review.
- True OS-level profile separation demonstrated on-device.
- Signed update path with integrity checks and rollback.
- Security review and device-specific compatibility matrix.

Until these criteria are met, describe the stock-firmware product as NOVA Home / NOVA TV, not as a full operating system.
