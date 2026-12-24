CROWNFALL 5E - STAGE 19: SPELL-SLOT PROGRESSION AND ACCOUNTING

WHAT CHANGED
- Added 2014 5e full-caster slot progression for Bard, Cleric, Druid, Sorcerer, Wizard.
- Added 2014 5e half-caster slot progression for Paladin and Ranger.
- Added Warlock Pact Magic slot-count and slot-level progression reference values.
- Added persistent expenditure tracking for standard spell slots using namespaced MOB tattoos.
- Added `5E SPELLS` to display slots and `5E SLOT <level>` to expend one.
- The existing SysOp-only `5E REST LONG` test command clears standard spell-slot expenditure; short rest does not restore standard slots.

IMPORTANT LIMITS
- This stage does NOT cast spells. `5E SLOT` only consumes a slot; it does not select, prepare, target, resolve, or apply a spell.
- Spell lists, known/prepared spells, spellcasting ability, spell save DC, spell attack bonus, components, concentration, ritual casting, and upcasting effects are not integrated.
- Warlock Pact Magic is displayed as progression data only; pact-slot expenditure/recovery is not yet persisted or wired to short rests.
- Multiclass slot calculation is not supported. One saved 5e class is assumed.
- Sorcerer Font of Magic and flexible spell-slot conversion are not implemented.
- Long-rest reset is connected only to the existing SysOp test-rest command, not to a timed in-world rest system.

COMMANDS
- `5E SPELLS`
- `5E SLOT 1` (replace 1 with the spell-slot level)
- `5E REST LONG` (SysOp-only test recovery; resets standard slots)

BUILD / TEST
- Targeted Java 8 source/target compile against CoffeeMud 5.11.0.1 precompiled classes succeeded.
- Ten automated test suites passed, including the new full/half caster progression test.
- Full clean Ant build, live server startup, in-game spell-slot persistence/relog, and actual spell casting have NOT been tested.

SAFE INSTALL
Use a separate test copy of CoffeeMud 5.11.0.1 first. Back up the test copy, merge the included CoffeeMud/com tree, and run build_and_test.bat from the CoffeeMud root. Do not install this package over the production server until live tests pass.
