# Implementation status — 0.2.0

## Implemented in this repository
- Separate Android application targets for mobile and Android TV.
- Shared device and maintenance-plan domain models.
- Conservative, read-only package safety policy with unit tests. It only assesses whether an action may be proposed; it does not execute package changes.
- Mobile NSD discovery for advertised ADB TCP services (`_adb-tls-connect._tcp` and legacy `_adb._tcp`).
- TV-side local read-only facts: manufacturer, model, Android release/API, installed package count, and app data partition capacity/availability.
- Remote-friendly TV navigation and a dark editorial visual foundation.
- Explicit safety copy: discovery is not pairing; the current build does not execute remote package changes.

## Not implemented yet
- ADB TLS pairing/authentication and shell transport.
- Remote package inventory and device snapshot over ADB.
- Device-specific verified policy profiles and maintenance planner.
- Reversible disable/enable execution, operation journal, and restore.
- Automated device-farm testing, release signing, and Play distribution.

## Important platform boundary
An ordinary Android TV application cannot silently acquire system privileges or clear another app's private cache. ADB operations require a separately implemented, authenticated session initiated with explicit user consent. Do not present local TV diagnostics as remote ADB diagnostics.
