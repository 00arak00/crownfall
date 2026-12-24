package com.planet_ink.coffee_mud.Libraries;

/** Regression tests for Stage 46 Paladin Aura of Protection. */
public class Crownfall5eAuraOfProtectionTest
{
    private static int tests=0;
    private static void check(final boolean condition, final String message)
    {
        tests++;
        if(!condition) throw new RuntimeException("FAILED: "+message);
    }
    public static void main(final String[] args)
    {
        check(Crownfall5eAuraOfProtection.bonus(5,18)==0,"no aura before Paladin 6");
        check(Crownfall5eAuraOfProtection.bonus(6,8)==1,"minimum +1 with negative CHA modifier");
        check(Crownfall5eAuraOfProtection.bonus(6,10)==1,"minimum +1 with zero CHA modifier");
        check(Crownfall5eAuraOfProtection.bonus(6,12)==1,"+1 CHA modifier");
        check(Crownfall5eAuraOfProtection.bonus(6,14)==2,"+2 CHA modifier");
        check(Crownfall5eAuraOfProtection.bonus(10,16)==3,"+3 CHA modifier");
        check(Crownfall5eAuraOfProtection.bonus(18,18)==4,"+4 CHA modifier");
        check(Crownfall5eAuraOfProtection.bonus(20,20)==5,"+5 CHA modifier");
        check(Crownfall5eAuraOfProtection.bonus(0,20)==0,"non-paladin level has no aura");
        System.out.println("Crownfall5eAuraOfProtectionTest: "+tests+" assertions passed.");
    }
}
