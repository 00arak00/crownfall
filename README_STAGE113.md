# Stage 113 — 2024 Druid

## Primal Order

- `5E DRUID ORDER MAGICIAN <cantrip ID>` grants a mapped Druid cantrip and adds the Wisdom modifier to Arcana and Nature checks, with a minimum bonus of one. The mapped choices include `Spell_CrownfallStarryWisp` and `Spell_ProduceFlame`.
- `5E DRUID ORDER WARDEN` grants Medium armor training and proficiency with mapped Martial weapons.

## Wild Shape

- `5E WILDSHAPE` lists the eligible forms, known forms, current form, and remaining uses.
- `5E WILDSHAPE LEARN <form>` fills an available repertoire choice. The limits are four forms at level 2, six at level 4, and eight at level 8. Form eligibility uses the Druid's challenge-rating and flight limits.
- `5E WILDSHAPE <form>` and `5E WILDSHAPE REVERT` use a bonus action. Shifting changes the physical scores and the form's armor class, movement, and attack profile. It keeps current and maximum HP, mental scores, creature type, languages, and existing concentration. It also offers temporary HP equal to Druid level.
- Worn equipment merges into the form and goes back to its original slots on reversion. The form ends after half the Druid's level in hours, on incapacitation or death, or when the player logs out. Saved forms and uses survive reconnect.
- `5E WILDSHAPE SWAP <old ID> <new ID>` queues one change for the next completed long rest. Use underscores in multiword form IDs. A short rest restores one use. A long rest restores the full pool.

## Other class features

- `5E DRUID COMPANION <SHAPE|slot level>` uses a Magic action to summon a fey cat follower. The companion disappears after a completed long rest or when its owner leaves the world.
- `5E DRUID RESURGENCE <slot level>` trades a slot for one Wild Shape use when the pool is empty, once per turn. `5E DRUID RESURGENCE SLOT` creates a first-level slot for one use, once per long rest.
- `5E DRUID FURY <POTENT|COLD|FIRE|LIGHTNING|THUNDER>` selects Potent Spellcasting or Primal Strike. Primal Strike applies to mapped weapon and beast attacks. Starry Wisp uses the Potent Spellcasting damage and range upgrades.
- Beast Spells permits mapped Druid spells in Wild Shape at level 18. Costly and consumed materials are excluded.
- At level 20, Evergreen Wild Shape restores one use when initiative begins with an empty pool. `5E DRUID NATURE <uses>` creates a single slot at two levels per use. The slot follows the regular spellcasting rules and expires at the next completed long rest.

The form catalog uses native single-attack profiles and merges equipment. Wolf Pack Tactics and its knockdown use known combat adjacency and size. Full beast stat-block actions, the drop and wear equipment choices, specialized climbing and burrowing, and Archdruid's aging benefit still need engine support. Starry Wisp uses native room lighting. Produce Flame retains its native effect.

[2024 Druid rules](https://www.dndbeyond.com/sources/dnd/br-2024/character-classes#Druid) · [Beast stat blocks](https://www.dndbeyond.com/sources/dnd/br-2024/creature-stat-blocks)
