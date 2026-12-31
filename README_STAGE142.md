# Stage 142 — Thief Rogue

Choose `5E SUBCLASS THIEF` at Rogue level 3. Fast Hands actions share the bonus-action budget with Cunning Action.

| Level | Command or feature | Effect |
| --- | --- | --- |
| 3 | `5E THIEF PICK <lock>`, `DISARM <trap>` or `POCKET <creature>` | Make a Dexterity check as a bonus action. Locks and traps require thieves' tools. The game resolves the interaction through the native pick, remove-traps, or swipe ability. |
| 3 | `5E THIEF USE <verb> <object>` | Use OPEN, CLOSE, PUSH, PULL, or GET as a bonus action. |
| 3 | `5E THIEF MAGIC <item> [@ target]` | Activate an equipped wand or drink a potion as a bonus action. Wands retain their native wand-use requirements. |
| 3 | `5E THIEF CLIMB <direction>` and `JUMP <signed feet> [RUN]` | Climb through an open vertical exit at normal Speed. Jump along the combat line with the higher of Strength or Dexterity. Use negative feet to advance and positive feet to retreat. A running jump requires ten feet of prior movement. |
| 9 | `5E CUNNING STRIKE STEALTH` | Trade one Sneak Attack die to keep hiding through the attack. End the turn in three-quarters or total cover to stay hidden. |
| 13 | `5E THIEF ATTUNE <item>` or `UNATTUNE <item>` | Queue an attunement change for your next completed short or long rest. Carry up to four attuned magic items. |
| 13 | `5E THIEF SCROLL <item> \| <spell> [\| target]` | Cast from a scroll as a bonus action. Cantrips and 1st-level spells work without a check. Higher-level spells require Intelligence against DC 10 plus spell level. |
| 13 | Use Magic Device | Preserve a wand charge on a 6 on a d6 when activating the wand. |
| 17 | Thief's Reflexes | Take a second turn in the first initiative round at your initiative minus 10. The turn gets its own movement, action, bonus action, and reaction budget. |

CoffeeMud uses relative combat range for jumps and touch. Builders can mark a combatant's current cover with `CROWNFALL5E_COVER:THREE_QUARTERS` or `CROWNFALL5E_COVER:TOTAL`. The attunement limit counts bound items carried by the Thief. Crownfall-mapped scroll effects use Intelligence where their spell adapters support a casting ability. Other scroll effects keep their native resolution and use native ability progression to estimate spell level.

[2024 Thief rules](https://www.dndbeyond.com/subclasses/2190987-thief)
