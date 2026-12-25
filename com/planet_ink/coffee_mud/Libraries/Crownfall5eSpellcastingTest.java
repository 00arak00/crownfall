package com.planet_ink.coffee_mud.Libraries;

import java.lang.reflect.Proxy;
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
                check(method.getName().equals("roll") && ((Integer)roll[1])==8,"Cure Wounds uses d8s");
                return ((Integer)roll[0])*4+((Integer)roll[2]);
            });
        check(Crownfall5eSpellcasting.cureWoundsHealing(1,16,dice)==11,"level 1 uses 2d8 plus the modifier");
        check(Crownfall5eSpellcasting.cureWoundsHealing(2,16,dice)==19,"level 2 adds two dice without repeating the modifier");
        check(Crownfall5eSpellcasting.cureWoundsHealing(9,9,dice)==71,"level 9 uses 18d8 and applies a negative modifier");
        final DiceLibrary ones=(DiceLibrary)Proxy.newProxyInstance(DiceLibrary.class.getClassLoader(),
            new Class<?>[]{DiceLibrary.class},(proxy,method,roll)->((Integer)roll[0])+((Integer)roll[2]));
        check(Crownfall5eSpellcasting.cureWoundsHealing(1,1,ones)==0,"healing cannot be negative");
        System.out.println("PASS: spellcasting ability, DC, attack bonus, and 2024 Cure Wounds scaling.");
    }
}
