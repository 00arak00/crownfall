package com.planet_ink.coffee_mud.Libraries;
/** Rules and monotonic combat-window gate for Cleave. */
public final class Crownfall5eCleave2024 {
 private Crownfall5eCleave2024(){}
 public static boolean eligible(boolean hit, boolean mastered, boolean melee, boolean secondaryEligible, boolean secondaryAttack){
  return hit&&mastered&&melee&&secondaryEligible&&!secondaryAttack;
 }
 public static int damageModifier(int modifier){return Math.min(0,modifier);}
 public static final class Gate {
  private long last=Long.MIN_VALUE;
  public synchronized boolean claim(long window){if(window<=last)return false;last=window;return true;}
 }
}
