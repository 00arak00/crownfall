package com.planet_ink.coffee_mud.Libraries;

public class Crownfall5eDiamondSoulTest
{
    private static void check(final boolean ok, final String message)
    { if(!ok) throw new RuntimeException("FAIL: "+message); }

    public static void main(final String[] args)
    {
        check(!Crownfall5eMonkFeatures.hasDiamondSoul("Monk",13),"Diamond Soul unavailable at Monk 13");
        check(Crownfall5eMonkFeatures.hasDiamondSoul("Monk",14),"Diamond Soul unlocks at Monk 14");
        check(Crownfall5eMonkFeatures.hasDiamondSoul("MONK",20),"Diamond Soul class matching is case-insensitive");
        check(!Crownfall5eMonkFeatures.hasDiamondSoul("Fighter",20),"non-Monks do not gain Diamond Soul");
        check(!Crownfall5eMonkFeatures.hasDiamondSoul(null,20),"null class is safely rejected");
        check(!Crownfall5eMonkFeatures.hasDiamondSoul("Monk",0),"invalid low level does not qualify");
        System.out.println("PASS: Diamond Soul eligibility (6 assertions).");
    }
}
