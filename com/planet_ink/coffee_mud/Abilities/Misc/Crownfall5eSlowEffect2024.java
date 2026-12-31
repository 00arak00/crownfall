package com.planet_ink.coffee_mud.Abilities.Misc;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.core.interfaces.Environmental;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.interfaces.Tickable;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eActiveFeatures;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eBarbarian2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMovementMastery2024;
/** Temporary effect limiting native in-room combat advances/retreats, not attack rate. */
public class Crownfall5eSlowEffect2024 extends StdAbility {
 private final Crownfall5eMovementMastery2024.SlowBudget budget=new Crownfall5eMovementMastery2024.SlowBudget();
 private final List<BooleanSupplier> turnExpiries=new ArrayList<>();
 private BooleanSupplier hamstringExpiry;
 private BooleanSupplier frostExpiry;
 @Override public String ID(){return "Crownfall5eSlowEffect2024";}
 @Override public String name(){return "Weapon Mastery: Slow";}
 @Override public String displayText(){int feet=penalty();return feet>0?"(Movement reduced by "+feet+" feet)":"";}
 @Override protected int canAffectCode(){return Ability.CAN_MOBS;}
 @Override protected int canTargetCode(){return 0;}
 public boolean active(){return penalty()>0;}
 public void refresh(){budget.refresh(Crownfall5eActiveFeatures.round());}
 public synchronized void refresh(BooleanSupplier expiry){
  if(expiry==null)refresh();
  else {turnExpiries.removeIf(test->!test.getAsBoolean());turnExpiries.add(expiry);}
 }
 public synchronized void rayOfFrost(BooleanSupplier expiry){
  final long until=Crownfall5eActiveFeatures.round()+1;
  frostExpiry=expiry==null?()->Crownfall5eActiveFeatures.round()<until:expiry;
 }
 private synchronized int frostPenalty(){return frostExpiry!=null && frostExpiry.getAsBoolean()?10:0;}
 private synchronized int penalty(){
  turnExpiries.removeIf(test->!test.getAsBoolean());
  return frostPenalty()+budget.penalty(Crownfall5eActiveFeatures.round(),!turnExpiries.isEmpty(),
   hamstringExpiry!=null && hamstringExpiry.getAsBoolean());
 }
 public void hamstring(long window){budget.hamstring(window);}
 public synchronized void hamstring(long window,BooleanSupplier boundary){
  hamstringExpiry=boundary;
  if(boundary==null) hamstring(window);
 }
 public static int speed(MOB mob){
  Ability effect=mob.fetchEffect("Crownfall5eSlowEffect2024");
  int penalty=effect instanceof Crownfall5eSlowEffect2024
   ?((Crownfall5eSlowEffect2024)effect).penalty():0;
  return com.planet_ink.coffee_mud.Libraries.Crownfall5eMartialConditions.speed(mob,Math.max(0,baseSpeed(mob)-penalty));
 }
 private static int baseSpeed(MOB mob){if(com.planet_ink.coffee_mud.Libraries.Crownfall5eDraconic2024.flying(mob))return 60; final int walking=com.planet_ink.coffee_mud.Libraries.Crownfall5eWildShape.speed(mob,Crownfall5eMovementMastery2024.BASE_SPEED_FEET+Crownfall5eBarbarian2024.speedBonus(mob)+com.planet_ink.coffee_mud.Libraries.Crownfall5eMonk2024.speedBonus(mob)+com.planet_ink.coffee_mud.Libraries.Crownfall5eRanger2024.speedBonus(mob)+com.planet_ink.coffee_mud.Libraries.Crownfall5eElements2024.speedBonus(mob));
  return com.planet_ink.coffee_mud.Libraries.Crownfall5eAberrant2024.aquatic(mob) && mob.location()!=null
   && com.planet_ink.coffee_mud.core.CMLib.flags().isWateryRoom(mob.location())?2*walking:walking;}
 private boolean movement(CMMsg msg){
  return affected==msg.source() && !Crownfall5eInitiative.enrolled(msg.source())
   && (msg.sourceMinor()==CMMsg.TYP_ADVANCE||msg.sourceMinor()==CMMsg.TYP_RETREAT);
 }
 @Override public boolean okMessage(Environmental host,CMMsg msg){
  if(!super.okMessage(host,msg))return false;
  if(movement(msg)&&!budget.allows(Crownfall5eActiveFeatures.round(),Math.max(0,baseSpeed(msg.source())-frostPenalty()))){
   msg.source().tell("Your slowed movement allowance is exhausted for this combat window.");return false;
  }
  return true;
 }
 @Override public void executeMsg(Environmental host,CMMsg msg){
  super.executeMsg(host,msg);
  if(movement(msg))budget.record(Crownfall5eActiveFeatures.round());
 }
 @Override public boolean tick(Tickable ticking,int tickID){
  if(!super.tick(ticking,tickID))return false;
  if(!active()){unInvoke();return false;}
  return true;
 }
}
