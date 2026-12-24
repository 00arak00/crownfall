# Crownfall 5e — Stage 93: 2024 Barbarian Brutal Strike

Cumulative Java source overlay based on Stage 92, for CoffeeMud 5.11.0.1.
Read INSTALL_TEST_COPY.txt first. This is not a standalone server. Stop and
back up a separate test copy before applying the overlay. Keep the database backup:
this build fixes character metadata reads, so previously hidden progression may
become visible. Do not reselect a class or reset XP to work around missing data.

## Commands

- `5E RECKLESS` commits to Reckless Attack for the first attack of a combat
  window. Strength attacks get advantage, as do attacks against you during
  the window. `5E RECKLESS OFF` cancels a pending choice, not existing exposure.
- `5E BRUTAL HAMSTRING` (Barbarian 9+) also readies Reckless Attack. On one
  eligible Strength weapon roll, give up all advantage for an extra 1d10
  weapon damage on a hit. A miss spends the attempt; a disadvantaged roll
  does not. Nick, Cleave and forced hits cannot spend the selection.
- `5E BRUTAL FORCEFUL` pushes up to three 5-foot range steps. Optionally add
  a pursuit distance in steps, e.g. `5E BRUTAL FORCEFUL:2` for up to 10 feet.
  The default is no pursuit. An isolated reciprocal combat pair is required.
- `5E BRUTAL STAGGERING` (13+) imposes disadvantage on the target's next
  supported save. This is consumed on a 5E SAVE or a Topple save. Advantage
  and disadvantage cancel. The pending save survives the window boundary.
- `5E BRUTAL SUNDERING` (13+) grants +5 on the next attack roll by a different
  creature against that target within the window. The source cannot use the
  bonus. Reapplication replaces rather than stacks. The bonus is evaluated
  before miss recovery and does not override a natural 1.
- `5E BRUTAL HAMSTRING SUNDERING` (17+) selects two distinct effects and adds
  2d10 instead of 1d10. Critical hits double only the extra dice, not the
  effects. `5E BRUTAL OFF` clears pending readiness.

A selection can be made before combat or during an already reckless window
before the strike is spent. A queued selection waits for the first attack;
a choice unused during that window does not automatically repeat. The damage
uses the weapon's normal damage type and resistance pipeline. The old 2014
Brutal Critical helper and its historical test remain for compatibility only.
Neither the live weapon damage path nor 5E FEATURES awards that old bonus.

## Character data fix

CoffeeMud DefaultTattoo stores uppercase names. The class, XP, level-up HP and
pending ASI prefix checks now accept that casing, and writes use uppercase.
Existing data is read in place; there is no database migration. Confirm that
characters retain the correct class, XP and level on login and after reconnecting.

## Smoke checks in a test world

1. Check `5E XP` and `5E FEATURES` before and after a login cycle. Verify
   level 8 rejects Brutal Strike. At level 9 verify only Forceful and Hamstring
   work. Confirm the level 13 and 17 unlocks, and rejection of duplicate blows.
2. In an isolated duel with room range >= 3, use a Strength weapon and
   `5E BRUTAL FORCEFUL:2`. On a hit at range 0, both actors should end at
   range 1 if pursuit is allowed. A blocked pursuit should leave the push
   intact. Verify missed attacks do not move either actor.
3. Verify Hamstring grants three movement steps at assumed speed 30, with
   repeated applications not stacking. With Slow too, only one step remains.
   Test a room veto and check that the effect expires rather than halving
   the target's attack rate.
4. With a second attacker, verify Sundering is not spent by the Barbarian,
   grants +5 once to the other actor and expires at the window boundary.
   Verify Staggering is consumed by a valid 5E SAVE, not by invalid syntax.
5. Test normal Reckless Attack against a non-Elusive opponent, check that
   both outgoing Strength and incoming attack rolls gain advantage, and
   verify a later swing after Brutal Strike does not receive extra dice.

## Limits and verification

The current engine uses shared six-second windows, not individually scheduled
turns. A window may end immediately after a hit. Forced movement stays in
the room, is capped by its range, and excludes mounted or ambiguous combat.
Pursuit is capped at half the assumed speed (30 feet before Slow/Hamstring)
and does not trigger native advance/retreat messages. There is no general
movement ledger or room traversal. Hamstring limits native in-room combat
movement. There is no separate opportunity-attack dispatcher in this version:
Staggering tracks the restriction but does not intercept arbitrary attacks.
Native percentile saves are not converted into d20 saves. Weapon eligibility
uses the existing Strength/Dexterity mapping and native weapon tools.

Compiled 139 overlay sources against the complete CoffeeMud 5.11.0.1 archive
with Java 21 targeting Java 8 bytecode. All 72 test programs passed, including
54 Stage 93 rule checks and 12 controlled combat adapter checks. The adapter
uses real engine interfaces, DefaultTattoo and scripted dice, not a running
server. Live multiplayer combat, room events, persistence and the Windows
batch script still require testing. Other legacy class/subclass systems remain
incomplete; this is not a complete 2024 conversion.

Rules reference: https://www.dndbeyond.com/sources/dnd/br-2024/character-classes
(Barbarian, levels 2, 9, 13 and 17).
