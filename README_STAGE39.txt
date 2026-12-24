Crownfall 5e — Stage 39
Paladin Divine Smite: Undead and Fiend Bonus

Install
1. Back up your CoffeeMud installation.
2. Merge the included CoffeeMud directory into the matching CoffeeMud source/runtime tree, preserving directory structure.
3. Compile the changed Java sources using build_and_test.bat on Windows, or TESTING_LINUX.sh on Linux, from the CoffeeMud directory with the normal CoffeeMud libraries available.
4. Restart the server and test on a disposable character before using on a live world.

Rules
- Divine Smite retains the existing slot-based dice progression (2d8 plus one d8 per slot level above 1, capped at 5d8).
- Against undead or fiends, add one more d8 (up to 6d8).
- Critical hits double all smite dice.
- Eligible targets are undead per CoffeeMud's undead flag, or creatures whose race category is Demon, Devil, Fiend, Demodand, or Yugoloth.

Testing
- The Divine Smite unit test now includes special-target dice progression.
- The cumulative package contains 24 standalone test programs.
- Targeted Java compilation and all standalone tests were run during package creation.
- This is an incremental source/class patch, not a standalone CoffeeMud distribution.
