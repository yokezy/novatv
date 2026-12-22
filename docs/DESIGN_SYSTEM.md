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

The implementation source of truth is `NovaDesign.kt`. Screen code must consume its tokens rather than define one-off colors, radii, margins or type sizes. Changes to the visual language are made centrally and propagated to every destination.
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
- Navigation: understated horizontal navigation for Home, Apps and Cinema. The profile/avatar control sits alone at the upper-right; selecting it opens a left-side navigation panel with Profile, Search, Settings, Maintenance and other system destinations. The panel is hidden by default and dismisses after navigation or Back.
- App cards: prominent real application icon, concise app name, independent favorite and management actions.
- Home feature area: cinematic wide hero with restrained atmospheric depth, large editorial type and one clear action. Artwork must never imply a real film or catalogue item unless it is backed by a connected content source. Until a real content source is connected, use restrained local cinematic landscape artwork rather than orbital logos, abstract brand diagrams, stock posters, or invented film covers.
- Content rows: only display actual catalogue or watch-history data. If a provider is absent, show a clear empty state.
- Profiles: generous avatar, name, active state and secondary metadata; do not imply Android user isolation.
- Settings: consistent graphite panels, clear grouping, readable values and concise explanations.
- Dialogs and fields: retain accessible Material 3 behavior while using NOVA spacing, surfaces and typography.
- Shared TV focus primitive: top navigation, side navigation and app cards use one focus surface with a consistent outline, selected state and graphite surface. Any new remote-operated control must use the same primitive or document why it needs a different interaction.

## Exclusions
- No mobile companion layout in NOVA Home.
- No copied Apple screens, proprietary assets, fonts or iconography.
- No random wallpaper gradients, pseudo-3D mountains, decorative neon, excessive rounded capsules or tiny dense controls.
- No misleading controls for features not implemented on the current Android firmware.


## Approved visual references — binding specification

The two user-selected reference images are the visual source of truth for the entire NOVA Home interface. They are not loose inspiration.

- The upper-right reference defines the default Home screen: preserve its overall composition, hierarchy, proportions, alignment, density, typography character, spacing, surface treatment and restrained cinematic presentation.
- The upper-left reference defines the left navigation panel opened from the avatar in the upper-right corner. Preserve its panel composition, hierarchy, spacing, typography, item treatment and visual weight.
- The avatar is the sole entry point to the side panel. Do not add a separate Profile item to the top navigation.
- Every remaining screen (Apps, Profile, Search, Settings, Maintenance and dialogs) must be designed as a direct extension of these same two references. Reuse the same grid, margins, type scale, corner logic, contrast, focus treatment and motion language.
- Do not introduce a third visual direction, generic Android/Material launcher patterns, decorative geometry, arbitrary gradients, invented hero artwork or extra controls that are not consistent with the references.
- When adapting a reference element to a functional Android TV screen, preserve its visual character and layout intent; change only what is required for real content, remote navigation, accessibility and platform behavior.
- Any proposed departure from these references requires explicit user approval.

Implementation note: the current Compose styling is an interim approximation. It must be reviewed against the selected reference images screen by screen before being treated as final.

## Global migration — 0.31 design foundation

- Introduced a centralized token source for canvas, surface levels, text contrast, divider, focus, hero surface, spacing, radii and type scale.
- Migrated the root TV frame to the shared screen margins, header rhythm and section spacing.
- Standardized Material 3 shape defaults so fields, buttons and dialogs inherit the same geometry.
- Reworked the avatar navigation panel proportions and surfaces to use the same graphite hierarchy.
- Migrated reusable metric, settings and empty-state panels to shared surface, radius, padding and typography tokens.
- Increased application-card scale and unified navigation sizing for television viewing distance.
- This is the foundation migration, not a claim that every individual screen has reached final reference fidelity. The next pass must replace remaining one-off screen layouts and validate remote focus order.


## Global system migration — continued

The current migration moves the implementation away from local styling decisions and into semantic tokens. The following are now centralized in `NovaDesign.kt`:
- canvas, base and raised surfaces, selected surface;
- primary, secondary and muted text, divider and focus colors;
- television-safe screen margins, header rhythm, section and panel spacing;
- shared corner radii and a consistent type scale.

The shared remote-focus primitive now consumes those semantic tokens. The common metric, settings and empty-state panels use one reusable panel component; settings shortcuts share a defined control height, shape, border and text color. Local color literals in the main screen implementation have been replaced with the semantic palette where they represented the same visual role.

### Remaining migration work

This is a live migration, not a declaration of visual completion. Remaining work includes:
- bring profile rows, widget toggles, dialogs, search results and maintenance subcomponents onto the same reusable interaction and panel primitives;
- replace residual one-off typography and spacing values with semantic type and layout tokens;
- audit every screen's remote focus order, selected/focused contrast, overscan-safe margins and empty/loading/error states;
- compare the implemented composition directly against the two approved reference images before calling the visual result final.

No new artwork or third visual direction is introduced as part of this migration.


## December 22 — 0.32.0 migration pass

The common visual language now covers the following implementation areas:
- app shell palette, spacing, shape and semantic type scale;
- top navigation and shared TV focus treatment;
- app cards, profile cards and widget preference rows;
- reusable metric, information and empty-state panels;
- settings shortcuts and maintenance / privacy center panels;
- avatar navigation panel and modal dialog surfaces.

All dialog containers now use the same graphite surface and shared primary/secondary text colors. The avatar profile entry and widget preference rows use the shared remote-focus surface rather than locally styled focusable containers.

The Android build workflow now also listens to pushes on the active feature branch, so the visual-system work can be checked without waiting for a merge into the default branch.

This pass is not the final reference-image sign-off: the implementation still needs a screen-by-screen visual audit on an actual television and confirmation against the two approved source images.
