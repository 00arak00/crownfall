package com.planet_ink.coffee_mud.Libraries;

/** Deterministic tests for the Battle Master Precision Attack adapter. */
public class Crownfall5eBattleMasterTest
{
    private static void check(final boolean value, final String label)
    {
        if(!value) throw new RuntimeException("FAIL: "+label);
        System.out.println("PASS: "+label);
    }
    public static void main(final String[] args)
    {
        check(Crownfall5eBattleMaster.superiorityDieSize(2)==0,"maneuvers unavailable before Fighter 3");
        check(Crownfall5eBattleMaster.superiorityDieSize(3)==8,"Battle Master starts with d8 superiority dice");
        check(Crownfall5eBattleMaster.superiorityDieSize(10)==10,"superiority die becomes d10 at level 10");
        check(Crownfall5eBattleMaster.superiorityDieSize(18)==12,"superiority die becomes d12 at level 18");
        check(Crownfall5eBattleMaster.superiorityDiceMaximum(3)==4,"Battle Master starts with four superiority dice");
        check(Crownfall5eBattleMaster.superiorityDiceMaximum(7)==5,"Battle Master gains fifth die at level 7");
        check(Crownfall5eBattleMaster.superiorityDiceMaximum(15)==6,"Battle Master gains sixth die at level 15");
        check(Crownfall5eBattleMaster.shouldSpendPrecision(12,16),"Precision Attack is eligible when attack would miss");
        check(!Crownfall5eBattleMaster.shouldSpendPrecision(16,16),"Precision Attack is preserved when attack already hits");
        check(Crownfall5eBattleMaster.precisionTotal(12,4)==16,"superiority die is added to attack total");
        check(Crownfall5eBattleMaster.precisionTotal(12,0)==12,"zero die result leaves attack total unchanged");
        System.out.println("All Battle Master tests passed.");
    }
}
