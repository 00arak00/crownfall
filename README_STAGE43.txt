CROWNfall 5E — STAGE 43: MARTIAL-CLASS EXTRA ATTACK PROGRESSION

The Stage 43 update expands the Extra Attack progression lookup to Barbarian, Fighter, Monk, Paladin, and Ranger under 2014 5e rules.

The class-aware method is Crownfall5eFighterFeatures.attacksPerAction(String classID, int classLevel). The legacy Fighter-only attacksPerAction(int) method remains compatible.

This does NOT yet cause multiple live attacks in CoffeeMud. A safe Attack-action scheduler is still required. Do not mistake the progression lookup for a complete combat integration.

This is a cumulative patch package, not a standalone CoffeeMud installation. Back up your server before applying patches. See CHANGELOG_STAGE43.txt and INSTALL_TEST_COPY.txt.
