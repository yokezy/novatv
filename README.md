# NOVA TV

NOVA TV is an Android companion and TV experience for understanding, maintaining, and managing Android TV / Google TV devices.

## Product direction
- **Mobile companion:** discover a TV, pair/connect through Android Debug Bridge (ADB), inspect device state, review a proposed plan, and run explicitly approved reversible actions.
- **TV application:** a remote-friendly interface for device status, guidance, and NOVA features that do not require privileged system access.
- **Visual identity:** editorial, high-contrast, Awwwards-inspired digital design with expressive typography, restrained electric-blue accents, generous spacing, and purposeful motion. The TV interface remains legible and usable from a sofa.

## Safety principles
1. Read-only inspection comes first.
2. Show the exact proposed changes before execution.
3. Never remove or disable protected system, accessibility, connectivity, input, package-installer, or recovery components.
4. Prefer reversible per-user disable operations over uninstalling packages.
5. Record every operation and verify its result; provide a recovery path.
6. Do not scan arbitrary IP ranges. Discover advertised services and require explicit pairing/connection.
7. Device-specific actions require a verified model/build profile. Unknown devices get inspection-only or universally safe actions.

## Repository layout
- `app/mobile` — phone/tablet companion.
- `app/tv` — Android TV / Google TV interface.
- `core/model` — shared domain types and contracts.
- Additional discovery, ADB, policy, planning, execution, and restore modules will be added behind these contracts.

## Current status
This is the initial application foundation: two Android app targets, a shared Kotlin model module, basic Compose entry screens, and architecture/security notes. It is not yet a complete cleaner, and no APK is published. ADB pairing, discovery, probing, policy evaluation, and reversible execution are subsequent implementation milestones.

## Build
Requirements: JDK 17+, Android SDK, Android Studio or Gradle.

```bash
./gradlew :app:mobile:assembleDebug
./gradlew :app:tv:assembleDebug
```

The Gradle wrapper is not included in this first commit; generate it with a compatible Gradle 8.9 installation using `gradle wrapper --gradle-version 8.9`.

## License
No license has been assigned yet. Third-party code, assets, fonts, and trademarks must be reviewed before reuse.
