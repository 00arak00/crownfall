package com.planet_ink.coffee_mud.Libraries;
/** Pure 2024 Fighter tactical rules. */
public final class Crownfall5eFighterTactics2024 {
 private Crownfall5eFighterTactics2024() {}
 public static boolean mindEligible(int level,int total,int dc,int uses) {
  return level>=2 && level<=20 && total<dc && uses>0;
 }
 public static boolean mindSucceeds(int total,int dc,int d10) {
  return total<dc && d10>=1 && d10<=10 && (long)total+d10>=dc;
 }
 public static int shiftRange(int level,int range,int max,int steps,int speedFeet,boolean isolated) {
  if(level<5||level>20||!isolated||range<0||range>max||steps==0||Math.abs((long)steps)>Math.max(0,speedFeet)/10) return range;
  long next=(long)range+steps;
  return next<0||next>max?range:(int)next;
 }
}
