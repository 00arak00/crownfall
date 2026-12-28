package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** The 2024 Archdruid retains a finite Wild Shape pool. */
public final class Crownfall5eArchdruid
{
    private Crownfall5eArchdruid() {}

    static int evergreenRecovery(final int level, final int current)
    {
        return level>=20 && current==0?1:0;
    }

    static void onInitiative(final MOB mob)
    {
        final int level=Crownfall5eDruid2024.level(mob);
        if(level<20) return;
        synchronized(mob)
        {
            if(evergreenRecovery(level,Crownfall5eDruid2024.current(mob,level))>0 && Crownfall5eDruid2024.recover(mob,level)>0)
                mob.tell("Evergreen Wild Shape restores one use.");
        }
    }

    public static String status(final MOB mob)
    {
        if(Crownfall5eDruid2024.level(mob)<20) return "Archdruid requires Druid level 20.";
        return "Evergreen Wild Shape restores one use on initiative when empty. Use 5E DRUID NATURE <uses> to create a spell slot.";
    }
}
