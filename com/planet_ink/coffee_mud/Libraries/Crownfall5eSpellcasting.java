package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Libraries.interfaces.DiceLibrary;

/** 5e spellcasting ability and proficiency calculations for the single-class rules layer. */
public final class Crownfall5eSpellcasting
{
    private Crownfall5eSpellcasting() {}

    public static int abilityStat(final String className)
    {
        if(className==null) return -1;
        final String c=className.toUpperCase();
        if(c.equals("BARD")||c.equals("PALADIN")||c.equals("SORCERER")||c.equals("WARLOCK"))
            return CharStats.STAT_CHARISMA;
        if(c.equals("CLERIC")||c.equals("DRUID")||c.equals("RANGER"))
            return CharStats.STAT_WISDOM;
        if(c.equals("WIZARD")) return CharStats.STAT_INTELLIGENCE;
        return -1;
    }

    public static int abilityModifier(final int score)
    {
        return (int)Math.floor((score-10)/2.0);
    }

    public static int cureWoundsHealing(final int slotLevel, final int abilityScore, final DiceLibrary dice)
    {
        return Math.max(0,dice.roll(2*slotLevel,8,abilityModifier(abilityScore)));
    }

    public static int spellSaveDC(final String className, final int level, final int abilityScore)
    {
        if(abilityStat(className)<0) return 0;
        return 8+Crownfall5eCombat.proficiencyBonus(level)+abilityModifier(abilityScore);
    }

    public static int spellAttackBonus(final String className, final int level, final int abilityScore)
    {
        if(abilityStat(className)<0) return 0;
        return Crownfall5eCombat.proficiencyBonus(level)+abilityModifier(abilityScore);
    }

    public static boolean isSpellcastingClass(final String className)
    {
        return abilityStat(className)>=0 || (className!=null && className.equalsIgnoreCase("WARLOCK"));
    }

    public static boolean isSpellAbility(final Ability ability)
    {
        if(ability==null) return false;
        final int code=ability.classificationCode() & Ability.ALL_ACODES;
        return code==Ability.ACODE_SPELL || code==Ability.ACODE_PRAYER || code==Ability.ACODE_CHANT;
    }
}
