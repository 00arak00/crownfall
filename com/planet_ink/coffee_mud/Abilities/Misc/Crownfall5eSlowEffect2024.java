package com.planet_ink.coffee_mud.Abilities.Misc;
import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.core.interfaces.Environmental;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.interfaces.Tickable;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eActiveFeatures;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMovementMastery2024;
/** Temporary effect limiting native in-room combat advances/retreats, not attack rate. */
public class Crownfall5eSlowEffect2024 extends StdAbility {
 private final Crownfall5eMovementMastery2024.SlowBudget budget=new Crownfall5eMovementMastery2024.SlowBudget();
 @Override public String ID(){return "Crownfall5eSlowEffect2024";}
 @Override public String name(){return "Weapon Mastery: Slow";}
 @Override public String displayText(){return active()?"(Movement reduced by "+budget.penalty(Crownfall5eActiveFeatures.round())+" feet)":"";}
 @Override protected int canAffectCode(){return Ability.CAN_MOBS;}
 @Override protected int canTargetCode(){return 0;}
 public boolean active(){return budget.active(Crownfall5eActiveFeatures.round());}
 public void refresh(){budget.refresh(Crownfall5eActiveFeatures.round());}
 public void hamstring(long window){budget.hamstring(window);}
 public static int speed(MOB mob){
  Ability effect=mob.fetchEffect("Crownfall5eSlowEffect2024");
  int penalty=effect instanceof Crownfall5eSlowEffect2024
   ?((Crownfall5eSlowEffect2024)effect).budget.penalty(Crownfall5eActiveFeatures.round()):0;
  return Math.max(0,Crownfall5eMovementMastery2024.BASE_SPEED_FEET-penalty);
 }
 private boolean movement(CMMsg msg){
  return affected==msg.source() && (msg.sourceMinor()==CMMsg.TYP_ADVANCE||msg.sourceMinor()==CMMsg.TYP_RETREAT);
 }
 @Override public boolean okMessage(Environmental host,CMMsg msg){
  if(!super.okMessage(host,msg))return false;
  if(movement(msg)&&!budget.allows(Crownfall5eActiveFeatures.round(),Crownfall5eMovementMastery2024.BASE_SPEED_FEET)){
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
  if(!budget.active(Crownfall5eActiveFeatures.round())){unInvoke();return false;}
  return true;
 }
}
