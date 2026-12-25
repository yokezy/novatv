# CleanYourTV integration baseline

This branch keeps NOVA 0.2.0 intact and pins the upstream CleanYourTV project as a Git submodule.

- Upstream: https://github.com/Gathin23/cleanyourtv
- Pinned upstream commit: d91ee8b08864e39164218bc880ddebe323ac41c1
- Upstream launcher module: `launcher/app` (native Java, Android TV, minSdk 26)
- Upstream license: MIT; preserve its LICENSE and copyright notice when copying or distributing substantial portions.
- Outfit font and Fluent Emoji assets have their own notices in the upstream `launcher/` directory.

## Integration approach

NOVA's current `app/tv` is a Kotlin/Compose diagnostic shell. CleanYourTV's launcher is a separate, mature native Android TV home application. They are not drop-in compatible: the upstream app uses a Groovy Android application module, Java sources, RecyclerView and DynamicAnimation, a dedicated manifest, resources, and device-specific install tooling.

The submodule is deliberately pinned rather than copied blindly. This makes the complete upstream implementation available for direct reuse while keeping its history and attribution visible. The next integration step is to bring the launcher module into NOVA's Gradle build under NOVA's application identity, then replace upstream visual assets/theme with the approved NOVA visual language without rewriting its remote navigation, app discovery, dock editing, settings, and device compatibility logic.

## Platform boundary

CleanYourTV's documented launcher floor is Android 8 / API 26. That does not prove compatibility with every vendor firmware. Android TV and Google TV are the initial build/test targets; Yandex TV needs device validation despite upstream's Yandex-specific support. Sber OS support is unverified and must be established on actual Sber TV hardware before it is advertised.

## Safety boundary

Do not run upstream ADB debloat/install scripts automatically from the NOVA TV app. Keep device modification opt-in, show the exact package/action list, back up state, preserve protected system packages, and provide a tested restore path. First integrate and validate the launcher itself; maintenance automation is a separate capability.

## Build and checkout

Clone NOVA with submodules:

```bash
git clone --recurse-submodules https://github.com/yokezy/novatv.git
```

If the repository was already cloned:

```bash
git submodule update --init --recursive
```

The pinned source can be updated intentionally after reviewing upstream changes and their licence/compatibility impact.
