package com.planet_ink.coffee_mud.Libraries;

import java.lang.reflect.Proxy;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Libraries.interfaces.DiceLibrary;

public class Crownfall5eSpellcastingTest
{
    private static void check(final boolean ok, final String message)
    { if(!ok) throw new RuntimeException(message); }
    public static void main(final String[] args)
    {
        check(Crownfall5eSpellcasting.abilityStat("Wizard")==CharStats.STAT_INTELLIGENCE,"Wizard uses Intelligence");
        check(Crownfall5eSpellcasting.abilityStat("Cleric")==CharStats.STAT_WISDOM,"Cleric uses Wisdom");
        check(Crownfall5eSpellcasting.abilityStat("Paladin")==CharStats.STAT_CHARISMA,"Paladin uses Charisma");
        check(Crownfall5eSpellcasting.abilityStat("Ranger")==CharStats.STAT_WISDOM,"Ranger uses Wisdom");
        check(Crownfall5eSpellcasting.abilityStat("Fighter")==-1,"Fighter has no spellcasting ability");
        check(Crownfall5eSpellcasting.spellSaveDC("Wizard",5,16)==14,"Wizard DC at level 5, INT 16");
        check(Crownfall5eSpellcasting.spellAttackBonus("Wizard",5,16)==6,"Wizard attack at level 5, INT 16");
        check(Crownfall5eSpellcasting.abilityModifier(9)==-1,"negative modifier floors correctly");
        check(Crownfall5eSpellcasting.isSpellcastingClass("Warlock"),"Warlock is spellcasting class");
        final DiceLibrary dice=(DiceLibrary)Proxy.newProxyInstance(DiceLibrary.class.getClassLoader(),
            new Class<?>[]{DiceLibrary.class},(proxy,method,roll)->{
                check(method.getName().equals("roll") && ((Integer)roll[1])==8,"Cure Wounds and Shocking Grasp use d8s");
                return ((Integer)roll[0])*4+((Integer)roll[2]);
            });
        check(Crownfall5eSpellcasting.cureWoundsHealing(1,16,dice)==11,"level 1 uses 2d8 plus the modifier");
        check(Crownfall5eSpellcasting.cureWoundsHealing(2,16,dice)==19,"level 2 adds two dice without repeating the modifier");
        check(Crownfall5eSpellcasting.cureWoundsHealing(9,9,dice)==71,"level 9 uses 18d8 and applies a negative modifier");
        final DiceLibrary ones=(DiceLibrary)Proxy.newProxyInstance(DiceLibrary.class.getClassLoader(),
            new Class<?>[]{DiceLibrary.class},(proxy,method,roll)->((Integer)roll[0])+((Integer)roll[2]));
        check(Crownfall5eSpellcasting.cureWoundsHealing(1,1,ones)==0,"healing cannot be negative");
        final DiceLibrary fireDice=(DiceLibrary)Proxy.newProxyInstance(DiceLibrary.class.getClassLoader(),
            new Class<?>[]{DiceLibrary.class},(proxy,method,roll)->{
                check(method.getName().equals("roll") && ((Integer)roll[1])==6,"Burning Hands uses d6s");
                return ((Integer)roll[0])*3+((Integer)roll[2]);
            });
        check(Crownfall5eSpellcasting.burningHandsDamage(1,fireDice)==9,"Burning Hands starts at 3d6");
        check(Crownfall5eSpellcasting.burningHandsDamage(3,fireDice)==15,"Burning Hands adds one die per higher slot");
        check(Crownfall5eSpellcasting.burningHandsDamage(9,fireDice)==33,"level 9 Burning Hands uses 11d6");
        check(Crownfall5eSpellcasting.dexterityHalfDamage(15,true,false)==7,"successful save halves and rounds down");
        check(Crownfall5eSpellcasting.dexterityHalfDamage(15,false,false)==15,"failed save takes full damage");
        check(Crownfall5eSpellcasting.dexterityHalfDamage(15,true,true)==0,"Evasion negates successful save damage");
        check(Crownfall5eSpellcasting.dexterityHalfDamage(15,false,true)==7,"Evasion halves failed save damage");
        check(Crownfall5eSpellcasting.spellAttackHits(10,6,16),"spell attack hits when it meets AC");
        check(!Crownfall5eSpellcasting.spellAttackHits(9,6,16),"spell attack misses below AC");
        check(!Crownfall5eSpellcasting.spellAttackHits(1,25,10),"natural 1 misses");
        check(Crownfall5eSpellcasting.spellAttackHits(20,0,30),"natural 20 hits");
        check(Crownfall5eSpellcasting.shockingGraspDamage(1,false,dice)==4,"Shocking Grasp starts at 1d8");
        check(Crownfall5eSpellcasting.shockingGraspDamage(5,false,dice)==8,"level 5 Shocking Grasp uses 2d8");
        check(Crownfall5eSpellcasting.shockingGraspDamage(11,false,dice)==12,"level 11 Shocking Grasp uses 3d8");
        check(Crownfall5eSpellcasting.shockingGraspDamage(17,true,dice)==32,"critical doubles the four scaled dice");
        final Ability mapped=(Ability)Proxy.newProxyInstance(Ability.class.getClassLoader(),
            new Class<?>[]{Ability.class},(proxy,method,values)->null);
        final Ability other=(Ability)Proxy.newProxyInstance(Ability.class.getClassLoader(),
            new Class<?>[]{Ability.class},(proxy,method,values)->null);
        check(Crownfall5eSpellcasting.withResolvedCombat(mapped,()->
            Crownfall5eSpellcasting.resolvesCombat(mapped) && !Crownfall5eSpellcasting.resolvesCombat(other)),
            "native rolls are suppressed only for the active mapped spell");
        check(!Crownfall5eSpellcasting.resolvesCombat(mapped),"native resolution is restored after the cast");
        System.out.println("PASS: spellcasting ability, attacks, save damage, and spell scaling.");
    }
}
