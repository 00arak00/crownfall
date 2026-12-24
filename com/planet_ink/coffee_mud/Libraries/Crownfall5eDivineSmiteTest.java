package com.planet_ink.coffee_mud.Libraries;
public class Crownfall5eDivineSmiteTest
{
 private static int checks=0;
 private static void check(boolean ok,String message){checks++;if(!ok)throw new RuntimeException(message);}
 public static void main(String[] args){
  check(Crownfall5eDivineSmite.diceCount(1)==2,"1st-level slot deals 2d8");
  check(Crownfall5eDivineSmite.diceCount(2)==3,"2nd-level slot deals 3d8");
  check(Crownfall5eDivineSmite.diceCount(4)==5,"4th-level slot caps at 5d8");
  check(Crownfall5eDivineSmite.diceCount(9)==5,"higher slots remain capped at 5d8");
  check(Crownfall5eDivineSmite.diceCount(1,true)==3,"1st-level smite adds a die against undead or fiends");
  check(Crownfall5eDivineSmite.diceCount(4,true)==6,"special-target bonus is added after the normal 5d8 cap");
  check(Crownfall5eDivineSmite.diceCount(9,true)==6,"higher-level smite against special target is 6d8");
  check(Crownfall5eDivineSmite.damageFromRoll(1,9,false)==9,"normal smite preserves rolled damage");
  check(Crownfall5eDivineSmite.damageFromRoll(1,9,true)==18,"critical hit doubles smite dice damage");
  check(Crownfall5eDivineSmite.damageFromRoll(1,-2,false)==0,"negative damage is clamped");
  System.out.println("Crownfall5eDivineSmiteTest: "+checks+" assertions passed.");
 }
}
