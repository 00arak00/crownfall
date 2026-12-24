package com.planet_ink.coffee_mud.Libraries;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
/** Opt-in actor-bound activation for 2024 class abilities. Not wired to live commands.
 * Serializes activation and rest operations for the same MOB when all callers use
 * the MOB monitor. Effect.prepare() must be side-effect-free and commit() infallible.
 */
public final class Crownfall5eMobAbilityActivation2024 {
 private Crownfall5eMobAbilityActivation2024() {}
 public static Crownfall5eAbilityActivation2024.Result activate(MOB mob,String className,int level,
   Crownfall5eAbilityResources2024.Ability ability,int cost,
   Crownfall5eAbilityActivation2024.Effect effect) {
  if(mob==null) return Crownfall5eAbilityActivation2024.Result.INVALID;
  synchronized(mob) {
   return Crownfall5eAbilityActivation2024.activate(
     new Crownfall5eMobAbilityResources2024(mob),className,level,ability,cost,effect);
  }
 }
}
