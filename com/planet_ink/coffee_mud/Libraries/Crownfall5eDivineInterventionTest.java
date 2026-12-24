package com.planet_ink.coffee_mud.Libraries;

/** Deterministic rules tests for Cleric Divine Intervention. */
public class Crownfall5eDivineInterventionTest
{
    private static int tests=0;
    private static void check(final boolean value, final String message)
    {
        tests++;
        if(!value) throw new RuntimeException("FAILED: "+message);
    }
    public static void main(final String[] args)
    {
        check(!Crownfall5eDivineIntervention.eligible("CLERIC",9),"locked before Cleric 10");
        check(Crownfall5eDivineIntervention.eligible("CLERIC",10),"unlocks at Cleric 10");
        check(Crownfall5eDivineIntervention.eligible("cleric",20),"class matching ignores case");
        check(!Crownfall5eDivineIntervention.eligible("DRUID",20),"non-Clerics denied");
        check(Crownfall5eDivineIntervention.successChancePercent(9)==0,"no chance before level 10");
        check(Crownfall5eDivineIntervention.successChancePercent(10)==10,"level 10 has 10 percent chance");
        check(Crownfall5eDivineIntervention.successChancePercent(17)==17,"chance equals Cleric level");
        check(Crownfall5eDivineIntervention.successChancePercent(19)==19,"level 19 has 19 percent chance");
        check(Crownfall5eDivineIntervention.successChancePercent(20)==100,"level 20 is automatic");
        check(!Crownfall5eDivineIntervention.succeeds(10,11),"roll above level fails");
        check(Crownfall5eDivineIntervention.succeeds(10,10),"roll equal to level succeeds");
        check(Crownfall5eDivineIntervention.succeeds(10,1),"roll below level succeeds");
        check(Crownfall5eDivineIntervention.succeeds(20,100),"level 20 succeeds even on percentile 100");
        check(!Crownfall5eDivineIntervention.succeeds(9,1),"pre-level-10 attempt cannot succeed");
        boolean invalid=false;
        try { Crownfall5eDivineIntervention.succeeds(10,0); } catch(final IllegalArgumentException e) { invalid=true; }
        check(invalid,"percentile zero rejected");
        check(Crownfall5eDivineIntervention.dayIndex(1,0,1,12,30)<Crownfall5eDivineIntervention.dayIndex(1,1,1,12,30),"calendar day index advances across months");
        check(Crownfall5eDivineIntervention.dayIndex(1,11,30,12,30)<Crownfall5eDivineIntervention.dayIndex(2,0,1,12,30),"calendar day index advances across years");
        check(Crownfall5eDivineIntervention.cooldownRemaining(100,100)==7,"success begins seven-day lockout");
        check(Crownfall5eDivineIntervention.cooldownRemaining(103,100)==4,"four days remain after three days");
        check(Crownfall5eDivineIntervention.cooldownRemaining(107,100)==0,"cooldown ends after seven days");
        check(Crownfall5eDivineIntervention.cooldownRemaining(99,100)==7,"backward clock does not bypass cooldown");
        System.out.println("Crownfall5eDivineInterventionTest: "+tests+" assertions passed.");
    }
}
