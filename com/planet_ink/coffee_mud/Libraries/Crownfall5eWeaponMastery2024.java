package com.planet_ink.coffee_mud.Libraries;

import java.util.*;
/** 2024 weapon mastery rule model. No automatic CoffeeMud combat hook yet.
 * Weapon proficiency, mastery selection and target conditions are enforced by callers.
 */
public final class Crownfall5eWeaponMastery2024 {
 private Crownfall5eWeaponMastery2024(){}
 public enum Mastery { CLEAVE, GRAZE, NICK, PUSH, SAP, SLOW, TOPPLE, VEX }
 public enum Trigger { HIT, MISS }
 public static final class Outcome {
  public final Mastery mastery;
  public final boolean applicable;
  public final int automaticDamage;
  public final int speedReductionFeet;
  public final int pushFeet;
  public final boolean disadvantageOnNextAttack;
  public final boolean advantageOnNextAttackAgainstTarget;
  public final boolean extraLightAttackAsPartOfAttackAction;
  public final boolean secondaryAttackAvailable;
  public final boolean requiresConstitutionSave;
  private Outcome(Mastery m,boolean applies,int damage,int slow,int push,boolean sap,boolean vex,boolean nick,boolean cleave,boolean topple){
   mastery=m;applicable=applies;automaticDamage=damage;speedReductionFeet=slow;pushFeet=push;
   disadvantageOnNextAttack=sap;advantageOnNextAttackAgainstTarget=vex;
   extraLightAttackAsPartOfAttackAction=nick;secondaryAttackAvailable=cleave;requiresConstitutionSave=topple;
  }
 }
 private static final Map<String,Mastery> WEAPONS;
 static {
  Map<String,Mastery> m=new LinkedHashMap<String,Mastery>();
  m.put("CLUB",Mastery.SLOW);m.put("DAGGER",Mastery.NICK);m.put("GREATCLUB",Mastery.PUSH);
  m.put("HANDAXE",Mastery.VEX);m.put("JAVELIN",Mastery.SLOW);m.put("LIGHT HAMMER",Mastery.NICK);
  m.put("MACE",Mastery.SAP);m.put("QUARTERSTAFF",Mastery.TOPPLE);m.put("SICKLE",Mastery.NICK);
  m.put("SPEAR",Mastery.SAP);m.put("DART",Mastery.VEX);m.put("LIGHT CROSSBOW",Mastery.SLOW);
  m.put("SHORTBOW",Mastery.VEX);m.put("SLING",Mastery.SLOW);
  m.put("BATTLEAXE",Mastery.TOPPLE);m.put("FLAIL",Mastery.SAP);m.put("GLAIVE",Mastery.GRAZE);
  m.put("GREATAXE",Mastery.CLEAVE);m.put("GREATSWORD",Mastery.GRAZE);m.put("HALBERD",Mastery.CLEAVE);
  m.put("LANCE",Mastery.TOPPLE);m.put("LONGSWORD",Mastery.SAP);m.put("MAUL",Mastery.TOPPLE);
  m.put("MORNINGSTAR",Mastery.SAP);m.put("PIKE",Mastery.PUSH);m.put("RAPIER",Mastery.VEX);
  m.put("SCIMITAR",Mastery.NICK);m.put("SHORTSWORD",Mastery.VEX);m.put("TRIDENT",Mastery.TOPPLE);
  m.put("WAR PICK",Mastery.SAP);m.put("WARHAMMER",Mastery.PUSH);m.put("WHIP",Mastery.SLOW);
  m.put("BLOWGUN",Mastery.VEX);m.put("HAND CROSSBOW",Mastery.VEX);m.put("HEAVY CROSSBOW",Mastery.PUSH);
  m.put("LONGBOW",Mastery.SLOW);m.put("MUSKET",Mastery.SLOW);m.put("PISTOL",Mastery.VEX);
  WEAPONS=Collections.unmodifiableMap(m);
 }
 public static Map<String,Mastery> weapons(){return WEAPONS;}
 public static Mastery masteryFor(String weapon){if(weapon==null)return null;return WEAPONS.get(weapon.trim().toUpperCase(Locale.ROOT));}
 /** Fighter Tactical Master can substitute Push, Sap, or Slow on a mastered weapon attack from level 9. */
 public static boolean canSubstitute(String className,int level,boolean weaponMastered,Mastery selected){
  return "FIGHTER".equalsIgnoreCase(className)&&level>=9&&weaponMastered&&
   (selected==Mastery.PUSH||selected==Mastery.SAP||selected==Mastery.SLOW);
 }
 /** Resolve a chosen substitution without granting mastery to an unmastered weapon. */
 public static Mastery tacticalProperty(String className,int level,Mastery original,Mastery requested){
  return canSubstitute(className,level,original!=null,requested)?requested:original;
 }
 /** Pure effect calculation; caller handles saves, target eligibility, once-per-turn limits and action economy. */
 public static Outcome resolve(Mastery mastery,Trigger trigger,int abilityModifier,boolean targetLargeOrSmaller){
  if(mastery==null||trigger==null)throw new IllegalArgumentException("Mastery and trigger required");
  boolean hit=trigger==Trigger.HIT;
  boolean applies=hit||mastery==Mastery.GRAZE||mastery==Mastery.NICK;
  return new Outcome(mastery,applies,
   !hit&&mastery==Mastery.GRAZE?Math.max(0,abilityModifier):0,
   hit&&mastery==Mastery.SLOW?10:0,
   hit&&mastery==Mastery.PUSH&&targetLargeOrSmaller?10:0,
   hit&&mastery==Mastery.SAP,hit&&mastery==Mastery.VEX,
   mastery==Mastery.NICK,hit&&mastery==Mastery.CLEAVE,
   hit&&mastery==Mastery.TOPPLE);
 }
}
