CROWNFALL 5E - STAGE 20: FIRST SPELLCASTING BRIDGE

WHAT CHANGED
- Added the 2014 5e spellcasting-ability mapping for Bard, Cleric, Druid, Paladin, Ranger, Sorcerer, Warlock, and Wizard.
- Added 5e spell save DC and spell attack bonus calculations.
- Added `5E SPELL STATS` to display the character's 5e spellcasting ability, save DC, and spell attack bonus.
- Added `5E CAST <slot level> <ability ID> [target arguments]`.
- The casting bridge finds an ability the player already knows, accepts only CoffeeMud spell/prayer/chant abilities, invokes the native CoffeeMud ability, and spends one 5e slot only when the ability invocation reports success.
- `5E SLOT <level>` remains available for manual slot expenditure.

IMPORTANT LIMITS
- This is an integration bridge, not a complete 2014 5e spell system.
- It uses abilities already learned in CoffeeMud. It does not implement 5e class spell lists, spellbooks, prepared/known spell limits, spell acquisition, or subclass spell lists.
- The player must provide the CoffeeMud ability ID as one token (for example, `Spell_...`), not a multiword display name.
- The player chooses the slot level manually. The bridge does not know the spell's 5e level, enforce minimum slot level, or implement upcasting.
- Native CoffeeMud mana/resource costs and resistance rules still apply in addition to the 5e slot expenditure.
- It does not implement 5e spell components, concentration, ritual casting, bonus-action casting limits, or 5e-specific damage scaling.
- Cantrips are not implemented as at-will spells by this bridge; do not use this command for cantrips.
- A native ability can have side effects before its invocation result is returned. Slot expenditure is recorded after a successful return; a rare concurrent state change could cause the ability to invoke but slot recording to fail, in which case the command warns the player.
- Multiclass spell-slot calculation and Warlock Pact Magic expenditure/recovery remain unsupported.

COMMANDS
- `5E SPELLS`
- `5E SPELL STATS`
- `5E CAST <slot level> <ability ID> [target arguments]`
- `5E SLOT <slot level>`

BUILD / TEST
- Targeted Java 8 source/target compilation against CoffeeMud 5.11.0.1 precompiled classes succeeded.
- Eleven automated test suites passed, including spellcasting ability mapping and DC/attack calculations.
- Full clean Ant build, live server startup, in-game ability invocation, slot persistence after relog, and multiplayer testing have NOT been completed.

SAFE INSTALL
Use a separate test copy of CoffeeMud 5.11.0.1 first. Back up the test copy, merge the included CoffeeMud/com tree, and run build_and_test.bat from the CoffeeMud root. Do not install this package over the production server until live tests pass.
