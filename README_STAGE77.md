# Crownfall Stage 77 — 2024 spell-slot foundation

Adds `Crownfall5eSpellSlots2024` and a standalone Java test with 21 assertions.

- Paladin and Ranger gain two first-level spell slots at class level 1 (2024 rule).
- Full caster and half caster single-class spell slot tables for levels 1–20.
- Warlock Pact Magic count and slot level remain separate.
- Reject invalid class levels and unavailable or exhausted spell slots.
- No subclass spellcasting, multiclass spell slots, ritual casting, spell preparation, or spell effects implemented in this stage.

**Important:** Existing `Crownfall5eSpellSlots` and `Crownfall5ePreparedSpells` are legacy 2014-era live code. This new rules module is NOT wired into gameplay, and does not certify the server as 2024 compliant. The live spellcasting and prepared spell systems must be migrated and integration tested.

Standalone test (JDK):

`javac -d out CoffeeMud/com/planet_ink/coffee_mud/Libraries/Crownfall5eSpellSlots2024.java CoffeeMud/com/planet_ink/coffee_mud/Libraries/Crownfall5eSpellSlots2024Test.java`

`java -cp out com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellSlots2024Test`

No full CoffeeMud build or in-game test has been performed for Stage 77.
