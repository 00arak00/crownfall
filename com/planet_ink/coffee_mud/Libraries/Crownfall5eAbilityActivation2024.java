package com.planet_ink.coffee_mud.Libraries;
/** Two-phase ability activation. Preparation must be side-effect-free; commit runs only after payment.
 * This class is an opt-in integration seam, NOT a CoffeeMud command hook.
 */
public final class Crownfall5eAbilityActivation2024 {
 private Crownfall5eAbilityActivation2024() {}
 public interface Effect {
  /** Check targets, action economy, and other requirements without changing game state. */
  boolean prepare();
  /** Apply the already-prepared effect. Must not throw or fail after payment. */
  void commit();
 }
 public enum Result { INVALID, UNAVAILABLE, PREPARATION_FAILED, PAYMENT_FAILED, APPLIED }
 public static Result activate(Crownfall5eAbilityResources2024.Ledger ledger,
   String className,int level,Crownfall5eAbilityResources2024.Ability ability,int cost,Effect effect) {
  if(effect==null||ledger==null||ability==null||className==null||cost<=0) return Result.INVALID;
  if(!Crownfall5eAbilityResources2024.canSpend(ledger,className,level,ability,cost)) return Result.UNAVAILABLE;
  if(!effect.prepare()) return Result.PREPARATION_FAILED;
  // Revalidate in case preparation affected availability. This does not guarantee atomicity
  // across concurrent game threads; the ledger itself must serialize writes for that.
  if(!Crownfall5eAbilityResources2024.spend(ledger,className,level,ability,cost)) return Result.PAYMENT_FAILED;
  effect.commit();
  return Result.APPLIED;
 }
}
