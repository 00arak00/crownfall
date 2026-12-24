CROWNFALL 5E — STAGE 33: ALL TWELVE CORE CLASSES IN ONE PASS

This cumulative development package is based on Stage 32 and adds a unified
2014 Player's Handbook subclass catalog for all twelve core classes.

Covered classes and selectable archetypes:
- Barbarian: Berserker, Totem Warrior
- Bard: Lore, Valor
- Cleric: Knowledge, Life, Light, Nature, Tempest, Trickery, War
- Druid: Land, Moon
- Fighter: Champion, Battle Master, Eldritch Knight
- Monk: Open Hand, Shadow, Four Elements
- Paladin: Devotion, Ancients, Vengeance
- Ranger: Hunter, Beast Master
- Rogue: Thief, Assassin, Arcane Trickster
- Sorcerer: Draconic Bloodline, Wild Magic
- Warlock: Archfey, Fiend, Great Old One
- Wizard: Abjuration, Conjuration, Divination, Enchantment, Evocation,
  Illusion, Necromancy, Transmutation

Subclass selection levels:
- Level 1: Cleric, Sorcerer, Warlock
- Level 2: Druid, Wizard
- Level 3: Barbarian, Bard, Fighter, Monk, Paladin, Ranger, Rogue

Player commands:
  5E SUBCLASS
  5E SUBCLASS LIST
  5E SUBCLASS CHAMPION
  5E SUBCLASS BATTLE_MASTER
  5E SUBCLASS DRACONIC_BLOODLINE

The command accepts spaces, underscores, or hyphens in subclass names. A subclass
can be selected once and is persisted on the character with a tattoo. Champion's
existing Improved/Superior Critical adapter remains active.

IMPORTANT SCOPE:
This stage makes subclass choices and progression milestones available for all
twelve classes. It does NOT implement all subclass powers. Apart from the already
integrated Fighter Champion critical threshold, subclass powers remain catalogued
or descriptive only. Likewise, the base-class feature progression is available
through 5E FEATURES, but many class features still lack live combat/action adapters.
This is a broad class-system foundation, not a complete 5e conversion.

Validation performed in the development workspace:
- Targeted Java 8 source/target compilation of Crownfall5eSubclasses.java and
  Crownfall5e.java against CoffeeMud 5.11.0.1 precompiled dependencies: PASS.
- All test sources compiled: PASS.
- 19 cumulative automated test suites: PASS.
- All twelve classes checked at every level 1–20 for non-empty, monotonic feature
  progression and subclass catalog availability: PASS.
- Subclass selection levels, canonical names, tattoo persistence, one-choice
  restriction, and Champion critical thresholds: PASS.

NOT VERIFIED:
- Full clean Ant build.
- Live CoffeeMud startup with this package installed.
- Player-to-player combat, saves, spells, or logout/relogin in a running server.
- All subclass powers or every base-class feature in live gameplay.

Build scripts are provided for use from the CoffeeMud source root. Keep a backup
and test in a separate copy of the server before replacing any production files.
