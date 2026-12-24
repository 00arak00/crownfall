package com.planet_ink.coffee_mud.Libraries;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.Set;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
public class Crownfall5eSpellSlotsTest
{
 public static void main(String[] a)
 {
  check(Crownfall5eSpellSlots.maximumSlots("WIZARD",1),new int[]{2});
  check(Crownfall5eSpellSlots.maximumSlots("CLERIC",5),new int[]{4,3,2});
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
  System.out.println("PASS: full-caster, half-caster, non-caster and persistent Warlock Pact Magic slot progression/recovery.");
 }
 static void check(int[] got,int[] want){if(got.length!=want.length)throw new RuntimeException("Length mismatch");for(int i=0;i<got.length;i++)if(got[i]!=want[i])throw new RuntimeException("Slot mismatch at "+i+": "+got[i]+" != "+want[i]);}
 static final class FakeMob implements InvocationHandler {
  final Set<String> tattoos=new HashSet<String>();
  final MOB mob=(MOB)Proxy.newProxyInstance(MOB.class.getClassLoader(),new Class<?>[]{MOB.class},this);
  public Object invoke(Object proxy,Method method,Object[] args) {
   String n=method.getName();
   if(n.equals("addTattoo")){tattoos.add((String)args[0]);return Boolean.TRUE;}
   if(n.equals("delTattoo")){tattoos.remove((String)args[0]);return Boolean.TRUE;}
   if(n.equals("findTattooStartsWith")){for(String t:tattoos)if(t.startsWith((String)args[0]))return tattoo(t);return null;}
   if(n.equals("findTattoo")){return tattoos.contains((String)args[0])?tattoo((String)args[0]):null;}
   Class<?> r=method.getReturnType(); if(r==Boolean.TYPE)return Boolean.FALSE; if(r==Integer.TYPE)return Integer.valueOf(0); if(r==Long.TYPE)return Long.valueOf(0); return null;
  }
  Tattoo tattoo(final String name){return (Tattoo)Proxy.newProxyInstance(Tattoo.class.getClassLoader(),new Class<?>[]{Tattoo.class},new InvocationHandler(){public Object invoke(Object p,Method m,Object[] a){if(m.getName().equals("getTattooName"))return name;return null;}});}
 }
}
