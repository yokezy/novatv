# Security model

- ADB access is powerful. Pair only after a clear user action and display the target device identity.
- Discovery uses advertised NSD services. No private IP range sweep is performed.
- Discovery is not authentication: finding an ADB endpoint does not authorize commands.
- Use Android 11+ wireless ADB pairing and TLS connection services. Do not send commands to legacy plaintext _adb._tcp endpoints.
- Pairing code entry is an explicit user action. The pairing and connection ports are separate services.
- Persist the ADB host identity encrypted with AES-GCM. Keep the AES key in Android Keystore; never log, export, or transmit the private key.
- Default to read-only diagnostics.
- Every mutation must be visible in a plan with package, reason, risk, and reversibility.
- Maintain a conservative protected-package policy. Protect Android framework, System UI, Settings, package installer, permission controller, accessibility, input/remote services, networking, Bluetooth, Google services, and vendor-critical components.
- Never act on a device profile that does not match the observed manufacturer, model, and build fingerprint.
- Verify device identity before each mutating session and after reconnect.
- Journal each operation and verify the resulting package state. Stop on unexpected results.
- Prefer disable-for-user over uninstall. Provide explicit restore operations.
- No root exploit, privilege escalation, hidden destructive action, or silent launcher replacement.

## Current package proposal gate

The shared PackageSafetyPolicy is a read-only assessment layer. It fails closed unless the app is enabled, explicitly selected by the user, the target device identity has been verified, and a restore baseline has been captured. It rejects system and updated-system apps, protected Android/Google package names, core system components, permission controllers, launchers, input methods, accessibility services, and device-admin apps. An allowed result means only that the UI may present a reversible proposal; it is not permission to execute it.

## Current ADB scope

The mobile companion uses a maintained third-party ADB client for pairing and TLS transport. The current remote shell request is fixed and read-only: pm list packages -3. User-provided text is not interpolated into shell commands. Package mutation, cache clearing, and uninstall are not exposed.
