CROWNFALL 5E - STAGE 25: PREPARED SPELL SELECTION

WHAT CHANGED
- Added persistent prepared-spell tracking for Cleric, Druid, and Paladin.
- Added player commands:
  - 5E PREPARE <ability ID>
  - 5E UNPREPARE <ability ID>
  - 5E PREPARED
- Cleric and Druid preparation capacity is class level + Wisdom modifier (minimum 1).
- Paladin preparation capacity is floor(class level / 2) + Charisma modifier (minimum 1).
- A spell can only be prepared if it is in the current mapped class list and the character has spell slots of that spell level.
- Prepared spell selections persist on the character using namespaced CoffeeMud tattoos.
- Leveled spells cast by Clerics, Druids, and Paladins must now be prepared first.
- Paladins and Rangers are blocked from casting through this 5e bridge before level 2, when 5e spellcasting begins.
- Prepared spell lookup is case-insensitive and stores canonical catalog IDs.

EXAMPLE
  5E PREPARE Prayer_Bless
  5E PREPARE Prayer_CureLight
  5E PREPARED
  5E CAST 1 Prayer_Bless <target arguments>
  5E UNPREPARE Prayer_Bless

IMPORTANT LIMITATIONS
- The catalog currently contains 21 mapped entries, not complete official class spell lists.
- A prepared spell still requires the corresponding native CoffeeMud ability to be learned before it can be cast through 5E CAST.
- Spell effects, targeting, damage/healing dice, duration, concentration, components, range, saving throws, and upcasting still use CoffeeMud's native implementation and are not fully converted to 5e.
- The current prepared-spell selection applies to Cleric, Druid, and Paladin only. Wizard spellbook/preparation rules are not implemented.
- Bard, Sorcerer, Ranger, and Warlock known-spell learning/progression is not yet implemented. They continue to depend on native learned abilities.
- Prepared selections persist until manually unprepared. Automatic daily preparation changes/rest timing are not implemented.
- Warlock Pact Magic slot expenditure and short-rest recovery are still not integrated into 5E CAST.
- Multiclassing is not implemented.

TESTING
- Compiled Crownfall5ePreparedSpells.java, its test, and the modified Crownfall5e command with Java 8 source/target compatibility against the supplied CoffeeMud 5.11.0.1 compiled class tree.
- All 13 cumulative automated test mains passed.
- This was a targeted compile against precompiled CoffeeMud dependencies; it is not a full clean Ant build.
- No live CoffeeMud startup, player command, combat, save/relog, or multiplayer test was performed in this stage.
- Production server was not modified.

INSTALLATION
- Cumulative package based on Stage 24.
- Test only on a separate copy of the matching CoffeeMud 5.11.0.1 source/runtime tree.
- Back up the test copy before merging. Run build_and_test.bat from the CoffeeMud source root.
