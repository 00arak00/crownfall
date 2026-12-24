Crownfall 5e Stage 47 - Evasion Resolution

Command:
  5E SAVE DEX <DC> [ADV|DIS] DAMAGE <amount>

Example:
  5E SAVE DEX 15 DAMAGE 24

For a Monk or Rogue with 5e class level 7+, Evasion resolves a successful
Dexterity save as 0 damage and a failed Dexterity save as half damage, rounded
down. Without Evasion, the command reports the ordinary damage amount.

This is a player-facing save/damage resolution helper. It does not automatically
apply hit point damage and does not yet intercept native CoffeeMud area-spell
damage. That requires a verified native effect-save callback that exposes the
actual Dexterity save result. Do not treat this stage as full native Evasion.

Verification performed for this package:
- Targeted Java 8 source/target compilation against the staged CoffeeMud classes.
- All 30 cumulative Java test programs passed.
- Linux shell test script syntax checked.
- ZIP integrity checked.
- No full clean Ant build or live multiplayer test is claimed.
