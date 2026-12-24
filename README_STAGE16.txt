CROWNFALL 5E - STAGE 16: MONK DEFLECT MISSILES + EVASION RULES
Target rules: 2014 D&D 5e core rules
Target engine: CoffeeMud 5.11.0.1

WHAT THIS STAGE ADDS

1) Deflect Missiles (Monk level 3+)
   - Player command: 5E DEFLECT
   - Cancel the readied reaction with: 5E DEFLECT OFF
   - Integrated into MUDFight.postWeaponDamage for ranged and thrown weapon
     attacks.
   - Requires the Monk to see the attacker and have readied the reaction.
   - Damage reduction is 1d10 + Dexterity modifier + Monk level.
   - If reduced damage reaches zero, the character is told the missile was
     caught. The projectile is not yet inserted into inventory and the
     optional Ki-powered return attack is not implemented.
   - The reaction is consumed when applied. MOB tick time is used as the
     one-reaction boundary; CoffeeMud does not yet have a D&D turn scheduler.

2) Evasion rules foundation (Rogue 7+ / Monk 7+)
   - Status command: 5E EVASION
   - Rule helper: successful Dexterity save => zero damage; failed save =>
     half damage, rounded down.
   - IMPORTANT: Evasion is NOT yet wired to spell/area-effect saving throws.
     CoffeeMud's generic postDamage hook does not receive the result of the
     relevant Dexterity saving throw. The helper is tested, but the live
     save-to-damage event integration remains a future stage. The command
     explicitly tells players this.

BUILD / TEST

Windows: run build_and_test.bat from the CoffeeMud root of a SEPARATE test copy.
Linux/macOS: run TESTING_LINUX.sh from that same test root.

Targeted Java 8 source/target compilation against the supplied CoffeeMud
5.11.0.1 compiled classes succeeded. Eight automated test suites passed:
  Crownfall5eRogueFeaturesTest
  Crownfall5eActiveFeaturesTest
  Crownfall5eMonkFeaturesTest
  Crownfall5eMonkDefenseTest
  Crownfall5eFeaturesTest
  Crownfall5eFeatureDataTest
  Crownfall5eCharacterDataTest
  Crownfall5eCombatTest

A full clean Ant build, live server startup, live combat, multiplayer, and
logout/relogin tests have NOT been performed. Do not install on production.
