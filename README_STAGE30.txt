CROWNFALL 5E - STAGE 30: KNOWN-SPELL REPLACEMENT

WHAT CHANGED
- Added `5E REPLACE <old ability ID> <new ability ID>` for Bard, Sorcerer, Ranger, and Warlock.
- Replacement is limited to one per 5e character level by a persistent tattoo ledger; use it when the character gains a level and the DM approves the new spell choice.
- Only leveled spells can be replaced through this command; cantrips are excluded.
- The replacement spell must be in the mapped class spell catalog, available to the class, and of a level the character can currently cast.
- The old known spell is removed and the new spell is added without changing known-spell capacity.
- Added tests for successful replacement, old-spell removal, new-spell persistence, one replacement per level, and slot-level restrictions.

COMMAND
  5E REPLACE Spell_MagicMissile Spell_Shield

IMPORTANT LIMITATIONS
- The command is a level-up tool, not automatic level-up detection. Use it only when the character gains a level and the DM authorizes the replacement. The code enforces one replacement per current 5e level, but it cannot independently verify the timing of the level-up event.
- Replacement is limited to spells already present in the small mapped catalog; full class spell lists and automatic spell selection remain outstanding.
- Native CoffeeMud abilities must still be learned separately. This updates the Crownfall 5e known-spell ledger only.
- Subclass spells, expanded lists, and replacement rules for multiclass characters are not implemented.

TESTING
- Targeted Java 8 source/target compilation succeeded against the precompiled CoffeeMud 5.11.0.1 dependency tree.
- All sixteen cumulative automated test mains passed; the known-spell test now includes replacement behavior.
- Full clean Ant build, live server startup, player command invocation, relog persistence, and multiplayer testing have not been performed.
- Production server was not modified.

INSTALLATION
- Cumulative patch based on Stage 29. Test only on a separate matching CoffeeMud 5.11.0.1 copy. Merge CoffeeMud/com and run the supplied build script from the CoffeeMud root.
