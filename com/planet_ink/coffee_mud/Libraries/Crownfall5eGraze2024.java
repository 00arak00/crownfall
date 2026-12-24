package com.planet_ink.coffee_mud.Libraries;

/** Graze is damage on a genuine missed roll, never a successful hit. */
public final class Crownfall5eGraze2024 {
 private Crownfall5eGraze2024(){}
 public static int damage(boolean rolledAttack,boolean hit,Crownfall5eWeaponMastery2024.Mastery mastery,int attackModifier){
  if(!rolledAttack||hit||mastery!=Crownfall5eWeaponMastery2024.Mastery.GRAZE)return 0;
  return Crownfall5eWeaponMastery2024.resolve(mastery,Crownfall5eWeaponMastery2024.Trigger.MISS,attackModifier,true).automaticDamage;
 }
 /** A native room message may reduce or cancel damage, but may not boost Graze. */
 public static int capDamage(int original,int modified){return Math.max(0,Math.min(original,modified));}
}
