package com.planet_ink.coffee_mud.Libraries;

import java.util.Arrays;
import java.util.Locale;

/** 2024 PHB single-class spell-slot policy. Used by live spell-slot accounting. */
public final class Crownfall5eSpellSlots2024
{
    private Crownfall5eSpellSlots2024() {}
    private static final int[][] FULL = {
        {}, {2}, {3}, {4,2}, {4,3}, {4,3,2}, {4,3,3}, {4,3,3,1}, {4,3,3,2},
        {4,3,3,3,1}, {4,3,3,3,2}, {4,3,3,3,2,1}, {4,3,3,3,2,1},
        {4,3,3,3,2,1,1}, {4,3,3,3,2,1,1}, {4,3,3,3,2,1,1,1},
        {4,3,3,3,2,1,1,1}, {4,3,3,3,2,1,1,1,1}, {4,3,3,3,3,1,1,1,1},
        {4,3,3,3,3,2,1,1,1}, {4,3,3,3,3,2,2,1,1}
    };
    // In the 2024 PHB Paladins and Rangers gain Spellcasting at class level 1.
    private static final int[][] HALF = {
        {}, {2}, {2}, {3}, {3}, {4,2}, {4,2}, {4,3}, {4,3}, {4,3,2},
        {4,3,2}, {4,3,3}, {4,3,3}, {4,3,3,1}, {4,3,3,1}, {4,3,3,2},
        {4,3,3,2}, {4,3,3,3,1}, {4,3,3,3,1}, {4,3,3,3,2}, {4,3,3,3,2}
    };
    private static final int[][] THIRD = {
        {}, {}, {}, {2}, {3}, {3}, {3}, {4,2}, {4,2}, {4,2},
        {4,3}, {4,3}, {4,3}, {4,3,2}, {4,3,2}, {4,3,2},
        {4,3,3}, {4,3,3}, {4,3,3}, {4,3,3,1}, {4,3,3,1}
    };

    private static String normalized(final String className)
    { return className==null ? "" : className.trim().toUpperCase(Locale.ROOT); }
    public static int[] maximumSlots(final String className, final int level)
    {
        if(level<1 || level>20) return new int[0];
        final String c=normalized(className);
        if(c.equals("PALADIN") || c.equals("RANGER")) return HALF[level].clone();
        if(c.equals(Crownfall5eEldritchKnight2024.CLASS)) return THIRD[level].clone();
        if(c.equals("BARD") || c.equals("CLERIC") || c.equals("DRUID") ||
           c.equals("SORCERER") || c.equals("WIZARD")) return FULL[level].clone();
        return new int[0]; // Warlock Pact Magic is separate; no default slots for subclasses.
    }
    public static int pactSlotCount(final int level)
    {
        if(level<1 || level>20) return 0;
        return level>=17?4:(level>=11?3:(level>=2?2:1));
    }
    public static int pactSlotLevel(final int level)
    {
        if(level<1 || level>20) return 0;
        return level>=9?5:(level>=7?4:(level>=5?3:(level>=3?2:1)));
    }
    public static boolean canSpendSlot(final String className,final int classLevel,
                                       final int slotLevel,final int available)
    {
        final int[] maximum=maximumSlots(className,classLevel);
        return slotLevel>=1 && slotLevel<=maximum.length && available>0 &&
               available<=maximum[slotLevel-1];
    }
}
