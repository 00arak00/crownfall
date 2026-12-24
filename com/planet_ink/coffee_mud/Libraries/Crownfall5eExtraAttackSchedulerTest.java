package com.planet_ink.coffee_mud.Libraries;

/** Regression tests for the live Extra Attack action-count adapter. */
public class Crownfall5eExtraAttackSchedulerTest
{
    private static int checks=0;
    private static void check(final boolean value, final String label)
    {
        checks++;
        if(!value) throw new RuntimeException("FAIL: "+label);
        System.out.println("PASS: "+label);
    }
    public static void main(final String[] args)
    {
        check(Crownfall5eFighterFeatures.additionalAttacksPerAction("FIGHTER",4)==0,"Fighter level 4 adds no repeat attacks");
        check(Crownfall5eFighterFeatures.additionalAttacksPerAction("FIGHTER",5)==1,"Fighter level 5 adds one repeat attack");
        check(Crownfall5eFighterFeatures.additionalAttacksPerAction("FIGHTER",11)==2,"Fighter level 11 adds two repeat attacks");
        check(Crownfall5eFighterFeatures.additionalAttacksPerAction("FIGHTER",20)==3,"Fighter level 20 adds three repeat attacks");
        check(Crownfall5eFighterFeatures.additionalAttacksPerAction("BARBARIAN",5)==1,"Barbarian level 5 adds one repeat attack");
        check(Crownfall5eFighterFeatures.additionalAttacksPerAction("MONK",5)==1,"Monk level 5 adds one repeat attack");
        check(Crownfall5eFighterFeatures.additionalAttacksPerAction("PALADIN",5)==1,"Paladin level 5 adds one repeat attack");
        check(Crownfall5eFighterFeatures.additionalAttacksPerAction("RANGER",5)==1,"Ranger level 5 adds one repeat attack");
        check(Crownfall5eFighterFeatures.additionalAttacksPerAction("ROGUE",20)==0,"Rogue receives no Extra Attack repeats");
        check(Crownfall5eFighterFeatures.additionalAttacksPerAction("WIZARD",20)==0,"Wizard receives no Extra Attack repeats");
        check(Crownfall5eFighterFeatures.additionalAttacksPerAction(null,20)==0,"unknown class receives no Extra Attack repeats");
        System.out.println("All "+checks+" Extra Attack scheduler tests passed.");
    }
}
