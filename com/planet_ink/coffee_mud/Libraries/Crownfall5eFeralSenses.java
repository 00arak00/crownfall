package com.planet_ink.coffee_mud.Libraries;
/** 2014 Ranger Feral Senses eligibility and unseen-target attack rule. */
public final class Crownfall5eFeralSenses {
 private Crownfall5eFeralSenses() {}
 public static boolean eligible(String cls,int level) { return "RANGER".equalsIgnoreCase(cls)&&level>=18; }
 /** Invisible creatures you cannot see do not cause disadvantage when their location is known. */
 public static boolean suppressUnseenDisadvantage(String cls,int level,boolean invisibleTarget,boolean targetLocationKnown,boolean rangerBlinded) { return eligible(cls,level)&&invisibleTarget&&targetLocationKnown&&!rangerBlinded; }
 /** Ranger senses an invisible, non-hidden creature within 30 feet if not blinded or deafened. */
 public static boolean detect(String cls,int level,boolean invisible,boolean hidden,int distanceFeet,boolean blinded,boolean deafened) { return eligible(cls,level)&&invisible&&!hidden&&distanceFeet>=0&&distanceFeet<=30&&!blinded&&!deafened; }
}
