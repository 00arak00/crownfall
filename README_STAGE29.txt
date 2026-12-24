CROWNFALL 5E - STAGE 29: WARLOCK MYSTIC ARCANUM

WHAT CHANGED
- Added persistent Mystic Arcanum selections for Warlocks: one choice each at spell levels 6, 7, 8, and 9.
- Unlocks at Warlock levels 11, 13, 15, and 17 respectively (2014 5e progression).
- Each recorded Arcanum can be invoked once per long rest, without spending a Pact Magic slot.
- Successful native CoffeeMud ability invocation marks the corresponding Arcanum as used. Failed invocation does not consume it.
- Long-rest recovery clears Arcanum usage markers; short rests do not.
- Choices persist as MOB tattoos. The player must already know the native CoffeeMud spell/prayer/chant, and the DM awards the Arcanum choice.
- Added `5E ARCANUM`, `5E ARCANUM LEARN <6-9> <ability ID>`, and `5E ARCANUM CAST <6-9> [target arguments]`.

COMMANDS
  5E ARCANUM LIST
  5E ARCANUM LEARN 6 Spell_<native ability ID>   (Warlock 11+)
  5E ARCANUM LEARN 7 Spell_<native ability ID>   (Warlock 13+)
  5E ARCANUM LEARN 8 Spell_<native ability ID>   (Warlock 15+)
  5E ARCANUM LEARN 9 Spell_<native ability ID>   (Warlock 17+)
  5E ARCANUM CAST 6 [target arguments]
  5E ARCANUM CAST 7 [target arguments]
  5E ARCANUM CAST 8 [target arguments]
  5E ARCANUM CAST 9 [target arguments]

IMPORTANT LIMITATIONS
- This is a usage/recovery adapter, not a complete 5e high-level spell implementation. The selected native CoffeeMud ability determines the actual effect, targeting, mana cost, duration, saving throws, and scaling.
- The current mapped 5e spell catalog contains no complete 6th- through 9th-level spell lists. The DM must ensure the selected native ability is appropriate for the intended Arcanum level.
- Spell choice is DM-awarded and requires the ability to be present in the character's native CoffeeMud abilities. Automatic class-level spell choice, replacement on level-up, and subclass expanded spell lists are not implemented.
- Multiclass Warlock progression is not implemented.
- `5E REST LONG` remains SysOp-only test tooling. It clears Arcanum usage, but it is not an in-world timed rest system.

TESTING
- New Mystic Arcanum helper and command integration compiled with Java 8 source/target against the precompiled CoffeeMud 5.11.0.1 dependency tree.
- New tests cover unlock levels, persistence, once-per-long-rest use, and long-rest recovery.
- All sixteen cumulative automated test mains passed in the development environment.
- Full clean Ant build, live CoffeeMud startup, player command invocation, actual high-level native spell effects, relog persistence, and multiplayer testing have not been performed.
- Production server was not modified.

INSTALLATION
- Cumulative patch based on Stage 28. Test only on a separate matching CoffeeMud 5.11.0.1 copy.
- Merge the included CoffeeMud directory into the test copy, then run build_and_test.bat from the CoffeeMud source root.
