package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;

/** Live Fighter feature adapters. Action Surge currently grants one immediate weapon attack. */
public final class Crownfall5eFighterFeatures
{
    private Crownfall5eFighterFeatures() {}

    /**
     * Number of attacks in a Fighter's Attack action under the 2014 5e
     * progression. This is a rules calculation only; CoffeeMud's current
     * combat action scheduler does not yet expose a safe per-action hook.
     */
    public static int attacksPerAction(final int fighterLevel)
    {
        return attacksPerAction("FIGHTER",fighterLevel);
    }

    /**
     * 2014 5e Extra Attack progression for the five core classes that receive
     * it. This is a rules lookup only; CoffeeMud still lacks a safe shared
     * Attack-action boundary, so it is not a live repeat-attack scheduler.
     */
    public static int attacksPerAction(final String classID, final int classLevel)
    {
        if((classID==null)||(classLevel<1)) return 0;
        final String id=classID.trim().toUpperCase(java.util.Locale.ROOT);
        if(id.equals("FIGHTER"))
        {
            if(classLevel>=20) return 4;
            if(classLevel>=11) return 3;
            if(classLevel>=5) return 2;
            return 1;
        }
        if(id.equals("BARBARIAN")||id.equals("MONK")||id.equals("PALADIN")||id.equals("RANGER"))
            return classLevel>=5?2:1;
        return 0;
    }

    /** Additional weapon attacks beyond the first attack in one Attack action. */
    public static int additionalAttacksPerAction(final String classID, final int classLevel)
    {
        return Math.max(0,attacksPerAction(classID,classLevel)-1);
    }

    public static int actionSurgeUses(final int fighterLevel)
    {
        if(fighterLevel<2) return 0;
        return fighterLevel>=17?2:1;
    }

    public static boolean eligibleForActionSurge(final String className, final int fighterLevel,
                                                  final boolean hasCombatTarget)
    {
        return "FIGHTER".equalsIgnoreCase(className) && (fighterLevel>=2) && hasCombatTarget;
    }

    /** Spend one use after the host has accepted the additional attack message. */
    public static boolean spendActionSurge(final MOB mob)
    {
        if(mob==null) return false;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if((r.characterClass!=Crownfall5eCombat.CoreClass.FIGHTER)||(r.level<2)) return false;
        final int cha=mob.charStats().getStat(CharStats.STAT_CHARISMA);
        return Crownfall5eFeatureData.spend(mob,"FIGHTER",r.level,cha,"Action Surge",1);
    }

    public static String status(final MOB mob)
    {
        if(mob==null) return "No character.";
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if((r.characterClass!=Crownfall5eCombat.CoreClass.FIGHTER)||(r.level<2))
            return "Action Surge unlocks at Fighter level 2.";
        for(final Crownfall5eFeatureData.Entry e:Crownfall5eFeatureData.load(mob,"FIGHTER",r.level,
                mob.charStats().getStat(CharStats.STAT_CHARISMA)))
            if(e.name.equalsIgnoreCase("Action Surge"))
                return "Action Surge: "+e.current+"/"+e.maximum+" uses remaining (short rest).";
        return "Action Surge resource is unavailable.";
    }
}
