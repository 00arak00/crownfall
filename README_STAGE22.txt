CROWNFALL 5E - STAGE 22: EXPANDED VERIFIED SPELL CATALOG

WHAT CHANGED
- Expanded the explicit 2014-5e spell catalog from 4 to 13 entries.
- Added these mappings to existing CoffeeMud native ability IDs:
  - Burning Hands (1st): Sorcerer, Wizard.
  - Feather Fall (1st): Bard, Sorcerer, Wizard.
  - Mage Armor (1st): Sorcerer, Wizard.
  - Sleep (1st): Bard, Sorcerer, Wizard.
  - Invisibility (2nd): Bard, Sorcerer, Wizard.
  - Mirror Image (2nd): Sorcerer, Wizard.
  - Fireball (3rd): Sorcerer, Wizard.
  - Fly (3rd): Sorcerer, Wizard.
  - Haste (3rd): Sorcerer, Wizard.
- Existing Light, Detect Magic, Magic Missile, and Shield mappings remain.
- The existing `5E SPELL LIST` and `5E CAST` commands consume the expanded registry; no new command syntax is needed.
- Verified each referenced `Spell_*.java` ability class exists in the supplied CoffeeMud 5.11.0.1 source tree.

HOW TO USE
- `5E SPELL LIST` displays the mapped subset for the character's 5e class.
- `5E CAST 1 Spell_BurningHands` casts the native ability if the character already knows it.
- `5E CAST 2 Spell_Invisibility <target if required>` uses a 2nd-level slot.
- `5E CAST 3 Spell_Fireball <target if required>` uses a 3rd-level slot.

IMPORTANT LIMITS
- This is still a limited catalog, not the complete 5e spell list.
- The player must already know the corresponding native CoffeeMud ability.
- Native CoffeeMud mana cost, targeting, duration, resistance, and effect implementation remain in force.
- The 5e catalog enforces class and minimum slot level, but higher-slot casting does not scale native effects.
- Concentration, components, preparation, known-spell selection, spellbook progression, ritual casting, and multiclass spellcasting are not implemented.
- CoffeeMud spell effects may not be mechanically identical to their 5e namesakes; this registry is a compatibility mapping, not a claim of exact rules equivalence.

TESTING
- Targeted Java 8 source/target compilation of the modified catalog and test succeeded against the supplied CoffeeMud 5.11.0.1 compiled classes.
- All 12 Crownfall 5e automated test mains in the cumulative package passed.
- Each of the nine newly referenced native spell ability source files was confirmed present in CoffeeMud 5.11.0.1.
- Full clean Ant build and live CoffeeMud server/player tests have not been completed.
- This package has not been installed on the user's production server.
