package com.planet_ink.coffee_mud.Libraries;
import java.lang.reflect.Proxy;
import java.util.*;
import com.planet_ink.coffee_mud.Common.DefaultTattoo;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWeaponMastery2024.Mastery;
public final class Crownfall5eMasteryIntegration2024Test {
 private static int checks;
 private static void check(boolean b){if(!b)throw new AssertionError("Check "+(checks+1));checks++;}
 public static void main(String[] args){
  check(Crownfall5eMasteryChoices2024.limit("Fighter",1)==3);
  check(Crownfall5eMasteryChoices2024.limit("Fighter",4)==4);
  check(Crownfall5eMasteryChoices2024.limit("Fighter",10)==5);
  check(Crownfall5eMasteryChoices2024.limit("Fighter",16)==6);
  check(Crownfall5eMasteryChoices2024.limit("Barbarian",1)==2);
  check(Crownfall5eMasteryChoices2024.limit("Barbarian",4)==3);
  check(Crownfall5eMasteryChoices2024.limit("Barbarian",10)==4);
  check(Crownfall5eMasteryChoices2024.limit("Paladin",20)==2);
  check(Crownfall5eMasteryChoices2024.limit("Ranger",20)==2);
  check(Crownfall5eMasteryChoices2024.limit("Rogue",20)==2);
  check(Crownfall5eMasteryChoices2024.limit("Wizard",20)==0);
  check(Crownfall5eMasteryChoices2024.limit("Fighter",0)==0);
  check(Crownfall5eMasteryChoices2024.limit("Fighter",21)==0);
  check(Crownfall5eMasteryChoices2024.eligible("Barbarian",1,"Handaxe"));
  check(!Crownfall5eMasteryChoices2024.eligible("Barbarian",1,"Shortbow"));
  check(Crownfall5eMasteryChoices2024.eligible("Rogue",1,"HandCrossbow"));
  check(Crownfall5eMasteryChoices2024.eligible("Rogue",1,"Mace"));
  check(!Crownfall5eMasteryChoices2024.eligible("Rogue",1,"Longsword"));
  check(!Crownfall5eMasteryChoices2024.eligible("Fighter",1,"StdWeapon"));
  check(Crownfall5eMasteryChoices2024.canonical("TwoHandedSword").equals("GREATSWORD"));
  check(Crownfall5eMasteryChoices2024.canonical("light-hammer").equals("LIGHT HAMMER"));
  Set<String> chosen=new HashSet<String>(Arrays.asList("MACE","RAPIER"));
  check(!Crownfall5eMasteryChoices2024.canAdd("Fighter",1,chosen,"Mace"));
  check(Crownfall5eMasteryChoices2024.canAdd("Fighter",1,chosen,"Longsword"));
  check(!Crownfall5eMasteryChoices2024.canAdd("Paladin",1,chosen,"Longsword"));
  Crownfall5eMasteryEffects2024<String> effects=new Crownfall5eMasteryEffects2024<String>();
  effects.onHit("a","b",Mastery.SAP,false,10);
  check(effects.consume("b","c",10).disadvantage);
  check(!effects.consume("b","a",10).disadvantage);
  effects.onHit("a","b",Mastery.SAP,true,10);
  check(!effects.consume("b","a",11).disadvantage);
  effects.onHit("a","b",Mastery.VEX,false,10);
  check(!effects.consume("a","b",10).advantage);
  effects.onHit("a","b",Mastery.VEX,true,10);
  check(!effects.consume("a","c",10).advantage);
  check(!effects.consume("c","b",10).advantage);
  check(effects.consume("a","b",11).advantage);
  check(!effects.consume("a","b",11).advantage);
  effects.onHit("a","b",Mastery.VEX,true,10);
  check(!effects.consume("a","b",12).advantage);
  effects.onHit("a","b",Mastery.VEX,true,15);
  effects.onHit("b","a",Mastery.SAP,true,15);
  Crownfall5eMasteryEffects2024.Roll both=effects.consume("a","b",15);
  check(both.advantage&&both.disadvantage);
  effects.onHit("a","b",Mastery.VEX,true,20);
  effects.onHit("a","c",Mastery.VEX,true,20);
  check(effects.consume("a","b",20).advantage);
  check(effects.consume("a","c",20).advantage);
  effects.onHit("a","b",Mastery.VEX,true,20);
  effects.clear("b");
  check(!effects.consume("a","b",20).advantage);
  effects.onHit("a","a",Mastery.VEX,true,20);
  check(!effects.consume("a","a",20).advantage);
  effects.onHit("a","b",Mastery.GRAZE,true,20);
  check(!effects.consume("a","b",20).advantage);
  effects.onHit("a","b",Mastery.SAP,true,20);
  effects.onHit("c","b",Mastery.SAP,true,20);
  check(effects.consume("b","a",20).disadvantage);
  check(!effects.consume("b","c",20).disadvantage);
  final List<Tattoo> saved=Arrays.asList(new DefaultTattoo().set("CROWNFALL5E_CLASS:FIGHTER"),
    new DefaultTattoo().set("CROWNfall5E_2024_MASTERY:WARHAMMER"),
    new DefaultTattoo().set("CROWNfall5E_2024_MASTERY:CLUB"));
  final MOB fighter=(MOB)Proxy.newProxyInstance(MOB.class.getClassLoader(),new Class<?>[]{MOB.class},
   (proxy,method,arguments)->{
    if(method.getName().equals("tattoos"))return Collections.enumeration(saved);
    if(method.getName().equals("hashCode"))return System.identityHashCode(proxy);
    if(method.getName().equals("findTattooStartsWith"))return null; // Native prefix search misses DefaultTattoo IDs.
    throw new AssertionError(method.getName());
   });
  check(Crownfall5eMobMastery2024.status(fighter).contains("chosen: [WARHAMMER, CLUB]"));
  System.out.println("Stage 85 checks passed: "+checks);
 }
}
