# Stage 76 — 2024 Weapon Mastery foundation

Adds `Crownfall5eWeaponMastery2024.java` and 20-check isolated test. Defines 2024 weapon-to-mastery lookup, hit/miss effect flags for Cleave, Graze, Nick, Push, Sap, Slow, Topple and Vex, and Fighter Tactical Master substitution eligibility.

**Not live-integrated:** The module does not grant mastery choices, check proficiency, track once-per-turn usage, apply conditions, resolve Topple saving throws, choose Cleave secondary targets, enforce Nick action economy, or hook CoffeeMud's combat events. `resolve` returns candidate effects, not completed attacks. Caller must enforce prerequisites and conditions. The firearm mappings are optional campaign entries and may require sourcebook/campaign review.

**Verification:** `javac` compiled both new Java files independently and `Crownfall5eWeaponMastery2024Test` passed 20 checks. Full CoffeeMud build and multiplayer testing not performed.

Compile and test from project root:
`javac -d out CoffeeMud/com/planet_ink/coffee_mud/Libraries/Crownfall5eWeaponMastery2024.java CoffeeMud/com/planet_ink/coffee_mud/Libraries/Crownfall5eWeaponMastery2024Test.java`
`java -cp out com.planet_ink.coffee_mud.Libraries.Crownfall5eWeaponMastery2024Test`
