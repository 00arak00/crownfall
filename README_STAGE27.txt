CROWNFALL 5E - STAGE 27: BARD, SORCERER, AND RANGER KNOWN SPELLS

WHAT CHANGED
- Added persistent known-spell records for Bard, Sorcerer, and Ranger.
- Added 5E KNOWN to show recorded known spells and separate leveled-spell/cantrip capacity.
- Expanded 5E LEARN to record DM-awarded known spells for Bard, Sorcerer, and Ranger; Wizard continues to use the spellbook path from Stage 26.
- 5E CAST now requires a known-spell record for Bard, Sorcerer, and Ranger spells (including cantrips).
- Added 2014 5e known leveled-spell progression arrays for Bard, Sorcerer, and Ranger.
- Added Bard and Sorcerer cantrip capacity progression.
- Ranger spellcasting/known-spell capacity begins at Ranger level 2; level 1 remains blocked by the existing cast gate.

COMMANDS
  5E KNOWN
  5E LEARN Spell_Prestidigitation
  5E LEARN Spell_FeatherFall
  5E CAST 0 Spell_Prestidigitation
  5E CAST 1 Spell_FeatherFall <target arguments>

PROGRESSION NOTE
- Bard leveled spells known: 4 at level 1 through 22 at level 20, following the 2014 table.
- Sorcerer leveled spells known: 2 at level 1 through 15 at level 20, following the 2014 table.
- Ranger leveled spells known: 0 at level 1, 2 at level 2, rising to 11 at level 20.
- Bard cantrips: 2 through level 3, then 3.
- Sorcerer cantrips: 4 through level 3, 5 at level 4, and 6 at level 10.

LIMITATIONS
- Spell learning is still a DM-awarded record operation, not a complete level-up choice workflow. It does not automatically prompt for or award the spells gained at each level.
- Known-spell replacement on level-up, subclass bonus spells, Magical Secrets, Sorcerous Origin bonus spells, and expanded Ranger options are not implemented.
- Only spells in the current mapped catalog can be learned; this is not a complete class spell list.
- Casting still requires the native CoffeeMud Ability to be learned. Native CoffeeMud mana costs, effects, targets, durations, saves, concentration, and upcasting remain unchanged.
- Warlock known spells/Pact Magic remain a separate future integration.

TESTING
- Targeted Java 8 source/target compilation succeeded against the precompiled CoffeeMud 5.11.0.1 dependency tree from the supplied source archive.
- All fifteen cumulative automated test mains passed, including the new Crownfall5eKnownSpellsTest.
- No full clean Ant build or live CoffeeMud startup/player command/relog/multiplayer test was performed.
- Production server was not modified.

INSTALLATION
- Cumulative patch based on Stage 26. Test only on a separate matching CoffeeMud 5.11.0.1 copy.
- Back up the test copy, merge the CoffeeMud directory, then run build_and_test.bat from the CoffeeMud source root.
