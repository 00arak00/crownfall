# Stage 78 — 2024 Weapon Mastery turn gate

Adds `Crownfall5eMasteryTurn2024` and 16 regression assertions. This turn-scoped rules adapter enforces mastery entitlement, once-per-turn Cleave and Nick gates, and per-target Slow gating. Nick is available after a miss when the Light extra attack is earned. `beginTurn()` resets tracking.

This is NOT a live MUDFight integration. The caller must enforce weapon identity, reach, Cleave target positioning, Nick Light weapon prerequisites, attack action timing, conditions, saves, and world mutations. No combat hooks were modified. Do not advertise mastery as playable yet.

Run isolated verification from the CoffeeMud directory:
`javac -d build78 com/planet_ink/coffee_mud/Libraries/Crownfall5eWeaponMastery2024.java com/planet_ink/coffee_mud/Libraries/Crownfall5eMasteryTurn2024.java com/planet_ink/coffee_mud/Libraries/Crownfall5eMasteryTurn2024Test.java`
`java -cp build78 com.planet_ink.coffee_mud.Libraries.Crownfall5eMasteryTurn2024Test`

A clean full CoffeeMud build and gameplay testing are still required.
