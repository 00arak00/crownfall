CROWNFALL 5E - STAGE 21: MAPPED SPELL CATALOG AND CANTRIP SUPPORT

WHAT CHANGED
- Added an explicit data-driven catalog for four native CoffeeMud ability mappings:
  - Light (Spell_Light), cantrip; Bard, Cleric, Druid, Sorcerer, Wizard.
  - Detect Magic (Spell_DetectMagic), 1st level; Bard, Cleric, Druid, Sorcerer, Wizard.
  - Magic Missile (Spell_MagicMissile), 1st level; Sorcerer, Wizard.
  - Shield (Spell_Shield), 1st level; Sorcerer, Wizard.
- Added `5E SPELL LIST` to show the mapped subset for the character's 5e class.
- `5E CAST 0 Spell_Light` casts the mapped Light cantrip without spending a 5e spell slot.
- Leveled spells require their listed minimum slot level; a higher slot can be selected and tracked.
- Enforces class access for the four catalog entries and rejects unregistered abilities.
- Fixed the cast command's minimum argument count so a spell can be cast without an explicit target argument.

LIMITS
- This is deliberately a small verified mapping, not a complete 5e spell list. Do not assume all 5e spells or CoffeeMud abilities are available.
- The player must already know the matching native CoffeeMud ability.
- Higher-level slot use is tracked but does not scale CoffeeMud's native spell effect.
- Native CoffeeMud mana costs, targeting, resistance, duration, and effect behavior remain in force.
- Light is the only mapped cantrip in this increment. Other cantrips are not yet available.
- The current character model is single-class; multiclass spellcasting remains unsupported.
- The four class-list mappings are a limited 2014 5e rules subset, not subclass or expanded-list coverage.

COMMANDS
- `5E SPELL LIST`
- `5E CAST 0 Spell_Light`
- `5E CAST 1 Spell_DetectMagic`
- `5E CAST 1 Spell_MagicMissile <target if required>`
- `5E CAST 1 Spell_Shield`
- `5E CAST 2 Spell_MagicMissile` (slot tracked at level 2; native effect is not upcast)

TESTING
- Targeted Java 8 source/target compilation against CoffeeMud 5.11.0.1 compiled classes succeeded.
- Twelve automated test suites passed, including new tests for cantrip usage, spell level, class restrictions, and higher-slot validation.
- Full clean Ant build and live CoffeeMud server startup/in-game tests have not been completed.
- This package has not been installed on the user's production server.
