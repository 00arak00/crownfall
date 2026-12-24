# Crownfall 5e — Stage 68: Class completion audit

This is a source-level inventory, **not** a declaration that the classes are finished.

## Feature progression represented

| Class | Listed progression entries | Subclass placeholder entries |
|---|---:|---:|
| Barbarian | 13 | 1 |
| Bard | 13 | 1 |
| Cleric | 12 | 1 |
| Druid | 9 | 1 |
| Fighter | 11 | 1 |
| Monk | 18 | 1 |
| Paladin | 11 | 1 |
| Ranger | 11 | 1 |
| Rogue | 12 | 1 |
| Sorcerer | 7 | 1 |
| Warlock | 12 | 1 |
| Wizard | 5 | 1 |

## Verified missing runtime integrations

The Stage 63–67 readmes explicitly describe pure rules adapters without automatic gameplay hooks. The current `MUDFight.java` and `Crownfall5eSpellcasting.java` contain no references to the following five adapters:

- `Crownfall5eFoeSlayer` — not yet wired to live event handling.
- `Crownfall5eFeralSenses` — not yet wired to live event handling.
- `Crownfall5eBeastSpells` — not yet wired to live event handling.
- `Crownfall5ePaladinAuras` — not yet wired to live event handling.
- `Crownfall5eDestroyUndead` — not yet wired to live event handling.

## Completion gates (must be satisfied before claiming classes finished)

1. Implement and test every core class feature at levels 1–20, not just progression labels or arithmetic adapters.
2. Implement subclasses and their choices/features, or explicitly define a limited supported subclass roster.
3. Wire feature activation into live combat, saves, spellcasting, rests, conditions, targeting, and party auras.
4. Validate state persistence, class/level restrictions, multiclass rules, and resource reset behavior.
5. Compile against a clean full CoffeeMud 5.11.0.1 installation and run live multiplayer acceptance scenarios.
6. Reconcile feature rules to the chosen D&D 5e edition (the current progression declares 2014 rules).

## Next implementation order

69: Ranger Foe Slayer + Feral Senses runtime hooks; 70: Paladin auras runtime hooks; 71: Cleric turning and Destroy Undead; 72: Druid Wild Shape and Beast Spells; 73+: remaining class features and subclass implementations, followed by end-to-end tests.

This package contains the cumulative Stage 67 code plus this audit. No untested feature implementation is claimed for Stage 68.
