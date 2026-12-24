package com.planet_ink.coffee_mud.Libraries;
import static com.planet_ink.coffee_mud.Libraries.Crownfall5eWeaponMastery2024.Mastery.*;
public class Crownfall5eTacticalMaster2024Test {
 public static void main(String[] args){
  int count=0;
  for(Crownfall5eWeaponMastery2024.Mastery original:Crownfall5eWeaponMastery2024.Mastery.values()){
   for(Crownfall5eWeaponMastery2024.Mastery requested:Crownfall5eWeaponMastery2024.Mastery.values()){
    check(Crownfall5eWeaponMastery2024.tacticalProperty("Fighter",9,original,requested)==((requested==PUSH||requested==SAP||requested==SLOW)?requested:original));count++;
    check(Crownfall5eWeaponMastery2024.tacticalProperty("Fighter",8,original,requested)==original);count++;
    check(Crownfall5eWeaponMastery2024.tacticalProperty("Rogue",20,original,requested)==original);count++;
    check(Crownfall5eWeaponMastery2024.tacticalProperty("Fighter",20,null,requested)==null);count++;
   }
   check(Crownfall5eWeaponMastery2024.tacticalProperty("Fighter",20,original,null)==original);count++;
  }
  System.out.println(count+" Tactical Master checks passed");
 }
 private static void check(boolean b){if(!b)throw new AssertionError();}
}
