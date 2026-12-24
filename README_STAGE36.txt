CROWNfall 5e — STAGE 36: BATTLE MASTER PRECISION ATTACK
======================================================

Cumulative development package based on Stage 35.

NEW PLAYER COMMANDS
-------------------
  5E MANEUVER PRECISION
  5E MANEUVER OFF

Battle Master Fighters of level 3 or higher can ready Precision Attack.
The next attack roll that would otherwise miss automatically adds one
Superiority Die. If the attack already hits, the maneuver remains readied and
no die is spent. A natural 1 remains an automatic miss under the 5e attack
rule and does not consume the maneuver.

SUPERIORITY DICE
----------------
  Fighter levels 3–6:  4d8
  Fighter levels 7–9:  5d8
  Fighter levels 10–14: 5d10
  Fighter levels 15–17: 6d10
  Fighter levels 18–20: 6d12

The current dice count and ready state are stored on the MOB as tattoos.
Short and long rest recovery is wired to the existing 5E REST test command.
That command remains SysOp-only in this development build.

INTEGRATION
-----------
MUDFight's 5e attack-roll resolver now checks for a readied Precision Attack
when the attack total (after any Bardic Inspiration bonus) would miss. It rolls
the appropriate superiority die, adds it to the attack total, consumes one die,
and clears the ready state. The die is not consumed if the attack already hits.

LIMITATIONS
-----------
- Precision Attack is the only Battle Master maneuver implemented in this stage.
- The player readies it before the attack; tabletop timing is approximated.
- Other maneuvers (Trip, Riposte, Menacing, Disarming, etc.) are not implemented.
- This is not a complete Battle Master subclass.
- The SysOp-only rest test command is not a player-facing timed rest system.
- No full clean Ant build, live server startup, or multiplayer combat test has
  been completed. Targeted compilation and automated test programs passed.

BUILD / TEST
------------
Run build_and_test.bat from the CoffeeMud root on Windows, or TESTING_LINUX.sh
from the CoffeeMud root on Linux. The scripts compile against the installed
CoffeeMud classes and libraries. Stage 36 targeted compilation used the
CoffeeMud 5.11.0.1 precompiled classes; it passed with only Java 8 source/target
obsolescence warnings. All 22 cumulative automated test programs passed.

INSTALLATION CAUTION
--------------------
This is a source/class patch package, not a standalone CoffeeMud server.
Install only into a disposable CoffeeMud 5.11.0.1 test copy after backing it up.
Do not overwrite the production server before a full clean build and live test.
