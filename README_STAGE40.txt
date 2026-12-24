Crownfall 5e — Stage 40
Paladin Improved Divine Smite

Implementation
- Paladins at 5e level 11 or higher automatically add 1d8 radiant damage to each successful melee weapon hit.
- Critical hits double the feature dice to 2d8.
- This is a passive feature; no command or spell slot is required.
- The bonus is integrated into MUDFight.postWeaponAttackResult alongside other successful-hit damage features.
- Ranged weapon hits do not receive the bonus.

Rules boundary
- This implements the 2014 5e Paladin Improved Divine Smite feature. It is separate from the slot-consuming Divine Smite reaction/readiness mechanic.
- The implementation treats CoffeeMud weapon classifications other than CLASS_RANGED as melee, matching the current weapon integration convention. Verify unusual/custom weapon classifications on the live server.

Verification
- New test covers level 10/11/20 eligibility, class restriction, and critical dice count.
- Targeted Java compilation against the available CoffeeMud compiled classes succeeded.
- All 25 cumulative standalone test programs passed.
- Full clean Ant build, live server startup, and live combat remain untested.

Install
1. Back up the CoffeeMud installation.
2. Merge the included CoffeeMud directory into the matching CoffeeMud source/runtime tree.
3. Compile using build_and_test.bat (Windows) or TESTING_LINUX.sh (Linux) from the CoffeeMud directory with the normal CoffeeMud libraries.
4. Restart and test with a disposable level-11+ Paladin before applying to the live world.

This is a cumulative incremental patch, not a standalone CoffeeMud distribution.
