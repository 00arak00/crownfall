# Stage 80 — 2024 Ability Activation Transactions

Adds Crownfall5eAbilityActivation2024: a two-phase opt-in activation seam for class abilities.
It checks resource availability, prepares an effect without side effects, spends the resource, then commits the effect. Failed preparation or payment does not invoke commit.

IMPORTANT: This is NOT yet connected to CoffeeMud live commands. The caller must provide a side-effect-free prepare() and a commit() that cannot fail. The tattoo-backed ledger is not atomic across concurrent game threads; synchronization and server integration remain open work. Existing 2014 handlers are untouched.

Isolated compile/test command (requires JDK):
 javac -d build Crownfall5eResources2024.java Crownfall5eAbilityResources2024.java Crownfall5eAbilityActivation2024.java Crownfall5eAbilityActivation2024Test.java
 java -cp build com.planet_ink.coffee_mud.Libraries.Crownfall5eAbilityActivation2024Test

Next: integrate this transaction seam into real class action handlers and add concurrency protection to the persistent ledger.
