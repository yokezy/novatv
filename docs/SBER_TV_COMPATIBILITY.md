# NOVA Home — Sber / Salute TV compatibility

## Goal

Keep the existing NOVA Home application and add support for Sber TVs running Salute TV, starting with the 5000-series and newer. This is a compatibility target, not a claim that every model or firmware revision has already been physically tested.

## Current package

- App version: 0.25.0
- Android application ID: `app.nova.tv.television`
- Minimum Android API: 26
- Package type: Android TV / Leanback-capable APK
- APK size: size is verified in the matching CI artifact
- Architectures included in the CI artifact: `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64`
- Native library payload: AndroidX graphics path library is packaged for all four ABIs
- Build: see the latest successful Android APK build in the [Actions history](https://github.com/yokezy/novatv/actions).

The package includes the `armeabi-v7a` ABI required by Sber's current Salute TV installation guidance, along with `arm64-v8a`, `x86` and `x86_64` variants for other Android devices. It also declares both standard Android launcher and Leanback TV launcher entry points. NOVA discovers installed apps using either `LAUNCHER` or `LEANBACK_LAUNCHER`, then starts the matching activity.

## Install on a Sber TV

### Option A — Sber app cabinet

1. Download the NOVA Home APK to a computer or phone.
2. Open [apps.sber.ru/my](https://apps.sber.ru/my) and sign in with the same Sber ID that is linked to the TV.
3. Upload the APK and save it.
4. On the TV, open the app catalogue and go to **My apps**.
5. Find NOVA Home and install it.

### Option B — USB drive

1. Copy the APK to a USB drive.
2. Connect it to the TV.
3. Open the TV's file manager / Files / Media Center.
4. Select the APK and confirm installation.
5. Open NOVA Home from **My apps**.

Sber's support page documents APK installation through the app cabinet or USB, requires TV-adapted applications, and specifies the `armeabi-v7a` architecture. It also notes a 300 MB per-file limit; NOVA's current APK is far below that limit.

## Device diagnostics in 0.25.0\n\nSettings now reports the Android feature flags exposed by the firmware (Leanback, touchscreen, Wi-Fi, Bluetooth and Ethernet) and lists HOME activity handlers visible to the app. This is diagnostic information only: a listed HOME handler does not prove that the firmware permits changing the default launcher.\n\n## What should work in the current build

- Launching NOVA Home as an installed application.
- Navigating the interface with a remote control.
- Listing installed applications that expose a standard Android or Leanback launch activity.
- Launching the corresponding app activity.
- Existing NOVA features such as profiles, favourites, app filters and app details, subject to the firmware's Android API behavior.

## Not yet confirmed on physical Sber hardware

- Successful installation on every Sber TV model from the 5000-series onward.
- Whether a particular firmware allows NOVA to be selected as the system HOME launcher.
- Whether Sber firmware exposes every installed package and allows every settings / uninstall / APK-installer hand-off.
- Correct focus behavior and remote-control key mapping on every remote and firmware generation.

The Sber app catalogue can install an APK as a third-party application. That does not automatically grant it permission to replace the manufacturer's home screen. Do not treat HOME replacement as supported until it has been tested on the target firmware.

## Device test matrix

For each physical model / firmware combination, record:

- Full TV model name and model code.
- Salute TV firmware version.
- Whether the APK installs through the Sber app cabinet.
- Whether NOVA opens from **My apps**.
- Whether the remote navigates every screen and returns correctly.
- Whether all installed TV apps appear and launch.
- Whether Settings, app details and uninstall hand-offs open correctly.
- Whether NOVA can be selected as HOME, if the firmware exposes that option.

A result on one model does not certify every model in the same numbered series. Keep the compatibility matrix model- and firmware-specific.


## Default launcher selection
NOVA Home declares the Android HOME intent entry point. On firmware that exposes Android's default Home-app selection flow, the user can choose NOVA Home through the system picker or the device's default-app settings. The available route and persistence are firmware-dependent and must be confirmed on each target Sber TV model. NOVA does not assume that Sber universally blocks third-party launchers, and it does not claim that every firmware build exposes the same settings screen.
