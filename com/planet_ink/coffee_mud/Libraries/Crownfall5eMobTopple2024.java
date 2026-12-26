package com.planet_ink.coffee_mud.Libraries;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Abilities.Misc.Crownfall5eProneEffect2024;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
/** Adapter for real delivered Topple hits. No extra hit or damage is generated. */
public final class Crownfall5eMobTopple2024 {
 private static final String ID="Crownfall5eProneEffect2024";
 private Crownfall5eMobTopple2024(){}
 private static Crownfall5eProneEffect2024 effect(MOB m){
  Ability a=m==null?null:m.fetchEffect(ID);return a instanceof Crownfall5eProneEffect2024?(Crownfall5eProneEffect2024)a:null;
 }
 public static boolean prone(MOB m){Crownfall5eProneEffect2024 a=effect(m);return a!=null&&a.prone();}
 public static String stand(MOB m){Crownfall5eProneEffect2024 a=effect(m);return a==null?"You are not prone.":a.stand(m);}
 /** Use only a known pair range. Native range 0 is adjacent; unknown range grants neither target modifier. */
 public static int range(MOB source,MOB target){
  if(source==null||target==null||source.location()==null||source.location()!=target.location())return -1;
  int a=source.getVictim()==target?source.rangeToTarget():-1;
  int b=target.getVictim()==source?target.rangeToTarget():-1;
  if(a>=0&&b>=0&&a!=b)return -1;
  return a>=0?a:b;
 }
 private static boolean present(MOB s,MOB t,Room room){return room!=null&&s!=null&&t!=null&&s!=t&&!s.amDead()&&!t.amDead()&&!s.amDestroyed()&&!t.amDestroyed()&&s.location()==room&&t.location()==room&&s.mayIFight(t)&&t.riding()==null&&Crownfall5eCharacterData.findByName(t,"CROWNFALL5E_IMMUNE:PRONE")==null;}
 public static void onHit(MOB source,MOB target,Weapon weapon,int attackModifier){
  Room room=source==null?null:source.location();
  if(!present(source,target,room)||weapon==null||prone(target))return;
  Crownfall5eCharacterData.Record attacker=Crownfall5eCharacterData.load(source),defender=Crownfall5eCharacterData.load(target);
  if(attacker.characterClass==null)return;
  int dc=Crownfall5eTopple2024.dc(attackModifier,Crownfall5eCombat.proficiencyBonus(attacker.level));
  int con=target.charStats().getStat(CharStats.STAT_CONSTITUTION);
  boolean prof=defender.characterClass!=null&&Crownfall5eCombat.classSavingThrowProficient(defender.characterClass.name(),Crownfall5eCombat.SavingThrow.CONSTITUTION);
  int bonus=Crownfall5eCombat.savingThrowBonus(con,defender.level,prof);
  int roll=Crownfall5eCombat.rollD20(false,Crownfall5eRecklessAttack.staggeredSave(target));
  if(!Crownfall5eTopple2024.failsSave(roll,bonus,dc)){target.tell("You resist Topple (Constitution save "+(roll+bonus)+" vs DC "+dc+").");return;}
  CMMsg msg=CMClass.getMsg(source,target,weapon,CMMsg.MSG_OK_VISUAL,"<S-NAME> knock(s) <T-NAMESELF> prone with weapon mastery!");
  if(!room.okMessage(source,msg))return;
  synchronized(target){
   if(!present(source,target,room)||prone(target))return;
   Crownfall5eProneEffect2024 existing=effect(target);
   if(existing!=null)existing.fall();
   else if(target.fetchEffect(ID)==null){
    Crownfall5eProneEffect2024 applied=new Crownfall5eProneEffect2024();applied.fall();applied.setSavable(false);
    applied.startTickDown(source,target,Integer.MAX_VALUE);
   }
  }
  if(prone(target)&&present(source,target,room))room.send(source,msg);
 }
}
