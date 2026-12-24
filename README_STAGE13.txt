CROWNFALL 5E - STAGE 13: ROGUE SNEAK ATTACK
Target rules: 2014 D&D 5e core rules
Target engine: CoffeeMud 5.11.0.1

WHAT THIS STAGE ADDS
1) Rogue Sneak Attack is connected to the weapon attack damage path.
   - Sneak Attack progression: 1d6 at Rogue level 1, increasing by 1d6
     every two Rogue levels, to 10d6 at level 19/20.
   - Applies automatically on a successful hit with a finesse weapon or
     ranged weapon (including thrown-class weapons).
   - Requires another member of the Rogue's group to be actively engaging
     the same target at CoffeeMud melee range (rangeToTarget()==0).
   - Adds Sneak Attack dice to the normal weapon damage.
   - Critical hits double Sneak Attack dice, as well as weapon damage dice.
   - A MOB tattoo guard prevents a second Sneak Attack during the same
     attacker MOB tick. This is the nearest available CoffeeMud turn boundary
     used by this adapter; it is not a full D&D initiative/turn scheduler.

2) Player information command
   5E SNEAKATTACK
   Shows the Rogue's Sneak Attack dice and the current trigger conditions.

3) Existing Stage 1-12 source is included cumulatively
   - Combat attack/armor/weapon foundations
   - Character class, XP, level and HP progression data
   - Ability improvements
   - Class feature and resource data
   - Player commands, Rage, Second Wind, Lay on Hands
   - Rogue Sneak Attack combat integration

BUILD AND TEST ON A TEST COPY
- Extract this package.
- Copy the included CoffeeMud/com directory over the matching com directory
  in a separate CoffeeMud 5.11.0.1 source/runtime test copy.
- Copy build_and_test.bat into that CoffeeMud root.
- Open a command prompt in that root and run: build_and_test.bat
- The script compiles against the CoffeeMud classes already present in that
  tree and runs the five Crownfall regression test programs.
- This is a targeted compile, not a full clean Ant build.

LIMITATIONS / HONEST STATUS
- Sneak Attack's advantage-based alternative trigger is not implemented.
  The current implementation uses the ally-engaging-target condition only.
- CoffeeMud does not expose a tactical 5-foot grid in this adapter. A grouped
  ally actively attacking the same target at rangeToTarget()==0 is used as
  the melee-adjacency proxy.
- The once-per-turn guard is once per attacker's CoffeeMud MOB tick, not a
  fully implemented D&D initiative turn. Multiple attacks in one tick will
  not receive multiple Sneak Attacks.
- Sneak Attack has not been verified against live player combat, group edge
  cases, death/relog, or a running server. The automated tests validate dice
  progression and eligibility rules; they do not simulate a full combat room.
- The full CoffeeMud Ant build has not been run. Compilation was targeted
  against the supplied 5.11.0.1 compiled classes.
- No changes have been made to the user's live server. Do not install this
  package on the production server; test on a separate copy first.

COMMANDS
  5E HELP
  5E SHEET
  5E CLASS <class>
  5E XP
  5E FEATURES
  5E RESOURCES
  5E SPEND <resource> [amount]
  5E RAGE [OFF]
  5E SECONDWIND
  5E LAYONHANDS <HP>
  5E SNEAKATTACK
  5E REST SHORT|LONG  (SysOp test command only)

NEXT DEVELOPMENT PRIORITIES
- Monk Ki active abilities and resource use
- Rogue Cunning Action and Uncanny Dodge
- Correct turn/action economy and combat-turn boundaries
- Advantage/disadvantage integration for attacks and Sneak Attack
- More live combat testing before production deployment
