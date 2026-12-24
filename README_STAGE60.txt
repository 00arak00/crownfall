CROWNFALL 5E — STAGE 60: SORCERER SORCEROUS RESTORATION

2014 5e feature: Sorcerer level 20 Sorcerous Restoration.

Implementation:
- Sorcerers at Crownfall 5e level 20 regain up to 4 expended Sorcery Points
  whenever the short-rest adapter is processed.
- Recovery is capped by the character's current Sorcery Points maximum and
  restores only the missing amount. A full pool receives nothing.
- Recovery uses the existing persistent resource ledger, so the updated value
  is stored in the MOB tattoo resource record.
- Added `5E SORCEROUS` to report eligibility and the current Sorcery Points pool.
- Integrated the recovery into `5E REST SHORT`; the existing test command is
  SysOp-only and does not advance in-game time or restore HP.
- Long rests continue to restore the Sorcery Points pool fully through the
  ordinary long-rest resource recovery path.

Limitations:
- This feature is reached through the existing SysOp-only rest test command,
  not a timed in-world rest system. It therefore does not yet fire from a
  natural short-rest event in the live world.
- Sorcerous Restoration is not invoked by long rests; those already restore
  the full resource pool under the existing class resource rules.
- Full clean Ant build and live multiplayer testing remain outstanding.

Testing:
- Thirteen focused assertions cover class/level gating, four-point recovery,
  partial recovery, full-pool behavior, and invalid resource bounds.
- All 42 cumulative test programs are included in the test script.
- Changed Java sources compile against CoffeeMud 5.11.0.1 base classes.
- Full cumulative Linux compile/test script passed; ZIP integrity and shell
  script syntax are checked.

This is a cumulative CoffeeMud patch package, not a standalone server. Back up
production files before applying. See CHANGELOG_STAGE60.txt.
