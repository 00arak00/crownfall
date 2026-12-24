# Stage 79 — 2024 ability resource gates

Introduces a reusable ability-to-resource gate with explicit class/level checks, spend-before-effect semantics, and rest delegation. Includes a CoffeeMud MOB adapter to the Stage 75 tattoo-backed ledger. The gate is opt-in; no combat command has been rewired. Metamagic costs vary by option, so callers must pass the actual cost; no blanket 1-point cost is implied. Unmodeled short-rest recovery remains fail-closed.

Isolated test: from CoffeeMud directory, run `javac -d build79 com/planet_ink/coffee_mud/Libraries/Crownfall5eResources2024.java com/planet_ink/coffee_mud/Libraries/Crownfall5eAbilityResources2024.java com/planet_ink/coffee_mud/Libraries/Crownfall5eAbilityResources2024Test.java` then `java -cp build79 com.planet_ink.coffee_mud.Libraries.Crownfall5eAbilityResources2024Test`.

The MOB adapter requires a full CoffeeMud compilation to verify. No live ability or combat hook has been changed. Stage 80 should integrate the gates into specific commands and test resource consumption against real MOBs.
