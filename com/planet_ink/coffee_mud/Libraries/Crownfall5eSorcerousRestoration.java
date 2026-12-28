package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

public final class Crownfall5eSorcerousRestoration
{
    private static final String USED="CROWNFALL5E_SORCEROUS_RESTORATION";
    private Crownfall5eSorcerousRestoration() {}

    public static boolean eligible(final String cls, final int level)
    {
        return "SORCERER".equalsIgnoreCase(cls) && level>=5;
    }

    static int recoveryAmount(final int current, final int level)
    {
        if(current<0 || current>level) throw new IllegalArgumentException("Invalid Sorcery Point balance.");
        return level<5?0:Math.min(level/2,level-current);
    }

    public static int onShortRest(final MOB mob)
    {
        if(mob==null) return 0;
        final int level=Crownfall5eSorcerer2024.level(mob);
        if(level<5) return 0;
        synchronized(mob)
        {
            if(mob.findTattoo(USED)!=null) return 0;
            final int amount=recoveryAmount(Crownfall5eSorcerer2024.points(mob,level),level);
            final int restored=Crownfall5eSorcerer2024.restore(mob,level,amount);
            if(restored>0) mob.addTattoo(USED);
            return restored;
        }
    }

    static void onLongRest(final MOB mob)
    {
        if(mob.findTattoo(USED)!=null) mob.delTattoo(USED);
    }

    public static String status(final MOB mob)
    {
        final int level=Crownfall5eSorcerer2024.level(mob);
        if(level<5) return "Sorcerous Restoration requires Sorcerer level 5.";
        return mob.findTattoo(USED)!=null?"Sorcerous Restoration returns after a long rest."
            :"Sorcerous Restoration can return up to "+level/2+" points on your next short rest.";
    }
}
