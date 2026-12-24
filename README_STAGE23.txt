CROWNFALL 5E - STAGE 23: DIVINE AND NATURE SPELL ACCESS

WHAT CHANGED
- Expanded the 5e spell registry from 13 to 18 mapped entries.
- Added access mappings for Cleric, Druid, Paladin, and Ranger, plus Dispel Magic for Warlock and the existing full-caster classes.
- Added these CoffeeMud native ability mappings:
  - Prayer_CureLight -> Cure Wounds (1st): Bard, Cleric, Druid, Paladin, Ranger.
  - Prayer_Bless -> Bless (1st): Cleric, Paladin.
  - Chant_Goodberry -> Goodberry (1st): Druid, Ranger.
  - Chant_Barkskin -> Barkskin (2nd): Druid, Ranger.
  - Spell_DispelMagic -> Dispel Magic (3rd): Bard, Cleric, Druid, Paladin, Sorcerer, Warlock, Wizard.
- Confirmed all five referenced CoffeeMud ability source files exist in the supplied CoffeeMud 5.11.0.1 source tree.
- Existing `5E SPELL LIST` and `5E CAST` use the expanded registry.

IMPORTANT COMPATIBILITY NOTES
- These are access/level mappings to CoffeeMud abilities, not rewritten 5e spell implementations.
- `Prayer_CureLight` is CoffeeMud's cure-light ability. It is only a functional approximation of 5e Cure Wounds; its healing formula, mana cost, targeting and effect are still native CoffeeMud behavior.
- Native Prayer/Chant/Spell prerequisites and native resource costs still apply. The player must already know or otherwise have access to the native ability.
- The catalog does not implement prepared spell selection, spellbook/known-spell progression, material/verbal/somatic components, concentration, ritual casting, or 5e upcast scaling.
- The class lists are deliberately limited to these mapped entries, not a complete official class spell list.
- Multiclass spellcasting is not implemented.

TESTING
- Targeted Java 8 source/target compilation succeeded against the supplied CoffeeMud 5.11.0.1 compiled classes.
- All 12 cumulative Crownfall 5e automated test mains passed, including the expanded spell catalog test.
- Full clean Ant build and live CoffeeMud server/player tests have not been completed.
- This package has not been installed on the user's production server.

INSTALLATION
- This is a cumulative development package. Test only on a separate copy of CoffeeMud.
- Merge the included CoffeeMud tree into a clean copy of the matching 5.11.0.1 source/runtime tree, then follow INSTALL_TEST_COPY.txt and build_and_test.bat.
- Do not overwrite a live server without a backup and a successful isolated test run.
