CROWNFALL 5E — STAGE 50: MONK DIAMOND SOUL

Diamond Soul — Monk level 14
  The Monk gains proficiency in all six saving throws.
  `5E SAVE <STR|DEX|CON|INT|WIS|CHA> <DC>` now recognizes this feature automatically
  for a saved Monk character at level 14 or higher. It combines with the existing
  base Monk Strength/Dexterity proficiencies (without double-counting proficiency),
  and the existing Aura of Protection bonus still applies separately.

Implementation notes
- Added `Crownfall5eMonkFeatures.hasDiamondSoul(classID, level)` as the level/class gate.
- Integrated the gate into the player-facing `5E SAVE` proficiency calculation.
- Save output identifies Diamond Soul when it contributes.
- Added a focused regression test with six assertions.

Limitations
- This affects Crownfall's player-facing `5E SAVE` command only. It does not intercept
  every native CoffeeMud spell, trap, or ability save.
- Monk class level is the saved Crownfall 5e level; multiclass character-level rules
  are not yet modeled.
- Full clean Ant build, live server startup, and live multiplayer combat/save testing
  remain outstanding.

Stage 50 cumulative test suite: 33 test programs passed. Changed Java sources
compiled against the CoffeeMud base classes. This is a cumulative patch package,
not a standalone CoffeeMud installation. Back up your server before applying it.
