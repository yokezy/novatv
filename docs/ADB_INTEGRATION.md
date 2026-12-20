# Wireless ADB integration

## Protocol client
The mobile application uses `com.flyfishxu:kadb-android:1.3.0` for ADB pairing and TLS transport. NOVA does not implement the SPAKE2/TLS handshake itself.

## Pairing flow
1. The user enables Wireless debugging on the TV.
2. The TV advertises a pairing service.
3. NOVA resolves the service and asks the user for the six-digit pairing code.
4. `Kadb.pair(host, port, code)` completes ADB pairing.
5. The host certificate and private key are serialized and encrypted with AES-GCM. The AES key is generated and retained by Android Keystore.
6. The TV's separate TLS connection service is used for subsequent authenticated connections.

Pairing and connection ports are not interchangeable. The legacy plaintext ADB TCP service is never used for NOVA's remote commands.

## Current remote inventory
The app issues two fixed, read-only commands over the authenticated session:

```sh
pm list packages -3 -f
dumpsys package
```

The first provides third-party package names and APK paths. The second provides package metadata; NOVA extracts version name/code, target SDK, and install/update timestamps where available. The parser accepts only conventional Android package identifiers and never interpolates user-entered text into shell commands.

Friendly labels/icons and per-app storage use are not yet available. Firmware output varies, so missing metadata is represented as unknown rather than guessed.

## Platform requirements
- TV: Android 11+ with Wireless debugging support enabled.
- Phone: Android 8.0+ (NOVA minSdk 26).
- Phone and TV must be on the same local network; network isolation must not block NSD or ADB traffic.

## Security and remaining work
- Pairing code entry is explicit and user initiated.
- The ADB private key is not stored as plaintext in preferences or files.
- The AES-GCM key is held by Android Keystore.
- The current remote inventory is read-only.
- Trusted device profile and build-fingerprint verification are required before any future mutation.
- Hardware testing is required across real TV brands and firmware versions.
