# Wireless ADB integration

## Protocol client
The mobile application uses com.flyfishxu:kadb-android:1.3.0 for the ADB protocol implementation. The library implements Android wireless pairing and ADB TLS transport; NOVA does not implement the SPAKE2/TLS handshake itself.

## Pairing flow
1. The user enables Wireless debugging on the TV.
2. The TV's "Pair device with pairing code" screen advertises _adb-tls-pairing._tcp.
3. NOVA resolves the service and asks the user for the six-digit pairing code.
4. Kadb.pair(host, port, code) completes the ADB pairing protocol.
5. The host certificate and private key are serialized and encrypted with AES-GCM. The AES key is generated and retained by Android Keystore.
6. The TV's separate _adb-tls-connect._tcp service is used for subsequent authenticated connections.

Pairing and connect ports are not interchangeable. The legacy _adb._tcp service is discovered for visibility only and is never used for NOVA's remote commands.

## Current remote probe
The only remote shell command exposed by the UI is the fixed command:

```sh
pm list packages -3
```

It reads the list of third-party package names. NOVA does not pass user input to the shell, disable packages, uninstall apps, clear app data, or change system settings.

## Device and platform requirements
- TV: Android 11+ with Wireless debugging support enabled.
- Phone: Android 8.0+ (NOVA minSdk 26); Android's TLS provider must support TLS 1.3 for pairing.
- Phone and TV must be on the same local network, and network isolation must not block NSD or ADB traffic.

## Security and remaining work
- Pairing code is entered only after the user initiates pairing.
- The ADB private key is not stored as plaintext in preferences or files.
- The AES-GCM encryption key is held by Android Keystore.
- A trusted device profile and build-fingerprint verification are still required before any future mutation.
- No mutation command is currently available.
- Hardware testing is required across real TV brands and firmware versions.
