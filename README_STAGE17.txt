Crownfall 5e CoffeeMud Integration — Stage 17
Monk Step of the Wind (movement adapter)

This cumulative package includes Stages 1–16 plus this increment.

NEW IN STAGE 17
- Adds `5E KI STEP <direction>` for Monk characters of level 2+.
- Spends 1 Ki and delegates movement to CoffeeMud's native RUN command.
- Shares the Monk bonus-action pending-effect guard with Flurry of Blows and Patient Defense.
- Adds a level/class eligibility test for the Monk level 2 unlock.

IMPORTANT LIMITATIONS
- CoffeeMud does not currently expose a D&D bonus-action scheduler in this integration. This is not a literal 5e bonus-action implementation.
- The adapter delegates to native RUN. It does not double movement speed, provide a true Dash distance budget, or suppress opportunity attacks as Disengage would.
- Ki is spent before native RUN executes. If the native command rejects a direction or movement, the Ki may still be consumed; test in a disposable server before using it in a live world.
- This increment does not implement Slow Fall or close the Evasion saving-throw damage integration gap.

VALIDATION
- Targeted Java 8 source/target compile against CoffeeMud 5.11.0.1 precompiled classes succeeded.
- Eight automated test mains passed, including the new Monk level-eligibility assertions.
- A full clean Ant build, live server startup, in-game movement test, multiplayer test, and relog persistence test have NOT been completed.

INSTALLATION
Do not install directly over a production server. Review INSTALL_TEST_COPY.txt and use a disposable copy of the CoffeeMud source/runtime. Compile the changed source files with the included build script or the instructions in the README files. Preserve a backup.

This is incremental development work, not a completed D&D 5e conversion. Several class features, spells, saving throw damage, action economy, conditions, and encounter systems remain incomplete.
