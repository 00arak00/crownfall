Crownfall 5e — Stage 69: Live attack-resolution correctness gate

Fixed a critical existing live-combat bug in Crownfall5eCombat.rollToHit: attacks whose base total missed AC were returned as hits when Bardic Inspiration was not needed (the old conditional was inverted). Misses now attempt Bardic Inspiration and Battle Master Precision Attack, then resolve against AC; hits do not consume recovery resources. Natural 1, critical threshold, and Stroke of Luck behavior remain unchanged.

Added a pure deterministic resolution helper and 10 regression assertions.

This is a narrow combat correctness stage, NOT Ranger Foe Slayer integration. The Ranger favored-enemy designation and turn-use state are not yet connected to live targeting; that remains pending.

Test scope: helper compiled and executed in isolation. Full CoffeeMud integration compile and live game verification are still required.
