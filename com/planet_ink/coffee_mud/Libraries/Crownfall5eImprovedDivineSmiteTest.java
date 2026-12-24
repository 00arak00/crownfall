package com.planet_ink.coffee_mud.Libraries;

public class Crownfall5eImprovedDivineSmiteTest
{
    private static void check(final boolean value, final String label)
    {
        if(!value) throw new RuntimeException("FAIL: " + label);
        System.out.println("PASS: " + label);
    }
    public static void main(final String[] args)
    {
        check(!Crownfall5eImprovedDivineSmite.eligible("PALADIN", 10), "Paladin level 10 does not have Improved Divine Smite");
        check(Crownfall5eImprovedDivineSmite.eligible("PALADIN", 11), "Paladin level 11 gains Improved Divine Smite");
        check(Crownfall5eImprovedDivineSmite.eligible("PALADIN", 20), "Paladin level 20 retains Improved Divine Smite");
        check(!Crownfall5eImprovedDivineSmite.eligible("FIGHTER", 20), "non-Paladins do not gain Improved Divine Smite");
        check(!Crownfall5eImprovedDivineSmite.eligible(null, 20), "missing class is ineligible");
        check(Crownfall5eImprovedDivineSmite.diceCount(false)==1, "normal hit adds 1d8");
        check(Crownfall5eImprovedDivineSmite.diceCount(true)==2, "critical hit doubles to 2d8");
        System.out.println("All Improved Divine Smite tests passed.");
    }
}
