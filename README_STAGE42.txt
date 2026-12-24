CROWNFALL 5E — STAGE 42: FIGHTER EXTRA ATTACK PROGRESSION

This is a cumulative patch package based on Stage 41.

NEW IN STAGE 42
- Added Crownfall5eFighterFeatures.attacksPerAction(level), implementing the 2014 5e Fighter Attack-action progression:
  - levels 1–4: 1 attack
  - levels 5–10: 2 attacks
  - levels 11–19: 3 attacks
  - level 20: 4 attacks
- Added eight boundary/progression assertions to the Fighter feature test.

IMPORTANT LIMITATION
This is a rules calculation foundation, NOT a live Extra Attack combat integration. CoffeeMud's current attack flow does not yet provide a safe per-player-action boundary in this patch, and automatically repeating postAttack risks granting extra attacks to NPC/autonomous attacks or recursively granting more attacks. The helper is deliberately not wired into postAttack until a reliable action scheduler is implemented.

VERIFICATION
- Targeted Java compilation and the cumulative test suite should be run using the supplied build scripts.
- This package is not a standalone CoffeeMud server.
- No claim is made of a full clean Ant build or live-server testing.

ACTUAL RUN RESULTS (this build)
- Targeted Java 8-compatible compilation succeeded under the available JDK (only source/target obsolescence warnings).
- All 26 cumulative test programs executed successfully.
- Linux test script passed shell syntax validation.
