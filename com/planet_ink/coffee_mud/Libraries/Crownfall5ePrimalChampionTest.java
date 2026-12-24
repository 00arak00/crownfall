package com.planet_ink.coffee_mud.Libraries;

/** Rule tests for Barbarian Primal Champion. */
public class Crownfall5ePrimalChampionTest
{
    private static int tests=0;
    private static void check(final boolean condition, final String message)
    {
        tests++;
        if(!condition) throw new RuntimeException("FAILED: "+message);
    }
    public static void main(final String[] args)
    {
        check(!Crownfall5ePrimalChampion.eligible("BARBARIAN",19),"locked at Barbarian 19");
        check(Crownfall5ePrimalChampion.eligible("BARBARIAN",20),"unlocks at Barbarian 20");
        check(Crownfall5ePrimalChampion.eligible("barbarian",20),"class matching ignores case");
        check(!Crownfall5ePrimalChampion.eligible("FIGHTER",20),"non-Barbarian denied");
        check(!Crownfall5ePrimalChampion.eligible(null,20),"null class denied");
        check(Crownfall5ePrimalChampion.increase(16)==4,"score 16 gains four");
        check(Crownfall5ePrimalChampion.resultingScore(18)==22,"score 18 becomes 22");
        check(Crownfall5ePrimalChampion.resultingScore(20)==24,"score 20 becomes 24");
        check(Crownfall5ePrimalChampion.resultingScore(22)==24,"score 22 is capped at 24");
        check(Crownfall5ePrimalChampion.resultingScore(24)==24,"score 24 remains 24");
        check(Crownfall5ePrimalChampion.hitPointAdjustment(18,22,20)==40,"CON 18 to 22 adds 40 max HP at level 20");
        check(Crownfall5ePrimalChampion.hitPointAdjustment(20,24,20)==40,"CON 20 to 24 adds 40 max HP at level 20");
        check(Crownfall5ePrimalChampion.hitPointAdjustment(22,24,20)==20,"CON 22 to 24 adds 20 max HP at level 20");
        check(Crownfall5ePrimalChampion.hitPointAdjustment(24,24,20)==0,"no HP change at CON cap");
        check(Crownfall5ePrimalChampion.abilityScoreCap("BARBARIAN",20,com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_STRENGTH)==24,"Primal Champion raises Barbarian STR ASI cap");
        check(Crownfall5ePrimalChampion.abilityScoreCap("BARBARIAN",20,com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_CONSTITUTION)==24,"Primal Champion raises Barbarian CON ASI cap");
        check(Crownfall5ePrimalChampion.abilityScoreCap("BARBARIAN",20,com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_DEXTERITY)==20,"DEX ASI cap remains 20");
        check(Crownfall5ePrimalChampion.abilityScoreCap("FIGHTER",20,com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_STRENGTH)==20,"non-Barbarian STR ASI cap remains 20");
        System.out.println("Crownfall5ePrimalChampionTest: "+tests+" assertions passed.");
    }
}
