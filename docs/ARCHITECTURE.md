# Architecture

## Application targets
- `app:mobile`: companion application. The current version discovers advertised ADB services on the local network; authenticated ADB pairing and transport are not implemented yet.
- `app:tv`: remote-first TV dashboard with local read-only device facts. It has no automatic system privileges.
- `core:model`: shared Kotlin device, snapshot, plan, and execution contracts.

## Current data flow
Mobile: NSD/mDNS discovery -> show the advertised service and endpoint -> user follows the TV's developer-settings pairing process (pairing UI/transport is a future milestone).

TV: Android framework read-only APIs -> collect manufacturer/model/Android version, package count, and data partition storage -> render dashboard.

## Target maintenance data flow
Discovery -> explicit authenticated ADB pairing -> verify device identity -> read-only probe -> policy evaluation -> preview plan -> user approval -> reversible operation -> post-operation verification -> journal and recovery.

## Design system
NOVA uses an editorial digital aesthetic: oversized but restrained typography, dark atmospheric surfaces, deliberate asymmetry, fine metadata labels, and a cool luminous accent. On TV, preserve large focus targets, visible focus indication, readable contrast, and directional navigation. Motion must communicate state, not delay tasks.

## Planned core modules
As the product grows, split discovery, ADB transport, probing, policy, planning, execution, and restore into independently testable modules. Keep Android framework dependencies at the platform boundary.
