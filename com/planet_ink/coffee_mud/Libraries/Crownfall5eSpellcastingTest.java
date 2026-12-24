package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;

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
        System.out.println("PASS: spellcasting ability, DC, attack bonus, and class mapping.");
    }
}
