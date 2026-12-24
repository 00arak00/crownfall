CROWNFALL 5E - STAGE 8: PLAYER COMMANDS / CHARACTER SHEET / XP AWARDS
Target source: CoffeeMud 5.11.0.1

WHAT THIS STAGE ADDS
- A player-facing `5E` command, loaded as a CoffeeMud command plugin.
- `5E HELP`: displays supported commands and the twelve core class names.
- `5E CLASS <class>`: lets a player select one of the twelve core 5e classes once.
- `5E SHEET` (or simply `5E`): displays the saved 5e class, derived level, XP,
  proficiency bonus, class hit die, ability scores/modifiers, and a fixed-average
  5e maximum-HP estimate based on the character's current Constitution score.
- `5E XP`: displays saved 5e XP, level, and next-level threshold.
- `5E AWARD <amount>`: SysOp-only test/admin XP award to the issuing character.
- Class and XP metadata continue to use the namespaced CoffeeMud tattoo persistence
  introduced in Stage 7.

COMMAND REGISTRATION
CoffeeMud 5.11.0.1 reads command plugin directories from the COMMANDS setting.
The stock setting is normally:
  COMMANDS=%DEFAULT%
For a test copy, change it to:
  COMMANDS=%DEFAULT%;Crownfall5e
The command class is placed under:
  com/planet_ink/coffee_mud/Commands/Crownfall5e/Crownfall5e.class
The semicolon-separated extra path is resolved relative to Commands/ by CMClass.
Do not edit the live server first. Make this change only in a separate test copy.

BUILD
1. Unzip/copy this package's com/ directory into the CoffeeMud 5.11.0.1 source root.
2. Run build_patch.bat from that source root.
3. Run test_patch.bat from that source root.
The build uses javac -sourcepath "" so it compiles against the supplied CoffeeMud
compiled classes rather than recursively discovering unrelated source files.

VALIDATION PERFORMED FOR THIS PACKAGE
- Targeted compilation of Crownfall5eCombat, Crownfall5eCharacterData,
  Crownfall5e command, and patched MUDFight against the supplied 5.11.0.1 classes.
- Character metadata and XP-boundary test passed.
- Combat/rules test passed (proficiency, armor, weapon dice, finesse, criticals,
  saves, skills, expertise, class saves, XP thresholds, hit dice, HP progression).
- No full Ant build or live-server command-load / logout-relogin test was performed.

IMPORTANT LIMITATIONS
- This is a command and data foundation, not a finished character creation system.
- `5E CLASS` stores a separate Crownfall 5e class; it does not replace CoffeeMud's
  native character class, level, or XP.
- `5E AWARD` changes only Crownfall 5e XP and currently awards XP to the SysOp
  issuing the command. It is a test/admin utility, not a quest reward integration.
- Level thresholds are detected and displayed, but level-up HP is not applied to
  native current/max HP. ASIs, feats, class/subclass features, spells, proficiency
  choices, and multiclassing are not implemented by this stage.
- The HP shown on the sheet is an estimate based on CoffeeMud current ability scores;
  it is not the character's actual current or maximum HP.
- Tattoo save/restore and command loading still require a live test-server round trip.
- Do not install this as a completed conversion or over the only copy of the server.
