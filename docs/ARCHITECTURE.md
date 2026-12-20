# Architecture

## Targets
- `app:mobile`: primary companion, network discovery, ADB pairing and connection, read-only inspection, planning, user approval, execution, and recovery.
- `app:tv`: remote-first TV surface. It must not imply it has system privileges merely because it runs on the television.
- `core:model`: platform-independent device, snapshot, plan, and execution contracts.

## Planned core modules
Introduce `core:discovery`, `core:adb`, `core:probe`, `core:policy`, `core:planner`, `core:executor`, and `core:restore` as independently testable modules. Keep Android framework dependencies at the platform boundary.

## Design system
NOVA's visual language takes cues from award-winning digital editorial design: oversized but restrained typography, dark atmospheric surfaces, deliberate asymmetry, fine metadata labels, and a cool luminous accent. On TV, preserve large focus targets, clear focus indication, readable contrast, and directional navigation. Motion must communicate state, not delay tasks.

## Data flow
Discovery -> explicit pairing/connection -> read-only probe -> device identity verification -> policy evaluation -> preview plan -> user approval -> reversible operation -> post-operation verification -> journal and recovery.
