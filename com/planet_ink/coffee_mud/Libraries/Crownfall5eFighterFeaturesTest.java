package com.planet_ink.coffee_mud.Libraries;

public class Crownfall5eFighterFeaturesTest
{
    private static void check(final boolean value, final String label)
    {
        if(!value) throw new RuntimeException("FAIL: "+label);
        System.out.println("PASS: "+label);
    }
    public static void main(final String[] args)
    {
        check(Crownfall5eFighterFeatures.attacksPerAction(0)==0,"unleveled character has no Fighter attacks");
        check(Crownfall5eFighterFeatures.attacksPerAction(1)==1,"Fighter levels 1-4 make one attack");
        check(Crownfall5eFighterFeatures.attacksPerAction(4)==1,"Fighter level 4 remains one attack");
        check(Crownfall5eFighterFeatures.attacksPerAction(5)==2,"Fighter level 5 gains Extra Attack");
        check(Crownfall5eFighterFeatures.attacksPerAction(10)==2,"Fighter levels 5-10 make two attacks");
        check(Crownfall5eFighterFeatures.attacksPerAction(11)==3,"Fighter level 11 gains a third attack");
        check(Crownfall5eFighterFeatures.attacksPerAction(19)==3,"Fighter levels 11-19 make three attacks");
        check(Crownfall5eFighterFeatures.attacksPerAction(20)==4,"Fighter level 20 makes four attacks");
        check(Crownfall5eFighterFeatures.attacksPerAction("BARBARIAN",4)==1,"Barbarian level 4 makes one attack");
        check(Crownfall5eFighterFeatures.attacksPerAction("BARBARIAN",5)==2,"Barbarian gains Extra Attack at level 5");
        check(Crownfall5eFighterFeatures.attacksPerAction("MONK",5)==2,"Monk gains Extra Attack at level 5");
        check(Crownfall5eFighterFeatures.attacksPerAction("PALADIN",5)==2,"Paladin gains Extra Attack at level 5");
        check(Crownfall5eFighterFeatures.attacksPerAction("RANGER",5)==2,"Ranger gains Extra Attack at level 5");
        check(Crownfall5eFighterFeatures.attacksPerAction("ROGUE",20)==0,"Rogue does not gain Extra Attack");
        check(Crownfall5eFighterFeatures.attacksPerAction("WIZARD",20)==0,"Wizard does not gain Extra Attack");
        check(Crownfall5eFighterFeatures.attacksPerAction(null,5)==0,"unknown class has no Extra Attack progression");
        check(Crownfall5eFighterFeatures.actionSurgeUses(1)==0,"Action Surge unavailable before Fighter 2");
        check(Crownfall5eFighterFeatures.actionSurgeUses(2)==1,"Fighter 2 gets one Action Surge use");
        check(Crownfall5eFighterFeatures.actionSurgeUses(16)==1,"Fighter 16 retains one use");
        check(Crownfall5eFighterFeatures.actionSurgeUses(17)==2,"Fighter 17 gets two uses");
        check(Crownfall5eFighterFeatures.eligibleForActionSurge("FIGHTER",2,true),"Fighter in combat can use attack adapter");
        check(!Crownfall5eFighterFeatures.eligibleForActionSurge("FIGHTER",1,true),"level 1 Fighter cannot use Action Surge");
        check(!Crownfall5eFighterFeatures.eligibleForActionSurge("ROGUE",5,true),"non-Fighter cannot use Action Surge");
        check(!Crownfall5eFighterFeatures.eligibleForActionSurge("FIGHTER",5,false),"attack adapter requires a combat target");
        System.out.println("All Fighter feature tests passed.");
    }
}
