package com.planet_ink.coffee_mud.Libraries;

public class Crownfall5eEmptyBodyTest
{
    private static void check(final boolean ok, final String message)
    { if(!ok) throw new RuntimeException("FAIL: "+message); }

    public static void main(final String[] args)
    {
        check(!Crownfall5eMonkFeatures.hasEmptyBody("Monk",17),"unavailable at Monk 17");
        check(Crownfall5eMonkFeatures.hasEmptyBody("Monk",18),"unlocks at Monk 18");
        check(Crownfall5eMonkFeatures.hasEmptyBody("MONK",20),"case-insensitive class");
        check(!Crownfall5eMonkFeatures.hasEmptyBody("Rogue",20),"non-Monk denied");
        check(!Crownfall5eMonkFeatures.hasEmptyBody(null,20),"null class denied");
        check(!Crownfall5eMonkFeatures.hasEmptyBody("Monk",0),"invalid level denied");
        check(Crownfall5eMonkFeatures.applyEmptyBodyWeaponResistance(null,20)==20,"null defender unchanged");
        check(Crownfall5eMonkFeatures.applyEmptyBodyWeaponResistance(null,0)==0,"zero damage unchanged");
        check(Crownfall5eMonkFeatures.halveDamage(20)==10,"half damage");
        check(Crownfall5eMonkFeatures.halveDamage(9)==4,"round half damage down");
        check(Crownfall5eMonkFeatures.halveDamage(-3)==0,"negative damage clamped");
        System.out.println("PASS: Empty Body eligibility and resistance arithmetic (11 assertions).");
    }
}
