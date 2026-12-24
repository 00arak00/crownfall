package com.planet_ink.coffee_mud.Libraries;
/** 2014 Paladin aura ranges and Charisma save bonus. */
public final class Crownfall5ePaladinAuras {
 private Crownfall5ePaladinAuras() {}
 public static boolean auraOfProtection(String cls,int level) { return "PALADIN".equalsIgnoreCase(cls)&&level>=6; }
 public static int radiusFeet(String cls,int level) { return !auraOfProtection(cls,level)?0:(level>=18?30:10); }
 public static int savingThrowBonus(String cls,int level,int charisma,boolean conscious,int distanceFeet) {
  return conscious&&distanceFeet>=0&&distanceFeet<=radiusFeet(cls,level)&&auraOfProtection(cls,level)?Math.max(1,Math.floorDiv(charisma-10,2)):0;
 }
 public static boolean immuneToFrightened(String cls,int level,boolean conscious,int distanceFeet) { return "PALADIN".equalsIgnoreCase(cls)&&level>=10&&conscious&&distanceFeet>=0&&distanceFeet<=radiusFeet(cls,level); }
}
