CROWNFALL 5E - STAGE 24: ADDITIONAL CANTRIPS

WHAT CHANGED
- Expanded the mapped spell catalog from 18 to 21 entries.
- Added three level-0 entries:
  - Spell_Prestidigitation -> Prestidigitation: Bard, Sorcerer, Warlock, Wizard.
  - Spell_ShockingGrasp -> Shocking Grasp: Sorcerer, Wizard.
  - Spell_ProduceFlame -> Produce Flame: Druid.
- These are cantrips in the Crownfall catalog and therefore use `5E CAST 0 <ability ID>` without spending a 5e spell slot.
- The mapped CoffeeMud ability IDs were checked against the supplied CoffeeMud source tree; all three source classes exist.
- Expanded automated spell-catalog checks for class eligibility, cantrip slot behavior, and total catalog size.

IMPORTANT LIMITATIONS
- These entries invoke CoffeeMud's native abilities. Their effects, targeting, range, damage, duration, and mana costs are not rewritten to match D&D 5e.
- In particular, CoffeeMud's native Produce Flame and Shocking Grasp should be treated as approximations, not exact 5e implementations.
- No prepared-spell system, spellbook/known-spell progression, material/verbal/somatic components, concentration, ritual casting, or true 5e upcasting is added in this stage.
- Existing CoffeeMud native ability prerequisites and native resource costs still apply.

TESTING
- Compiled Crownfall5eSpellCatalog and Crownfall5eSpellCatalogTest using Java 8 source/target compatibility against the available CoffeeMud compiled class tree and libraries.
- All 12 cumulative Crownfall 5e automated test mains passed.
- Full clean Ant build and live CoffeeMud server/player tests have not been completed.
- This package has not been installed on the user's production server.

INSTALLATION
- Cumulative development package based on Stage 23.
- Test only on a separate copy of the matching CoffeeMud 5.11.0.1 source/runtime tree.
- Follow INSTALL_TEST_COPY.txt and build_and_test.bat. Back up any existing work before merging.
