# Architecture

## Application targets
- app:mobile: companion application. Discovers ADB services, performs Android 11+ wireless pairing, stores the host identity encrypted with Android Keystore, opens authenticated ADB TLS sessions, and reads third-party package inventory.
- app:tv: remote-first TV dashboard with local read-only device facts. It has no automatic system privileges.
- core:model: shared Kotlin device, snapshot, plan, and execution contracts plus package-safety policy.

## Current data flow
Mobile: NSD/mDNS discovery -> user enters pairing code from TV settings -> ADB SPAKE2/TLS pairing -> encrypted host identity persisted locally -> authenticated TLS ADB transport -> fixed read-only package inventory command.

TV: Android framework read-only APIs -> collect manufacturer/model/Android version, package count, and data partition storage -> render dashboard.

## Target maintenance data flow
Discovery -> explicit authenticated ADB pairing -> verify device identity -> read-only probe -> policy evaluation -> preview plan -> user approval -> reversible operation -> post-operation verification -> journal and recovery.

## Design system
NOVA uses an editorial digital aesthetic: oversized but restrained typography, dark atmospheric surfaces, deliberate asymmetry, fine metadata labels, and a cool luminous accent. On TV, preserve large focus targets, visible focus indication, readable contrast, and directional navigation. Motion must communicate state, not delay tasks.

## Planned core modules
As the product grows, split discovery, ADB transport, probing, policy, planning, execution, and restore into independently testable modules. Keep Android framework dependencies at the platform boundary.

## Long-term NOVA OS architecture
The stock-firmware product and the future system image are separate delivery levels:
- NOVA Home runs as an ordinary launcher/application on supported existing Android TV firmware. Profiles at this level are app-scoped unless the host OS explicitly supports real Android users.
- NOVA OS is a future AOSP-based firmware target with system-level services, OS users/profiles, integrated settings, package management, OTA and recovery. It requires a device-specific BSP and a verified boot/recovery path.

The detailed product boundary, security rules, profile model, APK trust flow, hardware requirements and delivery gates are defined in [NOVA OS Vision](NOVA_OS_VISION.md).

## Architecture rules for future work
- Keep product/domain contracts independent from Android framework classes and device-board details.
- Route platform operations through explicit interfaces; UI must not issue shell commands or perform privileged actions.
- Represent device capabilities and profile isolation levels explicitly rather than assuming every vendor firmware behaves alike.
- Treat app-scoped profiles and OS-level Android users as different security guarantees.
- Do not add system-image flashing, privileged package operations, or OTA execution until exact-device identity, signature verification, recovery and rollback are implemented and tested.
