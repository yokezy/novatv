# NOVA Home visual system — 0.10.0

## Direction
A quiet, precise interface informed by Apple's platform design principles and contemporary Awwwards editorial composition. This is an original Android design system; Apple UI assets, proprietary fonts, icons, and copied layouts are not embedded.

## Principles
- Content first: remove decorative gradients, glows, and unnecessary framing.
- Neutral foundation: near-black canvas, graphite surfaces, soft white text, muted secondary text.
- One accent: white is reserved for selected and focused states; avoid ornamental color.
- Geometry: consistent 10–14 dp corner radii and restrained 1 dp separators.
- Typography: clear hierarchy, measured line lengths, fewer all-caps labels, no excessive tracking.
- TV interaction: visible high-contrast focus ring, stable remote navigation, generous hit targets.
- Motion: short, calm transitions; no bouncing or attention-seeking animation.
- Responsive composition: preserve the same hierarchy while adapting spacing and density to TV and mobile.

## Color tokens
- Canvas: #09090B
- Surface: #171719
- Elevated surface / selected navigation: #29292D
- Primary text / focus: #F2F2F4
- Secondary text: #98989F
- Divider: #343438

## Component rules
- Navigation: understated labels, graphite selected state, white focus outline.
- App rows: real app icons, concise metadata, clear launch action and separate favorite control.
- Metric and settings panels: neutral surfaces with thin separators, no gradients.
- Profiles: neutral avatar treatment; profile state is communicated by typography and surface contrast.
- Dialogs and fields: standard Material 3 semantics, restyled to match NOVA tokens.

## Platform composition
- TV and mobile share the same four-section information architecture and order: Home, Apps, Profiles, Settings.
- The mobile companion keeps the TV's top navigation and monochrome visual language, adapting card width, spacing and text scale for touch.
- The TV launcher retains its larger focus targets, remote-first focus states and horizontal favorites rail.
- Mobile Apps is a remote, read-only inventory reached after authenticated ADB pairing; it must never imply that the phone can launch or modify TV packages.
- Profile and security screens must disclose the real capability boundary. Do not display controls for features that are not implemented.

## Platform note
Use official Apple Human Interface Guidelines as design research, not as a source of proprietary assets for Android. Implement NOVA components natively with Jetpack Compose and Material 3 foundations.
