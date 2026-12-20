# Security model

- ADB access is powerful. Pair only after a clear user action and display the target device identity.
- Discovery uses advertised NSD services. No private IP range sweep is performed.
- Discovery is not authentication: finding an ADB endpoint does not authorize commands.
- Default to read-only diagnostics.
- Every mutation must be visible in a plan with package, reason, risk, and reversibility.
- Maintain a conservative protected-package policy. Protect Android framework, System UI, Settings, package installer, permission controller, accessibility, input/remote services, networking, Bluetooth, Google services, and vendor-critical components.
- Never act on a device profile that does not match the observed manufacturer, model, and build fingerprint.
- Verify device identity before each mutating session and after reconnect.
- Journal each operation and verify the resulting package state. Stop on unexpected results.
- Prefer disable-for-user over uninstall. Provide explicit restore operations.
- No root exploit, privilege escalation, hidden destructive action, or silent launcher replacement.

## Current package proposal gate

The shared `PackageSafetyPolicy` is a read-only assessment layer. It fails closed unless the app is enabled, explicitly selected by the user, the target device identity has been verified, and a restore baseline has been captured. It rejects system and updated-system apps, protected Android/Google package names, core system components, permission controllers, launchers, input methods, accessibility services, and device-admin apps. An allowed result means only that the UI may present a reversible proposal; it is not permission to execute it.

This policy is intentionally conservative and is not yet a substitute for verified vendor/device profiles. The ADB transport, fresh pre-execution identity check, operation journal, post-action verification, and restore executor remain unimplemented.
