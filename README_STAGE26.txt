CROWNFALL 5E - STAGE 26: WIZARD SPELLBOOK AND PREPARATION

WHAT CHANGED
- Added a persistent Wizard spellbook, stored on the player as namespaced CoffeeMud tattoos.
- Added 5E SPELLBOOK to list the Wizard's currently recorded spellbook entries.
- Added 5E LEARN <ability ID> to record a spell awarded to the Wizard by the DM.
- Wizard spellbook capacity follows the 2014 5e count: six spells at Wizard level 1, plus two per additional Wizard level.
- Only leveled spells in the mapped Wizard spell catalog can be learned; a spell must be of a level for which the Wizard has a slot.
- Wizard preparation is now enabled alongside Cleric, Druid, and Paladin.
- Wizard preparation capacity is Wizard level + Intelligence modifier, minimum one.
- A Wizard can prepare only a spell recorded in their spellbook.
- The existing 5E CAST gate now requires a Wizard's leveled spell to be prepared, while cantrips remain at-will.
- 5E UNPREPARE also supports Wizards.

COMMANDS
  5E SPELLBOOK
  5E LEARN Spell_MagicMissile
  5E PREPARE Spell_MagicMissile
  5E PREPARED
  5E CAST 1 Spell_MagicMissile <target arguments>
  5E UNPREPARE Spell_MagicMissile

RULES / LIMITATIONS
- 5E LEARN is an administrative/campaign award abstraction. It does not implement copying from scrolls or enemy spellbooks, gold/material costs, downtime, or automatic level-up spell grants.
- The Wizard spellbook only accepts spells currently present in Crownfall5eSpellCatalog and available to Wizard.
- It does not yet implement ritual casting, Arcane Recovery, spellbook destruction/replacement, or preparing different lists after a long rest.
- Casting still requires the corresponding native CoffeeMud Ability to be learned by the character. Native CoffeeMud spell targeting, effects, mana costs, duration, concentration, saves, and upcasting remain in effect.
- This is a 2014 5e Wizard spellbook/preparation foundation, not full Wizard spellcasting parity.

TESTING
- Compiled the cumulative Crownfall 5e Java sources, including modified Crownfall5e command, prepared-spell service, and new Wizard spellbook service, with javac -source 8 -target 8.
- Compile classpath used the precompiled classes and libraries in the supplied CoffeeMud 5.11.0.1 source archive.
- All fourteen cumulative automated test mains passed, including the new Crownfall5eWizardSpellbookTest.
- This was a targeted compile against the supplied precompiled CoffeeMud dependency tree. It was NOT a clean full Ant build.
- No live CoffeeMud startup, interactive player command, combat, save/relog, or multiplayer test was performed.
- Production server was not modified.

INSTALLATION
- This is a cumulative source/class patch based on Stage 25.
- Test on a separate copy of the exact CoffeeMud 5.11.0.1 installation/source tree first.
- Back up the test copy, merge the contents of the CoffeeMud directory, then run build_and_test.bat from the CoffeeMud source root.
- Do not install directly over the production server until a full build and live-server tests pass.
