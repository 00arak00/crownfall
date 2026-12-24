package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;

/** Fighter Indomitable: persistent long-rest rerolls for failed saving throws. */
public final class Crownfall5eIndomitable
{
    private Crownfall5eIndomitable() {}

    /** 2014 Fighter uses: one at 9, two at 13, three at 17. */
    public static int usesPerLongRest(final int fighterLevel)
    {
        if(fighterLevel<9) return 0;
        if(fighterLevel>=17) return 3;
        if(fighterLevel>=13) return 2;
        return 1;
    }

    public static boolean eligible(final String classID, final int level)
    {
        return (classID!=null) && classID.equalsIgnoreCase("FIGHTER") && (usesPerLongRest(level)>0);
    }

    /** A player elects to use the feature before the reroll; successful first rolls never spend it. */
    public static boolean shouldReroll(final boolean firstRollSucceeded, final boolean requested)
    {
        return requested && !firstRollSucceeded;
    }

    public static boolean rerollSucceeds(final int rerollD20, final int saveBonus, final int dc)
    {
        if((rerollD20<1)||(rerollD20>20)) throw new IllegalArgumentException("A d20 result must be between 1 and 20");
        return rerollD20+saveBonus>=dc;
    }

    /** Spend one persistent Indomitable use. The resource ledger refreshes it on a long rest. */
    public static boolean spendUse(final MOB mob)
    {
        if(mob==null) return false;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if((r.characterClass!=Crownfall5eCombat.CoreClass.FIGHTER)||(usesPerLongRest(r.level)==0)) return false;
        final int cha=mob.charStats().getStat(CharStats.STAT_CHARISMA);
        return Crownfall5eFeatureData.spend(mob,"FIGHTER",r.level,cha,"Indomitable",1);
    }

    public static String status(final MOB mob)
    {
        if(mob==null) return "No character.";
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if((r.characterClass!=Crownfall5eCombat.CoreClass.FIGHTER)||(usesPerLongRest(r.level)==0))
            return "Indomitable unlocks at Fighter level 9.";
        final int cha=mob.charStats().getStat(CharStats.STAT_CHARISMA);
        for(final Crownfall5eFeatureData.Entry e:Crownfall5eFeatureData.load(mob,"FIGHTER",r.level,cha))
            if(e.name.equalsIgnoreCase("Indomitable"))
                return "Indomitable: "+e.current+"/"+e.maximum+" uses remaining (long rest).";
        return "Indomitable resource is unavailable.";
    }
}
