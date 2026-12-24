package com.planet_ink.coffee_mud.Libraries;
/** Explicit edition gate for Crownfall class rules during the 2024 migration. */
public final class Crownfall5eEditionGate
{
    public static final String TARGET_EDITION = "2024 PHB";
    public static final String LEGACY_PROGRESSION_EDITION = "2014 PHB";
    private Crownfall5eEditionGate() { }
    public static boolean isClassProgression2024Ready(final String classID)
    {
        // No class is certified until progression, resources, features, and runtime hooks pass acceptance tests.
        return false;
    }
    public static void require2024ClassProgression(final String classID)
    {
        if(!isClassProgression2024Ready(classID))
            throw new IllegalStateException("2024 class progression not yet certified: " + classID);
    }
}
