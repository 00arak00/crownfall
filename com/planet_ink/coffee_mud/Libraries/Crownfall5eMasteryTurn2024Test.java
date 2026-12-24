package com.planet_ink.coffee_mud.Libraries;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWeaponMastery2024.Mastery;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWeaponMastery2024.Trigger;
public class Crownfall5eMasteryTurn2024Test {
 private static int tests=0;
 private static void check(boolean ok){tests++;if(!ok)throw new AssertionError("Check "+tests);}
 public static void main(String[] args){
  Crownfall5eMasteryTurn2024 turn=new Crownfall5eMasteryTurn2024();
  check(!turn.attempt(Mastery.SLOW,Trigger.HIT,false,3,true,"a",false,false).allowed);
  check(turn.attempt(Mastery.SLOW,Trigger.HIT,true,3,true,"a",false,false).allowed);
  check(!turn.attempt(Mastery.SLOW,Trigger.HIT,true,3,true,"a",false,false).allowed);
  check(turn.attempt(Mastery.SLOW,Trigger.HIT,true,3,true,"b",false,false).allowed);
  check(!turn.attempt(Mastery.CLEAVE,Trigger.HIT,true,3,true,"a",false,false).allowed);
  check(turn.attempt(Mastery.CLEAVE,Trigger.HIT,true,3,true,"a",true,false).allowed);
  check(!turn.attempt(Mastery.CLEAVE,Trigger.HIT,true,3,true,"a",true,false).allowed);
  check(!turn.attempt(Mastery.NICK,Trigger.MISS,true,3,true,"a",false,false).allowed);
  check(turn.attempt(Mastery.NICK,Trigger.MISS,true,3,true,"a",false,true).allowed);
  check(!turn.attempt(Mastery.NICK,Trigger.HIT,true,3,true,"a",false,true).allowed);
  turn.beginTurn();
  check(turn.attempt(Mastery.SLOW,Trigger.HIT,true,3,true,"a",false,false).allowed);
  check(turn.attempt(Mastery.CLEAVE,Trigger.HIT,true,3,true,"a",true,false).allowed);
  check(turn.attempt(Mastery.NICK,Trigger.MISS,true,3,true,"a",false,true).allowed);
  check(turn.attempt(Mastery.GRAZE,Trigger.MISS,true,3,true,"a",false,false).outcome.automaticDamage==3);
  check(turn.attempt(Mastery.GRAZE,Trigger.HIT,true,3,true,"a",false,false).outcome.automaticDamage==0);
  check(!turn.attempt(Mastery.SLOW,Trigger.HIT,true,3,true,"",false,false).allowed);
  System.out.println("Stage 78: "+tests+" checks passed");
 }
}
