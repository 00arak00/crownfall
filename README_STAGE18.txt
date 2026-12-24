CROWNFALL 5E - STAGE 18: PALADIN LAY ON HANDS TARGET HEALING

WHAT CHANGED
- Lay on Hands now supports healing another creature in the same room.
- Syntax: 5E LAYONHANDS <HP> (self) or 5E LAYONHANDS <target name> <HP> (other creature).
- The Paladin spends their own Lay on Hands pool; healing remains point-for-point.
- The requested amount cannot exceed the target's missing HP, and a full-health target is rejected.
- The target receives a message when healed.
- The original self-healing syntax remains supported.

LIMITS
- Same-room presence is used as the touch-range approximation; CoffeeMud has no 5e five-foot grid here.
- This is not a full 5e action/reaction economy integration.
- The Stage 18 package does not modify the user's running server. Install only after backing up and following the install notes.

BUILD / TEST
- Targeted Java 8 source/target compile against CoffeeMud 5.11.0.1 precompiled classes succeeded.
- Six focused Lay on Hands rule tests passed.
- Full clean Ant build, live server startup, live player healing, combat, multiplayer, and relog persistence tests have not been performed.
