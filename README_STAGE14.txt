CROWNFALL 5E - STAGE 14: MONK KI ACTIONS
Target rules: 2014 D&D 5e core rules
Target engine: CoffeeMud 5.11.0.1

WHAT THIS STAGE ADDS

1) Monk Martial Arts die progression helper:
   - Monk levels 1-4: d4
   - Monk levels 5-10: d6
   - Monk levels 11-16: d8
   - Monk levels 17-20: d10

2) Player commands (Monk level 2+):
   - 5E KI FLURRY
     Spends 1 persistent Ki point and marks a pending Flurry effect.
     On the next successful melee weapon hit, the combat damage hook adds
     one Martial Arts die. A critical hit doubles that added die.
   - 5E KI PATIENT
     Spends 1 persistent Ki point and marks Patient Defense.
     The next incoming attack roll against the Monk rolls two d20s and uses
     the lower result (disadvantage).
   - Only one of these bonus-action effects may be pending at a time.
   - Pending effects are cleared by the existing SysOp-only LONG REST test
     command. Short rest does not clear them.

3) Existing cumulative Stage 1-13 source and class data are included.

IMPORTANT RULES ADAPTER LIMITATIONS

- Flurry of Blows in tabletop 5e is two separate unarmed strikes as a bonus
  action. CoffeeMud's current weapon-result hook does not create a second
  attack event. This stage approximates the extra strike as one Martial Arts
  die added to the next successful melee weapon hit. It is not rules-exact,
  and currently does not enforce that the Monk's attack is unarmed.
- Patient Defense normally grants Dodge until the start of the Monk's next
  turn. CoffeeMud does not yet have the D&D action/turn scheduler in this
  adapter. This stage applies disadvantage to the next incoming attack only.
- Step of the Wind is NOT implemented in this stage. Its Dash/Disengage and
  doubled movement behavior need a movement/action-economy integration.
- The 5E KI commands spend the persistent Ki resource, but bonus-action
  economy is only partially approximated. This stage prevents two pending
  Monk bonus-action effects at once; it does not yet track all actions per
  D&D turn.
- No live player combat, server startup, death/relog, or long-running session
  test has been performed. Automated tests cover the Monk die and Ki pool
  progressions; they do not simulate a live fight.
- This is a targeted Java compile against the supplied CoffeeMud 5.11.0.1
  compiled classes. It is NOT a full clean Ant build.
- Do not install on the production server. Test on a separate CoffeeMud copy.

BUILD / TEST

Windows:
  Extract this package. Copy the included CoffeeMud/com directory over the
  matching com directory in a SEPARATE CoffeeMud 5.11.0.1 test copy. Copy
  build_and_test.bat to that CoffeeMud root and run it there.

Linux/macOS:
  Copy the included CoffeeMud/com directory over the matching com directory
  in a separate CoffeeMud test copy. Copy TESTING_LINUX.sh to that root,
  make executable, and run it from the CoffeeMud root.

COMMANDS
  5E KI FLURRY
  5E KI PATIENT
  5E RESOURCES
  5E FEATURES
  5E REST SHORT|LONG   (SysOp-only test command)

NEXT DEVELOPMENT PRIORITIES
- Step of the Wind movement integration
- Correct separate unarmed bonus-attack event for Flurry of Blows
- Turn/action economy and effect expiration
- Rogue Cunning Action / Uncanny Dodge
- Live combat and persistence testing before production use
