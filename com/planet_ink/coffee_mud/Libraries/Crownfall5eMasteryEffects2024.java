package com.planet_ink.coffee_mud.Libraries;
import java.util.*;
import java.util.function.BooleanSupplier;
/** Transient Sap/Vex tokens. Weak keys prevent holding discarded characters alive.
 * Caller supplies the same monotonic round clock for all actors. */
public final class Crownfall5eMasteryEffects2024<T> {
 private final Map<T,Map<T,Expiry>> sap=new WeakHashMap<T,Map<T,Expiry>>();
 private final Map<T,Map<T,Expiry>> vex=new WeakHashMap<T,Map<T,Expiry>>();
 private static final class Expiry {
  final long legacyRound;
  final BooleanSupplier boundary;
  Expiry(long legacyRound,BooleanSupplier boundary){this.legacyRound=legacyRound;this.boundary=boundary;}
  boolean active(long round){return boundary==null?round<legacyRound:boundary.getAsBoolean();}
 }
 public static final class Roll {
  public final boolean advantage,disadvantage;
  private Roll(boolean a,boolean d){advantage=a;disadvantage=d;}
 }
 public synchronized void onHit(T source,T target,Crownfall5eWeaponMastery2024.Mastery m,boolean dealtDamage,long round){
  onHit(source,target,m,dealtDamage,round,null);
 }
 synchronized void onHit(T source,T target,Crownfall5eWeaponMastery2024.Mastery m,boolean dealtDamage,long round,BooleanSupplier boundary){
  if(source==null||target==null||source==target||round<0)return;
  if(m==Crownfall5eWeaponMastery2024.Mastery.SAP){
   final Map<T,Expiry> effects=sap.computeIfAbsent(target,key->new WeakHashMap<T,Expiry>());
   effects.values().removeIf(effect->!effect.active(round));
   effects.put(source,new Expiry(round+1,boundary));
  }
  if(m==Crownfall5eWeaponMastery2024.Mastery.VEX&&dealtDamage){
   vex.computeIfAbsent(source,key->new WeakHashMap<T,Expiry>()).put(target,new Expiry(round+2,boundary));
  }
 }
 public synchronized Roll consume(T source,T target,long round){
  if(source==null||target==null||round<0)return new Roll(false,false);
  Map<T,Expiry> sources=sap.remove(source);
  Map<T,Expiry> targets=vex.get(source);
  Expiry a=targets==null?null:targets.remove(target);
  if(targets!=null){targets.values().removeIf(e->!e.active(round));if(targets.isEmpty())vex.remove(source);}
  return new Roll(a!=null&&a.active(round),sources!=null&&sources.values().stream().anyMatch(e->e.active(round)));
 }
 public synchronized void clear(T actor){
  sap.remove(actor);vex.remove(actor);
  for(Map<T,Expiry> targets:vex.values())targets.remove(actor);
  for(Map<T,Expiry> sources:sap.values())sources.remove(actor);
 }
}
