# Stage 86 — 2024 Weapon Mastery: Graze

Cumulative source overlay based on Stage 85. Rules reference: https://www.dndbeyond.com/sources/dnd/br-2024/equipment (Graze).

## Implemented
- The real weapon attack path now passes the attack ability modifier into the attack-result handler. Shared ability selection keeps attack rolls and weapon damage consistent with the existing Crownfall ability-choice policy. Exact Greatsword ID now maps to 2d6, alongside existing aliases.
- A genuine missed roll with a mastered Graze weapon can deliver damage equal to the nonnegative attack ability modifier, using the normal weapon-type damage message. Unmastered weapons, successful attacks and synthetic forced results cannot trigger it. No weapon dice, hit bonuses, hit counters, critical riders, Sneak Attack, Smite, or other Crownfall on-hit effects are applied on the Graze path. A miss converted to a hit by the existing recovery rules does not Graze.
- Damage is delivered only after the room accepts the miss; source and target must still be present, alive and permitted to fight. The room may reject or reduce Graze damage. The code caps the outgoing damage message after approval, preserving earlier Crownfall resistance reductions. Graze does not trigger Crownfall's hit-only Uncanny Dodge/Deflect Missiles paths. Sap and Vex remain unchanged.
- Updated status text, current-stage/install documentation, and cumulative build/test manifests (121 Java sources, 64 test programs).

## Decisions and limitations
Graze automatically activates when eligible, as with the existing Sap/Vex implementation. The same exact weapon IDs and single-class selection requirements as Stage 85 apply. The current attack ability policy automatically uses Dexterity for recognized finesse and ranged weapons; full ability choice is still outstanding. The modifier is sampled immediately before the real attack roll. Native CoffeeMud damage callbacks may still have their own hit-like behavior or change HP downstream; the message cap is not a full guarantee about all native effects. Full server compilation and live tests were not possible with the source-only baseline and absent dependencies. Cleave, Nick, Push, Slow and Topple still require live action, distance and condition integration; no claim of completed 2024 classes. Six-second combat windows remain an approximation. 

## Verification
Compiled nine pure mastery sources with javac --release 8 and ran four tests: Stage 76 (20), Stage 78 (16), Stage 85 (41), Stage 86 (20): 97 checks passed. These do not compile MUDFight or the MOB adapters. The full 64-program suite is available in the package, not executed here.

## Live test checklist
1. In a test server create a Fighter with positive Strength modifier, select Greatsword or Glaive via `5E WEAPONMASTERY LEARN Greatsword`, equip the corresponding exact mapped item. On a miss expect Graze damage equal to the attack ability modifier (subject to reductions). On a hit expect normal damage and no extra Graze.
2. Repeat without selecting the weapon, with a zero/negative modifier, and with blocked combat/damage. Expect no Graze. Test synthetic attack results and combat against a target with damage resistance; Graze should not trigger hit-only resources or be increased by native room modifiers.
3. Verify Sap and Vex regression checks from Stage 85. Inspect native damage callbacks and logs for unintended effects. Do not deploy until complete build and live tests pass.
