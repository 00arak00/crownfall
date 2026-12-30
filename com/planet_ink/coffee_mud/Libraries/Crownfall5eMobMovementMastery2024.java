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
 static boolean sizeEligible(MOB target){
  Tattoo t=Crownfall5eCharacterData.findByName(target,SIZE);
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
 static boolean canPullTogether(MOB source,MOB target){
  return Crownfall5eMobTopple2024.range(source,target)==0 || isolatedPair(source,target,source.location());
 }
 static boolean pullTogether(MOB source,MOB target){
  Room room=source.location();
  if(room==null||!canPullTogether(source,target))return false;
  CMMsg msg=CMClass.getMsg(source,target,null,CMMsg.MSG_OK_VISUAL,"Spectral branches teleport <T-NAME> beside <S-NAME>.");
  if(!room.okMessage(source,msg)||msg.target()!=target||!canPullTogether(source,target))return false;
  if(Crownfall5eMobTopple2024.range(source,target)>0)reposition(source,target,0);
  room.send(source,msg);
  return true;
 }
 private static int shiftDestination(MOB m,int level,int steps){
  if(m==null)return -1;
  MOB target=m.getVictim(); Room room=m.location();
  if(!isolatedPair(m,target,room)||Crownfall5eMobTopple2024.prone(m))return -1;
  int speed=Crownfall5eSlowEffect2024.speed(m);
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
 static void repel(MOB source,MOB target){
  push(source,target,null,source.location(),"<S-NAME> push(es) <T-NAMESELF> away with Repelling Blast.",true);
 }
 public static void thunderwave(MOB source,MOB target){
  push(source,target,null,source.location(),"<T-NAME> is pushed away by Thunderwave.",false);
 }
 private static void push(MOB source,MOB target,Weapon weapon,Room room,String message,boolean sizeBound){
  if(room==null)return;
  int old=source.rangeToTarget();
  int next=Crownfall5eMovementMastery2024.pushedRange(old,room.maxRange(),!sizeBound||sizeEligible(target),isolatedPair(source,target,room));
  if(next==old)return;
  CMMsg msg=CMClass.getMsg(source,target,weapon,CMMsg.MSG_OK_VISUAL,message);
  if(!room.okMessage(source,msg))return;
  // Revalidate after listeners. Never move to another room or alter either combat victim.
  if(!isolatedPair(source,target,room)||source.rangeToTarget()!=old||(sizeBound&&!sizeEligible(target)))return;
  next=Crownfall5eMovementMastery2024.pushedRange(old,room.maxRange(),true,true);
  if(next==old)return;
  source.setRangeToTarget(next);target.setRangeToTarget(next);
  source.recoverPhyStats();target.recoverPhyStats();
  room.send(source,msg);
 }
 public static void rayOfFrost(MOB source,MOB target){
  synchronized(target){
   if(!present(source,target,source.location()))return;
   Ability existing=target.fetchEffect("Crownfall5eSlowEffect2024");
   if(existing!=null && !(existing instanceof Crownfall5eSlowEffect2024))return;
   Crownfall5eSlowEffect2024 effect=existing==null?new Crownfall5eSlowEffect2024():(Crownfall5eSlowEffect2024)existing;
   effect.rayOfFrost(Crownfall5eInitiative.masteryBoundary(source,false));
   if(existing==null){
    effect.setSavable(false);
    effect.startTickDown(source,target,Crownfall5eInitiative.enrolled(source)?Integer.MAX_VALUE:100);
   }
   if(target.fetchEffect(effect.ID())!=null)target.tell("Ray of Frost reduces your speed by 10 feet.");
  }
 }
 /** Apply the existing movement budget to Hamstring Blow. */
 static void hamstring(MOB source,MOB target,long window){
  if(window==Crownfall5eActiveFeatures.round())reduceSpeed(source,target,source.location(),window);
 }
 private static void reduceSpeed(MOB source,MOB target,Room room,long hamstringWindow){
  synchronized(target){
   if(!present(source,target,room))return;
   Ability existing=target.fetchEffect("Crownfall5eSlowEffect2024");
   if(existing!=null && !(existing instanceof Crownfall5eSlowEffect2024))return;
   Crownfall5eSlowEffect2024 effect=existing==null?new Crownfall5eSlowEffect2024():(Crownfall5eSlowEffect2024)existing;
   if(hamstringWindow>=0)effect.hamstring(hamstringWindow,Crownfall5eInitiative.masteryBoundary(source,false));
   else effect.refresh(Crownfall5eInitiative.masteryBoundary(source,false));
   if(existing==null){
    effect.setSavable(false);
    effect.startTickDown(source,target,hamstringWindow<0 && Crownfall5eInitiative.enrolled(source)?Integer.MAX_VALUE:100);
   }
   if(target.fetchEffect(effect.ID())!=null)
    target.tell(hamstringWindow>=0?"Hamstring Blow reduces your speed by 15 feet.":"Weapon mastery Slow limits your movement.");
  }
 }
 static void battleMasterPush(MOB source,MOB target){
  Room room=source.location();
  if(!isolatedPair(source,target,room)||!sizeEligible(target))return;
  int old=source.rangeToTarget();
  int pushed=Math.min(old+3,room.maxRange());
  if(pushed<=old)return;
  CMMsg msg=CMClass.getMsg(source,target,null,CMMsg.MSG_OK_VISUAL,"<S-NAME> drive(s) <T-NAMESELF> back with Pushing Attack.");
  if(!room.okMessage(source,msg)||!isolatedPair(source,target,room)||!sizeEligible(target)||source.rangeToTarget()!=old||room.maxRange()<pushed)return;
  reposition(source,target,pushed);
  room.send(source,msg);
 }
 /** Forced displacement and optional pursuit are separate, vetoable room events. */
 static void forceful(MOB source,MOB target,int steps){
  Room room=source.location();
  if(!isolatedPair(source,target,room))return;
  int old=source.rangeToTarget();
  int pushed=Crownfall5eBrutalStrike2024.push(old,room.maxRange());
  if(pushed==old)return;
  CMMsg push=CMClass.getMsg(source,target,null,CMMsg.MSG_OK_VISUAL,"<S-NAME> drive(s) <T-NAMESELF> back with Forceful Blow!");
  if(!room.okMessage(source,push)||!isolatedPair(source,target,room)||source.rangeToTarget()!=old||room.maxRange()<pushed)return;
  reposition(source,target,pushed);
  room.send(source,push);
  if(steps<=0||!isolatedPair(source,target,room)||source.rangeToTarget()!=pushed||Crownfall5eMobTopple2024.prone(source))return;
  int next=Crownfall5eBrutalStrike2024.follow(pushed,steps,Crownfall5eSlowEffect2024.speed(source));
  if(next==pushed)return;
  CMMsg follow=CMClass.getMsg(source,target,null,CMMsg.MSG_OK_VISUAL,"<S-NAME> follow(s) <T-NAMESELF> after the blow.");
  if(!room.okMessage(source,follow)||!isolatedPair(source,target,room)||source.rangeToTarget()!=pushed
    ||Crownfall5eMobTopple2024.prone(source)||next!=Crownfall5eBrutalStrike2024.follow(pushed,steps,Crownfall5eSlowEffect2024.speed(source)))return;
  reposition(source,target,next);
  room.send(source,follow);
 }
 private static void reposition(MOB source,MOB target,int range){
  source.setRangeToTarget(range);target.setRangeToTarget(range);
  source.recoverPhyStats();target.recoverPhyStats();
 }
 public static void onHit(MOB source,MOB target,Weapon weapon,Crownfall5eWeaponMastery2024.Mastery mastery,boolean damaged){
  if(source==null||target==null||weapon==null)return;
  Room room=source.location();if(!present(source,target,room))return;
  if(mastery==Crownfall5eWeaponMastery2024.Mastery.PUSH)push(source,target,weapon,room,"<S-NAME> push(es) <T-NAMESELF> away with weapon mastery.",true);
  if(mastery==Crownfall5eWeaponMastery2024.Mastery.SLOW&&Crownfall5eMovementMastery2024.slowApplies(true,damaged))reduceSpeed(source,target,room,-1);
 }
}
