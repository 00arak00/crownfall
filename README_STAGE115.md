# Stage 115 — 2024 Warlock

## Pact Magic and class features

- `5E PACT` reports the shared slot balance and slot level. Use that level for any prepared Warlock spell of level 1–5. Short and long rests both refill the Pact pool.
- `5E WARLOCK CUNNING` begins a one-minute rite at level 2. It restores up to half your maximum Pact slots, rounded up. At level 20, Eldritch Master restores all expended Pact slots. The rite spends its one use on completion and refreshes on a long rest. Moving away, casting, taking damage, or entering combat interrupts it.
- `5E WARLOCK CONTACT` begins a one-minute slot-free Contact Patron rite at level 9. The saving throw succeeds automatically and the DM supplies the patron's answers. A long rest refreshes its use.
- `5E ARCANUM REPLACE <6–9> <ability ID>` replaces one existing arcanum at a newly gained Warlock level, using a DM-awarded native spell of the same tier. Replacement preserves that arcanum's spent status until a long rest.
- `5E REPLACE <old ability ID> <new ability ID>` supports one Warlock cantrip replacement and one leveled spell replacement per level-up. A cantrip that an invocation requires must stay available.

## Spells

- `5E CAST 0 Spell_CrownfallEldritchBlast <target>[+<target>...]` fires 1–4 beams at levels 1, 5, 11, and 17. Each beam makes a separate ranged attack for force damage. With one target name, all beams aim at that creature.
- `5E CAST <Pact slot level> Spell_CrownfallHex <STR|DEX|CON|INT|WIS|CHA> <target>` curses one creature, adds necrotic damage on weapon and Eldritch Blast hits, and imposes disadvantage on the selected ability checks. `5E WARLOCK HEX <target>` moves the curse after the previous target reaches 0 HP. Higher slots extend concentration.
- `5E CAST <Pact slot level> Spell_CrownfallArmorOfAgathys` grants 5 temporary HP per slot level and deals the same amount of cold damage to melee weapon attackers while the spell is active.
- Comprehend Languages and Speak with Animals join Detect Magic as mapped Warlock rituals. Minor Illusion uses CoffeeMud's native Minor Image.

## Eldritch Invocations

Use `5E INVOCATION LIST`, `LEARN <choice>`, `REPLACE <old> <new>`, or `CAST <choice> [arguments]` after `5E INVOCATION` as appropriate. Choices persist, follow the 2024 class-level limits, and protect prerequisites during replacement.

- Agonizing Blast, Eldritch Spear, and Repelling Blast use Eldritch Blast, the mapped Warlock attack cantrip. Repelling Blast uses the native combat-range displacement hook. Eldritch Mind grants advantage on concentration checks. Devil's Sight and Witch Sight use CoffeeMud's visibility flags.
- Armor of Shadows, Ascendant Step, Fiendish Vigor, Gift of the Depths, Mask of Many Faces, Misty Visions, One with Shadows, and Whispers of the Grave provide slot-free casts. Native spell adapters still use CoffeeMud's applicable mana, targeting, and room checks. One with Shadows uses rooms flagged as dark. Gift of the Depths adds water breathing and one Water Breathing cast per long rest.
- Pact of the Blade bonds a carried magic melee weapon or conjures a mapped melee weapon. Use `5E WARLOCK BLADE CONJURE Dagger` or `5E WARLOCK BLADE BIND <weapon>`. Use `TYPE <NORMAL|NECROTIC|PSYCHIC|RADIANT>` and `STAT <CHA|NORMAL>` to set its damage and attack ability. Thirsting Blade and Devouring Blade add attacks to Attack actions with that weapon. `SMITE ON [PRONE]` readies Eldritch Smite for a landed hit. `LIFEDRINKER <type|OFF> [HEAL]` sets its bonus damage and optional Hit Point Die healing.
- Pact of the Chain casts Find Familiar without a Pact slot or the native XP cost. Supply a native form such as `5E INVOCATION CAST PACT_OF_THE_CHAIN RAVEN`.
- Pact of the Tome accepts three mapped cantrip IDs and two level-1 ritual IDs in `5E WARLOCK TOME <five IDs>`. The book grants those spells after the next completed short or long rest. Cast granted cantrips and leveled spells with `5E CAST`, or use `5E RITUAL` for the rituals. The book is represented by its saved spell selection.

The remaining invocation options are Gaze of Two Minds, Gift of the Protectors, Investment of the Chain Master, Lessons of the First Ones, Master of Myriad Forms, Otherworldly Leap, and Visions of Distant Realms. Warlock subclass features and spells outside the mapped catalog still need adapters. Chain uses CoffeeMud's familiar forms and follower behavior. Blade bonds and active rites are runtime state. Mystic Arcanum uses the existing DM-awarded spell mapping.

[2024 Warlock rules](https://www.dndbeyond.com/sources/dnd/br-2024/character-classes#Warlock)
