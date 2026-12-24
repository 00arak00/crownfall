package com.planet_ink.coffee_mud.Libraries;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWeaponMastery2024.Mastery;
public final class Crownfall5eGraze2024Test {
 private static int checks;
 private static void check(boolean ok){if(!ok)throw new AssertionError("Check "+(checks+1));checks++;}
 public static void main(String[] args){
  check(Crownfall5eGraze2024.damage(true,false,Mastery.GRAZE,4)==4);
  check(Crownfall5eGraze2024.damage(true,false,Mastery.GRAZE,1)==1);
  check(Crownfall5eGraze2024.damage(true,false,Mastery.GRAZE,0)==0);
  check(Crownfall5eGraze2024.damage(true,false,Mastery.GRAZE,-2)==0);
  check(Crownfall5eGraze2024.damage(false,false,Mastery.GRAZE,4)==0);
  check(Crownfall5eGraze2024.damage(true,true,Mastery.GRAZE,4)==0);
  check(Crownfall5eGraze2024.damage(true,false,null,4)==0);
  for(Mastery m:Mastery.values())if(m!=Mastery.GRAZE)check(Crownfall5eGraze2024.damage(true,false,m,4)==0);
  check(Crownfall5eGraze2024.capDamage(4,10)==4);
  check(Crownfall5eGraze2024.capDamage(4,2)==2);
  check(Crownfall5eGraze2024.capDamage(4,0)==0);
  check(Crownfall5eGraze2024.capDamage(4,-2)==0);
  check(Crownfall5eGraze2024.capDamage(0,5)==0);
  check(Crownfall5eGraze2024.capDamage(4,4)==4);
  System.out.println("Stage 86 Graze checks passed: "+checks);
 }
}
