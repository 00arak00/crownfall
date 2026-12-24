package com.planet_ink.coffee_mud.Libraries;

/** Dependency-free regression tests for Monk defensive rules. */
public class Crownfall5eMonkDefenseTest
{
    private static void check(final boolean condition, final String message)
    {
        if(!condition) throw new RuntimeException("FAIL: "+message);
    }

    public static void main(final String[] args)
    {
        check(Crownfall5eMonkDefense.deflectDamage(12,5,3,5)==0,"Deflect catches when reduction meets damage");
        check(Crownfall5eMonkDefense.deflectDamage(20,5,3,5)==7,"Deflect reduces by d10 + Dex + monk level");
        check(Crownfall5eMonkDefense.deflectDamage(4,1,-2,3)==2,"negative Dexterity modifier is included");
        check(Crownfall5eMonkDefense.deflectDamage(0,10,5,20)==0,"zero incoming damage remains zero");
        check(Crownfall5eMonkDefense.evasionDamage(21,true,true)==0,"Evasion negates damage on successful save");
        check(Crownfall5eMonkDefense.evasionDamage(21,false,true)==10,"Evasion halves damage on failed save, rounding down");
        check(Crownfall5eMonkDefense.evasionDamage(21,true,false)==21,"without Evasion, damage is unchanged");
        check(Crownfall5eMonkDefense.evasionDamage(0,false,true)==0,"zero damage remains zero");
        System.out.println("PASS: Deflect Missiles and Evasion rules.");
    }
}
