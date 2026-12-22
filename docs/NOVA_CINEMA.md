# NOVA Cinema 0.32.0

NOVA Cinema is a TV-first section inside NOVA Home for saved video links and supported external video sources.

## Current implementation

- Opens the installed Zona Android client when available (package IDs checked: `mobi.zona`, `ru.zona`).
- Falls back to the Zona web experience at `https://w1.zona.im` when the app is not installed.
- Stores up to 100 user-added HTTP/HTTPS links locally in NOVA preferences.
- Supports custom titles, favorites, a favorites filter, and deletion.
- Sends saved links to Android's activity resolver. Direct video file URLs are sent with the `video/*` MIME type so an installed compatible player can handle them.
- Validates links before saving and rejects non-HTTP(S) schemes.

## Deliberate limitations

Zona does not expose a documented public catalog API in the reviewed developer-facing help material. NOVA therefore does not pretend to scrape a stable catalog API or depend on undocumented app internals. The Zona entry currently hands off to the installed Zona app or its web catalogue. Automatic poster/title extraction and in-app playback are not yet implemented.

Protected streams, authentication, and DRM are not bypassed. Playback availability depends on the destination service, firmware, browser, and installed players.

## Future integration path

If Zona provides a supported API, documented deep links, or a stable partner interface, NOVA can add catalog metadata, search, seasons/episodes, posters, and playback handoff without relying on brittle reverse-engineered endpoints.
