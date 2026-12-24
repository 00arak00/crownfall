CROWNFALL 5E - STAGE 45: SAVING-THROW FOUNDATION

New player command:
  5E SAVE <STR|DEX|CON|INT|WIS|CHA> <DC> [ADV|DIS]

The command rolls a 5e d20 saving throw using the character's saved Crownfall
class and level, the corresponding CoffeeMud ability score, and the 2014 PHB
class saving-throw proficiency list. Advantage/disadvantage use the shared d20
roller; natural 1 and natural 20 are not automatic failure/success for saves.

The combat library now exposes classSavingThrowBonus and
savingThrowTotalMeetsDC as reusable 5e save primitives.

IMPORTANT LIMITATIONS:
- This stage does not replace CoffeeMud's existing checkSavingThrows or
  checkDamageSaves pipeline. Those are legacy resistance/chance mechanics,
  not a one-to-one D&D saving throw event with a DC and damage payload.
- Aura of Protection, Evasion, Indomitable, and spell save DC integration are
  therefore not yet wired into native incoming ability effects.
- The command is a real player-facing 5e save roller, useful for DM calls and
  a foundation for later effect-specific save integration.
- No automatic natural 1/20 rules are applied to saving throws.

Build/test:
  Run build_and_test.bat on Windows or TESTING_LINUX.sh on Linux from the
  CoffeeMud directory. The scripts compile changed sources and run 28 test
  programs. Full clean Ant build and live server/multiplayer tests are not
  claimed by this package.
