package com.planet_ink.coffee_mud.Abilities.Misc;
import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.interfaces.Environmental;
import com.planet_ink.coffee_mud.core.interfaces.Tickable;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eActiveFeatures;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eTopple2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMovementMastery2024;
/** Separate Crownfall condition; native sitting is not used because combat auto-stands targets. */
public class Crownfall5eProneEffect2024 extends StdAbility {
 private final Crownfall5eTopple2024.Budget budget=new Crownfall5eTopple2024.Budget();
 @Override public String ID(){return "Crownfall5eProneEffect2024";}
 @Override public String name(){return "Prone (2024)";}
 @Override public String displayText(){return prone()?"(Prone)":"";}
 @Override protected int canAffectCode(){return Ability.CAN_MOBS;}
 @Override protected int canTargetCode(){return 0;}
 public boolean prone(){return budget.prone();}
 public void fall(){budget.fall(Crownfall5eActiveFeatures.round());}
 private int speed(MOB mob){
  Ability slow=mob.fetchEffect("Crownfall5eSlowEffect2024");
  return Crownfall5eMovementMastery2024.BASE_SPEED_FEET-((slow instanceof Crownfall5eSlowEffect2024&&((Crownfall5eSlowEffect2024)slow).active())?10:0);
 }
 public String stand(MOB mob){
  if(!prone())return "You are not prone.";
  if(!CMLib.flags().isAliveAwakeMobile(mob,true)||mob.riding()!=null)return "You cannot stand right now.";
  if(!budget.stand(Crownfall5eActiveFeatures.round(),speed(mob)))return "You need more movement to stand.";
  return "You stand up, spending half your movement speed.";
 }
 private boolean movement(CMMsg msg){return affected==msg.source()&&(msg.sourceMinor()==CMMsg.TYP_ADVANCE||msg.sourceMinor()==CMMsg.TYP_RETREAT);}
 @Override public boolean okMessage(Environmental host,CMMsg msg){
  if(!super.okMessage(host,msg))return false;
  if(movement(msg)&&!budget.allowsStep(Crownfall5eActiveFeatures.round(),speed(msg.source()))){msg.source().tell("You have insufficient movement remaining.");return false;}
  return true;
 }
 @Override public void executeMsg(Environmental host,CMMsg msg){super.executeMsg(host,msg);if(movement(msg))budget.recordStep(Crownfall5eActiveFeatures.round());}
 @Override public boolean tick(Tickable ticking,int tickID){
  if(!super.tick(ticking,tickID))return false;
  if(!(affected instanceof MOB)){unInvoke();return false;}
  MOB mob=(MOB)affected;
  if(mob.amDead()||mob.amDestroyed()){unInvoke();return false;}
  long round=Crownfall5eActiveFeatures.round();
  if(mob.isMonster()&&budget.npcMayStand(round)&&CMLib.flags().isAliveAwakeMobile(mob,true)&&mob.riding()==null)budget.stand(round,speed(mob));
  if(budget.expired(round)){unInvoke();return false;}
  return true;
 }
}
