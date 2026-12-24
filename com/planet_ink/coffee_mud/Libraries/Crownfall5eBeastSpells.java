package com.planet_ink.coffee_mud.Libraries;
/** 2014 Druid Beast Spells: level 18 somatic/verbal casting in Wild Shape. */
public final class Crownfall5eBeastSpells {
 private Crownfall5eBeastSpells() {}
 public static boolean eligible(String cls,int level) { return "DRUID".equalsIgnoreCase(cls)&&level>=18; }
 /** Material components remain restricted until level-20 Archdruid, except costly/consumed ones. */
 public static boolean mayCastInWildShape(String cls,int level,boolean wildShaped,boolean materialComponent,boolean costlyMaterial,boolean consumedMaterial) {
  if(!wildShaped) return true;
  if(!eligible(cls,level)) return false;
  return !materialComponent || (level>=20&&!costlyMaterial&&!consumedMaterial);
 }
}
