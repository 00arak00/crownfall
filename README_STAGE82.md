# Stage 82: 2024 Resource Status Command

Adds a read-only `5E 2024 RESOURCES` diagnostic to the player-facing Crownfall5e command. Shows the independent 2024 resource ledger for Barbarian, Fighter, Monk, Sorcerer and Cleric. Does not spend, initialize, or migrate resources. Existing live class ability commands still use legacy paths.

Verification: source inspection and ZIP integrity only. Full CoffeeMud compilation and live command tests remain required.

This is NOT a completed 2024 ability activation integration. Before enabling resource-spending commands, reconcile existing legacy handlers and test effects, rest behavior, and concurrency on a full server.
