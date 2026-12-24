package com.planet_ink.coffee_mud.Libraries;

import java.util.HashSet;
import java.util.Set;

/** Combat-turn gate for 2024 Weapon Mastery. A combat adapter must call beginTurn
 * at the start of each creature's turn and apply returned effects to the world.
 * This class does not itself modify MOBs, rooms, conditions, or attack actions.
 */
public final class Crownfall5eMasteryTurn2024 {
 private final Set<String> slowTargets = new HashSet<String>();
 private boolean cleaveUsed;
 private boolean nickUsed;
 public void beginTurn(){slowTargets.clear();cleaveUsed=false;nickUsed=false;}
 public static final class Decision {
  public final boolean allowed;
  public final Crownfall5eWeaponMastery2024.Outcome outcome;
  public final String reason;
  private Decision(boolean ok,Crownfall5eWeaponMastery2024.Outcome effect,String why){allowed=ok;outcome=effect;reason=why;}
 }
 /** Checks mastery entitlement and per-turn restrictions before returning an effect.
  * targetKey must be a stable nonempty identifier for Slow tracking.
  * secondaryTargetAvailable is required for Cleave (the caller checks reach and positioning).
  * lightExtraAttackAvailable means the character has earned a Light-property extra attack.
  */
 public Decision attempt(Crownfall5eWeaponMastery2024.Mastery mastery,
                         Crownfall5eWeaponMastery2024.Trigger trigger,
                         boolean weaponMastered,int abilityModifier,
                         boolean targetLargeOrSmaller,String targetKey,
                         boolean secondaryTargetAvailable,boolean lightExtraAttackAvailable){
  if(mastery==null||trigger==null)return new Decision(false,null,"Missing mastery or attack result");
  if(!weaponMastered)return new Decision(false,null,"Weapon mastery not selected");
  boolean hit=trigger==Crownfall5eWeaponMastery2024.Trigger.HIT;
  if(mastery==Crownfall5eWeaponMastery2024.Mastery.SLOW && hit &&
     (targetKey==null||targetKey.length()==0))return new Decision(false,null,"Slow needs a target identifier");
  if(mastery==Crownfall5eWeaponMastery2024.Mastery.SLOW && hit && slowTargets.contains(targetKey))
   return new Decision(false,null,"Slow already applied to this target this turn");
  if(mastery==Crownfall5eWeaponMastery2024.Mastery.CLEAVE && hit &&
     (cleaveUsed||!secondaryTargetAvailable))return new Decision(false,null,"Cleave unavailable");
  if(mastery==Crownfall5eWeaponMastery2024.Mastery.NICK &&
     (nickUsed||!lightExtraAttackAvailable))return new Decision(false,null,"Nick extra attack unavailable");
  // Nick changes the timing of the Light-property extra attack; it is not hit-dependent.
  if(mastery==Crownfall5eWeaponMastery2024.Mastery.NICK){
   nickUsed=true;
   return new Decision(true,Crownfall5eWeaponMastery2024.resolve(mastery,
     Crownfall5eWeaponMastery2024.Trigger.HIT,abilityModifier,targetLargeOrSmaller),"");
  }
  Crownfall5eWeaponMastery2024.Outcome effect=Crownfall5eWeaponMastery2024.resolve(mastery,trigger,abilityModifier,targetLargeOrSmaller);
  if(mastery==Crownfall5eWeaponMastery2024.Mastery.SLOW && hit)slowTargets.add(targetKey);
  if(mastery==Crownfall5eWeaponMastery2024.Mastery.CLEAVE && hit)cleaveUsed=true;
  return new Decision(true,effect,"");
 }
}
