package com.planet_ink.coffee_mud.Libraries;
/** Conservative melee Light/Nick eligibility and a shared once-per-window gate. */
public final class Crownfall5eNick2024 {
 private Crownfall5eNick2024(){}
 public static boolean light(String id){
  String w=Crownfall5eMasteryChoices2024.canonical(id);
  return w.equals("DAGGER")||w.equals("HANDAXE")||w.equals("LIGHT HAMMER")||w.equals("SICKLE")||w.equals("SCIMITAR")||w.equals("SHORTSWORD")||w.equals("CLUB");
 }
 public static boolean eligible(String first,String second,boolean different,boolean secondMasteredNick,boolean nested){
  return different&&!nested&&light(first)&&light(second)&&secondMasteredNick;
 }
 public static int damageModifier(int modifier,boolean twoWeaponStyle){return twoWeaponStyle?modifier:Math.min(0,modifier);}
 public static final class Gate {
  private long last=Long.MIN_VALUE;
  public synchronized boolean claim(long window){if(window<=last)return false;last=window;return true;}
 }
}
