package com.planet_ink.coffee_mud.Libraries;
/** Pure Topple save and Prone movement rules. Range zero is native melee adjacency. */
public final class Crownfall5eTopple2024 {
 private Crownfall5eTopple2024(){}
 public static int dc(int attackModifier,int proficiency){return 8+attackModifier+proficiency;}
 public static boolean failsSave(int d20,int saveBonus,int dc){
  if(d20<1||d20>20)throw new IllegalArgumentException("Invalid d20");
  return (long)d20+saveBonus<dc;
 }
 public static boolean attackAdvantage(boolean defenderProne,int range){return defenderProne&&range==0;}
 public static boolean attackDisadvantage(boolean attackerProne,boolean defenderProne,int range){return attackerProne||(defenderProne&&range>0);}
 /** Tracks movement from the moment this effect is applied, using provisional six-second windows.
  * Standing leaves the spent movement in place until the next window. */
 public static final class Budget {
  private long window=-1, fellAt=-1;
  private int spent;
  private boolean prone;
  private void update(long round){if(window!=round){window=round;spent=0;}}
  public synchronized void fall(long round){update(round);if(!prone){prone=true;fellAt=round;}}
  public synchronized boolean prone(){return prone;}
  public synchronized void rise(){prone=false;}
  public synchronized boolean npcMayStand(long round){return prone&&round>fellAt;}
  public synchronized boolean allowsStep(long round,int speed){if(expired(round))return true;update(round);return speed>0&&spent+(prone?10:5)<=speed;}
  public synchronized void recordStep(long round){if(expired(round))return;update(round);spent+=prone?10:5;}
  public synchronized boolean stand(long round,int speed){
   update(round);if(!prone||speed<=0||spent+speed/2>speed)return false;
   spent+=speed/2;prone=false;return true;
  }
  public synchronized boolean expired(long round){return !prone&&window!=round;}
 }
}
