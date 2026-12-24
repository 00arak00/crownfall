STAGE 55 — BARBARIAN PRIMAL CHAMPION

Barbarian level 20 gains the 2014 Primal Champion capstone. On the first
Crownfall 5e command after reaching level 20, the adapter permanently increases
base Strength and Constitution by 4, with each score capped at 24. The increase
is persisted through CoffeeMud's normal base-character-stat storage; a
namespaced MOB tattoo prevents applying the capstone more than once.

The Constitution modifier change retroactively adjusts maximum and current HP
by the modifier difference multiplied by the character's 5e level. If a score
is already 24, it receives no further increase. `5E PRIMAL` reports capstone
status. Strength and Constitution ASI caps are also raised to 24 for a level-20
Barbarian; other ability scores retain the normal cap of 20.

This is a permanent stat mutation and should be tested on a backup/test player
before deployment. Existing 5e character data is not reset. The capstone is
applied automatically when a level-20 Barbarian next uses a 5E command.

Validation: 38 cumulative test programs passed in a separate full CoffeeMud
source/class tree. Primal Champion tests include 18 rule assertions. Changed
sources compiled against CoffeeMud base classes; the full cumulative Linux test
script passed. No clean Ant build or live server/multiplayer test was performed.
