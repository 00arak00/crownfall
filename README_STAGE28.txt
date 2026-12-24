CROWNFALL 5E - STAGE 28: WARLOCK PACT MAGIC

WHAT CHANGED
- Added persistent Warlock Pact Magic slot expenditure using a dedicated character tattoo.
- Warlock slot count follows the 2014 progression: 1 at level 1, 2 at level 2, 3 at level 11, and 4 at level 17.
- Pact slot level advances at Warlock levels 3, 5, 7, and 9, reaching level 5.
- `5E PACT` displays current/max Pact slots and their shared slot level.
- `5E SLOT PACT` manually spends one Pact slot for administrative/testing purposes.
- `5E CAST <pact slot level> <ability ID>` spends a Pact slot only after the native CoffeeMud ability successfully invokes. All leveled Warlock spells use the current Pact slot level.
- Pact slots recover on short rests and long rests. The current `5E REST SHORT|LONG` command remains SysOp-only test functionality, not timed player rest gameplay.
- Added Warlock known-spell and cantrip capacity progressions and enabled Warlock spell learning through the existing DM-awarded `5E LEARN` workflow.
- Corrected Ranger known-spell progression at levels 7-8 to match the 2014 class table.
- Expanded the current mapped Warlock spell access to include Detect Magic, Mage Armor, Sleep, Invisibility, and Mirror Image, in addition to Prestidigitation and Dispel Magic.

COMMANDS
  5E PACT
  5E SPELLS
  5E KNOWN
  5E LEARN Spell_Prestidigitation
  5E LEARN Spell_DetectMagic
  5E CAST 0 Spell_Prestidigitation
  5E CAST 1 Spell_DetectMagic     (Warlock levels 1-2)
  5E CAST 3 Spell_DispelMagic    (Warlock level 5+)
  5E SLOT PACT                   (manual expenditure test)
  5E REST SHORT                  (SysOp-only test recovery)

LIMITATIONS
- Warlock spell learning is still DM-awarded; it does not automatically prompt for spells at each level or support replacing a known spell on level-up.
- The current spell registry is only a small mapped subset, not the full Warlock spell list. No subclass expanded spell lists or Mystic Arcanum (6th-9th-level once-per-long-rest spells) are implemented.
- Warlock slots are tracked as Pact Magic, but native CoffeeMud mana costs, spell effects, durations, saving throws, concentration, components, and upcasting remain unchanged. The native CoffeeMud ability must already be learned.
- `5E REST SHORT|LONG` remains SysOp-only test tooling. It does not advance in-game time or implement safe-location/rest interruption rules.
- The project remains single-class; multiclass spell slot calculations are not implemented.

TESTING
- Targeted Java 8 source/target compilation succeeded against the precompiled CoffeeMud 5.11.0.1 dependency tree from the supplied source archive.
- All fifteen cumulative automated test mains passed, including Warlock known-spell capacity, Pact Magic progression, persistent expenditure, short-rest recovery, and long-rest recovery checks.
- Full clean Ant build, live CoffeeMud startup, actual player command invocation, spell casting, relog persistence, and multiplayer testing have not been performed.
- Production server was not modified.

INSTALLATION
- Cumulative patch based on Stage 27. Test only on a separate matching CoffeeMud 5.11.0.1 copy.
- Back up the test copy, merge the CoffeeMud directory, then run build_and_test.bat from the CoffeeMud source root.
