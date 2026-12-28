package com.planet_ink.coffee_mud.Libraries;
/** Druid Beast Spells (2024). */
public final class Crownfall5eBeastSpells {
 private Crownfall5eBeastSpells() {}
 public static boolean eligible(String cls,int level) { return "DRUID".equalsIgnoreCase(cls)&&level>=18; }
 /** Ordinary material components are allowed from level 18. */
 public static boolean mayCastInWildShape(String cls,int level,boolean wildShaped,boolean materialComponent,boolean costlyMaterial,boolean consumedMaterial) {
  if(!wildShaped) return true;
  if(!eligible(cls,level)) return false;
  return !costlyMaterial && !consumedMaterial;
 }
}
