# Stage 114 — 2024 Sorcerer

- `5E SORCERER INNATE` spends a bonus action to activate Innate Sorcery for one minute. It adds 1 to mapped Sorcerer spell save DCs and gives advantage on mapped Sorcerer spell attacks. The two uses refresh on a long rest. From level 7, activating it with an empty use pool costs two Sorcery Points.
- `5E SORCERER FONT CREATE <slot level>` creates a slot with a bonus action. Created slots expire on a long rest. `5E SORCERER FONT SPEND <slot level>` converts a slot to Sorcery Points without using an action or the spellcasting slot limit.
- From level 5, the first completed short rest with expended Sorcery Points restores up to half the Sorcerer level, rounded down. The feature refreshes on a long rest.

Use `5E METAMAGIC LEARN <option>` to fill Metamagic choices and `5E METAMAGIC REPLACE <old> <new>` for the level-based replacement. Add `META <option>` after the spell ID when casting. Combine compatible options with `+`. For example, `5E CAST 1 Spell_BurningHands META HEIGHTENED+TRANSMUTED:COLD <foe>` uses two options while Sorcery Incarnate is active.

| Option | Mapped effect |
| --- | --- |
| Careful | Burning Hands. Use `CAREFUL:<name>/<name>` to choose protected targets from the spell's target list. |
| Distant | Shocking Grasp reaches 30 feet in known combat range. |
| Empowered | Burning Hands and Shocking Grasp reroll their lowest dice up to the Charisma modifier, minimum one. |
| Extended | Mapped concentration spells last up to twice as long, with advantage on concentration saves. |
| Heightened | Burning Hands imposes disadvantage on one target. Use `HEIGHTENED:<name>` to pick it. |
| Quickened | Mapped action spells use a bonus action. A Quickened spell and another level 1+ spell cannot share a turn. |
| Seeking | Shocking Grasp rerolls a miss. It spends points only if the reroll occurs. |
| Subtle | Burning Hands and Shocking Grasp omit verbal and somatic cast messages. |
| Transmuted | Burning Hands and Shocking Grasp use the selected Acid, Cold, Fire, Lightning, Poison, or Thunder damage type. |
| Twinned | Invisibility can affect one additional creature. Separate touch-range targets with `+`. |

At level 20, Arcane Apotheosis covers one applied option per turn while Innate Sorcery is active. The adapter applies the discount to the highest-cost option on that cast. Empowered and Seeking retain their ability to combine with other options. Native mana costs and room checks still apply. The spell-specific Metamagic effects listed above use the mapped adapters.

[2024 Sorcerer rules](https://www.dndbeyond.com/sources/dnd/br-2024/character-classes#Sorcerer)
