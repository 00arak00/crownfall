CROWNFALL 5E — STAGE 59: ROGUE ELUSIVE

2014 5e feature: Rogue level 18 Elusive.

Implementation:
- Added Elusive eligibility for Rogues at level 18+.
- Integrated the feature into the live 5e attack-roll resolver.
- Attack-roll advantage is suppressed against an eligible Rogue while the
  CoffeeMud status library reports that Rogue as alive, awake, and mobile.
- Existing disadvantage sources (Patient Defense and Reckless Attack exposure)
  remain active. Elusive removes advantage; it does not cancel disadvantage.
- Incapacitated/dead/destroyed targets do not receive the protection.
- Existing Reliable Talent and Slippery Mind behavior is unchanged.

Limitations:
- CoffeeMud does not provide a single canonical D&D incapacitated condition.
  This adapter uses isAliveAwakeMobile as the operational status proxy. This
  covers the native awake/alive/mobile checks but should be verified against
  each installed stun, paralysis, and incapacitation effect in live play.
- Only advantage sources currently represented in the Crownfall 5e attack
  resolver can be suppressed. Native CoffeeMud attack modifiers outside this
  resolver are not changed.
- Full clean Ant build and live multiplayer testing remain outstanding.

Testing:
- Twelve new deterministic assertions cover level gating, class gating,
  advantage cancellation, and incapacitation behavior.
- All 41 cumulative test programs are included in the test script.
- Changed Java sources are compiled against the CoffeeMud 5.11.0.1 base classes.
- ZIP integrity and Linux shell syntax are checked.

This is a cumulative CoffeeMud patch package, not a standalone server. Back up
production files before applying. See CHANGELOG_STAGE59.txt.
