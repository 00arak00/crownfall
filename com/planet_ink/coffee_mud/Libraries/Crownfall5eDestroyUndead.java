package com.planet_ink.coffee_mud.Libraries;
/** 2014 Cleric Destroy Undead CR threshold rule. */
public final class Crownfall5eDestroyUndead {
 private Crownfall5eDestroyUndead() {}
 /** Return CR threshold in quarter-CR units: 2=1/2, 4=1, 8=2, 12=3, 16=4. */
 public static int thresholdQuarters(String cls,int level) {
  if(!"CLERIC".equalsIgnoreCase(cls)||level<5) return -1;
  if(level>=17) return 16;
  if(level>=14) return 12;
  if(level>=11) return 8;
  if(level>=8) return 4;
  return 2;
 }
 public static boolean destroys(String cls,int level,boolean undead,boolean failedTurnSave,int challengeQuarters) {
  return undead&&failedTurnSave&&challengeQuarters>=0&&challengeQuarters<=thresholdQuarters(cls,level);
 }
}
