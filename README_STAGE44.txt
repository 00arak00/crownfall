CROWNfall 5E — CURRENT CUMULATIVE PACKAGE: STAGE 44

Stage 44 connects the 2014 Extra Attack progression to CoffeeMud's postAttack combat entry point for player characters with saved Crownfall 5e class data. A native postAttack request is treated as one 5e Attack action; the adapter emits the additional weapon attacks immediately, with an identity-based recursion guard. Fighters receive the level 5/11/20 progression; Barbarians, Monks, Paladins, and Rangers receive Extra Attack at level 5.

Action Surge enters through the same postAttack entry point, so its additional action receives the character's full Extra Attack sequence. NPCs without playerStats and characters without a saved 5e class are not affected.

IMPORTANT TIMING LIMITATION: CoffeeMud's combat engine does not expose a distinct D&D turn/action object. This integration treats each top-level postAttack request as one Attack action. It is a practical live adapter, but it does not add movement/action/bonus-action economy, selectable targets between attacks, two-weapon bonus attacks, or the 5e turn scheduler. Full live server and multiplayer validation are still required.

This is a cumulative patch package, not a standalone CoffeeMud installation. Back up your server before applying patches. See CHANGELOG_STAGE44.txt and INSTALL_TEST_COPY.txt.

Previous cumulative stages 1–43 are included.
