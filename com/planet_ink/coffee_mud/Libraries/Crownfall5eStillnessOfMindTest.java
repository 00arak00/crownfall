package com.planet_ink.coffee_mud.Libraries;

public class Crownfall5eStillnessOfMindTest
{
    private static void check(final boolean ok, final String message)
    { if(!ok) throw new RuntimeException("FAIL: "+message); }

    public static void main(final String[] args)
    {
        check(!Crownfall5eMonkFeatures.hasStillnessOfMind("Monk",6),"unavailable at Monk 6");
        check(Crownfall5eMonkFeatures.hasStillnessOfMind("Monk",7),"unlocks at Monk 7");
        check(Crownfall5eMonkFeatures.hasStillnessOfMind("MONK",20),"case-insensitive class match");
        check(!Crownfall5eMonkFeatures.hasStillnessOfMind("Fighter",20),"non-Monk denied");
        check(!Crownfall5eMonkFeatures.hasStillnessOfMind(null,20),"null class denied");
        check(!Crownfall5eMonkFeatures.hasStillnessOfMind("Monk",0),"invalid level denied");
        check(Crownfall5eMonkFeatures.hasStillnessOfMind("Monk",7),"level 7 boundary");
        check(!Crownfall5eMonkFeatures.hasStillnessOfMind("Monk",-1),"negative level denied");
        System.out.println("PASS: Stillness of Mind (8 assertions).");
    }
}
