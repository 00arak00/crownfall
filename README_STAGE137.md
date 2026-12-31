# Stage 137 — Psi Warrior Fighter

Choose the subclass with `5E SUBCLASS PSI WARRIOR` at Fighter level 3. Use `5E PSI` to see your Psionic Energy Dice and remaining free powers.

| Fighter level | Pool |
| --- | --- |
| 3–4 | 4d6 |
| 5–8 | 6d8 |
| 9–10 | 8d8 |
| 11–12 | 8d10 |
| 13–16 | 10d10 |
| 17–20 | 12d12 |

A short rest restores one expended die. A long rest restores all of them. Use `5E PSI RECHARGE <MOVEMENT|LEAP|BULWARK|MASTER>` to spend one die to recover a spent power without taking an action. Movement and Leap also refresh on a short rest. Bulwark and Master refresh on a long rest.

| Level | Command | Effect |
| --- | --- | --- |
| 3 | `5E PSI FIELD <SELF|creature|OFF>` | Ready Protective Field for one creature within 30 feet. When it takes damage, use a reaction and a die to reduce the damage by the roll plus Intelligence, with a minimum reduction of 1. |
| 3 | `5E PSI STRIKE <ON|OFF>` | Once on your turn after dealing weapon damage within 30 feet, spend a die for additional Force damage equal to the roll plus Intelligence. |
| 3 | `5E PSI MOVE <destination> [ITEM] <target>` | Use a Magic action to move a loose object or a willing creature. Players can accept with `5E PSI WILLING ON`. Use an open direction, `PUSH[:steps]` or `PULL[:steps]` for a creature in combat, or `HAND` and `GROUND` for a small item. |
| 7 | `5E PSI LEAP` | Use a bonus action to fly at twice your Speed through the end of your turn. |
| 7 | `5E PSI STRIKE <PRONE|PUSH|PULL>` | Add Telekinetic Thrust to Psionic Strike. On a failed Strength save, knock the target prone or move it up to ten feet along the current combat line. |
| 10 | `5E PSI GUARD <ON|OFF>` | Guarded Mind grants Psychic resistance. Turn automatic cleansing on to spend one die at the start of a turn when you are Charmed or Frightened. |
| 15 | `5E PSI BULWARK <SELF+ally+...>` | Use a bonus action to grant half cover to creatures within 30 feet, up to your Intelligence modifier (minimum one). The cover lasts one minute or until you are incapacitated. |
| 18 | `5E PSI TELEKINESIS <HOLD|PUSH[:steps]|PULL[:steps]> <creature>` | Cast Telekinesis without a slot or components. A failed Strength save restrains the creature. Use the command on later turns as a Magic action to exert the spell again. |
| 18 | `5E PSI TELEKINESIS <destination> ITEM <item>` | Exert Telekinesis on an object. Use `owner/item` for an item another creature is holding. |
| 18 | `5E PSI ATTACK [target]` | Make one weapon attack as a bonus action while concentrating on Telekinesis from Telekinetic Master. |

CoffeeMud tracks a shared room and combat range rather than exact positions. Push and pull use that range. Directional object movement uses visible, open exits when the current room represents 30 feet or less. The item adapter uses portability and weight to estimate size, with a five-pound limit for Telekinetic Movement to or from a hand. Telekinesis models horizontal creature movement and restraint.

[2024 Psi Warrior rules](https://roll20.net/compendium/dnd5e/Subclasses%3APsi%20Warrior?expansion=32231&iframe=true) · [2024 Telekinesis rules](https://www.dndbeyond.com/spells/2619157-telekinesis)
