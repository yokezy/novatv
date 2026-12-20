# Roadmap

## Foundation — implemented
- [x] Mobile and TV Android application targets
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
- [ ] Collect friendly application labels and icons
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

## Product release
- [ ] Full remote navigation and focus-state audit
- [ ] Motion and accessibility review
- [ ] Localization and compatibility testing
- [ ] Release signing, privacy review, and store preparation
