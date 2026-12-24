Crownfall 5e — Stage 37: Barbarian Reckless Attack

Adds `5E RECKLESS` and `5E RECKLESS OFF` for Barbarian level 2+. Readiness
applies advantage to the next Strength-based melee attack. That attack exposes
the Barbarian, granting advantage to the next attack made against them. The
combat resolver cancels simultaneous advantage and disadvantage, including
Patient Defense.

Timing is deliberately approximate: without a shared D&D turn scheduler, the
exposure ends on the first incoming attack rather than at the start of the
Barbarian's next turn. This does not implement the full 5e duration.

Verification: targeted compilation passed against existing CoffeeMud 5.11.0.1
precompiled dependencies. All 23 cumulative test programs passed. No full clean
Ant build or live server/multiplayer test is claimed.
