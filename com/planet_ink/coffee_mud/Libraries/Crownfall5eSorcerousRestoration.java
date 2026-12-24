package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** 2014 Sorcerer level-20 Sorcerous Restoration. */
public final class Crownfall5eSorcerousRestoration
{
    private Crownfall5eSorcerousRestoration() {}

    public static boolean eligible(final String classID, final int level)
    {
        return (classID!=null) && classID.equalsIgnoreCase("SORCERER") && (level>=20);
    }

    /** Restore up to four expended points, never exceeding the Sorcerer's maximum. */
    public static int recoveryAmount(final int current, final int maximum)
    {
        if((current<0)||(maximum<0)||(current>maximum))
            throw new IllegalArgumentException("Sorcery point values must satisfy 0 <= current <= maximum.");
        return Math.min(4,maximum-current);
    }

    /** Called when the adapter processes a short rest; returns points actually restored. */
    public static int onShortRest(final MOB mob)
    {
        if(mob==null) return 0;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        if(!eligible(record.characterClass==null?null:record.characterClass.name(),record.level)) return 0;
        final int charisma=mob.charStats().getStat(CharStats.STAT_CHARISMA);
        return Crownfall5eFeatureData.restore(mob,"SORCERER",record.level,charisma,"Sorcery Points",4);
    }

    public static String status(final MOB mob)
    {
        if(mob==null) return "Sorcerous Restoration requires a Sorcerer of level 20.";
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        if(!eligible(record.characterClass==null?null:record.characterClass.name(),record.level))
            return "Sorcerous Restoration unlocks at Sorcerer level 20.";
        final int charisma=mob.charStats().getStat(CharStats.STAT_CHARISMA);
        for(final Crownfall5eFeatureData.Entry entry:Crownfall5eFeatureData.load(mob,"SORCERER",record.level,charisma))
            if(entry.name.equalsIgnoreCase("Sorcery Points"))
                return "Sorcerous Restoration is active. Sorcery Points: "+entry.current+"/"+entry.maximum+". Each short rest restores up to 4 expended points.";
        return "Sorcerous Restoration is unlocked, but the Sorcery Points resource pool is unavailable.";
    }
}
