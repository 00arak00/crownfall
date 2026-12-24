CROWNFALL 5E - STAGE 15: ROGUE CUNNING ACTION DASH + UNCANNY DODGE
Target rules: 2014 D&D 5e core rules
Target engine: CoffeeMud 5.11.0.1

WHAT THIS STAGE ADDS

1) Uncanny Dodge (Rogue level 5+)
   - Integrated into MUDFight.postWeaponDamage.
   - Requires the Rogue to be able to see the attacker.
   - Halves the next weapon-attack damage event in the current defender
     MOB tick, rounding down.
   - A namespaced tattoo records use for the current tick and is replaced
     when a later tick uses the feature.

2) Cunning Action: Dash adapter (Rogue level 2+)
   - Command: 5E CUNNING DASH <direction>
   - Delegates to CoffeeMud's native RUN command for movement.
   - This is intentionally described as an adapter, not exact 5e timing.

3) Status/help commands
   - 5E UNCANNY reports whether the Rogue has unlocked Uncanny Dodge and
     explains the current timing approximation.
   - 5E HELP lists the new commands.

RULES / ENGINE LIMITATIONS

- D&D Uncanny Dodge is a reaction used when an attacker the Rogue can see
  hits them. CoffeeMud has no D&D reaction/round scheduler in this patch.
  This implementation limits it to one weapon damage event per MOB tick.
  A tick is only an approximation of a round and can differ from tabletop
  timing. Spell damage is not currently routed through this weapon hook.
- Cunning Action normally permits Dash, Disengage, or Hide as a bonus action.
  Only a Dash adapter is exposed here. It invokes CoffeeMud RUN, which uses
  CoffeeMud's own command/action and movement rules; it does not guarantee
  the exact 5e doubled movement distance or bonus-action economy.
- Cunning Action Hide and Disengage are not implemented. CoffeeMud's native
  Thief_Hide explicitly refuses use during combat, and there is no unified
  5e opportunity-attack hook to support Disengage correctly. The patch does
  not fake either behavior.
- No live server startup, player combat, relog, multiplayer, or long-session
  test has been performed. Automated tests cover pure Uncanny Dodge rules,
  damage rounding, and regression tests for the existing 5e rules helpers.
- Targeted Java 8 source/target compilation against the supplied CoffeeMud
  5.11.0.1 compiled classes succeeded. A full clean Ant build was not run.
- Do not install on the production server. Test on a separate CoffeeMud copy.

BUILD / TEST

Windows:
  Copy the included CoffeeMud/com directory over the matching com directory
  in a SEPARATE CoffeeMud 5.11.0.1 test copy. Copy build_and_test.bat to the
  CoffeeMud root and run it there.

Linux/macOS:
  Copy the included CoffeeMud/com directory over the matching com directory
  in a separate test copy. Copy TESTING_LINUX.sh to that root, make it
  executable, and run it from the CoffeeMud root.

TESTS INCLUDED
  Crownfall5eRogueFeaturesTest
  Crownfall5eActiveFeaturesTest
  Crownfall5eMonkFeaturesTest
  Crownfall5eFeaturesTest
  Crownfall5eFeatureDataTest
  Crownfall5eCharacterDataTest
  Crownfall5eCombatTest

NEXT DEVELOPMENT PRIORITIES
  - Complete Cunning Action Hide and Disengage with a shared action/reaction
    model instead of bypassing CoffeeMud's existing behavior.
  - Implement the D&D action economy, turn boundaries, and condition expiry.
  - Add Evasion (Rogue 7 / Monk 7) and Deflect Missiles (Monk 3) into the
    damage pipeline.
  - Continue remaining class features and then spellcasting integration.
