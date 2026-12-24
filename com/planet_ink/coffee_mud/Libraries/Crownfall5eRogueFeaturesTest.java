package com.planet_ink.coffee_mud.Libraries;

/** Pure rule tests for Rogue Uncanny Dodge eligibility and damage rounding. */
public class Crownfall5eRogueFeaturesTest
{
    private static void check(final boolean value, final String message)
    {
        if(!value) throw new RuntimeException("FAIL: "+message);
    }

    public static void main(final String[] args)
    {
        check(Crownfall5eRogueFeatures.uncannyDodgeEligible(true,true,false,9),"eligible rogue reaction");
        check(!Crownfall5eRogueFeatures.uncannyDodgeEligible(false,true,false,9),"level below 5");
        check(!Crownfall5eRogueFeatures.uncannyDodgeEligible(true,false,false,9),"unseen attacker");
        check(!Crownfall5eRogueFeatures.uncannyDodgeEligible(true,true,true,9),"reaction already used");
        check(!Crownfall5eRogueFeatures.uncannyDodgeEligible(true,true,false,0),"zero damage");
        check(Crownfall5eRogueFeatures.halveDamage(9)==4,"round down odd damage");
        check(Crownfall5eRogueFeatures.halveDamage(8)==4,"halve even damage");
        check(Crownfall5eRogueFeatures.halveDamage(1)==0,"one damage rounds down to zero");
        check(Crownfall5eRogueFeatures.halveDamage(-2)==0,"negative damage clamped");
        System.out.println("PASS: Rogue Uncanny Dodge eligibility and damage rounding.");
    }
}
