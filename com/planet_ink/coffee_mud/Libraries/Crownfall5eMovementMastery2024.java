package com.planet_ink.coffee_mud.Libraries;
import java.util.Locale;
/** Pure range and movement policies for the 2024 Push and Slow masteries.
 * Crownfall maps one native combat range step to five feet. */
public final class Crownfall5eMovementMastery2024 {
 private Crownfall5eMovementMastery2024(){}
 public static final int FEET_PER_STEP=5, SLOW_FEET=10, BASE_SPEED_FEET=30;
 public static boolean eligibleSize(String size){
  if(size==null)return false;
  switch(size.trim().toUpperCase(Locale.ROOT)){
   case "TINY":case "SMALL":case "MEDIUM":case "LARGE":return true;
   default:return false;
  }
 }
 /** Unknown monster sizes deliberately do not qualify. Explicit builder metadata overrides race defaults. */
 public static boolean eligibleTarget(String sizeOverride,String raceID,boolean monster){
  if(sizeOverride!=null)return eligibleSize(sizeOverride);
  if(monster||raceID==null)return false;
  switch(raceID.toUpperCase(Locale.ROOT)){
   case "HUMAN":case "ELF":case "DWARF":case "HALFLING":case "GNOME":case "HALFELF":case "HALFORC":case "ORC":return true;
   default:return false;
  }
 }
 /** Never reduce distance or exceed room bounds. No forced movement in ambiguous encounters. */
 public static int pushedRange(int range,int roomMaximum,boolean eligible,boolean isolatedPair){
  if(!eligible||!isolatedPair||range<0||roomMaximum<=range)return range;
  return range+Math.min(10/FEET_PER_STEP,roomMaximum-range);
 }
 public static boolean slowApplies(boolean hit,boolean damage){return hit&&damage;}
 public static int movementSteps(int baseFeet,boolean slowed){
  return Math.max(0,Math.max(0,baseFeet)-(slowed?SLOW_FEET:0))/FEET_PER_STEP;
 }
 public static final class SlowBudget {
  private long expires=-1, hamstring=-1, movementWindow=-1;
  private int spent;
  public synchronized void refresh(long round){
   if(round<0)return;
   expires=Math.max(expires,round==Long.MAX_VALUE?round:round+1);
  }
  public synchronized void hamstring(long round){if(round>=0)hamstring=Math.max(hamstring,round);}
  public synchronized int penalty(long round){
   return penalty(round,false);
  }
  public synchronized int penalty(long round,boolean turnSlow){
   return penalty(round,turnSlow,false);
  }
  public synchronized int penalty(long round,boolean turnSlow,boolean turnHamstring){
   if(round<0)return 0;
   return (turnSlow||round<expires?SLOW_FEET:0)+(turnHamstring||round==hamstring?15:0);
  }
  public synchronized boolean active(long round){return penalty(round)>0;}
  private void reset(long round){if(movementWindow!=round){movementWindow=round;spent=0;}}
  public synchronized boolean allows(long round,int baseFeet){
   if(!active(round))return true;
   reset(round);return spent<Math.max(0,baseFeet-penalty(round))/FEET_PER_STEP;
  }
  public synchronized void record(long round){
   if(active(round)){reset(round);if(spent<Integer.MAX_VALUE)spent++;}
  }
 }
}
