package com.planet_ink.coffee_mud.Libraries;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Abilities.Misc.Crownfall5eSlowEffect2024;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.interfaces.Rideable;
/** Conservative bridge for native CoffeeMud combat distances. */
public final class Crownfall5eMobMovementMastery2024 {
 private static final String SIZE="CROWNFALL5E_SIZE:";
 private Crownfall5eMobMovementMastery2024(){}
 private static boolean present(MOB source,MOB target,Room r){
  return r!=null&&source!=null&&target!=null&&source!=target&&!source.amDead()&&!target.amDead()
   &&!source.amDestroyed()&&!target.amDestroyed()&&source.location()==r&&target.location()==r&&source.mayIFight(target);
 }
 private static boolean sizeEligible(MOB target){
  Tattoo t=target.findTattooStartsWith(SIZE);
  String size=t==null?null:t.getTattooName().substring(SIZE.length());
  return Crownfall5eMovementMastery2024.eligibleTarget(size,target.charStats().getMyRace().ID(),target.isMonster());
 }
 private static boolean mounted(MOB m){return m.riding()!=null||(m instanceof Rideable&&((Rideable)m).numRiders()>0);}
 private static boolean isolatedPair(MOB source,MOB target,Room room){
  if(!present(source,target,room)||source.getVictim()!=target||target.getVictim()!=source||mounted(source)||mounted(target)
    ||source.rangeToTarget()<0||source.rangeToTarget()!=target.rangeToTarget())return false;
  for(int i=0;i<room.numInhabitants();i++){
   MOB m=room.fetchInhabitant(i);
   if(m!=null&&m!=source&&m!=target&&(m.getVictim()==source||m.getVictim()==target))return false;
  }
  return true;
 }
 private static int shiftDestination(MOB m,int level,int steps){
  if(m==null)return -1;
  MOB target=m.getVictim(); Room room=m.location();
  if(!isolatedPair(m,target,room)||Crownfall5eMobTopple2024.prone(m))return -1;
  Ability slow=m.fetchEffect("Crownfall5eSlowEffect2024");
  int speed=(slow instanceof Crownfall5eSlowEffect2024 && ((Crownfall5eSlowEffect2024)slow).active())?20:30;
  int old=m.rangeToTarget();
  int next=Crownfall5eFighterTactics2024.shiftRange(level,old,room.maxRange(),steps,speed,true);
  return next==old?-1:next;
 }
 public static boolean canShift(MOB m,int level,int steps){return shiftDestination(m,level,steps)>=0;}
 public static void shift(MOB m,int level,int steps){
  int next=shiftDestination(m,level,steps); if(next<0){m.tell("Tactical Shift is no longer available.");return;}
  Room room=m.location(); MOB target=m.getVictim(); int old=m.rangeToTarget();
  CMMsg msg=CMClass.getMsg(m,target,null,CMMsg.MSG_OK_VISUAL,"<S-NAME> reposition(s) with Tactical Shift.");
  if(!room.okMessage(m,msg)||m.location()!=room||m.getVictim()!=target||m.rangeToTarget()!=old||shiftDestination(m,level,steps)!=next){m.tell("Tactical Shift was blocked; Second Wind still activated.");return;}
  m.setRangeToTarget(next);target.setRangeToTarget(next);m.recoverPhyStats();target.recoverPhyStats();room.send(m,msg);
 }
 private static void push(MOB source,MOB target,Weapon weapon,Room room){
  int old=source.rangeToTarget();
  int next=Crownfall5eMovementMastery2024.pushedRange(old,room.maxRange(),sizeEligible(target),isolatedPair(source,target,room));
  if(next==old)return;
  CMMsg msg=CMClass.getMsg(source,target,weapon,CMMsg.MSG_OK_VISUAL,"<S-NAME> push(es) <T-NAMESELF> away with weapon mastery.");
  if(!room.okMessage(source,msg))return;
  // Revalidate after listeners. Never move to another room or alter either combat victim.
  if(!isolatedPair(source,target,room)||source.rangeToTarget()!=old||!sizeEligible(target))return;
  next=Crownfall5eMovementMastery2024.pushedRange(old,room.maxRange(),true,true);
  if(next==old)return;
  source.setRangeToTarget(next);target.setRangeToTarget(next);
  source.recoverPhyStats();target.recoverPhyStats();
  room.send(source,msg);
 }
 private static void slow(MOB source,MOB target,Room room){
  synchronized(target){
   if(!present(source,target,room))return;
   Ability existing=target.fetchEffect("Crownfall5eSlowEffect2024");
   if(existing instanceof Crownfall5eSlowEffect2024){((Crownfall5eSlowEffect2024)existing).refresh();return;}
   if(existing!=null)return;
   Crownfall5eSlowEffect2024 effect=new Crownfall5eSlowEffect2024();
   effect.refresh();effect.setSavable(false);
   effect.startTickDown(source,target,100); // Real expiration is controlled by the shared combat clock.
   if(target.fetchEffect(effect.ID())!=null)target.tell("A weapon mastery Slow effect limits your combat movement.");
  }
 }
 public static void onHit(MOB source,MOB target,Weapon weapon,Crownfall5eWeaponMastery2024.Mastery mastery,boolean damaged){
  if(source==null||target==null||weapon==null)return;
  Room room=source.location();if(!present(source,target,room))return;
  if(mastery==Crownfall5eWeaponMastery2024.Mastery.PUSH)push(source,target,weapon,room);
  if(mastery==Crownfall5eWeaponMastery2024.Mastery.SLOW&&Crownfall5eMovementMastery2024.slowApplies(true,damaged))slow(source,target,room);
 }
}
