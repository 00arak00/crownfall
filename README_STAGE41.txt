Crownfall 5e — Stage 41
Barbarian Brutal Critical

New feature
Barbarians automatically gain Brutal Critical:
- Level 9: +1 weapon damage die on a critical hit.
- Level 13: +2 weapon damage dice on a critical hit.
- Level 17: +3 weapon damage dice on a critical hit.

The extra die size comes from the weapon's explicit Crownfall 5e mapping. The feature does not guess the damage die for unfamiliar/custom CoffeeMud weapon IDs. It is integrated into the successful critical weapon-hit damage pipeline.

This is a cumulative incremental patch, not a standalone CoffeeMud distribution.

Verification performed
- Targeted Java compilation succeeded against the available CoffeeMud compiled classes.
- The new Brutal Critical test passed all 11 assertions.
- The cumulative suite and ZIP integrity are verified in the package build.
- Full clean Ant build, live server startup, and live combat remain untested.

Install
1. Back up the CoffeeMud installation.
2. Merge the included CoffeeMud directory into the matching CoffeeMud source/runtime tree.
3. Compile using build_and_test.bat (Windows) or TESTING_LINUX.sh (Linux) from the CoffeeMud directory with the normal CoffeeMud libraries.
4. Restart and test with a disposable level-9+ Barbarian using a mapped weapon.
