# NOVA — 18 approved feature directions

The complete approved scope is retained. The goal is to deliver all 18 directions with real behavior, tests and honest platform-capability reporting.

| # | Feature | Delivery boundary |
|---:|---|---|
| 1 | Dynamic Home | Profile-aware layout; no fabricated activity data |
| 4 | Personal widgets | Clock, device facts, network and storage; weather requires a provider |
| 9 | Update Center | Version/source discovery; updates remain user-confirmed |
| 10 | Universal Search | Installed apps, NOVA sections, settings and future store catalogue |
| 11 | Voice Control | Speech input where available; confirmation for consequential actions |
| 16 | Maintenance Center | Read-only diagnostics first; no fake RAM cleaning or privileged cache clearing |
| 17 | Network Diagnostics | Connectivity checks; throughput tests require a real test endpoint |
| 18 | Device Passport | Firmware, model, API, ABI, display, memory, storage and exposed capabilities |
| 19 | Privacy Center | Permission visibility and system-settings hand-offs |
| 20 | Settings Backup | Versioned export/import, checksum validation and safe restore preview |
| 21 | User Profiles | NOVA-scoped settings and app preferences on stock Android |
| 22 | Child Mode | PIN and allow-list inside NOVA; not OS-level isolation |
| 24 | Guest Mode | Temporary NOVA profile without owner preferences |
| 25 | Notification Center | Persistent notices with read state and categories |
| 26 | NOVA Store | Signed catalogue, checksum and signing-certificate verification |
| 28 | NOVA OS | Separate AOSP firmware track, not an ordinary launcher feature |
| 29 | NOVA Connect | Authenticated local pairing and user-approved device/file actions |
| 30 | Unified Shell | Shared visual language; system surfaces require NOVA OS |

## Dependency order

1. Shared domain contracts, capability reporting, persistence and migration.
2. Home, widgets, search, device passport, network diagnostics and read-only maintenance.
3. Update discovery, privacy hand-offs, notifications and verified backup/restore.
4. Profile policy, PIN-protected child mode and guest mode.
5. Store trust pipeline and authenticated NOVA Connect.
6. AOSP reference-device selection, reproducible build/recovery pipeline and system integration.

## Engineering rules

- Every visible control must perform its stated action or clearly report why it is unavailable.
- Device-dependent functions report one of: AVAILABLE, LIMITED_BY_FIRMWARE, REQUIRES_PERMISSION, REQUIRES_PROVIDER or FUTURE_OS.
- No silent APK installation, permission escalation, unsupported cache clearing or claims of OS-level user isolation on stock firmware.
- Store packages require catalogue provenance, SHA-256 verification and signing-certificate validation before installation is offered.
- Backups are schema-versioned, checksummed and previewed before restore; no overwrite without explicit confirmation.
- NOVA OS requires a named target board, reproducible AOSP build, boot/recovery validation, signed updates and rollback.

## Current baseline — NOVA Home 0.29.0 workstream

The current feature branch adds a stock-Android capability matrix, read-only network diagnostics, a device passport view, conservative storage/RAM assessment in the Maintenance Center, a Privacy Center inventory of granted dangerous app permissions with system-settings hand-off, expanded search across apps/profiles/sections, and versioned SHA-256-checked export/import of NOVA-owned preferences with an explicit restore confirmation. These are real initial slices, not completion of the 18-feature scope. Permission visibility is limited by Android package visibility and firmware behavior; physical-device validation remains required.

The companion source under app/mobile is not included in the active Gradle settings yet. NOVA Connect therefore remains a separate integration task; no paired-device control is claimed by this TV build.
