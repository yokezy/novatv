# NOVA Home — TV visual system

## Product direction
NOVA is a television-first interface. The visual language is editorial, cinematic and restrained: a premium dark environment where the content and installed applications carry the visual weight. The interface is original and implemented natively with Jetpack Compose.

## Core principles
- Design for a 10-foot viewing distance and remote-control navigation first.
- Use composition, scale and spacing instead of decorative gradients, glows, badges and nested cards.
- Keep the approved NOVA wordmark unchanged: thin white geometric lettering with generous tracking, on a dark field. No symbol, gradient or additional mark.
- Give the home screen a clear sequence: continue watching, new releases when a real catalogue is connected, then personal app rows.
- Never fabricate films, watch history, app ratings, device capabilities or service availability.
- Make the selected and focused states unmistakable from across a room.
- Keep all primary actions reachable with a directional remote; avoid tiny controls and focus traps.
- Use calm transitions and stable layouts. No bouncing, excessive motion or decorative animation.
- Maintain a single coherent visual language across Home, Apps, Profiles and Settings.

## Palette
- Canvas: #09090B
- Main surface: #171719
- Elevated surface: #252529
- Selected surface: #F2F2F4
- Primary text: #F2F2F4
- Secondary text: #98989F
- Divider: #343438
- Focus outline: #F2F2F4

White is the primary interaction accent. Avoid ornamental accent colors.

## Typography
- Use a light, large editorial title for section openings.
- Use medium weights for app names and actionable content.
- Secondary information stays readable at TV distance; avoid tiny all-caps labels.
- Reserve letter spacing for the NOVA wordmark and short metadata labels.
- Prefer sentence case for interface copy.

## Components
- Navigation: understated horizontal navigation for Home, Apps, Search and Settings. The profile/avatar control sits alone at the upper-right; selecting it opens a left-side navigation panel with Profile, Search, Apps, Settings and Maintenance destinations. The panel is hidden by default and dismisses after navigation or Back.
- App cards: prominent real application icon, concise app name, independent favorite and management actions.
- Home feature area: cinematic wide hero with restrained atmospheric depth, large editorial type and one clear action. Artwork must never imply a real film or catalogue item unless it is backed by a connected content source.
- Content rows: only display actual catalogue or watch-history data. If a provider is absent, show a clear empty state.
- Profiles: generous avatar, name, active state and secondary metadata; do not imply Android user isolation.
- Settings: consistent graphite panels, clear grouping, readable values and concise explanations.
- Dialogs and fields: retain accessible Material 3 behavior while using NOVA spacing, surfaces and typography.

## Exclusions
- No mobile companion layout in NOVA Home.
- No copied Apple screens, proprietary assets, fonts or iconography.
- No random wallpaper gradients, pseudo-3D mountains, decorative neon, excessive rounded capsules or tiny dense controls.
- No misleading controls for features not implemented on the current Android firmware.
