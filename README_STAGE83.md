# Crownfall 2024 — Stage 83: Live Rage and Second Wind resource migration

This cumulative patch moves the **existing player-facing** `5E RAGE` and `5E SECONDWIND` actions from the legacy `Crownfall5eFeatureData` resource pool to the distinct 2024 `Crownfall5eResourceLedger2024` tattoo ledger. `5E REST SHORT/LONG` now restores those same 2024 pools, while continuing legacy recovery for features not yet migrated. `5E 2024 RESOURCES` reports the pool that these two actions now consume.

The 2024 policy provides level-scaled Rage and Second Wind maxima, and one-use short-rest recovery. This does **not** convert all Rage timing, action-economy, Second Wind bonus-action timing, Tactical Mind, or combat features. Existing legacy resource tattoos are intentionally not migrated. Existing characters therefore start with a fresh 2024 pool for these features.

## Verification limits

Source patch and ZIP integrity verified. Full CoffeeMud compilation, server startup, and in-game execution are not verified in this environment. `5E REST` remains a SysOp/test rest adapter, not a timed in-world rest. A follow-up stage should test in-game activation and implement proper 2024 action-economy and rage-duration behavior.
