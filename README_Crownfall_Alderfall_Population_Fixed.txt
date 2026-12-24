Crownfall: The Shattered Crown
Alderfall Population Import — Encoding Fix

This package preserves the 24-room Alderfall area and its eight NPC instances.
The fix corrects the nested MTEXT XML encoding so CoffeeMud can read each NPC's
NAME and DISPLAY fields rather than treating the serialized mob as a generic mob.

Import:
1. Move to a room outside Alderfall.
2. Run: import crownfall_alderfall_population_fixed.cmare
3. Wait for "Area successfully imported!"
4. Check: goto Alderfall#2
5. Run: look

This package has been structurally checked for valid outer XML and correctly
single-escaped nested mob serialization. Runtime behavior still needs confirmation
in the user's CoffeeMud server.
