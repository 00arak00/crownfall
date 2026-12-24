# Stage 74 — 2024 class resource policy foundation

Adds `Crownfall5eResources2024` as a **pure, isolated rules module** with level-dependent maximums for Barbarian Rage, Fighter Second Wind, Monk Focus Points, Sorcerer Sorcery Points, and Cleric Channel Divinity. Supports verified long-rest refill and selected short-rest recovery policies (Rage +1, Second Wind +1, Monk Focus full).

**Not live gameplay integration.** The legacy `Crownfall5eFeatureData` MOB tattoo ledger remains unchanged. The resource policy deliberately throws for unmodeled pools and short-rest recovery to prevent silent application of 2014 rules. Other class pools, special recovery abilities, 2024 migration of saved tattoos, and full server compilation remain outstanding.

## Isolated verification

From `CoffeeMud`:

```sh
javac -d /tmp/crownfall-stage74 com/planet_ink/coffee_mud/Libraries/Crownfall5eResources2024.java com/planet_ink/coffee_mud/Libraries/Crownfall5eResources2024Test.java
java -cp /tmp/crownfall-stage74 com.planet_ink.coffee_mud.Libraries.Crownfall5eResources2024Test
```

Next: review remaining recovery rules and connect 2024 resource policy to the existing tattoo ledger with a migration plan and integration tests.
