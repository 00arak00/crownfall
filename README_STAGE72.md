# Crownfall Stage 72 — 2024 progression metadata, classes 5–8

Adds Fighter, Monk, Paladin, Ranger to the 2024 progression metadata catalog, bringing coverage to 8/12 classes. Updates the Stage 71 test to expect eight classes and adds fourteen Stage 72 assertions. This is a **metadata-only** migration, not working combat abilities, spell slots, subclasses, or character conversion. The edition gate remains closed.

Note: the catalog records selected feature milestones, not a complete official level-by-level class table. Exact feature text, resource counts, subclass feature grants, and level-up integration require further implementation and rule verification. The legacy combat modules remain unchanged.

Test locally with `javac -d <temp> Crownfall5eProgression2024.java Crownfall5eEditionGate.java Crownfall5eProgression2024Test.java Crownfall5eProgression2024Stage72Test.java` from the Libraries folder and run the two test classes using the temp classpath. Full CoffeeMud compilation and live tests are still outstanding.
