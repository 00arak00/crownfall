package com.planet_ink.coffee_mud.Libraries;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Commands.Crownfall5e;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Common.DefaultPhyStats;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.PhyStats;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.interfaces.DiceLibrary;
import com.planet_ink.coffee_mud.Libraries.interfaces.LanguageLibrary;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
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
  verifyKnight();
  verifyTrickster();
  verifySpellThief();
  verifyPsiWarrior();
  if(Crownfall5eSpellSlots.warlockPactSlotCount(1)!=1 || Crownfall5eSpellSlots.warlockPactSlotCount(2)!=2 || Crownfall5eSpellSlots.warlockPactSlotCount(11)!=3 || Crownfall5eSpellSlots.warlockPactSlotCount(17)!=4) throw new RuntimeException("Warlock pact slot count progression mismatch");
  if(Crownfall5eSpellSlots.warlockPactSlotLevel(3)!=2 || Crownfall5eSpellSlots.warlockPactSlotLevel(5)!=3 || Crownfall5eSpellSlots.warlockPactSlotLevel(7)!=4 || Crownfall5eSpellSlots.warlockPactSlotLevel(9)!=5) throw new RuntimeException("Warlock pact slot level progression mismatch");
  if(Crownfall5eSpellSlots.maximumSlots("WARLOCK",20).length!=0) throw new RuntimeException("Warlock must not receive standard spell slots");
  if(Crownfall5eSpellSlots.maximumSlots("WIZARD",20)[8]!=1) throw new RuntimeException("Wizard 9th-level slot mismatch");
  final FakeMob f=new FakeMob();
  if(Crownfall5eSpellSlots.currentPactSlots(f.mob,"WARLOCK",5)!=2) throw new RuntimeException("Warlock pact slots should initialize full");
  if(!Crownfall5eSpellSlots.spendPactSlot(f.mob,"WARLOCK",5) || Crownfall5eSpellSlots.currentPactSlots(f.mob,"WARLOCK",5)!=1) throw new RuntimeException("Warlock pact slot spend failed");
  if(Crownfall5eSpellSlots.spendPactSlot(f.mob,"WARLOCK",5)==false || Crownfall5eSpellSlots.currentPactSlots(f.mob,"WARLOCK",5)!=0) throw new RuntimeException("Second Warlock pact slot spend failed");
  if(Crownfall5eSpellSlots.spendPactSlot(f.mob,"WARLOCK",5)) throw new RuntimeException("Warlock should not spend below zero");
  require(Crownfall5eSpellSlots.recoverPactSlots(f.mob,5,Crownfall5eWarlock2024.recoveryLimit(5))==1
      && Crownfall5eSpellSlots.currentPactSlots(f.mob,"WARLOCK",5)==1,"Magical Cunning restores half rounded up");
  require(Crownfall5eWarlock2024.recoveryLimit(11)==2 && Crownfall5eWarlock2024.recoveryLimit(17)==2
      && Crownfall5eWarlock2024.recoveryLimit(20)==4,"Magical Cunning and Eldritch Master recovery caps");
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
 private static void verifyPsiWarrior()
 {
  final int[] levels={3,5,9,11,13,17};
  final int[] dice={4,6,8,8,10,12};
  final int[] size={6,8,8,10,10,12};
  require(Crownfall5ePsiWarrior2024.maxDice(2)==0,"Psionic Energy unlocks at level 3");
  for(int i=0;i<levels.length;i++)
   require(Crownfall5ePsiWarrior2024.maxDice(levels[i])==dice[i]
       && Crownfall5ePsiWarrior2024.sides(levels[i])==size[i],"Psi Warrior dice progression at "+levels[i]);
  require(Crownfall5ePsiWarrior2024.dc(7,3)==14,"Telekinetic save DC uses Intelligence");
  require(Crownfall5ePsiMotion.shiftedRange(1,-2,8)==0 && Crownfall5ePsiMotion.shiftedRange(7,6,8)==8,
      "forced movement respects encounter bounds");
  final FakeMob fighter=new FakeMob();
  Crownfall5eCharacterData.save(fighter.mob,Crownfall5eCombat.CoreClass.FIGHTER,Crownfall5eCombat.xpForLevel(18));
  require(Crownfall5eSubclasses.choose(fighter.mob,"FIGHTER",18,"Psi Warrior"),"choose Psi Warrior");
  final Crownfall5eSpellCatalog.Spell shadowDarkness=Crownfall5eSpellCatalog.find(Crownfall5eShadowMonk2024.DARKNESS);
  require(shadowDarkness.concentrationSeconds==600 && !shadowDarkness.availableTo("WIZARD"),
      "Shadow Arts Darkness lasts up to ten minutes and uses its subclass entry point");
  require(Crownfall5eShadowMonk2024.darkvisionRange(false)==12 && Crownfall5eShadowMonk2024.darkvisionRange(true)==24,
      "Shadow Arts grants or extends sixty feet of Darkvision");
  require(Crownfall5eSubclasses.supports("MONK","Warrior of the Elements"),"2024 Elements subclass alias");
  require(Crownfall5eElements2024.element("THUNDER")==Crownfall5eDraconic2024.Element.THUNDER
       && Crownfall5eElements2024.element("poison")==null,"Elemental damage includes Thunder and excludes Poison");
  require(Crownfall5eSpellCatalog.find(Crownfall5eElementalism.SPELL).level==0,"Elementalism is a cantrip");
  final String energy=Crownfall5ePsiWarrior2024.ENERGY;
  require(Crownfall5eResourceLedger2024.spend(fighter.mob,"FIGHTER",energy,18,3),"spend three Psionic Energy Dice");
  Crownfall5ePsiWarrior2024.use(fighter.mob,Crownfall5ePsiWarrior2024.Power.LEAP);
  Crownfall5ePsiWarrior2024.use(fighter.mob,Crownfall5ePsiWarrior2024.Power.BULWARK);
  Crownfall5ePsiWarrior2024.rest(fighter.mob,false);
  require(Crownfall5ePsiWarrior2024.dice(fighter.mob,18)==10
      && Crownfall5ePsiWarrior2024.available(fighter.mob,Crownfall5ePsiWarrior2024.Power.LEAP)
      && !Crownfall5ePsiWarrior2024.available(fighter.mob,Crownfall5ePsiWarrior2024.Power.BULWARK),
      "short rest restores one die and Leap, preserving a spent Bulwark");
  require(Crownfall5ePsiWarrior2024.recharge(fighter.mob,"BULWARK").contains("restores")
      && Crownfall5ePsiWarrior2024.dice(fighter.mob,18)==9,"a die restores a spent free power");
  Crownfall5ePsiWarrior2024.rest(fighter.mob,true);
  require(Crownfall5ePsiWarrior2024.dice(fighter.mob,18)==12,"long rest refills Psionic Energy Dice");
 }

 private static void verifyKnight()
 {
  final String knight=Crownfall5eEldritchKnight2024.CLASS;
  check(Crownfall5eSpellSlots.maximumSlots("FIGHTER",20),new int[]{});
  check(Crownfall5eSpellSlots.maximumSlots(knight,3),new int[]{2});
  check(Crownfall5eSpellSlots.maximumSlots(knight,7),new int[]{4,2});
  check(Crownfall5eSpellSlots.maximumSlots(knight,13),new int[]{4,3,2});
  check(Crownfall5eSpellSlots.maximumSlots(knight,19),new int[]{4,3,3,1});
  require(Crownfall5eEldritchKnight2024.preparationLimit(3)==3 && Crownfall5eEldritchKnight2024.preparationLimit(20)==13
      && Crownfall5eEldritchKnight2024.cantripLimit(9)==2 && Crownfall5eEldritchKnight2024.cantripLimit(10)==3,
      "Eldritch Knight preparation progression");
  final Crownfall5eSpellCatalog.Spell frost=Crownfall5eSpellCatalog.find("Spell_Frost");
  final Crownfall5eSpellCatalog.Spell hands=Crownfall5eSpellCatalog.find("Spell_BurningHands");
  require(Crownfall5eEldritchKnight2024.replacementCost(6,0,frost)==0
      && Crownfall5eEldritchKnight2024.replacementCost(7,0,frost)==1
      && Crownfall5eEldritchKnight2024.replacementCost(17,1,hands)==0
      && Crownfall5eEldritchKnight2024.replacementCost(18,2,hands)==2
      && Crownfall5eEldritchKnight2024.replacementCost(18,1,Crownfall5eSpellCatalog.find("Spell_Shield"))==0,
      "War Magic replaces one or two attacks at the appropriate levels and excludes reaction spells");
  final FakeMob fighter=new FakeMob();
  Crownfall5eCharacterData.save(fighter.mob,Crownfall5eCombat.CoreClass.FIGHTER,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(fighter.mob,"FIGHTER",3,"ELDRITCH_KNIGHT"),"choose Eldritch Knight");
  require(Crownfall5eEldritchKnight2024.learn(fighter.mob,hands.id).contains("now prepared")
      && Crownfall5eEldritchKnight2024.learn(fighter.mob,"Spell_MagicMissile").contains("now prepared")
      && Crownfall5eEldritchKnight2024.learn(fighter.mob,"Spell_Shield").contains("now prepared")
      && Crownfall5eEldritchKnight2024.learn(fighter.mob,"Spell_DetectMagic").contains("choices are full"),
      "Eldritch Knight draws Wizard spells from any school and observes its preparation cap");
  require(Crownfall5eEldritchKnight2024.replace(fighter.mob,hands.id,"Spell_DetectMagic").contains("after level 3"),
      "Eldritch Knight cannot replace its starting selections at level 3");
  Crownfall5eCharacterData.save(fighter.mob,Crownfall5eCombat.CoreClass.FIGHTER,Crownfall5eCombat.xpForLevel(4));
  require(Crownfall5eEldritchKnight2024.replace(fighter.mob,hands.id,"Spell_DetectMagic").contains("replaced with")
      && Crownfall5eEldritchKnight2024.replace(fighter.mob,"Spell_Shield",hands.id).contains("per Fighter level"),
      "one prepared swap per Fighter level");
  require(Crownfall5eSpellcasting.abilityStat(knight)==CharStats.STAT_INTELLIGENCE
      && Crownfall5eSpellPreparation2024.canSelectLeveledSpell(knight,7,Crownfall5eSpellCatalog.find(Crownfall5eArchfey2024.MISTY)),
      "Intelligence is used to cast and the Misty Step mapping is selectable");
 }

 private static void verifyTrickster()
 {
  final String cls=Crownfall5eArcaneTrickster2024.CLASS;
  check(Crownfall5eSpellSlots.maximumSlots("ROGUE",20),new int[]{});
  check(Crownfall5eSpellSlots.maximumSlots(cls,3),new int[]{2});
  check(Crownfall5eSpellSlots.maximumSlots(cls,7),new int[]{4,2});
  check(Crownfall5eSpellSlots.maximumSlots(cls,13),new int[]{4,3,2});
  check(Crownfall5eSpellSlots.maximumSlots(cls,19),new int[]{4,3,3,1});
  final FakeMob rogue=new FakeMob();
  Crownfall5eCharacterData.save(rogue.mob,Crownfall5eCombat.CoreClass.ROGUE,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(rogue.mob,"ROGUE",3,cls),"choose Arcane Trickster");
  require(cls.equals(Crownfall5eThirdCaster.spellClass(rogue.mob,Crownfall5eCharacterData.load(rogue.mob)))
      && Crownfall5eSpellcasting.abilityStat(cls)==CharStats.STAT_INTELLIGENCE,"Arcane Trickster uses Intelligence spellcasting");
  final String hand=Crownfall5eArcaneTrickster2024.HAND;
  require(Crownfall5eArcaneTrickster2024.knows(rogue.mob,Crownfall5eSpellCatalog.find(hand))
      && Crownfall5eArcaneTrickster2024.learn(rogue.mob,"Spell_Frost").contains("is now")
      && Crownfall5eArcaneTrickster2024.learn(rogue.mob,"Spell_ShockingGrasp").contains("is now")
      && Crownfall5eArcaneTrickster2024.learn(rogue.mob,"Spell_CrownfallAcidSplash").contains("choices are full"),
      "Mage Hand is automatic and leaves both elective cantrip choices available");
  require(Crownfall5eArcaneTrickster2024.learn(rogue.mob,"Spell_BurningHands").contains("now prepared")
      && Crownfall5eArcaneTrickster2024.learn(rogue.mob,"Spell_Fireball").contains("available spell level"),
      "Arcane Trickster can prepare Wizard spells from available slot levels");
  Crownfall5eCharacterData.save(rogue.mob,Crownfall5eCombat.CoreClass.ROGUE,Crownfall5eCombat.xpForLevel(4));
  require(Crownfall5eArcaneTrickster2024.replace(rogue.mob,hand,"Spell_CrownfallAcidSplash").contains("selected spell")
      && Crownfall5eArcaneTrickster2024.replace(rogue.mob,"Spell_Frost","Spell_CrownfallAcidSplash").contains("replaced"),
      "level-up replacement applies to electives and preserves Mage Hand");
 }

 private static void verifySpellThief()
 {
  require(!Crownfall5eSpellThief.canSteal(16,1,1) && !Crownfall5eSpellThief.canSteal(17,0,0),
      "Spell Thief requires Rogue 17 and cannot learn cantrips");
  require(Crownfall5eSpellThief.canSteal(17,1,3) && !Crownfall5eSpellThief.canSteal(17,1,4)
      && Crownfall5eSpellThief.canSteal(19,4,4) && !Crownfall5eSpellThief.canSteal(20,5,5),
      "Spell Thief checks the slot used by the cast against slots the Rogue can cast");
  require(Crownfall5eSpellThief.active(1001,1000) && !Crownfall5eSpellThief.active(1000,1000),
      "Spell Thief access expires at the recorded instant");
  final FakeMob rogue=new FakeMob();
  Crownfall5eCharacterData.save(rogue.mob,Crownfall5eCombat.CoreClass.ROGUE,Crownfall5eCombat.xpForLevel(17));
  require(Crownfall5eSubclasses.choose(rogue.mob,"ROGUE",17,Crownfall5eArcaneTrickster2024.CLASS),"choose Arcane Trickster for Spell Thief");
  require(Crownfall5eSpellThief.command(rogue.mob,"ON").contains("readied")
      && Crownfall5eSpellThief.command(rogue.mob,"OFF").contains("off"),"Spell Thief can be readied and disabled");
  final String prefix="CROWNFALL2024_SPELL_THIEF:";
  final Crownfall5eSpellCatalog.Spell heal=Crownfall5eSpellCatalog.find("Prayer_CureLight");
  rogue.mob.addTattoo(prefix+"PREPARED:"+heal.id+":"+(System.currentTimeMillis()+60000));
  rogue.mob.addTattoo(prefix+"SPENT");
  require(Crownfall5eSpellThief.prepared(rogue.mob,heal) && !Crownfall5eArcaneTrickster2024.knows(rogue.mob,heal)
      && Crownfall5eSpellThief.command(rogue.mob,"").contains("needs a long rest"),
      "stolen off-list preparation is separate from permanent choices and has its own use ledger");
  Crownfall5eSpellThief.onLongRest(rogue.mob);
  require(Crownfall5eSpellThief.prepared(rogue.mob,heal)
      && !Crownfall5eSpellThief.command(rogue.mob,"").contains("needs a long rest"),
      "long rest resets the use while leaving the original spell expiration intact");
 }

 private static void verifyCastAndRecovery() throws Exception
 {
  new CMProps();
  CMLib.initialize();
  CMLib.registerLibrary((LanguageLibrary)Proxy.newProxyInstance(LanguageLibrary.class.getClassLoader(),
      new Class<?>[]{LanguageLibrary.class},(self,method,args)->args[0]));
  final int[] d20Rolls={0};
  CMLib.registerLibrary((DiceLibrary)Proxy.newProxyInstance(DiceLibrary.class.getClassLoader(),
      new Class<?>[]{DiceLibrary.class},(self,method,args)->{
       if((Integer)args[1]!=20) return (Integer)args[0]*4;
       d20Rolls[0]++;
       return 10;
      }));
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
  command.execute(ranger.mob,cast,0);
  require(ranger.invocations==2 && ranger.slots("RANGER",1)==1,"second slotted cast is blocked before invocation");
  command.execute(ranger.mob,Arrays.asList("5E","SLOT","1"),0);
  command.execute(ranger.mob,cast,0);
  require(ranger.invocations==2 && ranger.slots("RANGER",1)==0,"manual expenditure shares the cast balance");
  Crownfall5eSpellSlots.restoreShortRest(ranger.mob,"RANGER",1);
  require(ranger.slots("RANGER",1)==0,"short rest preserves standard slot depletion");
  Crownfall5eSpellSlots.restoreLongRest(ranger.mob);
  require(ranger.slots("RANGER",1)==2,"long rest restores standard slots");
  command.execute(ranger.mob,cast,0);
  require(ranger.invocations==2 && ranger.slots("RANGER",1)==2,"rest recovery does not reset the turn gate");

  final FakeMob paladin=new FakeMob();
  Crownfall5eCharacterData.save(paladin.mob,Crownfall5eCombat.CoreClass.PALADIN,0);
  paladin.spell("Prayer_Bless",Ability.ACODE_PRAYER);
  paladin.invokeSuccess=true;
  require(Crownfall5ePreparedSpells.prepare(paladin.mob,"PALADIN",1,"Prayer_Bless"),"prepare Bless at level 1");
  paladin.tattoos.add("CROWNFALL5E_SLOT:1:1");
  command.execute(paladin.mob,Arrays.asList("5E","CAST","1","Prayer_Bless"),0);
  require(paladin.invocations==1 && paladin.slots("PALADIN",1)==0,"Paladin casts using the existing saved balance");

  final FakeMob warlock=new FakeMob();
  Crownfall5eCharacterData.save(warlock.mob,Crownfall5eCombat.CoreClass.WARLOCK,Crownfall5eCombat.xpForLevel(5));
  warlock.spell("Spell_DetectMagic",Ability.ACODE_SPELL);
  warlock.invokeSuccess=true;
  require(Crownfall5eInvocations.capacity(1)==1 && Crownfall5eInvocations.capacity(2)==3
      && Crownfall5eInvocations.capacity(5)==5 && Crownfall5eInvocations.capacity(18)==10,"2024 invocation progression");
  require(Crownfall5eInvocations.select(warlock.mob,null,"THIRSTING_BLADE").contains("prerequisites"),
      "dependent invocation requires Pact of the Blade");
  require(Crownfall5eInvocations.select(warlock.mob,null,"PACT_OF_THE_BLADE").contains("learn")
      && Crownfall5eInvocations.select(warlock.mob,null,"THIRSTING_BLADE").contains("learn"),"learn pact before its upgrade");
  require(Crownfall5eInvocations.select(warlock.mob,"PACT_OF_THE_BLADE","ELDRITCH_MIND").contains("depends"),
      "cannot replace an invocation required by another choice");
  require(Crownfall5eInvocations.select(warlock.mob,null,"AGONIZING_BLAST").contains("prerequisites"),
      "Agonizing Blast requires its mapped cantrip");
  require(Crownfall5eKnownSpells.learn(warlock.mob,"WARLOCK",5,Crownfall5eInvocations.BLAST)
      && Crownfall5eInvocations.select(warlock.mob,null,"AGONIZING_BLAST").contains("learn"),"known cantrip qualifies");
  require(!Crownfall5eKnownSpells.replace(warlock.mob,"WARLOCK",5,Crownfall5eInvocations.BLAST,"Spell_Prestidigitation"),
      "known-spell replacement preserves invocation prerequisites");
  require(Crownfall5eInvocations.select(warlock.mob,"THIRSTING_BLADE","ELDRITCH_MIND").contains("replace")
      && Crownfall5eInvocations.select(warlock.mob,"ELDRITCH_MIND","FIENDISH_VIGOR").contains("gain a Warlock level"),
      "one invocation replacement per Warlock level");
  require(Crownfall5eKnownSpells.learn(warlock.mob,"WARLOCK",5,"Spell_DetectMagic"),"learn mapped Warlock spell");
  command.execute(warlock.mob,Arrays.asList("5E","CAST","1","Spell_DetectMagic"),0);
  require(warlock.invocations==0,"Pact Magic rejects the wrong slot level");
  command.execute(warlock.mob,Arrays.asList("5E","CAST","3","Spell_DetectMagic"),0);
  require(warlock.invocations==1 && Crownfall5eSpellSlots.currentPactSlots(warlock.mob,"WARLOCK",5)==1,
      "Warlock cast consumes one Pact slot");
  command.execute(warlock.mob,Arrays.asList("5E","CAST","3","Spell_DetectMagic"),0);
  require(warlock.invocations==1 && Crownfall5eSpellSlots.currentPactSlots(warlock.mob,"WARLOCK",5)==1,
      "Pact Magic cannot use a second slot in the same turn");
  Crownfall5eSpellSlots.restoreShortRest(warlock.mob,"WARLOCK",5);
  require(Crownfall5eSpellSlots.currentPactSlots(warlock.mob,"WARLOCK",5)==2,"short rest refills Pact slots");

  verifySlotlessCasting(command);
  verifySmiteSharesTurn(command);
  verifyPendingCast();
  verifyConcentration(command);
  verifyAbjurer(d20Rolls);
  verifyDiviner(d20Rolls);
  verifyIllusionist();
  verifyFeyStep();
  verifyDraconic();
  verifyWildMagic(d20Rolls);
  verifyAberrant();
  verifyClockwork(d20Rolls);
  verifyFiend();
  verifyArchfey();
  verifyGreatOldOne();
  verifyCelestial();
  verifyBerserker();
  verifyWildHeart();
  verifyWorldTree();
  verifyZealot();
  verifyRitualCasting(command);
 }

 private static void verifyZealot()
 {
  final FakeMob zealot=new FakeMob();
  Crownfall5eCharacterData.save(zealot.mob,Crownfall5eCombat.CoreClass.BARBARIAN,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(zealot.mob,"BARBARIAN",3,"Path of the Zealot"),"choose Zealot");
  require(Crownfall5eZealot2024.furyType(zealot.mob)==Weapon.TYPE_LASERING
      && Crownfall5eZealot2024.furyMode(zealot.mob,"NECROTIC").contains("Necrotic"),"Divine Fury defaults to Radiant and allows Necrotic");
  require(Crownfall5eZealot2024.focusMode(zealot.mob,true).contains("level 6")
      && Crownfall5eZealot2024.presence(zealot.mob,"RESTORE").contains("level 10")
      && Crownfall5eZealot2024.rageOfTheGods(zealot.mob).contains("level 14"),"Zealot feature level gates");
  final String warrior=Crownfall5eZealot2024.WARRIOR;
  require(Crownfall5eResourceLedger2024.spend(zealot.mob,"BARBARIAN",warrior,3,3)
      && Crownfall5eResourceLedger2024.current(zealot.mob,"BARBARIAN",warrior,6)==2,"Warrior pool grows while preserving spent dice");
  Crownfall5eCharacterData.save(zealot.mob,Crownfall5eCombat.CoreClass.BARBARIAN,Crownfall5eCombat.xpForLevel(17));
  final String presence=Crownfall5eZealot2024.PRESENCE;
  final String form=Crownfall5eZealot2024.FORM;
  Crownfall5eResourceLedger2024.spend(zealot.mob,"BARBARIAN",presence,17,1);
  Crownfall5eResourceLedger2024.spend(zealot.mob,"BARBARIAN",form,17,1);
  Crownfall5eZealot2024.rest(zealot.mob,false);
  require(Crownfall5eResourceLedger2024.current(zealot.mob,"BARBARIAN",warrior,17)==4
      && Crownfall5eResourceLedger2024.current(zealot.mob,"BARBARIAN",form,17)==0,"short rest preserves expenditure");
  require(Crownfall5eZealot2024.presence(zealot.mob,"RESTORE").contains("restores")
      && Crownfall5eResourceLedger2024.current(zealot.mob,"BARBARIAN","Rage",17)==5,"Presence restored by one Rage use");
  Crownfall5eZealot2024.rest(zealot.mob,true);
  require(Crownfall5eResourceLedger2024.current(zealot.mob,"BARBARIAN",warrior,17)==7
      && Crownfall5eResourceLedger2024.current(zealot.mob,"BARBARIAN",form,17)==1,"long rest replenishes Zealot resources");
  require(Crownfall5eZealot2024.resistsType(Weapon.TYPE_CORRUPTING,-1,false)
      && Crownfall5eZealot2024.resistsType(Weapon.TYPE_STULTIFYING,-1,false)
      && Crownfall5eZealot2024.resistsType(Weapon.TYPE_LASERING,-1,false)
      && !Crownfall5eZealot2024.resistsType(Weapon.TYPE_LASERING,-1,true)
      && !Crownfall5eZealot2024.resistsType(Weapon.TYPE_BASHING,-1,false),"divine form only grants the three designated resistances");
 }

 private static void verifyWorldTree()
 {
  final FakeMob tree=new FakeMob();
  Crownfall5eCharacterData.save(tree.mob,Crownfall5eCombat.CoreClass.BARBARIAN,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(tree.mob,"BARBARIAN",3,"Path of the World Tree"),"World Tree unlocks at level 3");
  require(Crownfall5eWorldTree2024.vitality(3)==3 && Crownfall5eWorldTree2024.giftDice(3)==2
      && Crownfall5eWorldTree2024.giftDice(16)==4,"Vitality uses level and Life-Giving Force scales with Rage damage");
  require(Crownfall5eWorldTree2024.branches(tree.mob,null,"OFF").contains("level 6")
      && Crownfall5eWorldTree2024.roots(tree.mob,"PUSH").contains("level 10")
      && Crownfall5eWorldTree2024.travel(tree.mob,"north",false,"",false).contains("level 14"),"World Tree feature gates");
  require(Crownfall5eWorldTree2024.branchesDC(6,18)==15
      && Crownfall5eWorldTree2024.extendedWeapon("TwoHandedSword")
      && Crownfall5eWorldTree2024.extendedWeapon("Quarterstaff")
      && !Crownfall5eWorldTree2024.extendedWeapon("Rapier"),"Branches DC and Heavy or Versatile melee reach");
  require(Crownfall5eWorldTree2024.limit(false)==60 && Crownfall5eWorldTree2024.limit(true)==150,"Travel range");
  final Crownfall5eActionTiming2024.State timing=new Crownfall5eActionTiming2024.State();
  require(timing.startRage(8,14,true),"start managed Rage before travel");
  timing.bindRage(27,()->true);
  timing.leaveManagedRage(8,27);
  require(timing.raging(9) && !timing.raging(10),"travel preserves remaining Rage across the room boundary");
  final Object rage=new Object();
  final Object anotherRage=new Object();
  final Crownfall5eConditions.State hp=new Crownfall5eConditions.State();
  require(hp.offer(8,rage) && hp.persistentTemporary()==0 && hp.absorb(3)==0,"rage-sourced HP absorb damage without persisting across restart");
  hp.clearTemporary(anotherRage);
  require(hp.temporary==5,"one Rage cannot remove another's temporary HP");
  hp.clearTemporary(rage);
  require(hp.temporary==0,"ending the source Rage clears its remaining grant");
  require(hp.offer(5,rage) && hp.offer(5,null),"an equal lasting grant may replace a Rage grant");
  hp.clearTemporary(rage);
  require(hp.persistentTemporary()==5,"ending Rage preserves replacement temporary HP");
 }

 private static void verifyWildHeart()
 {
  final FakeMob wild=new FakeMob();
  Crownfall5eCharacterData.save(wild.mob,Crownfall5eCombat.CoreClass.BARBARIAN,Crownfall5eCombat.xpForLevel(3));
  wild.mob.addTattoo("CROWNfall5E_SUBCLASS:TOTEM_WARRIOR");
  require(Crownfall5eSubclasses.supports("BARBARIAN","Path of the Wild Heart")
      && Crownfall5eSubclasses.selected(wild.mob).equals("WILD_HEART"),"legacy Totem Warrior selection enables Wild Heart");
  require(Crownfall5eConcentration.canCastRitual(wild.mob,Crownfall5eSpellCatalog.find(Crownfall5eWildHeart2024.BEAST))
      && Crownfall5eConcentration.canCastRitual(wild.mob,Crownfall5eSpellCatalog.find(Crownfall5eWildHeart2024.SPEAK))
      && !Crownfall5eConcentration.canCastRitual(wild.mob,Crownfall5eSpellCatalog.find(Crownfall5eWildHeart2024.NATURE)),
      "Animal Speaker grants only its rituals at level 3");
  require(Crownfall5eWildHeart2024.selectAspect(wild.mob,"OWL").contains("level 6"),"Aspect unlocks at level 6");
  Crownfall5eCharacterData.save(wild.mob,Crownfall5eCombat.CoreClass.BARBARIAN,Crownfall5eCombat.xpForLevel(10));
  require(Crownfall5eConcentration.canCastRitual(wild.mob,Crownfall5eSpellCatalog.find(Crownfall5eWildHeart2024.NATURE)),
      "Nature Speaker grants Commune with Nature at level 10");
  require(Crownfall5eWildHeart2024.selectAspect(wild.mob,"OWL").contains("Aspect of the Wilds: OWL"),"first Aspect applies immediately");
  require(Crownfall5eWildHeart2024.selectAspect(wild.mob,"SALMON").contains("long rest"),"later Aspect change queues");
  Crownfall5eWildHeart2024.rest(wild.mob,false);
  require(Crownfall5eWildHeart2024.status(wild.mob).contains("Aspect: OWL"),"short rest preserves current Aspect");
  Crownfall5eWildHeart2024.rest(wild.mob,true);
  require(Crownfall5eWildHeart2024.status(wild.mob).contains("Aspect: SALMON"),"completed long rest switches Aspect");
  require(Crownfall5eWildHeart2024.bearType(-1,CMMsg.TYP_FIRE,false)
      && Crownfall5eWildHeart2024.bearType(Weapon.TYPE_FROSTING,CMMsg.TYP_COLD,false)
      && !Crownfall5eWildHeart2024.bearType(Weapon.TYPE_BURSTING,-1,true)
      && !Crownfall5eWildHeart2024.bearType(Weapon.TYPE_CORRUPTING,CMMsg.TYP_UNDEAD,false)
      && !Crownfall5eWildHeart2024.bearType(Weapon.TYPE_STULTIFYING,CMMsg.TYP_MIND,false)
      && !Crownfall5eWildHeart2024.bearType(Weapon.TYPE_LASERING,CMMsg.TYP_LASER,false),"Bear excludes Force, Necrotic, Psychic, and Radiant");
  require(Crownfall5eWildHeart2024.ramSize("LARGE",200,false)
      && !Crownfall5eWildHeart2024.ramSize("HUGE",72,true),"Ram honors declared creature size");
 }

 private static void verifyBerserker()
 {
  final FakeMob barbarian=new FakeMob();
  Crownfall5eCharacterData.save(barbarian.mob,Crownfall5eCombat.CoreClass.BARBARIAN,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(barbarian.mob,"BARBARIAN",3,"Path of the Berserker"),"choose Berserker at level 3");
  require(Crownfall5eBerserker2024.level(barbarian.mob)==3
      && Crownfall5eBerserker2024.frenzyDice(3,false)==2
      && Crownfall5eBerserker2024.frenzyDice(9,true)==6
      && Crownfall5eBerserker2024.frenzyDice(16,false)==4,"Frenzy scales with Rage damage and doubles dice on a critical hit");
  require(!Crownfall5eBerserker2024.frenzyEligible(barbarian.mob,4),"Frenzy requires an active Reckless Rage");
  final long claimed=Crownfall5eBerserker2024.claimFrenzy(barbarian.mob,4);
  require(claimed!=0 && Crownfall5eBerserker2024.claimFrenzy(barbarian.mob,4)==0,"Frenzy is once per turn");
  Crownfall5eBerserker2024.releaseFrenzy(barbarian.mob,claimed);
  require(Crownfall5eBerserker2024.claimFrenzy(barbarian.mob,4)==claimed
      && Crownfall5eBerserker2024.claimFrenzy(barbarian.mob,5)!=0,"blocked damage preserves Frenzy and a new turn resets it");
  require(Crownfall5eBerserker2024.counter(barbarian.mob,true).contains("level 10"),"Retaliation is gated at level 10");
  Crownfall5eCharacterData.save(barbarian.mob,Crownfall5eCombat.CoreClass.BARBARIAN,Crownfall5eCombat.xpForLevel(14));
  require(Crownfall5eBerserker2024.presenceDC(14,20)==18,"Intimidating Presence uses Strength and proficiency");
  require(Crownfall5eResourceLedger2024.spend(barbarian.mob,"Barbarian","Intimidating Presence",14,1),"spend Intimidating Presence");
  Crownfall5eBerserker2024.rest(barbarian.mob,false);
  require(Crownfall5eBerserker2024.status(barbarian.mob).contains("Intimidating Presence: spent"),"short rest preserves spent Presence");
  final int rage=Crownfall5eResourceLedger2024.current(barbarian.mob,"Barbarian","Rage",14);
  require(Crownfall5eBerserker2024.presence(barbarian.mob,"RESTORE").contains("restores")
      && Crownfall5eResourceLedger2024.current(barbarian.mob,"Barbarian","Rage",14)==rage-1,
      "Presence can be restored with a Rage use");
  require(Crownfall5eResourceLedger2024.spend(barbarian.mob,"Barbarian","Intimidating Presence",14,1),"spend restored Presence");
  Crownfall5eBerserker2024.rest(barbarian.mob,true);
  require(Crownfall5eBerserker2024.status(barbarian.mob).contains("Intimidating Presence: available"),"long rest restores Presence");
 }

 private static void verifyCelestial()
 {
  final FakeMob warlock=new FakeMob();
  final FakeMob patient=new FakeMob();
  Crownfall5eCharacterData.save(warlock.mob,Crownfall5eCombat.CoreClass.WARLOCK,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(warlock.mob,"WARLOCK",3,"Celestial Patron"),"choose Celestial Patron at level 3");
  require(Crownfall5eCelestial2024.prepared(warlock.mob,"Prayer_CureLight")
      && Crownfall5eCelestial2024.prepared(warlock.mob,Crownfall5eCleric2024.FLAME)
      && !Crownfall5eCelestial2024.prepared(warlock.mob,Crownfall5eCelestial2024.DAYLIGHT),"Celestial spells unlock at their listed tiers");
  require(Crownfall5eCelestial2024.lightDice(warlock.mob)==4,"Healing Light starts with Warlock level plus one dice");
  warlock.charisma=8;
  require(Crownfall5eCelestial2024.maxHealingDice(warlock.mob)==1,"Healing Light has a minimum one die cap");
  warlock.charisma=18;
  require(Crownfall5eCelestial2024.maxHealingDice(warlock.mob)==4,"Healing Light caps dice at Charisma modifier");
  require(Crownfall5eCelestial2024.heal(warlock.mob,null,1).contains("visible living")
      && Crownfall5eCelestial2024.lightDice(warlock.mob)==4,"invalid Healing Light patient spends no dice");
  require(Crownfall5eResourceLedger2024.spend(warlock.mob,"WARLOCK","Healing Light",3,3),"spend three Healing Light dice");
  Crownfall5eCelestial2024.rest(warlock.mob,Crownfall5eResources2024.Rest.SHORT);
  require(Crownfall5eCelestial2024.lightDice(warlock.mob)==1,"short rest preserves spent Healing Light dice");
  Crownfall5eCelestial2024.rest(warlock.mob,Crownfall5eResources2024.Rest.LONG);
  require(Crownfall5eCelestial2024.lightDice(warlock.mob)==4,"long rest refreshes the full pool");
  Crownfall5eCharacterData.save(warlock.mob,Crownfall5eCombat.CoreClass.WARLOCK,Crownfall5eCombat.xpForLevel(6));
  final int radiant=com.planet_ink.coffee_mud.Items.interfaces.Weapon.TYPE_LASERING;
  final int fire=com.planet_ink.coffee_mud.Items.interfaces.Weapon.TYPE_BURNING;
  require(Crownfall5eCelestial2024.resistsRadiant(warlock.mob,radiant,-1)
      && !Crownfall5eCelestial2024.resistsRadiant(warlock.mob,fire,-1),"Radiant Soul resists radiant, not fire");
  Crownfall5eCelestial2024.radiantTarget(warlock.mob,null,"OFF");
  require(Crownfall5eCelestial2024.radiantSoul(warlock.mob,patient.mob,fire,-1)==0,"Radiant Soul is optional");
  Crownfall5eCelestial2024.radiantTarget(warlock.mob,null,"AUTO");
  require(Crownfall5eCelestial2024.radiantSoul(warlock.mob,patient.mob,fire,-1)==4
      && Crownfall5eCelestial2024.radiantSoul(warlock.mob,patient.mob,radiant,-1)==0,"Radiant Soul enhances one qualifying target per turn");
  require(Crownfall5eCelestial2024.selfTemporary(11,4)==15 && Crownfall5eCelestial2024.otherTemporary(11,4)==9,
      "Celestial Resilience uses full level for the caster and half level for recipients");
  require(Crownfall5eResources2024.maximum("WARLOCK","Searing Vengeance",13)==0
      && Crownfall5eResources2024.maximum("WARLOCK","Searing Vengeance",14)==1
      && Crownfall5eResources2024.recovered("WARLOCK","Searing Vengeance",14,0,Crownfall5eResources2024.Rest.SHORT)==0,
      "Searing Vengeance unlocks at level 14 and does not recover on a short rest");
 }

 private static void verifyGreatOldOne()
 {
  final FakeMob warlock=new FakeMob();
  Crownfall5eCharacterData.save(warlock.mob,Crownfall5eCombat.CoreClass.WARLOCK,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(warlock.mob,"WARLOCK",3,"Great Old One Patron"),"choose Great Old One Patron at level 3");
  require(Crownfall5eGreatOldOne2024.prepared(warlock.mob,Crownfall5eAberrant2024.WHISPERS)
      && Crownfall5eGreatOldOne2024.prepared(warlock.mob,"Spell_Phantasm")
      && !Crownfall5eGreatOldOne2024.prepared(warlock.mob,Crownfall5eGreatOldOne2024.SUMMON)
      && !Crownfall5eGreatOldOne2024.prepared(warlock.mob,Crownfall5eWarlockSpells.HEX),"patron grants unlock at their specified levels");
  final String id="Spell_CrownfallEldritchBlast";
  final List<String> targets=new ArrayList<>(Arrays.asList("PSYCHIC","Target"));
  final Crownfall5eGreatOldOne2024.Cast blast=Crownfall5eGreatOldOne2024.plan(warlock.mob,Crownfall5eSpellCatalog.find(id),0,targets);
  require(targets.equals(Collections.singletonList("Target")),"Psychic Spells preserves target arguments");
  warlock.spell(id,Ability.ACODE_SPELL|Ability.DOMAIN_EVOCATION);
  final Ability beam=warlock.mob.fetchAbility(id);
  final int code=CMMsg.MSG_CAST_VERBAL_SPELL|CMMsg.MASK_HANDS;
  require(blast.invoke(beam,()->Crownfall5eGreatOldOne2024.converts(warlock.mob,beam)
      && Crownfall5eGreatOldOne2024.castCode(warlock.mob,code)==code),"Psychic damage conversion does not omit components for evocations");
  require(!Crownfall5eGreatOldOne2024.psychic(warlock.mob),"Psychic Spells context ends with the casting");
  final String laugh="Spell_Laughter";
  warlock.spell(laugh,Ability.ACODE_SPELL|Ability.DOMAIN_ENCHANTMENT);
  final Crownfall5eGreatOldOne2024.Cast enchant=Crownfall5eGreatOldOne2024.plan(warlock.mob,Crownfall5eSpellCatalog.find(laugh),2,new ArrayList<>());
  require(enchant.invoke(warlock.mob.fetchAbility(laugh),()->Crownfall5eGreatOldOne2024.castCode(warlock.mob,code)==(code&~(CMMsg.MASK_MOUTH|CMMsg.MASK_HANDS|CMMsg.MASK_SOUND))
      && !Crownfall5eGreatOldOne2024.psychic(warlock.mob)),"Enchantment omits verbal and somatic masks without changing damage automatically");
  Crownfall5eCharacterData.save(warlock.mob,Crownfall5eCombat.CoreClass.WARLOCK,Crownfall5eCombat.xpForLevel(10));
  require(Crownfall5eGreatOldOne2024.prepared(warlock.mob,Crownfall5eWarlockSpells.HEX)
      && !Crownfall5eKnownSpells.learn(warlock.mob,"WARLOCK",10,Crownfall5eWarlockSpells.HEX),
      "Eldritch Hex is always prepared without consuming a known-spell choice");
  require(Crownfall5eGreatOldOne2024.blocksReading(warlock.mob),"Thought Shield defaults to closed");
  Crownfall5eGreatOldOne2024.option(warlock.mob,"OPEN");
  require(!Crownfall5eGreatOldOne2024.blocksReading(warlock.mob) && Crownfall5eGreatOldOne2024.thoughtShield(warlock.mob),
      "opening the shield permits thought reading while keeping resistance");
  warlock.mob.addTattoo("CROWNFALL2024_GOO_CLAIRVOYANT_SPENT");
  final int pact=Crownfall5eSpellSlots.currentPactSlots(warlock.mob,"WARLOCK",10);
  require(Crownfall5eGreatOldOne2024.option(warlock.mob,"RESTORE").contains("restores")
      && Crownfall5eSpellSlots.currentPactSlots(warlock.mob,"WARLOCK",10)==pact-1,"Clairvoyant Combatant recharges with one Pact slot");
  warlock.mob.addTattoo("CROWNFALL2024_GOO_CLAIRVOYANT_SPENT");
  Crownfall5eGreatOldOne2024.rest(warlock.mob);
  require(Crownfall5eGreatOldOne2024.status(warlock.mob).contains("Clairvoyant Combatant: available"),"rest also refreshes Clairvoyant Combatant");
 }

 private static void verifyArchfey()
 {
  final FakeMob fey=new FakeMob();
  Crownfall5eCharacterData.save(fey.mob,Crownfall5eCombat.CoreClass.WARLOCK,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(fey.mob,"WARLOCK",3,"Archfey Patron"),"choose Archfey Patron at level 3");
  require(Crownfall5eArchfey2024.prepared(fey.mob,Crownfall5eArchfey2024.MISTY)
      && Crownfall5eArchfey2024.prepared(fey.mob,"Spell_Sleep")
      && !Crownfall5eArchfey2024.prepared(fey.mob,"Spell_Blink"),"Archfey spells unlock at their listed levels");
  require(!Crownfall5eKnownSpells.learn(fey.mob,"WARLOCK",3,"Spell_Sleep"),"patron spell does not consume a known-spell choice");
  fey.charisma=6;
  require(Crownfall5eArchfey2024.remaining(fey.mob)==1,"minimum one slotless casting");
  fey.charisma=18;
  fey.mob.addTattoo("CROWNFALL2024_ARCHFEY_STEPS:2");
  Crownfall5eArchfey2024.rest(fey.mob,false);
  require(Crownfall5eArchfey2024.remaining(fey.mob)==2,"short rest preserves spent Steps");
  Crownfall5eArchfey2024.rest(fey.mob,true);
  require(Crownfall5eArchfey2024.remaining(fey.mob)==4,"long rest refreshes Steps");
  require(Crownfall5eArchfey2024.command(fey.mob,Arrays.asList("ESCAPE","FREE","NORTH")).contains("level 6"),
      "Misty Escape requires level 6");
  require(!Crownfall5eArchfey2024.charmImmune(fey.mob),"low-level Archfey lacks charm immunity");
  Crownfall5eCharacterData.save(fey.mob,Crownfall5eCombat.CoreClass.WARLOCK,Crownfall5eCombat.xpForLevel(10));
  require(Crownfall5eArchfey2024.charmImmune(fey.mob) && Crownfall5eArchfey2024.prepared(fey.mob,Crownfall5eArchfey2024.PERSON),
      "higher-level Archfey gains Beguiling Defenses and fifth-level spells");
  fey.mob.addTattoo("CROWNFALL2024_ARCHFEY_BEGUILED");
  final int slots=Crownfall5eSpellSlots.currentPactSlots(fey.mob,"WARLOCK",10);
  require(Crownfall5eArchfey2024.command(fey.mob,Arrays.asList("BEGUILE","RESTORE")).contains("restores")
      && Crownfall5eSpellSlots.currentPactSlots(fey.mob,"WARLOCK",10)==slots-1
      && Crownfall5eArchfey2024.remaining(fey.mob)==4,"Beguiling recharge only uses a Pact slot");
  final Crownfall5eActionTiming2024.State timing=new Crownfall5eActionTiming2024.State();
  require(timing.beginSlotCast(8,31),"managed slot payment begins");
  timing.finishSlotCast(8,31,true);
  timing.carryManagedSlotCast(31,8);
  require(!timing.beginSlotCast(8,0) && timing.beginSlotCast(9,0),"departing a managed turn preserves the current slot limit");
 }

 private static void verifyFiend()
 {
  final FakeMob fiend=new FakeMob();
  Crownfall5eCharacterData.save(fiend.mob,Crownfall5eCombat.CoreClass.WARLOCK,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(fiend.mob,"WARLOCK",3,"Fiend Patron"),"choose Fiend Patron at Warlock level 3");
  require(Crownfall5eFiend2024.prepared(fiend.mob,"Spell_BurningHands")
      && !Crownfall5eFiend2024.prepared(fiend.mob,"Spell_Fireball"),"Fiend spell grants unlock at their table levels");
  require(Crownfall5eFiend2024.blessingHP(3,-5)==1 && Crownfall5eFiend2024.blessingHP(6,3)==9,"Blessing adds level and Charisma, minimum one");
  Crownfall5eCharacterData.save(fiend.mob,Crownfall5eCombat.CoreClass.WARLOCK,Crownfall5eCombat.xpForLevel(10));
  require(Crownfall5eFiend2024.readyLuck(fiend.mob,"SAVE").contains("readied"),"ready save Luck");
  require(Crownfall5eFiend2024.luck(fiend.mob,Crownfall5eDiviner2024.Test.CHECK,1,20)==0
      && Crownfall5eFiend2024.luck(fiend.mob,Crownfall5eDiviner2024.Test.SAVE,20,20)==0
      && Crownfall5eFiend2024.luck(fiend.mob,Crownfall5eDiviner2024.Test.SAVE,1,20)==4,"Luck spends only on a matching failed roll");
  require(Crownfall5eFiend2024.readyLuck(fiend.mob,"SAVE").contains("long rest"),"Luck respects its Charisma-based cap");
  require(Crownfall5eFiend2024.resilience(fiend.mob,"FORCE").contains("Choose")
      && Crownfall5eFiend2024.resilience(fiend.mob,"FIRE").contains("next short or long rest"),"resilience prepares only valid types");
  final int fire=com.planet_ink.coffee_mud.Items.interfaces.Weapon.TYPE_BURNING;
  require(!Crownfall5eFiend2024.resists(fiend.mob,fire,-1,false),"resistance does not activate before the rest");
  Crownfall5eFiend2024.rest(fiend.mob,false);
  require(Crownfall5eFiend2024.resists(fiend.mob,fire,-1,false) && !Crownfall5eFiend2024.resists(fiend.mob,fire,-1,true)
      && Crownfall5eFiend2024.readyLuck(fiend.mob,"SAVE").contains("long rest"),"short rest changes resistance without restoring Luck");
  Crownfall5eFiend2024.rest(fiend.mob,true);
  require(Crownfall5eFiend2024.readyLuck(fiend.mob,"SAVE").contains("readied"),"long rest restores Luck");
 }

 private static void verifyClockwork(final int[] rolls)
 {
  final FakeMob clock=new FakeMob();
  Crownfall5eCharacterData.save(clock.mob,Crownfall5eCombat.CoreClass.SORCERER,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(clock.mob,"SORCERER",3,"Clockwork Sorcery"),"choose Clockwork Sorcery at level 3");
  require(Crownfall5eClockwork2024.prepared(clock.mob,Crownfall5eClockwork2024.AID)
      && !Crownfall5eClockwork2024.prepared(clock.mob,"Spell_DispelMagic"),"Clockwork spells unlock at their required tiers");
  require(Crownfall5eClockwork2024.ready(clock.mob,clock.mob,false).contains("readied"),"ready a self Restore Balance");
  final int before=rolls[0];
  Crownfall5eWildMagic2024.roll(clock.mob,Crownfall5eDiviner2024.Test.CHECK,false,true,null);
  require(rolls[0]-before==1 && Crownfall5eClockwork2024.status(clock.mob).contains("uses remaining: 0"),"Balance spends one use and removes disadvantage");
  Crownfall5eClockwork2024.rest(clock.mob);
  require(Crownfall5eClockwork2024.status(clock.mob).contains("uses remaining: 1"),"long rest restores Balance");
  Crownfall5eCharacterData.save(clock.mob,Crownfall5eCombat.CoreClass.SORCERER,Crownfall5eCombat.xpForLevel(14));
  final int points=Crownfall5eSorcerer2024.points(clock.mob,14);
  require(Crownfall5eClockwork2024.ward(clock.mob,clock.mob,2).contains("wards")
      && Crownfall5eSorcerer2024.points(clock.mob,14)==points-2,"Bastion spends Sorcery Points for dice");
  require(Crownfall5eClockwork2024.reduce(clock.mob,10)==6 && Crownfall5eClockwork2024.reduce(clock.mob,10)==6
      && Crownfall5eClockwork2024.reduce(clock.mob,10)==10,"Bastion consumes one die by default until empty");
  require(Crownfall5eClockwork2024.trance(clock.mob,false).contains("one minute")
      && Crownfall5eClockwork2024.floor(clock.mob,1)==10 && Crownfall5eClockwork2024.floor(clock.mob,20)==20,"Trance floors low results and preserves natural 20");
 }

 private static void verifyAberrant()
 {
  final FakeMob psi=new FakeMob();
  Crownfall5eCharacterData.save(psi.mob,Crownfall5eCombat.CoreClass.SORCERER,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(psi.mob,"SORCERER",3,"Aberrant Sorcery"),"choose Aberrant Sorcery");
  final Crownfall5eSpellCatalog.Spell whispers=Crownfall5eSpellCatalog.find(Crownfall5eAberrant2024.WHISPERS);
  require(Crownfall5eAberrant2024.prepared(psi.mob).size()==5
      && !Crownfall5eAberrant2024.eligible(psi.mob,whispers),"Psionic Spells precede paid Psionic Sorcery");
  Crownfall5eCharacterData.save(psi.mob,Crownfall5eCombat.CoreClass.SORCERER,Crownfall5eCombat.xpForLevel(6));
  final int points=Crownfall5eSorcerer2024.points(psi.mob,6);
  require(!Crownfall5eAberrant2024.eligible(psi.mob,Crownfall5eSpellCatalog.find(Crownfall5eAberrant2024.MIND))
      && !Crownfall5eAberrant2024.eligible(psi.mob,Crownfall5eSpellCatalog.find("Spell_DetectMagic")),
      "cantrips and ordinary spells are excluded");
  require(!Crownfall5eAberrant2024.cast(psi.mob,whispers,()->false)
      && Crownfall5eSorcerer2024.points(psi.mob,6)==points,"failed invocation refunds points");
  require(Crownfall5eAberrant2024.cast(psi.mob,whispers,()->Crownfall5eAberrant2024.componentless(psi.mob))
      && Crownfall5eSorcerer2024.points(psi.mob,6)==points-1
      && !Crownfall5eAberrant2024.componentless(psi.mob),"successful cast spends points and scopes component bypass");
  require(Crownfall5eAberrant2024.psychicDefense(psi.mob),"Psychic Defenses starts at level six");
 }

 private static void verifyWildMagic(final int[] d20Rolls)
 {
  final FakeMob wild=new FakeMob();
  Crownfall5eCharacterData.save(wild.mob,Crownfall5eCombat.CoreClass.SORCERER,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(wild.mob,"SORCERER",3,"Wild Magic Sorcery"),"choose Wild Magic at level 3");
  require(Crownfall5eWildMagic2024.tides(wild.mob,"CHECK").contains("ready"),"declare Tides for a specific roll");
  final int before=d20Rolls[0];
  Crownfall5eDiviner2024.roll(wild.mob,Crownfall5eDiviner2024.Test.SAVE,false,false);
  require(Crownfall5eWildMagic2024.status(wild.mob).contains("ready for CHECK"),"an unmatched test preserves Tides");
  Crownfall5eDiviner2024.roll(wild.mob,Crownfall5eDiviner2024.Test.CHECK,false,false);
  require(d20Rolls[0]-before==3 && Crownfall5eWildMagic2024.status(wild.mob).contains("Tides of Chaos: spent"),
      "a matching test rolls two dice and spends Tides of Chaos");
  Crownfall5eWildMagic2024.surgeMode(wild.mob,false);
  final List<Integer> dice=new ArrayList<>();
  final java.util.function.IntUnaryOperator oracle=sides->{dice.add(sides); return sides==100?5:1;};
  Crownfall5eWildMagic2024.afterCast(wild.mob,3,1,oracle);
  require(dice.equals(Arrays.asList(100,4)) && Crownfall5eWildMagic2024.status(wild.mob).contains("Tides of Chaos: available"),
      "spent Tides skips the trigger d20 and forces a surge even when checks are off");
  dice.clear();
  Crownfall5eWildMagic2024.surgeMode(wild.mob,true);
  Crownfall5eWildMagic2024.afterCast(wild.mob,3,1,oracle);
  require(dice.isEmpty(),"the same turn cannot trigger another surge check");
  Crownfall5eWildMagic2024.afterCast(wild.mob,3,2,oracle);
  require(dice.equals(Arrays.asList(20)),"a non-20 causes no roll on the surge table");
  dice.clear();
  Crownfall5eWildMagic2024.afterCast(wild.mob,3,3,sides->{dice.add(sides);return sides==20?20:sides==100?5:1;});
  require(dice.equals(Arrays.asList(20,100,4)),"a 20 triggers the surge table and its secondary die");
  Crownfall5eCharacterData.save(wild.mob,Crownfall5eCombat.CoreClass.SORCERER,Crownfall5eCombat.xpForLevel(18));
  require(Crownfall5eWildMagic2024.tame(wild.mob,25).contains("1 to 24")
      && Crownfall5eWildMagic2024.tame(wild.mob,2).contains("ready"),"Tamed Surge excludes the final row");
  dice.clear();
  Crownfall5eWildMagic2024.afterCast(wild.mob,18,4,oracle);
  require(dice.equals(Arrays.asList(4)) && Crownfall5eWildMagic2024.status(wild.mob).contains("Tamed Surge: spent"),
      "Tamed Surge chooses a row while still rolling its secondary die");
  Crownfall5eWildMagic2024.rest(wild.mob);
  require(Crownfall5eWildMagic2024.status(wild.mob).contains("Tamed Surge: available"),"long rest restores Tamed Surge");
  require(Crownfall5eWildMagic2024.row(4)==1 && Crownfall5eWildMagic2024.row(5)==2
      && Crownfall5eWildMagic2024.row(100)==25,"all d100 boundaries map to the 25 surge rows");
 }

 private static void verifyDraconic()
 {
  final FakeMob dragon=new FakeMob();
  Crownfall5eCharacterData.save(dragon.mob,Crownfall5eCombat.CoreClass.SORCERER,Crownfall5eCombat.xpForLevel(2));
  require(!Crownfall5eSubclasses.choose(dragon.mob,"SORCERER",2,"Draconic Sorcery"),"Draconic Sorcery requires level 3");
  Crownfall5eCharacterData.save(dragon.mob,Crownfall5eCombat.CoreClass.SORCERER,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(dragon.mob,"SORCERER",3,"Draconic Sorcery"),"Draconic Sorcery preserves the compatible subclass key");
  require(Crownfall5eDraconic2024.bonusHP(dragon.mob)==3 && Crownfall5eDraconic2024.available(dragon.mob).size()==4
      && !Crownfall5eKnownSpells.canLearn(dragon.mob,"SORCERER",3,Crownfall5eDraconic2024.ORB),"starting Draconic Spells are always prepared");
  Crownfall5eCharacterData.save(dragon.mob,Crownfall5eCombat.CoreClass.SORCERER,Crownfall5eCombat.xpForLevel(6));
  require(Crownfall5eDraconic2024.bonusHP(dragon.mob)==6
      && Crownfall5eDraconic2024.choose(dragon.mob,"FIRE").contains("chosen")
      && !Crownfall5eDraconic2024.choose(dragon.mob,"COLD").contains("chosen:"),"affinity is chosen once");
  require(Crownfall5eDraconic2024.resist(dragon.mob,com.planet_ink.coffee_mud.Items.interfaces.Weapon.TYPE_BURNING,-1,13)==6
      && Crownfall5eDraconic2024.resist(dragon.mob,com.planet_ink.coffee_mud.Items.interfaces.Weapon.TYPE_FROSTING,-1,13)==13,
      "Elemental Affinity halves matching incoming damage");
  final Crownfall5eDraconic2024.Cast damage=Crownfall5eDraconic2024.cast(dragon.mob,Crownfall5eSpellCatalog.find("Spell_Fireball"),false,new ArrayList<>());
  dragon.charisma=18;
  damage.invoke(()->{
   require(Crownfall5eDraconic2024.damageBonus(dragon.mob,com.planet_ink.coffee_mud.Items.interfaces.Weapon.TYPE_FROSTING)==0,
       "nonmatching damage leaves the bonus available");
   require(Crownfall5eDraconic2024.damageBonus(dragon.mob,com.planet_ink.coffee_mud.Items.interfaces.Weapon.TYPE_BURNING)==4
       && Crownfall5eDraconic2024.damageBonus(dragon.mob,com.planet_ink.coffee_mud.Items.interfaces.Weapon.TYPE_BURNING)==0,
       "Charisma applies to exactly one damage roll in a cast");
   return true;
  });
  require(Crownfall5eDraconic2024.damageBonus(dragon.mob,com.planet_ink.coffee_mud.Items.interfaces.Weapon.TYPE_BURNING)==0,"affinity cast scope ends");
  Crownfall5eCharacterData.save(dragon.mob,Crownfall5eCombat.CoreClass.SORCERER,Crownfall5eCombat.xpForLevel(18));
  final Crownfall5eDraconic2024.Cast summon=Crownfall5eDraconic2024.cast(dragon.mob,Crownfall5eSpellCatalog.find(Crownfall5eDraconic2024.DRAGON),true,
      new ArrayList<>(Arrays.asList("BRIEF","FIRE")));
  require(summon.brief && !summon.invoke(()->false) && summon.invoke(()->true) && !summon.invoke(()->true),
      "only a successful free summon spends the Dragon Companion use");
  Crownfall5eDraconic2024.rest(dragon.mob);
  require(summon.invoke(()->true) && Crownfall5eIllusionist2024.dragonHP(7)==70,
      "long rest restores the free summon and slotted dragon HP scale");
 }

 private static void verifyFeyStep()
 {
  require(Crownfall5eFeyStep2024.inStepRange(-1) && Crownfall5eFeyStep2024.inStepRange(6)
      && !Crownfall5eFeyStep2024.inStepRange(7),"Fey Step uses a 30-foot limit when range is known");
  require(!Crownfall5eFeyStep2024.inCube(-1) && Crownfall5eFeyStep2024.inCube(0)
      && Crownfall5eFeyStep2024.inCube(1) && !Crownfall5eFeyStep2024.inCube(2),
      "Tricksy includes known nearby creatures instead of darkening the whole room");
  final FakeMob owner=new FakeMob();
  require(Crownfall5eIllusionist2024.step(owner.mob,null,null,true,false).contains("Summon a Fey Spirit"),
      "Fey Step requires an active fey");
 }

 private static void verifyIllusionist()
 {
  final FakeMob caster=new FakeMob(), attacker=new FakeMob();
  Crownfall5eCharacterData.save(caster.mob,Crownfall5eCombat.CoreClass.WIZARD,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(caster.mob,"WIZARD",3,"Illusionist"),"choose 2024 Illusionist alias");
  require(Crownfall5eIllusionist2024.grantsCantrip(caster.mob,Crownfall5eIllusionist2024.MINOR),"Improved Illusions grants Minor Illusion");
  require(Crownfall5eIllusionist2024.savant(caster.mob,Crownfall5eIllusionist2024.SILENT).contains("adds")
      && Crownfall5eIllusionist2024.savant(caster.mob,"Spell_MirrorImage").contains("adds")
      && !Crownfall5eIllusionist2024.savant(caster.mob,"Spell_Invisibility").contains("adds"),"two starting Illusion Savant choices");
  final Crownfall5eIllusionist2024.Cast minor=Crownfall5eIllusionist2024.cast(caster.mob,
      Crownfall5eSpellCatalog.find(Crownfall5eIllusionist2024.MINOR),0,false,new ArrayList<>(Arrays.asList("BOTH","BENCH","Footsteps")));
  require(minor.bonus() && minor.custom() && minor.invoke(()->Crownfall5eIllusionist2024.verbalOmitted(caster.mob))
      && !Crownfall5eIllusionist2024.verbalOmitted(caster.mob),"Minor Illusion supports paired effects and scoped silent casting");
  require(Crownfall5eIllusionist2024.rangeFeet(30,true)==90 && Crownfall5eIllusionist2024.rangeFeet(5,true)==5,"only ranges of at least 10 feet increase");
  Crownfall5eCharacterData.save(caster.mob,Crownfall5eCombat.CoreClass.WIZARD,Crownfall5eCombat.xpForLevel(10));
  require(Crownfall5eIllusionist2024.alwaysPrepared(caster.mob,Crownfall5eIllusionist2024.BEAST)
      && Crownfall5eIllusionist2024.alwaysPrepared(caster.mob,Crownfall5eIllusionist2024.FEY),"both Phantasmal Creatures spells are always prepared");
  final Crownfall5eIllusionist2024.Cast free=Crownfall5eIllusionist2024.cast(caster.mob,
      Crownfall5eSpellCatalog.find(Crownfall5eIllusionist2024.BEAST),2,true,new ArrayList<>());
  require(!free.invoke(()->false) && free.invoke(()->true) && !free.invoke(()->true),"a failed summon preserves the free cast");
  require(Crownfall5eIllusionist2024.spiritHP(true,"AIR",2,true)==10 && Crownfall5eIllusionist2024.spiritHP(true,"LAND",3,false)==35
      && Crownfall5eIllusionist2024.spiritHP(false,"FUMING",4,false)==40,"spectral summon HP uses the correct form and slot");
  Crownfall5eIllusionist2024.rest(caster.mob,false);
  require(!free.invoke(()->true),"short rest preserves free-cast expenditure");
  Crownfall5eIllusionist2024.rest(caster.mob,true);
  require(free.invoke(()->true),"long rest restores a free summon");
  require(Crownfall5eIllusionist2024.ready(caster.mob,true).contains("readied"),"ready Illusory Self");
  require(!Crownfall5eSpellcasting.attackLands(attacker.mob,caster.mob,1,20,10)
      && Crownfall5eIllusionist2024.status(caster.mob).contains("Illusory Self: available"),"a miss does not spend Illusory Self");
  require(!Crownfall5eSpellcasting.attackLands(attacker.mob,caster.mob,20,20,10)
      && Crownfall5eIllusionist2024.status(caster.mob).contains("Illusory Self: spent"),"a critical hit can be redirected");
  require(Crownfall5eIllusionist2024.recharge(caster.mob,1).contains("level 2 or higher")
      && Crownfall5eIllusionist2024.recharge(caster.mob,2).contains("restored"),"only level 2 or higher restores Illusory Self");
  require(Crownfall5eIllusionist2024.reality(caster.mob,"").contains("level 14"),"Illusory Reality has a level gate");
  Crownfall5eCharacterData.save(caster.mob,Crownfall5eCombat.CoreClass.WIZARD,Crownfall5eCombat.xpForLevel(14));
  require(Crownfall5eIllusionist2024.reality(caster.mob,"").contains("slotted Silent Image"),"Illusory Reality needs a qualifying active image");
 }

 private static void verifyDiviner(final int[] d20Rolls)
 {
  final FakeMob diviner=new FakeMob();
  Crownfall5eCharacterData.save(diviner.mob,Crownfall5eCombat.CoreClass.WIZARD,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(diviner.mob,"WIZARD",3,"Diviner"),"choose 2024 Diviner alias");
  Crownfall5eDiviner2024.rest(diviner.mob,false);
  require(Crownfall5eDiviner2024.status(diviner.mob).contains("Portent dice: []"),"a short rest does not roll Portent");
  Crownfall5eDiviner2024.rest(diviner.mob,true);
  require(Crownfall5eDiviner2024.status(diviner.mob).contains("[1=10, 2=10]"),"level 3 long rest records two dice");
  require(Crownfall5eDiviner2024.ready(diviner.mob,1,"SAVE",diviner.mob).contains("readied"),"declare a specific test before rolling");
  final int before=d20Rolls[0];
  require(Crownfall5eDiviner2024.replacement(diviner.mob,Crownfall5eDiviner2024.Test.ATTACK)==0,"wrong test leaves the die ready");
  Crownfall5eSpellcasting.rollSpellSave(diviner.mob,Crownfall5eCombat.SavingThrow.CONSTITUTION,15);
  require(d20Rolls[0]==before && Crownfall5eDiviner2024.status(diviner.mob).contains("[2=10]"),"save consumes one recorded result without rolling");
  Crownfall5eDiviner2024.ready(diviner.mob,2,"CHECK",diviner.mob);
  require(Crownfall5eDiviner2024.replacement(diviner.mob,Crownfall5eDiviner2024.Test.CHECK)==0
      && Crownfall5eDiviner2024.status(diviner.mob).contains("[2=10]"),"same window preserves the second die");
  require(Crownfall5eDiviner2024.savant(diviner.mob,"Spell_DetectMagic").contains("adds")
      && Crownfall5eDiviner2024.savant(diviner.mob,"Spell_DetectInvisible").contains("adds")
      && !Crownfall5eDiviner2024.savant(diviner.mob,"Spell_IdentifyObject").contains("adds"),"Savant enforces two initial choices");
  Crownfall5eCharacterData.save(diviner.mob,Crownfall5eCombat.CoreClass.WIZARD,Crownfall5eCombat.xpForLevel(6));
  final Crownfall5eSpellCatalog.Spell detection=Crownfall5eSpellCatalog.find("Spell_DetectMagic");
  require(Crownfall5eDiviner2024.savant(diviner.mob,"Spell_IdentifyObject").contains("adds"),"new slot tier can add a lower-level spell");
  require(Crownfall5eSpellSlots.spend(diviner.mob,"WIZARD",6,1)
      && Crownfall5eSpellSlots.spend(diviner.mob,"WIZARD",6,2),"set up expended slots");
  require(Crownfall5eDiviner2024.recovery(diviner.mob,detection,2,2)==0
      && Crownfall5eDiviner2024.recovery(diviner.mob,detection,3,0)==2,"recovery is strictly lower and defaults to highest");
  Crownfall5eDiviner2024.onSlotCast(diviner.mob,detection,3,1);
  final List<Crownfall5eSpellSlots.Slot> slots=Crownfall5eSpellSlots.load(diviner.mob,"WIZARD",6);
  require(slots.get(0).current==slots.get(0).maximum && slots.get(1).current<slots.get(1).maximum,
      "Expert Divination can choose an eligible lower slot");
  Crownfall5eCharacterData.save(diviner.mob,Crownfall5eCombat.CoreClass.WIZARD,Crownfall5eCombat.xpForLevel(14));
  require(Crownfall5eDiviner2024.activate(diviner.mob,"SIGHT").contains("opens")
      && Crownfall5eDiviner2024.freeSight(diviner.mob,Crownfall5eDiviner2024.SEE_INVISIBILITY),"The Third Eye enables free See Invisibility");
  Crownfall5eDiviner2024.startRest(diviner.mob);
  require(!Crownfall5eDiviner2024.freeSight(diviner.mob,Crownfall5eDiviner2024.SEE_INVISIBILITY)
      && Crownfall5eDiviner2024.activate(diviner.mob,"COMPREHENSION").contains("refreshes"),"rest start ends the mode without refreshing it");
  Crownfall5eDiviner2024.rest(diviner.mob,true);
  require(Crownfall5eDiviner2024.status(diviner.mob).contains("[1=10, 2=10, 3=10]")
      && Crownfall5eDiviner2024.status(diviner.mob).contains("Third Eye: available"),"Greater Portent replaces the dice and long rest restores Third Eye");
 }

 private static void verifyAbjurer(final int[] d20Rolls)
 {
  final FakeMob abjurer=new FakeMob();
  Crownfall5eCharacterData.save(abjurer.mob,Crownfall5eCombat.CoreClass.WIZARD,Crownfall5eCombat.xpForLevel(3));
  require(Crownfall5eSubclasses.choose(abjurer.mob,"WIZARD",3,"Abjurer"),"choose 2024 Abjurer alias");
  abjurer.intelligence=20;
  final Crownfall5eSpellCatalog.Spell mageArmor=Crownfall5eSpellCatalog.find("Spell_MageArmor");
  Crownfall5eAbjurer2024.onSlotCast(abjurer.mob,mageArmor,0);
  require(Crownfall5eAbjurer2024.wardDamage(abjurer.mob,5,false)==5,"zero-slot spell does not create a ward");
  Crownfall5eAbjurer2024.onSlotCast(abjurer.mob,mageArmor,1);
  require(Crownfall5eAbjurer2024.wardDamage(abjurer.mob,5,false)==0
      && Crownfall5eAbjurer2024.wardDamage(abjurer.mob,8,false)==2,"ward absorbs separately and passes overflow through");
  Crownfall5eAbjurer2024.onSlotCast(abjurer.mob,mageArmor,2);
  require(Crownfall5eAbjurer2024.wardDamage(abjurer.mob,5,false)==1,"zero-point ward recharges instead of reforming");
  Crownfall5eAbjurer2024.onLongRest(abjurer.mob);
  require(Crownfall5eAbjurer2024.wardDamage(abjurer.mob,1,false)==1,"long rest removes the ward");
  Crownfall5eCharacterData.save(abjurer.mob,Crownfall5eCombat.CoreClass.WIZARD,Crownfall5eCombat.xpForLevel(14));
  require(Crownfall5eAbjurer2024.alwaysPrepared(abjurer.mob,"Spell_Counterspell")
      && Crownfall5eAbjurer2024.alwaysPrepared(abjurer.mob,"Spell_DispelMagic"),"Spell Breaker always prepares both spells");
  int beforeSave=d20Rolls[0];
  Crownfall5eSpellcasting.rollSaveAgainstSpell(abjurer.mob,Crownfall5eCombat.SavingThrow.CONSTITUTION,15,false,false);
  require(d20Rolls[0]-beforeSave==2,"Spell Resistance grants advantage on a spell saving throw");
  beforeSave=d20Rolls[0];
  Crownfall5eSpellcasting.rollSpellSave(abjurer.mob,Crownfall5eCombat.SavingThrow.CONSTITUTION,15);
  require(d20Rolls[0]-beforeSave==1,"Spell Resistance does not affect an ordinary saving throw");
  require(Crownfall5eAbjurer2024.wardDamage(abjurer.mob,11,true)==5
      && Crownfall5eAbjurer2024.wardDamage(abjurer.mob,11,false)==11,"Spell Resistance applies only to spell damage");
  Crownfall5eAbjurer2024.onSlotCast(abjurer.mob,mageArmor,1);
  require(Crownfall5eAbjurer2024.wardDamage(abjurer.mob,70,true)==2,"resistance applies before the 33-point Ward");
  final Crownfall5eAbjurer2024.Cast dispelCast=Crownfall5eAbjurer2024.cast(abjurer.mob,
      Crownfall5eSpellCatalog.find("Spell_DispelMagic"),3,true);
  require(!dispelCast.invoke(null,()->{Crownfall5eAbjurer2024.markDispelFailure(abjurer.mob);return true;})
      && dispelCast.retainedSlot(),"Spell Breaker retains a slot after an attempted Dispel");
 }

 private static void verifyRitualCasting(Crownfall5e command) throws Exception
 {
  final Crownfall5eSpellCatalog.Spell detect=Crownfall5eSpellCatalog.find("Spell_DetectMagic");
  final Room room=(Room)Proxy.newProxyInstance(Room.class.getClassLoader(),new Class<?>[]{Room.class},
      (self,method,args)->null);
  final FakeMob evoker=new FakeMob();
  Crownfall5eCharacterData.save(evoker.mob,Crownfall5eCombat.CoreClass.WIZARD,Crownfall5eCombat.xpForLevel(14));
  require(Crownfall5eSubclasses.choose(evoker.mob,"WIZARD",14,"Evoker"),"activate Evoker with a real subclass choice");
  evoker.intelligence=20;
  final Crownfall5eEvoker2024.Cast ordinary=Crownfall5eEvoker2024.cast(evoker.mob,
      Crownfall5eSpellCatalog.find("Spell_CrownfallScorchingRay"),2,new ArrayList<>());
  ordinary.invoke(()->{
   require(Crownfall5eEvoker2024.damage(evoker.mob,2,6,0)==13,"Empowered Evocation adds Intelligence to the first damage roll");
   require(Crownfall5eEvoker2024.damage(evoker.mob,2,6,0)==8,"another ray gets its own roll without Empowered Evocation");
   return true;
  });
  final List<String> noBonus=new ArrayList<>(Arrays.asList("NOEMPOWER","target"));
  Crownfall5eEvoker2024.cast(evoker.mob,Crownfall5eSpellCatalog.find("Spell_CrownfallScorchingRay"),2,noBonus).invoke(()->{
   require(Crownfall5eEvoker2024.damage(evoker.mob,2,6,0)==8,"Evoker may decline Empowered Evocation");
   return true;
  });
  final List<String> overArgs=new ArrayList<>(Arrays.asList("OVERCHANNEL","target"));
  final Crownfall5eEvoker2024.Cast over=Crownfall5eEvoker2024.cast(evoker.mob,
      Crownfall5eSpellCatalog.find("Spell_Fireball"),4,overArgs);
  require(overArgs.equals(Arrays.asList("target")),"Overchannel consumes only the modifier");
  over.invoke(()->{
   require(Crownfall5eEvoker2024.damage(evoker.mob,9,6,0)==59,"Overchannel maximizes dice and retains Empowered Evocation");
   return true;
  });
  require(Crownfall5eEvoker2024.damage(evoker.mob,2,6,0)==8,"Evoker modifiers are scoped to the cast");
  require(Crownfall5eEvoker2024.recoilDice(0,3)==0 && Crownfall5eEvoker2024.recoilDice(1,3)==6
      && Crownfall5eEvoker2024.recoilDice(2,3)==9,"Overchannel recoil escalates per slot level");
  over.complete();
  require(Crownfall5eEvoker2024.uses(evoker.mob)==1,"successful Overchannel records a use");
  Crownfall5eEvoker2024.onLongRest(evoker.mob);
  require(Crownfall5eEvoker2024.uses(evoker.mob)==0,"long rest resets recoil history");
  final FakeMob recovery=new FakeMob();
  Crownfall5eCharacterData.save(recovery.mob,Crownfall5eCombat.CoreClass.WIZARD,Crownfall5eCombat.xpForLevel(5));
  require(Crownfall5eWizard2024.chooseSkill(recovery.mob,"ARCANA",true).contains("requires proficiency"),
      "Scholar requires existing proficiency");
  require(Crownfall5eWizard2024.chooseSkill(recovery.mob,"ARCANA",false).contains("gain proficiency")
      && Crownfall5eWizard2024.chooseSkill(recovery.mob,"ARCANA",true).contains("grants Expertise")
      && Crownfall5eWizard2024.expertise(recovery.mob,Crownfall5eCombat.Skill.ARCANA),"Scholar applies persistent Wizard expertise");
  require(Crownfall5eSpellSlots.spend(recovery.mob,"WIZARD",5,1)
      && Crownfall5eSpellSlots.spend(recovery.mob,"WIZARD",5,2),"spend mixed spell slots before recovery");
  Crownfall5eWizard2024.recover(recovery.mob,Crownfall5eCombat.CoreClass.WIZARD,5,Arrays.asList("1","2"));
  require(Crownfall5eSpellSlots.load(recovery.mob,"WIZARD",5).get(0).current==4
      && Crownfall5eSpellSlots.load(recovery.mob,"WIZARD",5).get(1).current==3,"Arcane Recovery restores selected mixed slots");
  require(Crownfall5eResourceLedger2024.current(recovery.mob,"WIZARD","Arcane Recovery",5)==0,
      "Arcane Recovery spends the long-rest use");
  Crownfall5eWizard2024.onLongRest(recovery.mob,5);
  require(Crownfall5eResourceLedger2024.current(recovery.mob,"WIZARD","Arcane Recovery",5)==1,
      "long rest readies Arcane Recovery");
  final FakeMob wizard=new FakeMob();
  wizard.room=room;
  wizard.invokeSuccess=true;
  wizard.spell(detect.id,Ability.ACODE_SPELL,()->wizard.attach(detect.id,wizard.mob));
  Crownfall5eCharacterData.save(wizard.mob,Crownfall5eCombat.CoreClass.WIZARD,0);
  require(!Crownfall5eConcentration.canCastRitual(wizard.mob,detect),"native ability alone does not grant a wizard ritual");
  require(Crownfall5eWizardSpellbook.learn(wizard.mob,1,detect.id),"record Wizard ritual in book");
  require(Crownfall5eConcentration.canCastRitual(wizard.mob,detect)
      && !Crownfall5ePreparedSpells.isPrepared(wizard.mob,detect.id),"Ritual Adept can use an unprepared book spell");
  require(!Crownfall5eConcentration.canCastRitual(wizard.mob,Crownfall5eSpellCatalog.find("Spell_Shield")),
      "Ritual Adept does not grant a ritual tag");
  command.execute(wizard.mob,Arrays.asList("5E","RITUAL",detect.id),0);
  require(Crownfall5eConcentration.isCastingRitual(wizard.mob),"the ritual command starts a timed cast");
  command.execute(wizard.mob,Arrays.asList("5E","RITUAL","CANCEL"),0);
  require(!Crownfall5eConcentration.isCastingRitual(wizard.mob),"cancel removes the timed cast");

  final long start=System.nanoTime();
  final long deadline=start+TimeUnit.SECONDS.toNanos(60);
  Crownfall5eConcentration.startRitual(wizard.mob,detect.id,Collections.emptyList(),start);
  Crownfall5eConcentration.tick(wizard.mob,deadline-1);
  require(wizard.invocations==0,"ritual cannot resolve early");
  Crownfall5eConcentration.onDamage(wizard.mob,20);
  require(Crownfall5eConcentration.isCastingRitual(wizard.mob),"successful concentration save preserves cast time");
  Crownfall5eConcentration.tick(wizard.mob,deadline);
  Crownfall5eConcentration.tick(wizard.mob,deadline+1);
  require(wizard.invocations==1 && wizard.slots("WIZARD",1)==2,"ritual resolves once at deadline without a spell slot");
  require(Crownfall5eConcentration.status(wizard.mob).contains("concentrating on Detect Magic"),
      "completed ritual maintains the actual native effect");
  Crownfall5eConcentration.startRitual(wizard.mob,detect.id,Collections.emptyList(),start);
  require(wizard.effects.isEmpty(),"beginning the ritual ends the old concentration effect");
  Crownfall5eConcentration.onDamage(wizard.mob,22);
  Crownfall5eConcentration.tick(wizard.mob,deadline);
  require(wizard.invocations==1 && !Crownfall5eConcentration.isCastingRitual(wizard.mob),
      "failed concentration save cancels the ritual before casting");

  final FakeMob cleric=new FakeMob();
  cleric.room=room;
  Crownfall5eCharacterData.save(cleric.mob,Crownfall5eCombat.CoreClass.CLERIC,0);
  require(!Crownfall5eConcentration.canCastRitual(cleric.mob,detect),"Cleric needs a prepared spell");
  require(Crownfall5ePreparedSpells.prepare(cleric.mob,"CLERIC",1,detect.id),"Cleric prepares Detect Magic");
  require(Crownfall5eConcentration.canCastRitual(cleric.mob,detect),"Cleric can ritual cast a prepared spell");
  cleric.spell(detect.id,Ability.ACODE_SPELL);
  Crownfall5eConcentration.startRitual(cleric.mob,detect.id,Collections.emptyList(),start);
  cleric.room=null;
  Crownfall5eConcentration.tick(cleric.mob,deadline);
  require(cleric.invocations==0 && !Crownfall5eConcentration.isCastingRitual(cleric.mob),"leaving interrupts the ritual");

  final FakeMob warlock=new FakeMob();
  warlock.room=room;
  warlock.invokeSuccess=true;
  Crownfall5eCharacterData.save(warlock.mob,Crownfall5eCombat.CoreClass.WARLOCK,0);
  require(Crownfall5eKnownSpells.learn(warlock.mob,"WARLOCK",1,detect.id),"Warlock records a prepared ritual");
  warlock.spell(detect.id,Ability.ACODE_SPELL);
  Crownfall5eConcentration.startRitual(warlock.mob,detect.id,Collections.emptyList(),start);
  command.execute(warlock.mob,Arrays.asList("5E","CAST","1",detect.id),0);
  require(warlock.invocations==0,"normal casting cannot run alongside a ritual");
  Crownfall5eConcentration.tick(warlock.mob,deadline);
  require(warlock.invocations==1 && Crownfall5eSpellSlots.currentPactSlots(warlock.mob,"WARLOCK",1)==1,
      "a prepared Warlock ritual does not spend Pact Magic");
 }

 private static void verifyConcentration(Crownfall5e command) throws Exception
 {
  final FakeMob caster=new FakeMob();
  final FakeMob ally=new FakeMob();
  final FakeMob outsider=new FakeMob();
  final Crownfall5eSpellCatalog.Spell bless=Crownfall5eSpellCatalog.find("Prayer_Bless");
  final Crownfall5eSpellCatalog.Spell detect=Crownfall5eSpellCatalog.find("Spell_DetectMagic");
  Crownfall5eCharacterData.save(caster.mob,Crownfall5eCombat.CoreClass.CLERIC,0);
  require(Crownfall5ePreparedSpells.prepare(caster.mob,"CLERIC",1,bless.id),"Cleric prepares Bless");
  require(Crownfall5ePreparedSpells.prepare(caster.mob,"CLERIC",1,detect.id),"Cleric prepares Detect Magic");
  caster.spell(bless.id,Ability.ACODE_PRAYER,()->ally.attach(bless.id,caster.mob));
  caster.spell(detect.id,Ability.ACODE_SPELL);
  outsider.attach(bless.id,outsider.mob);
  caster.invokeSuccess=true;
  command.execute(caster.mob,Arrays.asList("5E","CAST","1",bless.id),0);
  require(Crownfall5eConcentration.status(caster.mob).contains("Bless"),"mapped cast tracks its ally effect");
  command.execute(caster.mob,Arrays.asList("5E","CAST","1",detect.id),0);
  require(ally.effects.containsKey(bless.id),"turn-rejected spell does not begin casting or end Bless");
  require(Crownfall5eConcentration.damageSaveDC(1)==10 && Crownfall5eConcentration.damageSaveDC(21)==10
      && Crownfall5eConcentration.damageSaveDC(23)==11 && Crownfall5eConcentration.damageSaveDC(200)==30,
      "concentration DC uses the floor, rounded-down half damage, and 30 cap");
  Crownfall5eConcentration.onDamage(caster.mob,21);
  require(ally.effects.containsKey(bless.id),"a Constitution save equal to the DC maintains concentration");
  Crownfall5eConcentration.onDamage(caster.mob,23);
  require(!ally.effects.containsKey(bless.id) && outsider.effects.containsKey(bless.id),
      "failed concentration save ends only the caster's attached effects");

  Crownfall5eConcentration.invoke(caster.mob,bless,()->{
   ally.attach(bless.id,caster.mob);
   caster.attach(bless.id,caster.mob);
   return true;
  });
  Crownfall5eConcentration.invoke(caster.mob,detect,()->{
   require(ally.effects.isEmpty() && caster.effects.isEmpty(),"old effects end before the next concentration invocation");
   return false;
  });
  require(!Crownfall5eConcentration.end(caster.mob),"a failed replacement leaves no active concentration");
  Crownfall5eConcentration.invoke(caster.mob,detect,()->{caster.attach(detect.id,caster.mob);return true;});
  Crownfall5eConcentration.invoke(caster.mob,Crownfall5eSpellCatalog.find("Chant_Barkskin"),()->true);
  require(caster.effects.containsKey(detect.id),"2024 Barkskin does not interrupt concentration");
  caster.stats.setDisposition(PhyStats.IS_SLEEPING);
  Crownfall5eConcentration.refresh(caster.mob);
  require(caster.effects.isEmpty(),"native sleep breaks concentration");
  caster.stats.setDisposition(0);
  Crownfall5eConcentration.invoke(caster.mob,bless,()->{ally.attach(bless.id,caster.mob);return true;});
  command.execute(caster.mob,Arrays.asList("5E","CONCENTRATION","END"),0);
  require(ally.effects.isEmpty(),"the END command voluntarily drops concentration");
  Crownfall5eConcentration.invoke(caster.mob,bless,()->{ally.attach(bless.id,caster.mob);return true;});
  ally.effects.remove(bless.id);
  ally.attach(bless.id,outsider.mob);
  Crownfall5eConcentration.refresh(caster.mob);
  require(!Crownfall5eConcentration.end(caster.mob) && ally.effects.containsKey(bless.id),
      "natural expiration clears tracking and preserves replacement effects from other casters");
 }

 private static void verifySlotlessCasting(Crownfall5e command) throws Exception
 {
  final FakeMob wizard=new FakeMob();
  Crownfall5eCharacterData.save(wizard.mob,Crownfall5eCombat.CoreClass.WIZARD,Crownfall5eCombat.xpForLevel(20));
  for(final String id:Arrays.asList("Spell_MagicMissile","Spell_Fireball","Spell_Fly"))
   require(Crownfall5eWizardSpellbook.learn(wizard.mob,20,id),"learn "+id);
  require(Crownfall5ePreparedSpells.prepare(wizard.mob,"WIZARD",20,"Spell_MagicMissile"),"prepare slotted spell");
  require(Crownfall5eWizardCapstones.setSignatures(wizard.mob,20,"Spell_Fireball","Spell_Fly"),"select free signature spells");
  for(final String id:Arrays.asList("Spell_MagicMissile","Spell_Light","Spell_Fly")) wizard.spell(id,Ability.ACODE_SPELL);
  wizard.invokeSuccess=true;

  command.execute(wizard.mob,Arrays.asList("5E","CAST","1","Spell_MagicMissile"),0);
  command.execute(wizard.mob,Arrays.asList("5E","CAST","0","Spell_Light"),0);
  command.execute(wizard.mob,Arrays.asList("5E","CAST","3","Spell_Fly"),0);
  require(wizard.invocations==3 && wizard.slots("WIZARD",20)==3
      && Crownfall5eSpellSlots.load(wizard.mob,"WIZARD",20).get(2).current==3,
      "cantrip and free signature spell can follow a slotted cast");
  command.execute(wizard.mob,Arrays.asList("5E","CAST","2","Spell_MagicMissile"),0);
  require(wizard.invocations==3 && Crownfall5eSpellSlots.load(wizard.mob,"WIZARD",20).get(1).current==3,
      "a different slot level still shares the same turn gate");
 }

 private static void verifySmiteSharesTurn(Crownfall5e command) throws Exception
 {
  final List<String> bless=Arrays.asList("5E","CAST","1","Prayer_Bless");
  for(final boolean smiteFirst:new boolean[]{false,true})
  {
   final FakeMob paladin=new FakeMob();
   Crownfall5eCharacterData.save(paladin.mob,Crownfall5eCombat.CoreClass.PALADIN,Crownfall5eCombat.xpForLevel(2));
   require(Crownfall5ePreparedSpells.prepare(paladin.mob,"PALADIN",2,"Prayer_Bless"),"prepare Paladin spell");
   paladin.spell("Prayer_Bless",Ability.ACODE_PRAYER);
   paladin.invokeSuccess=true;
   Crownfall5eDivineSmite.ready(paladin.mob,1);
   if(smiteFirst)
   {
    require(Crownfall5eDivineSmite.consumeOnHit(paladin.mob,null,true,false)==8,"readied Smite resolves on a hit");
    command.execute(paladin.mob,bless,0);
    require(paladin.invocations==0,"Smite blocks a later slotted spell");
   }
   else
   {
    command.execute(paladin.mob,bless,0);
    require(paladin.invocations==1 && Crownfall5eDivineSmite.consumeOnHit(paladin.mob,null,true,false)==0,
        "slotted spell blocks a later Smite");
   }
   require(paladin.slots("PALADIN",2)==1,"Smite and spell share exactly one slot expenditure");
  }
 }

 private static void verifyPendingCast()
 {
  final FakeMob cleric=new FakeMob();
  require(Crownfall5eSpellSlots.castWithSlot(cleric.mob,"CLERIC",1,1,()->{
   require(!Thread.holdsLock(cleric.mob),"native invocation runs outside the MOB monitor");
   require(Crownfall5eSpellSlots.castWithSlot(cleric.mob,"CLERIC",1,1,()->true)
       ==Crownfall5eSpellSlots.CastResult.TURN_LIMIT,"a nested invocation cannot reserve a second cast");
   require(!Crownfall5eSpellSlots.spend(cleric.mob,"CLERIC",1,1),"manual expenditure cannot take the pending slot");
   return false;
  })==Crownfall5eSpellSlots.CastResult.INVOKE_FAILED,"failed cast releases the reservation");
  require(cleric.slots("CLERIC",1)==2,"failed reservation leaves both slots intact");
  require(Crownfall5eSpellSlots.castWithSlot(cleric.mob,"CLERIC",1,1,()->true)
      ==Crownfall5eSpellSlots.CastResult.CAST,"retry can spend a slot after a failed invocation");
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
  final Map<String,Ability> effects=new HashMap<String,Ability>();
  final PhyStats stats=new DefaultPhyStats();
  Room room;
  boolean invokeSuccess;
  int intelligence=10, charisma=10;
  int invocations;

  int slots(String className,int level)
  {
   return Crownfall5eSpellSlots.load(mob,className,level).get(0).current;
  }

  void spell(String id,int code)
  {
   spell(id,code,()->{});
  }

  void spell(String id,int code,Runnable effect)
  {
   abilities.add((Ability)Proxy.newProxyInstance(Ability.class.getClassLoader(),new Class<?>[]{Ability.class},
      (self,method,args)->{
       switch(method.getName())
       {
       case "ID": return id;
       case "classificationCode": return code;
       case "invoke": invocations++; if(invokeSuccess) effect.run(); return invokeSuccess;
       default: throw new AssertionError(method.getName());
       }
      }));
  }
  void attach(String id,MOB caster)
  {
   final Ability effect=(Ability)Proxy.newProxyInstance(Ability.class.getClassLoader(),new Class<?>[]{Ability.class},
       (self,method,args)->{
        switch(method.getName())
        {
        case "ID": return id;
        case "invoker": return caster;
        case "affecting": return mob;
        case "unInvoke": effects.remove(id); return null;
        default: throw new AssertionError(method.getName());
        }
       });
   effects.put(id,effect);
   Crownfall5eConcentration.effectAttached(effect);
  }
  public Object invoke(Object proxy,Method method,Object[] args) {
   String n=method.getName();
   if(n.equals("addTattoo")){tattoos.add((String)args[0]);return Boolean.TRUE;}
   if(n.equals("delTattoo")){tattoos.remove((String)args[0]);return Boolean.TRUE;}
   if(n.equals("findTattooStartsWith")) return null;
   if(n.equals("items")) return java.util.Collections.enumeration(java.util.Collections.emptyList());
   if(n.equals("phyStats")) return stats;
   if(n.equals("hashCode")) return System.identityHashCode(proxy);
   if(n.equals("equals")) return proxy==args[0];
   if(n.equals("charStats")) return Proxy.newProxyInstance(CharStats.class.getClassLoader(),
       new Class<?>[]{CharStats.class},(self,m,a)->a!=null && a.length==1 && Integer.valueOf(CharStats.STAT_INTELLIGENCE).equals(a[0])?intelligence:
       a!=null && a.length==1 && Integer.valueOf(CharStats.STAT_CHARISMA).equals(a[0])?charisma:10);
   if(n.equals("fetchEffect")) return effects.get(args[0]);
   if(n.equals("location")) return room;
   if(n.equals("getGroupMembers")) return args[0];
   if(n.equals("allAbilities")) return Collections.enumeration(abilities);
   if(n.equals("fetchAbility"))
   {
    for(final Ability ability:abilities) if(ability.ID().equalsIgnoreCase(String.valueOf(args[0]))) return ability;
    return null;
   }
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
