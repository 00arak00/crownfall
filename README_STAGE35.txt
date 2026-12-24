CROWNFALL 5E — STAGE 35: FIGHTER ACTION SURGE
================================================

This is a cumulative development package based on Stage 34.

NEW PLAYER COMMAND
------------------
  5E ACTIONSURGE

Fighter level 2+ may use Action Surge while already in combat with a target.
The adapter spends one Action Surge use and calls CoffeeMud's native
CombatLibrary.postAttack(...) to send one additional weapon attack immediately.
The additional attack uses the currently wielded weapon (or CoffeeMud's normal
weapon selection behavior if none is supplied).

PROGRESSION
-----------
  Fighter levels 2–16: 1 use per short rest
  Fighter levels 17–20: 2 uses per short rest

The resource is already part of the shared Crownfall resource ledger. Recovery
therefore follows that ledger's short-rest behavior. The existing REST SHORT
command remains SysOp-only in this development build.

IMPORTANT SCOPE LIMITS
---------------------
- This adapter implements Action Surge as one immediate extra weapon attack.
- It does not yet grant arbitrary additional actions such as Dash, Disengage,
  Use an Object, or casting a spell.
- It requires an existing combat target; it is not a general out-of-combat
  action-grant system.
- CoffeeMud's combat scheduling is not identical to tabletop initiative/action
  economy. This is a practical integration adapter, not a full turn scheduler.
- Indomitable is still only represented in the class progression/resource
  catalog; the generic saving-throw pipeline is not yet connected to a 5e reroll.
- No full clean Ant build or live server/multiplayer test has been performed.
- Do not install over the production MUD. Test in a separate copy first.

BUILD / TEST
------------
From the CoffeeMud source/runtime root, run:
  build_and_test.bat

The development verification for this package used targeted Java 8 source/target
compilation against CoffeeMud 5.11.0.1 precompiled dependencies, and all 21
cumulative automated test programs passed. The compiler emitted only the
expected obsolete Java 8 source/target warnings from the newer JDK.

INSTALLATION CAUTION
--------------------
This ZIP is a source/class patch package, not a standalone CoffeeMud server.
Keep a backup. Install only into a disposable copy of CoffeeMud 5.11.0.1 until
a full clean build, server startup, player login, combat, rest, and relog tests
have been completed.
