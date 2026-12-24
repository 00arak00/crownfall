# Stage 73 — 2024 progression metadata for Rogue, Sorcerer, Warlock, Wizard

Adds selected class-feature milestone metadata for the final four 2024 PHB classes, bringing the metadata catalog to 12/12 classes. Updates older metadata tests to reflect the expanded catalog and adds a Stage 73 regression test. **Not a completed rules implementation.** No runtime class switching, spellcasting, combat hooks, resource pools, subclass abilities, or migration of existing characters is claimed. The edition readiness gate remains closed.

## Validation

Compile the four progression/edition/test sources with `javac -d <builddir> Crownfall5eProgression2024.java Crownfall5eEditionGate.java Crownfall5eProgression2024Test.java Crownfall5eProgression2024Stage72Test.java Crownfall5eProgression2024Stage73Test.java` and run all three test mains. A full CoffeeMud server build requires the external complete CoffeeMud installation and dependencies.

## Next work

Stage 74 should establish authoritative 2024 resource scaling, with specific tests for per-level uses, rest recovery, and invalid values; Stage 75 should connect features to live CoffeeMud actions. Review all selected milestones against licensed rule references before calling the catalog comprehensive.
