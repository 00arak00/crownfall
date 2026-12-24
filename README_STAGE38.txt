Crownfall 5e — Stage 38: Paladin Divine Smite

New command:
  5E SMITE <spell slot level>
  5E SMITE OFF

A Paladin of level 2 or higher can ready Divine Smite using an available
spell slot. The slot is not consumed when readied: it is spent only when the
next melee weapon hit succeeds. The damage is radiant: 2d8 with a 1st-level
slot, plus 1d8 for each slot level above first, to a maximum of 5d8. On a
critical hit the number of smite dice is doubled. Cancelling readiness does
not spend the slot.

Limitations: this first adapter does not implement the extra d8 against
undead/fiends because the current target-type integration is not sufficiently
reliable. It also does not offer the 5e choice to smite after seeing the hit
roll; readiness is declared before the attack, but the slot is still spent
only on a successful melee weapon hit. Unarmed strikes and ranged attacks do
not trigger this implementation.

Verification: changed Java sources compiled against the existing CoffeeMud
5.11.0.1 precompiled dependencies. All 24 cumulative automated test programs
passed. Linux script syntax and ZIP integrity were checked. A full clean Ant
build and live server/multiplayer test have not been completed.

This is a cumulative development patch package, not a standalone server.
Install only into a separate CoffeeMud test copy after backing up files.
