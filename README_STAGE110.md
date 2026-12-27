# Stage 110 — 2024 Monk and Rogue

Monk Focus Points still use the persistent class resource ledger and recover on short and long rests. Stunning Strike spends one point on the first eligible delivered hit each turn while enabled. A failed Constitution save stuns the target until the Monk's next turn. A successful save halves the target's Speed for that period and grants advantage to the next attack roll against it.

- `5E FOCUS STUN ON|OFF` enables Stunning Strike at level 5.
- `5E FOCUS FORCE ON|OFF` chooses Force damage for unarmed strikes from level 6.
- `5E FOCUS ACROBATIC <direction>` lets a level-9 Monk cross a native vertical or water-surface exit during initiative. The temporary footing lasts through the crossing.
- `5E DEFLECT` readies Deflect Attacks. `5E DEFLECT REDIRECT ATTACKER` or `5E DEFLECT REDIRECT <name>` also attempts a one-point redirect when the reduction leaves zero damage. Level 13 adds Deflect Energy for mapped attack rolls of every damage type.
- `5E FOCUS SURVIVOR ON|OFF` controls the level-14 automatic reroll of failed mapped saving throws. The reroll costs one Focus Point.
- `5E FOCUS SUPERIOR` spends three points at the start of an initiative turn for one minute of resistance to damage other than Force. Incapacitation ends the benefit.
- `5E FOCUS BODY` applies the level-20 Dexterity and Wisdom increases once per character. Level-10 Self-Restoration automatically clears one supported condition at the end of each turn.

Rogue Sneak Attack tracks the active initiative turn, including attacks made on another creature's turn. The weapon must be finesse or ranged. Advantage qualifies on its own. A nearby conscious ally also qualifies if the attack lacks disadvantage.

- `5E CUNNING AIM` uses a bonus action before movement. It grants advantage on the next attack roll and sets Speed to zero until the turn ends.
- `5E CUNNING STRIKE TRIP|POISON|WITHDRAW [steps]` configures effects for the next qualifying Sneak Attacks. Cunning Strike removes dice before critical doubling and resolves the selected effects after damage. Poison requires a poisoner's kit on the character.
- Level 11 allows two effects. At level 14, `DAZE`, `KNOCKOUT`, and `OBSCURE` become available. `5E CUNNING STRIKE OFF` clears the selection.
- `5E CUNNING HIDE` uses CoffeeMud's Hide ability. In initiative combat, the room must be dark. `5E STROKE SAVE` prepares Stroke of Luck for a failed mapped saving throw and shares its short- or long-rest use with attacks and checks.
- Reliable Talent starts at level 7. Slippery Mind adds Wisdom and Charisma saving-throw proficiency at level 15.

CoffeeMud uses room membership and known combat range in place of a grid. Redirect requires a visible target with a known range. Withdraw retreats in the current room. Poison and Knock Out expire after a minute or after a successful end-of-turn save, and damage also ends Knock Out. Native combat outside Crownfall initiative uses its combat window and MOB ticks as timing fallbacks.

Step of the Wind's doubled jumps and passenger movement still need engine support. CoffeeMud uses its own hunger and thirst mechanics. Native Hide uses CoffeeMud's visibility and skill checks, and spell reactions and Evasion require spells connected to Crownfall's attack-roll or saving-throw damage paths.
