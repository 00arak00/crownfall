CROWNFALL: THE SHATTERED CROWN
Alderfall Mob Catalog Import

Contents:
- crownfall_alderfall_mobs.cmare: 11 GenMob records (7 non-hostile village characters, 4 hostile/scavenger creatures).

Important:
- This is a CoffeeMud MOBS catalog file, based on the native MOBS/MOB/MTEXT structure in the CoffeeMud example export.
- It defines the mobs; it does NOT place them in Alderfall rooms and does NOT create functioning shops, quests, or item inventories.
- The user's world mob and item exports were empty (<MOBS></MOBS> and <ITEMS></ITEMS>), so no installed-world shop/item examples were available to clone.
- XML and escaped MTEXT fragments were validated for well-formedness. Import into the live server has not yet been tested.

Import:
1. Copy crownfall_alderfall_mobs.cmare into the CoffeeMud installation root.
2. In Mudlet, run:
   import crownfall_alderfall_mobs.cmare
3. Send back the complete CoffeeMud response.

Next:
After the catalog import is accepted, export the Alderfall area with room contents or export a sample room containing one mob. That gives the exact room-content serialization needed to place these NPCs and creatures directly into their rooms.
