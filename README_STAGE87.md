# Stage 87 — 2024 Weapon Mastery: Push and Slow

Cumulative source overlay based on Stage 86 for CoffeeMud 5.11.0.1.
Rules reference: https://www.dndbeyond.com/sources/dnd/br-2024/equipment

## Implemented at source level
- The existing real, delivered-hit hook now routes mastered Push and Slow attacks to a native movement adapter. Push does not require HP loss; Slow requires the existing positive-damage/HP-loss check. Neither applies on a miss, on Graze damage, or on synthetic forced attack results.
- Push increases reciprocal combat range by at most two range steps, clamped to the room maximum. It is enabled only for a living, same-room, mutually engaged, unmounted pair with equal known ranges, no other combatant targeting either, and a recognized eligible target size. It does not move a creature to another room. The room can veto the visual event before the range update, and the adapter rechecks eligibility after approval.
- Explicit size metadata is a builder tattoo `CROWNFALL5E_SIZE:TINY`, `SMALL`, `MEDIUM`, `LARGE`, `HUGE`, or `GARGANTUAN` (one tattoo per creature, not multiple). Only the first four qualify. Untagged NPCs and unrecognized races are excluded; a small list of ordinary player race IDs defaults to eligible. Builders must update size metadata if the creature changes size; the current system does not track size-changing effects.
- Slow adds a temporary non-savable CoffeeMud ability effect to the damaged target. It checks native advance/retreat messages, records executed moves, and limits the movement budget from an assumed 30 ft to 20 ft (four five-foot steps). Repeated Slow hits refresh the same effect without stacking or resetting spent movement in the same window. The effect expires at the next shared six-second combat-window boundary, and does not modify attack speed or movement stamina. The status command reports the new source hooks.

## Decisions and limitations
- CoffeeMud does not yet have Crownfall's complete grid, size, movement-speed, or per-actor turn model. Five feet per range step and a default 30-ft speed are provisional mappings. Push uses the maximum available distance automatically, and is intentionally disabled in ambiguous/mounted/multi-party encounters. Room approval of a visual message is not equivalent to a general forced-movement event; range mutation is not globally atomic. Slow uses the shared clock rather than the attacker's actual next turn and does not account for movement before the first Slow hit, species-specific speed, Dash, movement through exits, other movement effects, or forced movement. Message approval and execution are not an atomic reservation. Native messages and effect callbacks must be tested on a complete server. These are partial adapters, not full 2024 implementations.
- Full server source/dependency libraries are absent. The new MOB bridge and native ability have not been compiled against CoffeeMud or exercised live. No claim of completed class conversion. Topple, Cleave and Nick still lack live combat hooks; Tactical Master substitution also remains pending.

## Verification
Compiled eleven pure Java mastery sources with `javac --release 8`; five test programs passed: Stage 76 (20), Stage 78 (16), Stage 85 (41), Stage 86 (20), Stage 87 (40), totaling 137 checks. These tests cover pure rule and budget logic, not live combat. Build manifests list 125 Java sources and 65 test programs. Full suite execution is outstanding.

## Live smoke tests
1. In an isolated test room with sufficient range, create a Fighter who has mastered Warhammer and an eligible target with explicit size metadata. Test a real hit, a zero-damage hit, a miss, a capped room range, a Huge target, an untagged NPC, a mounted target, and a third attacker. Verify equal reciprocal ranges and no movement to another room.
2. Master Club, hit and damage a target, and verify the temporary Slow effect is installed. Check advance/retreat events, repeat hits in a single window, an absorbed hit, effect expiry and save/logout behavior. Use a controlled combat window to verify four accepted steps then a veto. Verify attacks and other unrelated actions are not slowed. Confirm that the ability is loaded correctly and no persistent duplicate effects are created.
3. Repeat Stage 85 and 86 mastery tests, compile the complete overlay, and check native effect and combat event logs before deployment.
