# Stage 70 — 2024 Player’s Handbook migration audit

**Status:** edition audit and migration guard only. No live class implementation is certified 2024-compatible.

Source audited: `Crownfall5eFeatures.java` from cumulative Stage 69.

## Per-class migration blockers

### Barbarian — 13 legacy progression entries
- **2024 corrections:** Brutal Critical replaced by Brutal Strike; subclass level 3; revised Rage progression.
- **Existing entries:** 1: Rage, 1: Unarmored Defense, 2: Reckless Attack, 2: Danger Sense, 3: Primal Path, 5: Extra Attack, 5: Fast Movement, 7: Feral Instinct, 9: Brutal Critical, 11: Relentless Rage, 15: Persistent Rage, 18: Indomitable Might, 20: Primal Champion

### Bard — 13 legacy progression entries
- **2024 corrections:** Song of Rest removed; Magical Secrets revised; Superior Inspiration moved to level 18.
- **Existing entries:** 1: Spellcasting, 1: Bardic Inspiration, 2: Jack of All Trades, 2: Song of Rest, 3: Bard College, 3: Expertise, 5: Font of Inspiration, 6: Countercharm, 10: Magical Secrets, 10: Expertise, 14: Magical Secrets, 18: Magical Secrets, 20: Superior Inspiration

### Cleric — 12 legacy progression entries
- **2024 corrections:** Divine Order level 1; subclass moved from level 1 to 3; revised Blessed Strikes and Divine Intervention.
- **Existing entries:** 1: Spellcasting, 1: Divine Domain, 2: Channel Divinity, 5: Destroy Undead, 6: Channel Divinity Improvement, 8: Destroy Undead, 10: Divine Intervention, 11: Destroy Undead, 14: Destroy Undead, 17: Destroy Undead, 18: Channel Divinity Improvement, 20: Divine Intervention Improvement

### Druid — 9 legacy progression entries
- **2024 corrections:** Primal Order level 1; Wild Shape level 2 with revised resource and transformation rules; subclass level 3.
- **Existing entries:** 1: Druidic, 1: Spellcasting, 2: Wild Shape, 2: Druid Circle, 4: Wild Shape Improvement, 8: Wild Shape Improvement, 18: Timeless Body, 18: Beast Spells, 20: Archdruid

### Fighter — 11 legacy progression entries
- **2024 corrections:** Weapon Mastery level 1; Second Wind resource progression revised; Tactical Mind and Tactical Shift.
- **Existing entries:** 1: Fighting Style, 1: Second Wind, 2: Action Surge, 3: Martial Archetype, 5: Extra Attack, 9: Indomitable, 11: Extra Attack, 13: Indomitable, 17: Action Surge Improvement, 17: Indomitable, 20: Extra Attack

### Monk — 18 legacy progression entries
- **2024 corrections:** Ki renamed Focus Points; revised Martial Arts die, Deflect Attacks, and level-20 Body and Mind.
- **Existing entries:** 1: Unarmored Defense, 1: Martial Arts, 2: Ki, 2: Unarmored Movement, 3: Monastic Tradition, 3: Deflect Missiles, 4: Slow Fall, 5: Extra Attack, 5: Stunning Strike, 6: Ki-Empowered Strikes, 7: Evasion, 7: Stillness of Mind, 10: Purity of Body, 13: Tongue of Sun and Moon, 14: Diamond Soul, 18: Timeless Body, 18: Empty Body, 20: Perfect Self

### Paladin — 11 legacy progression entries
- **2024 corrections:** Spellcasting level 1; Divine Smite uses spell rules; Weapon Mastery; revised level-11 Radiant Strikes.
- **Existing entries:** 1: Divine Sense, 1: Lay on Hands, 2: Fighting Style, 2: Spellcasting, 2: Divine Smite, 3: Sacred Oath, 5: Extra Attack, 6: Aura of Protection, 10: Aura of Courage, 11: Improved Divine Smite, 14: Cleansing Touch

### Ranger — 11 legacy progression entries
- **2024 corrections:** Spellcasting and Favored Enemy level 1; Weapon Mastery; revised Foe Slayer and Hunter’s Mark.
- **Existing entries:** 1: Favored Enemy, 1: Natural Explorer, 2: Fighting Style, 2: Spellcasting, 3: Ranger Archetype, 5: Extra Attack, 8: Land's Stride, 10: Hide in Plain Sight, 14: Vanish, 18: Feral Senses, 20: Foe Slayer

### Rogue — 12 legacy progression entries
- **2024 corrections:** Weapon Mastery level 1; Cunning Strike level 5; revised Stroke of Luck level 20.
- **Existing entries:** 1: Expertise, 1: Sneak Attack, 1: Thieves' Cant, 2: Cunning Action, 3: Roguish Archetype, 5: Uncanny Dodge, 7: Evasion, 11: Reliable Talent, 14: Blindsense, 15: Slippery Mind, 18: Elusive, 20: Stroke of Luck

### Sorcerer — 7 legacy progression entries
- **2024 corrections:** Innate Sorcery level 1; subclass level 3; Sorcerous Restoration level 5; Arcane Apotheosis level 20.
- **Existing entries:** 1: Spellcasting, 1: Sorcerous Origin, 2: Font of Magic, 3: Metamagic, 10: Metamagic Improvement, 17: Metamagic Improvement, 20: Sorcerous Restoration

### Warlock — 12 legacy progression entries
- **2024 corrections:** Invocations level 1; subclass level 3; Pact Boon via invocations; Magical Cunning level 2.
- **Existing entries:** 1: Otherworldly Patron, 1: Pact Magic, 2: Eldritch Invocations, 3: Pact Boon, 5: Eldritch Invocations Improvement, 7: Eldritch Invocations Improvement, 9: Eldritch Invocations Improvement, 11: Mystic Arcanum, 13: Mystic Arcanum, 15: Mystic Arcanum, 17: Mystic Arcanum, 18: Eldritch Invocations Improvement

### Wizard — 5 legacy progression entries
- **2024 corrections:** Scholar level 2; subclass level 3; Memorize Spell level 5; Spell Mastery level 18 and Signature Spells level 20.
- **Existing entries:** 1: Spellcasting, 1: Arcane Recovery, 2: Arcane Tradition, 18: Spell Mastery, 20: Signature Spells

## Cross-cutting blockers

- Existing resource maxima and rest rules are 2014-era; audit `resources()` and callers before changing them.
- Existing spells, spell preparation, multiclassing, feats, Weapon Mastery, conditions and combat action economy require edition-specific review.
- Prior stages 61–69 may implement 2014 mechanics; their isolated passing tests do not establish 2024 correctness.
- No full clean CoffeeMud compile or multiplayer acceptance test has been performed.

## Required next steps

1. Introduce explicit 2024 class progression and resource profiles without silently changing persisted character resources.
2. Migrate each class feature and subclass, and connect to gameplay events.
3. Reconcile 2024 spell lists, Weapon Mastery, action economy, feats, and multiclassing.
4. Add edition-specific regression tests and run clean CoffeeMud builds and live acceptance scenarios.
