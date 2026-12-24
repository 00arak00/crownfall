CROWNFALL 5E - STAGE 32: FIGHTING STYLES

WHAT CHANGED
- Added persistent Fighting Style selections for Fighters (level 1), Paladins (level 2), and Rangers (level 2).
- Implemented Archery: +2 to attack rolls with ranged weapons.
- Implemented Defense: +1 AC while wearing armor.
- Implemented Dueling: +2 weapon damage with supported one-handed melee weapons when no other weapon is held.
- Fighter Champion receives its second Fighting Style selection at level 10 (Additional Fighting Style).
- Styles are stored on the character using namespaced CoffeeMud tattoos.
- Duplicate style selections are rejected; unsupported styles are rejected.

COMMANDS
  5E STYLE
  5E STYLE ARCHERY
  5E STYLE DEFENSE
  5E STYLE DUELING
  5E STYLE EXTRA ARCHERY   (Champion Fighter level 10+ only)

IMPLEMENTATION NOTES / LIMITATIONS
- This stage implements three commonly selected 2014 styles, not every official fighting style.
- Dueling uses a conservative allow-list of known one-handed weapon IDs; unknown weapons do not receive its bonus.
- Off-hand weapon detection uses CoffeeMud's held-item slot. This should be verified in live gameplay with dual-wield configurations.
- Archery applies only to CoffeeMud weapons classified as ranged; thrown weapons do not receive the bonus.
- Defense applies when an Armor item is worn in the torso slot.
- Fighting Style selection is permanent; respec is not implemented.
- Champion's Additional Fighting Style is available only when Champion was selected and the Fighter reaches level 10.

TESTING
- Targeted Java 8 source/target compilation succeeded against the compiled CoffeeMud 5.11.0.1 distribution classes.
- New Fighting Style rules test passed.
- All 17 pre-existing cumulative automated test suites passed (18 total including the new test).
- Full clean Ant build, live server startup, in-game command execution, actual attack/AC/damage behavior, dual-wield edge cases, relog persistence, and multiplayer tests remain outstanding.
- Production server was not modified.

INSTALLATION
- Cumulative patch based on Stage 31. Back up the matching CoffeeMud 5.11.0.1 test installation.
- Merge the supplied CoffeeMud/com tree into the CoffeeMud source root.
- Run build_and_test.bat from the CoffeeMud source root on Windows, or TESTING_LINUX.sh on Linux/macOS.
- Test on a separate server copy before considering production deployment.
