package com.planet_ink.coffee_mud.Libraries;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWeaponMastery2024.*;
public final class Crownfall5eWeaponMastery2024Test {
 private static int checks=0;
 private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("check "+checks);}
 public static void main(String[]args){
  check(Crownfall5eWeaponMastery2024.masteryFor("dagger")==Mastery.NICK);
  check(Crownfall5eWeaponMastery2024.masteryFor("greatsword")==Mastery.GRAZE);
  check(Crownfall5eWeaponMastery2024.masteryFor("not a weapon")==null);
  check(Crownfall5eWeaponMastery2024.weapons().size()>=35);
  check(Crownfall5eWeaponMastery2024.resolve(Mastery.GRAZE,Trigger.MISS,3,true).automaticDamage==3);
  check(Crownfall5eWeaponMastery2024.resolve(Mastery.GRAZE,Trigger.MISS,-2,true).automaticDamage==0);
  check(Crownfall5eWeaponMastery2024.resolve(Mastery.GRAZE,Trigger.HIT,3,true).automaticDamage==0);
  check(Crownfall5eWeaponMastery2024.resolve(Mastery.SLOW,Trigger.HIT,3,true).speedReductionFeet==10);
  check(Crownfall5eWeaponMastery2024.resolve(Mastery.SLOW,Trigger.MISS,3,true).speedReductionFeet==0);
  check(Crownfall5eWeaponMastery2024.resolve(Mastery.PUSH,Trigger.HIT,3,true).pushFeet==10);
  check(Crownfall5eWeaponMastery2024.resolve(Mastery.PUSH,Trigger.HIT,3,false).pushFeet==0);
  check(Crownfall5eWeaponMastery2024.resolve(Mastery.SAP,Trigger.HIT,3,true).disadvantageOnNextAttack);
  check(Crownfall5eWeaponMastery2024.resolve(Mastery.VEX,Trigger.HIT,3,true).advantageOnNextAttackAgainstTarget);
  check(Crownfall5eWeaponMastery2024.resolve(Mastery.NICK,Trigger.HIT,3,true).extraLightAttackAsPartOfAttackAction);
  check(Crownfall5eWeaponMastery2024.resolve(Mastery.NICK,Trigger.MISS,3,true).extraLightAttackAsPartOfAttackAction);
  check(Crownfall5eWeaponMastery2024.resolve(Mastery.CLEAVE,Trigger.HIT,3,true).secondaryAttackAvailable);
  check(Crownfall5eWeaponMastery2024.resolve(Mastery.TOPPLE,Trigger.HIT,3,true).requiresConstitutionSave);
  check(Crownfall5eWeaponMastery2024.canSubstitute("Fighter",9,true,Mastery.SAP));
  check(!Crownfall5eWeaponMastery2024.canSubstitute("Fighter",8,true,Mastery.SAP));
  check(!Crownfall5eWeaponMastery2024.canSubstitute("Rogue",12,true,Mastery.SAP));
  check(!Crownfall5eWeaponMastery2024.canSubstitute("Fighter",9,false,Mastery.SAP));
  System.out.println("Stage 76 checks passed: "+checks);
 }
}
