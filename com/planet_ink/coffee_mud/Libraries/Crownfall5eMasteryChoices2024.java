package com.planet_ink.coffee_mud.Libraries;
import java.util.*;
/** Single-class mastery selection limits; no feat or multiclass grants yet. */
public final class Crownfall5eMasteryChoices2024 {
 private Crownfall5eMasteryChoices2024(){}
 private static final Set<String> SIMPLE=new HashSet<String>(Arrays.asList("CLUB","DAGGER","GREATCLUB","HANDAXE","JAVELIN","LIGHT HAMMER","MACE","QUARTERSTAFF","SICKLE","SPEAR","DART","LIGHT CROSSBOW","SHORTBOW","SLING"));
 private static final Set<String> RANGED=new HashSet<String>(Arrays.asList("DART","LIGHT CROSSBOW","SHORTBOW","SLING","BLOWGUN","HAND CROSSBOW","HEAVY CROSSBOW","LONGBOW","MUSKET","PISTOL"));
 private static final Set<String> ROGUE_MARTIAL=new HashSet<String>(Arrays.asList("RAPIER","SCIMITAR","SHORTSWORD","WHIP","HAND CROSSBOW"));
 public static String canonical(String weapon){
  if(weapon==null)return "";
  String n=weapon.trim().toUpperCase(Locale.ROOT).replaceAll("[ _-]+", " ");
  for(String w:Crownfall5eWeaponMastery2024.weapons().keySet()) if(w.replace(" ","").equals(n.replace(" ","")))return w;
  if(n.equals("TWOHANDEDSWORD")||n.equals("TWO HANDED SWORD")||n.equals("CLAYMORE"))return "GREATSWORD";
  return ""; // Generic StdWeapon/StdBow cannot establish a weapon type.
 }
 public static int limit(String cls,int level){
  if(cls==null||level<1||level>20)return 0;
  switch(cls.toUpperCase(Locale.ROOT)){
   case "FIGHTER":return level>=16?6:level>=10?5:level>=4?4:3;
   case "BARBARIAN":return level>=10?4:level>=4?3:2;
   case "PALADIN":case "RANGER":case "ROGUE":return 2;
   default:return 0;
  }
 }
 public static boolean eligible(String cls,int level,String weapon){
  String w=canonical(weapon);
  if(limit(cls,level)==0||w.isEmpty())return false;
  if(cls.equalsIgnoreCase("BARBARIAN"))return !RANGED.contains(w);
  if(cls.equalsIgnoreCase("ROGUE"))return SIMPLE.contains(w)||ROGUE_MARTIAL.contains(w);
  return true;
 }
 public static boolean canAdd(String cls,int level,Set<String> chosen,String weapon){
  String w=canonical(weapon);
  return chosen!=null&&eligible(cls,level,w)&&chosen.size()<limit(cls,level)&&!chosen.contains(w);
 }
}
