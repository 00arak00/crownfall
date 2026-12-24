# Stage 75 — Opt-in 2024 Persistent Class Resources

Adds `Crownfall5eResourceLedger2024` for MOB-tattoo persistence of the five resources currently supported by `Crownfall5eResources2024`: Barbarian Rage, Fighter Second Wind, Monk Focus Points, Sorcerer Sorcery Points, and Cleric Channel Divinity.

- `current` reads the 2024 pool and clamps existing values to level-appropriate maxima; absent pools begin full.
- `spend` atomically checks and writes a pool value in the single-threaded call path; insufficient balance returns false.
- `rest` delegates to Stage 74's policy, including explicit unsupported short-rest cases; no silent fallbacks.
- `initialize` writes an initial persistent record.
- Uses `CROWNFALL2024_RES:` namespace; **does not silently convert old `CROWNfall5E_RES:` records**. Character migration requires a separately designed conversion step.

**Important:** This is an opt-in persistence API. Legacy commands and combat paths still use the old ledger; switching them requires per-feature review and integration testing. The `spend` API is not synchronized across simultaneous callers. Full CoffeeMud compilation and MOB persistence integration tests are not verified in this package.

Run `Crownfall5eResourceLedger2024Test` in a full CoffeeMud development environment. It checks arithmetic and Stage 74 policy only; it does not exercise a live MOB.
