CROWNFALL 5E - STAGE 31: FIGHTER CHAMPION SUBCLASS

WHAT CHANGED
- Added persistent subclass selection for Fighter Champion.
- Selection is available at Crownfall 5e Fighter level 3 or higher and can only be made once.
- Improved Critical is integrated into the actual Crownfall 5e weapon attack roll: Champion criticals on natural 19-20 from level 3.
- Superior Critical expands this to natural 18-20 at level 15.
- Critical weapon damage continues through the existing critical-damage hook, which doubles weapon damage dice.
- Attack proficiency now uses the saved Crownfall 5e character level for registered player characters, rather than the unrelated native CoffeeMud physical level. Unregistered MOBs retain the native level fallback.

COMMANDS
  5E SUBCLASS
  5E SUBCLASS CHAMPION

LIMITATIONS
- Stage 31 implements only Fighter Champion. Battle Master, Eldritch Knight, and other class subclasses are not implemented and are rejected rather than silently accepted.
- Champion Remarkable Athlete, Additional Fighting Style, and Survivor are not yet mechanically integrated.
- Subclass progression for the other eleven core classes remains outstanding.
- Attack proficiency now uses Crownfall's 5e level, but a complete character progression migration still needs more validation across NPCs, pets, summoned creatures, and all attack paths.
- This remains an incremental patch, not a finished 5e conversion.

TESTING
- Targeted Java 8 source/target compilation succeeded against precompiled CoffeeMud 5.11.0.1 dependencies.
- The new Champion rules test passed, and all sixteen previous cumulative test suites passed: 17 total.
- Full clean Ant build, live server startup, in-game command execution, actual combat rolls, relog persistence, and multiplayer tests have not been performed.
- Production server was not modified.

INSTALLATION
- Cumulative patch based on Stage 30. Test on a separate matching CoffeeMud 5.11.0.1 copy.
- Merge the supplied CoffeeMud/com tree and run build_and_test.bat from the CoffeeMud source root.
