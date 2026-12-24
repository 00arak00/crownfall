CROWNFALL 5E — STAGE 53: MONK PERFECT SELF

2014 5e feature: Perfect Self, Monk level 20.

When an encounter begins and the Monk has zero Ki, Perfect Self restores 4 Ki.
It does nothing when the Monk has any Ki remaining. It is limited to once per
encounter, and the marker is cleared by combat-tick cleanup or group peace handling
after CoffeeMud reports the character is no longer in combat.

Integration detail / limitation: CoffeeMud does not expose a separate initiative-roll
callback in this combat adapter. The first top-level weapon attack of an encounter
is therefore used as the encounter-start boundary. Both attacker and target are
checked, so a level-20 Monk can receive the recovery even when an NPC attacks first.
This means the recovery is not guaranteed at the exact initiative-roll moment, and
encounters initiated only by non-weapon effects are not yet covered. This is an
explicit timing approximation, not a claim of exact 5e initiative integration.

Resource restoration is persistent, capped at the Monk's Ki maximum, and tested
independently. No new player command is required; the feature triggers automatically
through the combat adapter.

Validation: changed Java sources compiled against the CoffeeMud base class tree.
All 36 cumulative test programs passed, including nine new Perfect Self assertions
and expanded resource-ledger restoration tests. ZIP integrity is verified. A full
clean Ant build and live multiplayer/initiative testing remain outstanding.
See CHANGELOG_STAGE53.txt.
