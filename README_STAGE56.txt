CROWNFALL 5E — STAGE 56: BARD SUPERIOR INSPIRATION

2014 5e feature: Bard level 20 Superior Inspiration.

When a level-20 Bard begins an encounter with zero Bardic Inspiration uses,
one use is restored. The existing persistent Bardic Inspiration resource pool
is used; the recovery cannot exceed its maximum. If the Bard has one or more
uses at encounter start, no use is restored.

Player status command:
  5E SUPERIOR

CoffeeMud timing adapter:
CoffeeMud does not expose a distinct D&D initiative-roll callback in the
current integration. The first top-level weapon attack in an encounter is
used as the encounter-start boundary. Both attacker and target are checked,
so the feature can trigger if the Bard is attacked first. An encounter marker
is set even if the Bard has remaining uses, preventing the feature from
triggering later in the same encounter after those uses are spent. The marker
is cleared when CoffeeMud reports combat has ended (combat tick / group peace).
Non-weapon-only encounter starts are not detected yet; this is not exact
initiative timing.

Validation:
- 11 focused Superior Inspiration assertions passed.
- All 39 cumulative test programs passed.
- Full cumulative Linux script compiled the changed Java sources and ran all
tests against a separate full CoffeeMud source/class tree.
- Linux shell syntax check passed.
- Full clean Ant build and live server/multiplayer testing remain outstanding.

This is a cumulative CoffeeMud patch package, not a standalone server. Back up
your server before applying patches. See CHANGELOG_STAGE56.txt.
