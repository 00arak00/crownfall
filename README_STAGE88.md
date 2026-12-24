# Stage 88 — 2024 Weapon Mastery: Topple and Prone

Cumulative source overlay based on Stage 87 for CoffeeMud 5.11.0.1.
Rules: https://www.dndbeyond.com/sources/dnd/br-2024/equipment and https://www.dndbeyond.com/sources/dnd/br-2024/rules-glossary

## Changes
- A real, delivered hit with a chosen Topple weapon automatically attempts a Constitution save even if damage was absorbed. DC is 8 + attack ability modifier captured from the original attack + attacker proficiency bonus. Equal or greater saves succeed; a natural 1 or 20 is not automatically a failure or success. The existing selected mastery and delivered-hit gate prevents unmastered, missed and synthetic attacks from applying Topple.
- Failed saves attach a temporary, non-savable Crownfall Prone effect; repeated hits do not stack it. Builder tattoo CROWNFALL5E_IMMUNE:PRONE prevents application. Mounted targets are excluded pending mounted combat support. The effect is independent of CoffeeMud's native sitting flag, because native combat automatically stands sitting targets.
- The existing Crownfall weapon attack resolver applies disadvantage to prone attackers, advantage against prone targets at native range zero, and disadvantage against prone targets at greater known ranges. Unknown or conflicting pair ranges apply no target-side modifier. Existing advantage/disadvantage cancellation and Elusive handling are retained.
- Players can use 5E STAND to spend half their modeled movement speed and end Prone. NPCs attempt to stand on a later shared combat window. The effect tracks native advance/retreat movement during Prone (10 feet per five-foot step), and retains expenditure through the standing window. It checks the existing Slow effect to reduce the assumed speed. It cleans up after standing and the window changes, or on death. Normal native sitting/standing does not clear Crownfall Prone.

## Limitations and deliberate adaptations
- Full CoffeeMud 5.11.0.1 source and dependencies are absent. MOB bridges, ability effect and native combat/command changes have NOT been compiled against or run in the full server.
- Topple is automatic when eligible, not an individual player choice. Constitution saves currently include ability modifier and recorded core-class proficiency only. NPCs without Crownfall class records have no save proficiency; monster stat-block bonuses, save advantage/disadvantage, auras, rerolls, immunity sources beyond the explicit tattoo and other features are not yet connected. Visual event approval is not a general condition-immunity system.
- Range zero is treated as melee adjacency (within five feet); nonzero range is treated as farther away. This is a CoffeeMud approximation. Only the weapon attack resolver is integrated, not every spell attack or skill.
- Uses shared six-second windows, a 30-foot default speed, and native in-room advance/retreat messages. Movement before condition attachment, exit movement, Dash, flying, forced movement, exact creature speed, and mount transitions are not fully modeled. Slow and Prone budgets are separate; prior movement tracked by Slow is not imported. Approval and execution are not an atomic movement transaction. Native stand commands and native posture are separate from 5E STAND. Prone is not saved across logout/reboot. NPC standing is a provisional AI policy. Native duration is a large finite fallback while tick logic handles actual cleanup.
- Only six of eight weapon mastery properties have source-level combat integration. Cleave, Nick, and Tactical Master substitution remain pending. No claim that all classes are complete.

## Verification
Compiled 13 pure Java mastery files using javac --release 8 and executed six test programs: Stage 76 (20), Stage 78 (16), Stage 85 (41), Stage 86 (20), Stage 87 (40), Stage 88 (44), totaling 181 checks. These are isolated rule/budget tests, not live combat tests. Build manifests include 129 Java sources and 66 test programs; full-suite execution remains outstanding.

## Live smoke checks
1. In a separate built CoffeeMud test copy, compile the overlay using build_and_test.bat or TESTING_LINUX.sh. Check that the new ability loads and that 5E HELP lists 5E STAND.
2. Choose a Fighter and master an actual Quarterstaff or Battleaxe whose native weapon ID maps to Topple. Test delivered hits, misses, absorbed hits, synthetic attacks, high/low Constitution, explicit immunity, and mounted targets. Confirm no duplicate prone effect and no extra damage.
3. Verify adjacent and farther attack roll modifiers, prone attackers' disadvantage, and cancellation when both apply. Confirm that native auto-standing does not remove the custom condition.
4. Test 5E STAND and advance/retreat, crawling and standing in the same window, Slow coexistence, NPC standing on a later window, death and relog cleanup. Verify movement budget resets and repeat hits after standing. Test prior mastery effects again before deploying.
