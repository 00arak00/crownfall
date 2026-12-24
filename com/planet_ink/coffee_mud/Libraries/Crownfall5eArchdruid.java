package com.planet_ink.coffee_mud.Libraries;

/** 2014 Druid Archdruid: unlimited Wild Shape uses at level 20. */
public final class Crownfall5eArchdruid
{
    private Crownfall5eArchdruid() {}
    public static boolean hasUnlimitedWildShape(final String className, final int level)
    {
        return className!=null && className.equalsIgnoreCase("DRUID") && level>=20;
    }
    public static boolean bypassesResourceSpend(final String className, final int level,
                                                 final String resource, final int amount)
    {
        return amount>0 && resource!=null && resource.equalsIgnoreCase("Wild Shape")
            && hasUnlimitedWildShape(className,level);
    }
    public static String status(final String className, final int level)
    {
        return hasUnlimitedWildShape(className,level)
            ? "Archdruid: Wild Shape uses are unlimited (no Wild Shape resource spent)."
            : "Archdruid unlimited Wild Shape unlocks at Druid level 20.";
    }
}
