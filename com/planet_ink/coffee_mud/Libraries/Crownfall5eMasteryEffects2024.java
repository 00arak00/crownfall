package com.planet_ink.coffee_mud.Libraries;
import java.util.*;
/** Transient Sap/Vex tokens. Weak keys prevent holding discarded characters alive.
 * Caller supplies the same monotonic round clock for all actors. */
public final class Crownfall5eMasteryEffects2024<T> {
 private final Map<T,Long> sap=new WeakHashMap<T,Long>();
 private final Map<T,Map<T,Long>> vex=new WeakHashMap<T,Map<T,Long>>();
 public static final class Roll {
  public final boolean advantage,disadvantage;
  private Roll(boolean a,boolean d){advantage=a;disadvantage=d;}
 }
 public synchronized void onHit(T source,T target,Crownfall5eWeaponMastery2024.Mastery m,boolean dealtDamage,long round){
  if(source==null||target==null||source==target||round<0)return;
  if(m==Crownfall5eWeaponMastery2024.Mastery.SAP){
   Long old=sap.get(target); sap.put(target,Long.valueOf(Math.max(old==null?0:old.longValue(),round+1)));
  }
  if(m==Crownfall5eWeaponMastery2024.Mastery.VEX&&dealtDamage){
   Map<T,Long> targets=vex.get(source);
   if(targets==null){targets=new WeakHashMap<T,Long>();vex.put(source,targets);}
   targets.put(target,Long.valueOf(round+2));
  }
 }
 public synchronized Roll consume(T source,T target,long round){
  if(source==null||target==null||round<0)return new Roll(false,false);
  Long d=sap.remove(source);
  Map<T,Long> targets=vex.get(source);
  Long a=targets==null?null:targets.remove(target);
  if(targets!=null){targets.values().removeIf(e->e.longValue()<=round);if(targets.isEmpty())vex.remove(source);}
  return new Roll(a!=null&&round<a.longValue(),d!=null&&round<d.longValue());
 }
 public synchronized void clear(T actor){
  sap.remove(actor);vex.remove(actor);
  for(Map<T,Long> targets:vex.values())targets.remove(actor);
 }
}
