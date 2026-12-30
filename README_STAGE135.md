# Stage 135 — Battle Master Fighter

Choose the subclass with `5E SUBCLASS BATTLE MASTER` at Fighter level 3. `5E MANEUVER` shows your dice and learned maneuvers. `LIST` lists the twenty 2024 options. Use `LEARN <name>` to fill 3 choices at level 3, 5 at level 7, 7 at level 10, or 9 at level 15. At each later milestone, after taking a new choice, use `SWAP <old> FOR <new>` once. Existing Precision Attack and spent dice carry forward.

Superiority Dice start at 4d8, rise to five dice at level 7 and six at level 15, and change to d10s at level 10 and d12s at level 18. Short and long rests refill the pool. At level 15 Relentless automatically substitutes one free d8 per turn. Use `RELENTLESS OFF` to spend pool dice instead. Use `DC STR` or `DC DEX` to choose the ability for maneuver saves and Parry.

| Command after `5E MANEUVER` | Trigger |
| --- | --- |
| `PRECISION` | Add a die after the next eligible miss. |
| `DISARMING_ATTACK [item]`, `DISTRACTING_STRIKE`, `GOADING_ATTACK`, `MENACING_ATTACK`, `PUSHING_ATTACK`, `TRIP_ATTACK` | Ready an effect for the next eligible hit. Disarming Attack defaults to the wielded or held item. |
| `SWEEPING_ATTACK <second enemy>`, `MANEUVERING_ATTACK <ally>` | Ready a sweep against a named enemy or let an ally use their reaction to retreat after your hit. |
| `COMMANDERS_STRIKE <ally>` | Replace the first attack of your next Attack action with a companion's reaction attack. |
| `PARRY`, `RIPOSTE` | Select an automatic reaction to eligible melee damage or a miss. |
| `FEINTING_ATTACK <enemy>`, `EVASIVE_FOOTWORK`, `LUNGING_ATTACK`, `RALLY <ally>` | Use your bonus action. Lunging Attack checks for combat-range movement before the follow-up melee attack. |
| `BAIT_AND_SWITCH <ally> [ALLY]` | Spend 5 feet of movement to exchange combat ranges relative to a shared opponent. The AC bonus goes to you by default or to the ally with `ALLY`. |
| `AMBUSH`, `COMMANDING_PRESENCE`, `TACTICAL_ASSESSMENT` | Ready a die for the next matching initiative or ability check. |

Only one of your maneuvers applies to an attack. Use `OFF` to clear declarations. Grouped NPC companions can participate automatically. Grouped players use `5E MANEUVER WILLING ON` to accept maneuvers that spend their reaction or move them. Positions and distances use CoffeeMud's same-room combat ranges.

Use `5E MANEUVER STUDENT` to see the skill and artisan tool choices or `STUDENT <skill> <tool>` to select both. Add `TOOL` to a `5E CHECK` to apply the chosen tool proficiency. At level 7, `KNOW <creature>` uses a bonus action to report defenses recognized by Crownfall's damage and condition systems. A long rest restores it, or `KNOW RESTORE` spends a pool die to restore it immediately.

[2024 Battle Master rules](https://roll20.net/compendium/dnd5e/Subclasses%3ABattle%20Master?expansion=32231&iframe=true)
