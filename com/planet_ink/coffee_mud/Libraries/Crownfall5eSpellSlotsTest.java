package com.planet_ink.coffee_mud.Libraries;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Commands.Crownfall5e;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Libraries.interfaces.LanguageLibrary;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMProps;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
public class Crownfall5eSpellSlotsTest
{
 public static void main(String[] a) throws InterruptedException
 {
  check(Crownfall5eSpellSlots.maximumSlots("WIZARD",1),new int[]{2});
  check(Crownfall5eSpellSlots.maximumSlots("CLERIC",5),new int[]{4,3,2});
  check(Crownfall5eSpellSlots.maximumSlots("PALADIN",1),new int[]{2});
  check(Crownfall5eSpellSlots.maximumSlots("RANGER",1),new int[]{2});
  check(Crownfall5eSpellSlots.maximumSlots("PALADIN",2),new int[]{2});
  check(Crownfall5eSpellSlots.maximumSlots("RANGER",5),new int[]{4,2});
  check(Crownfall5eSpellSlots.maximumSlots("BARBARIAN",20),new int[]{});
  if(Crownfall5eSpellSlots.warlockPactSlotCount(1)!=1 || Crownfall5eSpellSlots.warlockPactSlotCount(2)!=2 || Crownfall5eSpellSlots.warlockPactSlotCount(11)!=3 || Crownfall5eSpellSlots.warlockPactSlotCount(17)!=4) throw new RuntimeException("Warlock pact slot count progression mismatch");
  if(Crownfall5eSpellSlots.warlockPactSlotLevel(3)!=2 || Crownfall5eSpellSlots.warlockPactSlotLevel(5)!=3 || Crownfall5eSpellSlots.warlockPactSlotLevel(7)!=4 || Crownfall5eSpellSlots.warlockPactSlotLevel(9)!=5) throw new RuntimeException("Warlock pact slot level progression mismatch");
  if(Crownfall5eSpellSlots.maximumSlots("WARLOCK",20).length!=0) throw new RuntimeException("Warlock must not receive standard spell slots");
  if(Crownfall5eSpellSlots.maximumSlots("WIZARD",20)[8]!=1) throw new RuntimeException("Wizard 9th-level slot mismatch");
  final FakeMob f=new FakeMob();
  if(Crownfall5eSpellSlots.currentPactSlots(f.mob,"WARLOCK",5)!=2) throw new RuntimeException("Warlock pact slots should initialize full");
  if(!Crownfall5eSpellSlots.spendPactSlot(f.mob,"WARLOCK",5) || Crownfall5eSpellSlots.currentPactSlots(f.mob,"WARLOCK",5)!=1) throw new RuntimeException("Warlock pact slot spend failed");
  if(Crownfall5eSpellSlots.spendPactSlot(f.mob,"WARLOCK",5)==false || Crownfall5eSpellSlots.currentPactSlots(f.mob,"WARLOCK",5)!=0) throw new RuntimeException("Second Warlock pact slot spend failed");
  if(Crownfall5eSpellSlots.spendPactSlot(f.mob,"WARLOCK",5)) throw new RuntimeException("Warlock should not spend below zero");
  Crownfall5eSpellSlots.restoreShortRest(f.mob,"WARLOCK",5);
  if(Crownfall5eSpellSlots.currentPactSlots(f.mob,"WARLOCK",5)!=2) throw new RuntimeException("Short rest did not restore Pact slots");
  Crownfall5eSpellSlots.spendPactSlot(f.mob,"WARLOCK",5);
  Crownfall5eSpellSlots.restoreLongRest(f.mob);
  if(Crownfall5eSpellSlots.currentPactSlots(f.mob,"WARLOCK",5)!=2) throw new RuntimeException("Long rest did not restore Pact slots");
  final Throwable[] failure=new Throwable[1];
  final Thread gameThread=new Thread(new ThreadGroup("0-Crownfall-test"),()->{
   try { verifyCastAndRecovery(); }
   catch(Throwable ex) { failure[0]=ex; }
  });
  gameThread.start();
  gameThread.join();
  if(failure[0]!=null) throw new AssertionError(failure[0]);
  System.out.println("PASS: 2024 spell-slot progression, casting, persistent balances and rest recovery.");
 }
 private static void verifyCastAndRecovery() throws Exception
 {
  new CMProps();
  CMLib.initialize();
  CMLib.registerLibrary((LanguageLibrary)Proxy.newProxyInstance(LanguageLibrary.class.getClassLoader(),
      new Class<?>[]{LanguageLibrary.class},(self,method,args)->args[0]));
  final Crownfall5e command=new Crownfall5e();
  final FakeMob ranger=new FakeMob();
  Crownfall5eCharacterData.save(ranger.mob,Crownfall5eCombat.CoreClass.RANGER,0);
  ranger.spell("Chant_Goodberry",Ability.ACODE_CHANT);
  require(Crownfall5eKnownSpells.learn(ranger.mob,"RANGER",1,"Chant_Goodberry"),"learn Goodberry at level 1");

  final List<String> cast=Arrays.asList("5E","CAST","1","Chant_Goodberry");
  command.execute(ranger.mob,cast,0);
  require(ranger.invocations==1 && ranger.slots("RANGER",1)==2,"failed invocation preserves slots");
  ranger.invokeSuccess=true;
  command.execute(ranger.mob,cast,0);
  require(ranger.invocations==2 && ranger.slots("RANGER",1)==1,"successful level-1 Ranger cast spends once");
  command.execute(ranger.mob,Arrays.asList("5E","SLOT","1"),0);
  command.execute(ranger.mob,cast,0);
  require(ranger.invocations==2 && ranger.slots("RANGER",1)==0,"manual expenditure shares the cast balance");
  Crownfall5eSpellSlots.restoreShortRest(ranger.mob,"RANGER",1);
  require(ranger.slots("RANGER",1)==0,"short rest preserves standard slot depletion");
  Crownfall5eSpellSlots.restoreLongRest(ranger.mob);
  require(ranger.slots("RANGER",1)==2,"long rest restores standard slots");

  final FakeMob paladin=new FakeMob();
  Crownfall5eCharacterData.save(paladin.mob,Crownfall5eCombat.CoreClass.PALADIN,0);
  paladin.spell("Prayer_Bless",Ability.ACODE_PRAYER);
  paladin.invokeSuccess=true;
  require(Crownfall5ePreparedSpells.prepare(paladin.mob,"PALADIN",1,10,"Prayer_Bless"),"prepare Bless at level 1");
  paladin.tattoos.add("CROWNFALL5E_SLOT:1:1");
  command.execute(paladin.mob,Arrays.asList("5E","CAST","1","Prayer_Bless"),0);
  require(paladin.invocations==1 && paladin.slots("PALADIN",1)==0,"Paladin casts using the existing saved balance");

  final FakeMob warlock=new FakeMob();
  Crownfall5eCharacterData.save(warlock.mob,Crownfall5eCombat.CoreClass.WARLOCK,Crownfall5eCombat.xpForLevel(5));
  warlock.spell("Spell_DetectMagic",Ability.ACODE_SPELL);
  warlock.invokeSuccess=true;
  require(Crownfall5eKnownSpells.learn(warlock.mob,"WARLOCK",5,"Spell_DetectMagic"),"learn mapped Warlock spell");
  command.execute(warlock.mob,Arrays.asList("5E","CAST","1","Spell_DetectMagic"),0);
  require(warlock.invocations==0,"Pact Magic rejects the wrong slot level");
  command.execute(warlock.mob,Arrays.asList("5E","CAST","3","Spell_DetectMagic"),0);
  require(warlock.invocations==1 && Crownfall5eSpellSlots.currentPactSlots(warlock.mob,"WARLOCK",5)==1,
      "Warlock cast consumes one Pact slot");
  Crownfall5eSpellSlots.restoreShortRest(warlock.mob,"WARLOCK",5);
  require(Crownfall5eSpellSlots.currentPactSlots(warlock.mob,"WARLOCK",5)==2,"short rest refills Pact slots");
 }

 private static void require(boolean result,String detail)
 {
  if(!result) throw new AssertionError(detail);
 }

 static void check(int[] got,int[] want){if(got.length!=want.length)throw new RuntimeException("Length mismatch");for(int i=0;i<got.length;i++)if(got[i]!=want[i])throw new RuntimeException("Slot mismatch at "+i+": "+got[i]+" != "+want[i]);}
 static final class FakeMob implements InvocationHandler {
  final Set<String> tattoos=new HashSet<String>();
  final MOB mob=(MOB)Proxy.newProxyInstance(MOB.class.getClassLoader(),new Class<?>[]{MOB.class},this);
  final List<Ability> abilities=new ArrayList<Ability>();
  boolean invokeSuccess;
  int invocations;

  int slots(String className,int level)
  {
   return Crownfall5eSpellSlots.load(mob,className,level).get(0).current;
  }

  void spell(String id,int code)
  {
   abilities.add((Ability)Proxy.newProxyInstance(Ability.class.getClassLoader(),new Class<?>[]{Ability.class},
      (self,method,args)->{
       switch(method.getName())
       {
       case "ID": return id;
       case "classificationCode": return code;
       case "invoke": invocations++; return invokeSuccess;
       default: throw new AssertionError(method.getName());
       }
      }));
  }
  public Object invoke(Object proxy,Method method,Object[] args) {
   String n=method.getName();
   if(n.equals("addTattoo")){tattoos.add((String)args[0]);return Boolean.TRUE;}
   if(n.equals("delTattoo")){tattoos.remove((String)args[0]);return Boolean.TRUE;}
   if(n.equals("findTattooStartsWith")) return null;
   if(n.equals("allAbilities")) return Collections.enumeration(abilities);
   if(n.equals("tattoos")){
    final List<Tattoo> tags=new ArrayList<Tattoo>();
    for(final String t:tattoos) tags.add(tattoo(t));
    return Collections.enumeration(tags);
   }
   if(n.equals("findTattoo")){return tattoos.contains((String)args[0])?tattoo((String)args[0]):null;}
   Class<?> r=method.getReturnType(); if(r==Boolean.TYPE)return Boolean.FALSE; if(r==Integer.TYPE)return Integer.valueOf(0); if(r==Long.TYPE)return Long.valueOf(0); return null;
  }
  Tattoo tattoo(final String name){return (Tattoo)Proxy.newProxyInstance(Tattoo.class.getClassLoader(),new Class<?>[]{Tattoo.class},new InvocationHandler(){public Object invoke(Object p,Method m,Object[] a){if(m.getName().equals("getTattooName"))return name;return null;}});}
 }
}
