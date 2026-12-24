# Crownfall Stage 71 — 2024 progression metadata foundation

Introduces an edition-explicit, engine-neutral progression catalog for Barbarian, Bard, Cleric, and Druid. This is **not** a live class migration: the legacy `Crownfall5eFeatures` class and existing runtime hooks remain unchanged to avoid silently altering existing characters. The edition gate deliberately remains false for all classes.

Notable 2024 milestones: Barbarian Brutal Strike; Bard Superior Inspiration at 18 and Words of Creation at 20; Cleric Divine Order and subclass at 3; Druid Primal Order and subclass at 3. Subclass features, full class tables, spellcasting and resources are not implemented by this stage.

Verification: isolated Java compilation and 16 assertions (if performed by packaging script). Full CoffeeMud compilation and live gameplay tests are still required. Next: migrate the remaining eight class metadata definitions, then reconcile resource systems and gameplay hooks.
