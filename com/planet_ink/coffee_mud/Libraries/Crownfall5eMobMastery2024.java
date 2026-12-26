package com.planet_ink.coffee_mud.Libraries;
import java.util.*;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
/** Persistent weapon choices, transient hit effects. Sap, Vex, Graze, Push, Slow and Topple are wired in this stage. */
public final class Crownfall5eMobMastery2024 {
 private static final String PREFIX="CROWNfall5E_2024_MASTERY:";
 private static final Map<MOB,Crownfall5eWeaponMastery2024.Mastery> TACTICAL=Collections.synchronizedMap(new WeakHashMap<MOB,Crownfall5eWeaponMastery2024.Mastery>());
 private static final String SWAP="CROWNfall5E_2024_MASTERY_SWAP";
 private static final Crownfall5eMasteryEffects2024<MOB> EFFECTS=new Crownfall5eMasteryEffects2024<MOB>();
 private Crownfall5eMobMastery2024(){}
 private static Set<String> choices(MOB mob){
  Set<String> result=new LinkedHashSet<String>();
  for(Enumeration<Tattoo> tags=mob.tattoos();tags.hasMoreElements();){
   String name=tags.nextElement().getTattooName();
   if(!name.regionMatches(true,0,PREFIX,0,PREFIX.length()))continue;
   for(String s:name.substring(PREFIX.length()).split(",")){
    String w=Crownfall5eMasteryChoices2024.canonical(s);if(!w.isEmpty())result.add(w);
   }
  }
  return result;
 }
 private static void save(MOB mob,Set<String> chosen){
  Tattoo t=Crownfall5eCharacterData.findByName(mob,PREFIX);
  while(t!=null){
   if(!mob.delTattoo(t.getTattooName()))throw new IllegalStateException("Unable to replace weapon mastery choices");
   t=Crownfall5eCharacterData.findByName(mob,PREFIX);
  }
  if(!chosen.isEmpty())mob.addTattoo(PREFIX+String.join(",",chosen));
 }
 private static String cls(Crownfall5eCharacterData.Record r){return r.characterClass==null?"":r.characterClass.name();}
 public static String status(MOB mob){synchronized(mob){
  Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
  Set<String> s=choices(mob);
  return "2024 Weapon Mastery: "+s.size()+"/"+Crownfall5eMasteryChoices2024.limit(cls(r),r.level)+" chosen: "+s
     +". Live attack hooks: Sap, Vex, Graze, Push, Slow, Topple, restricted Cleave and restricted Nick. Tactical preference: "+TACTICAL.get(mob)+". Swap available: "+(Crownfall5eCharacterData.findByName(mob,SWAP)!=null?"yes":"no")+".";
 }}
 public static String learn(MOB mob,String weapon){synchronized(mob){
  if(mob.isInCombat()||Crownfall5eInitiative.enrolled(mob))return "Choose weapon masteries outside combat.";
  Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
  Set<String> s=choices(mob);
  if(!Crownfall5eMasteryChoices2024.canAdd(cls(r),r.level,s,weapon))return "Invalid, duplicate, or no available mastery choice.";
  s.add(Crownfall5eMasteryChoices2024.canonical(weapon));save(mob,s);return status(mob);
 }}
 public static String swap(MOB mob,String oldWeapon,String newWeapon){synchronized(mob){
  if(mob.isInCombat()||Crownfall5eInitiative.enrolled(mob))return "Choose weapon masteries outside combat.";
  Tattoo token=Crownfall5eCharacterData.findByName(mob,SWAP);
  if(token==null)return "A completed long rest is required for a mastery swap.";
  Set<String> s=choices(mob);
  String old=Crownfall5eMasteryChoices2024.canonical(oldWeapon), next=Crownfall5eMasteryChoices2024.canonical(newWeapon);
  Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
  if(!s.contains(old)||s.contains(next)||!Crownfall5eMasteryChoices2024.eligible(cls(r),r.level,next))return "Invalid mastery replacement.";
  s.remove(old);s.add(next);save(mob,s);mob.delTattoo(token.getTattooName());return status(mob);
 }}
 public static void onLongRest(MOB mob){synchronized(mob){
  Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
  if(Crownfall5eMasteryChoices2024.limit(cls(r),r.level)>0&&Crownfall5eCharacterData.findByName(mob,SWAP)==null)mob.addTattoo(SWAP);
  EFFECTS.clear(mob);
 }}
 public static Crownfall5eWeaponMastery2024.Mastery selected(MOB mob,Weapon weapon){
  if(mob==null||weapon==null)return null;
  synchronized(mob){
   Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
   String w=Crownfall5eMasteryChoices2024.canonical(weapon.ID());
   Set<String> s=choices(mob);
   if(s.size()>Crownfall5eMasteryChoices2024.limit(cls(r),r.level)||!s.contains(w)||!Crownfall5eMasteryChoices2024.eligible(cls(r),r.level,w))return null;
   return Crownfall5eWeaponMastery2024.tacticalProperty(cls(r),r.level,Crownfall5eWeaponMastery2024.masteryFor(w),TACTICAL.get(mob));
  }
 }
 /** Session-only automatic preference for subsequent mastered attacks. */
 public static String tactical(MOB mob,String property){synchronized(mob){
  if("OFF".equalsIgnoreCase(property)){TACTICAL.remove(mob);return "Tactical Master substitution disabled.";}
  Crownfall5eWeaponMastery2024.Mastery choice;
  try{choice=Crownfall5eWeaponMastery2024.Mastery.valueOf(property.toUpperCase(Locale.ROOT));}
  catch(IllegalArgumentException e){return "Choose PUSH, SAP, SLOW or OFF.";}
  Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
  if(!Crownfall5eWeaponMastery2024.canSubstitute(cls(r),r.level,true,choice))return "Tactical Master requires Fighter level 9 and PUSH, SAP or SLOW.";
  TACTICAL.put(mob,choice);return "Tactical Master preference: "+choice+" for mastered weapon attacks.";
 }}
 public static void onDeliveredHit(MOB source,MOB target,Weapon weapon,boolean damaged,int attackModifier){
  if(source==null||target==null||source.amDead()||target.amDead()||source.amDestroyed()||target.amDestroyed()||source.location()==null||source.location()!=target.location())return;
  Crownfall5eWeaponMastery2024.Mastery mastery=selected(source,weapon);
  if(mastery==Crownfall5eWeaponMastery2024.Mastery.SAP || mastery==Crownfall5eWeaponMastery2024.Mastery.VEX)
   EFFECTS.onHit(source,target,mastery,damaged,Crownfall5eActiveFeatures.round(),
    Crownfall5eInitiative.masteryBoundary(source,mastery==Crownfall5eWeaponMastery2024.Mastery.VEX));
  Crownfall5eMobMovementMastery2024.onHit(source,target,weapon,mastery,damaged);
  if(mastery==Crownfall5eWeaponMastery2024.Mastery.TOPPLE)Crownfall5eMobTopple2024.onHit(source,target,weapon,attackModifier);
 }
 public static Crownfall5eMasteryEffects2024.Roll consume(MOB source,MOB target){
  return EFFECTS.consume(source,target,Crownfall5eActiveFeatures.round());
 }
}
