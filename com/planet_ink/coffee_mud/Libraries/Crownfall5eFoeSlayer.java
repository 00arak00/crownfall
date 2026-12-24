package com.planet_ink.coffee_mud.Libraries;
/** 2014 Ranger Foe Slayer calculation adapter; once per turn, favored enemy only. */
public final class Crownfall5eFoeSlayer {
 private Crownfall5eFoeSlayer() {}
 public static boolean eligible(String cls,int level,boolean favoredEnemy,boolean alreadyUsed) { return "RANGER".equalsIgnoreCase(cls)&&level>=20&&favoredEnemy&&!alreadyUsed; }
 public static int wisdomModifier(int score) { return Math.floorDiv(score-10,2); }
 public static int bonus(String cls,int level,boolean favoredEnemy,boolean alreadyUsed,int wisdomScore) { return eligible(cls,level,favoredEnemy,alreadyUsed)?wisdomModifier(wisdomScore):0; }
 public static boolean validChoice(String choice) { return "ATTACK".equalsIgnoreCase(choice)||"DAMAGE".equalsIgnoreCase(choice); }
}
