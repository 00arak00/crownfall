package com.planet_ink.coffee_mud.Libraries;

/** Focused rule tests for point-for-point Lay on Hands healing. */
public class Crownfall5eLayOnHandsTest
{
    private static void check(final boolean value, final String label)
    {
        if(!value) throw new RuntimeException("FAIL: "+label);
        System.out.println("PASS: "+label);
    }
    public static void main(final String[] args)
    {
        check(Crownfall5eActiveFeatures.validLayOnHandsAmount(1,1),"one point heals one missing HP");
        check(Crownfall5eActiveFeatures.validLayOnHandsAmount(5,12),"partial healing is allowed");
        check(!Crownfall5eActiveFeatures.validLayOnHandsAmount(0,12),"zero-point healing is rejected");
        check(!Crownfall5eActiveFeatures.validLayOnHandsAmount(-1,12),"negative healing is rejected");
        check(!Crownfall5eActiveFeatures.validLayOnHandsAmount(13,12),"healing cannot exceed missing HP");
        check(!Crownfall5eActiveFeatures.validLayOnHandsAmount(1,0),"full-health target cannot be healed");
        System.out.println("All Lay on Hands tests passed.");
    }
}
