package com.planet_ink.coffee_mud.Libraries;

/** Battle Master progression and maneuver rule checks. */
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
        check(Crownfall5eBattleMaster.maneuverMaximum(3)==3 && Crownfall5eBattleMaster.maneuverMaximum(7)==5
            && Crownfall5eBattleMaster.maneuverMaximum(10)==7 && Crownfall5eBattleMaster.maneuverMaximum(15)==9,
            "maneuver choices expand at the 2024 milestones");
        check(Crownfall5eBattleMaster.legacySpent(4,1)==3 && Crownfall5eBattleMaster.legacySpent(5,-1)==5,
            "legacy remaining dice convert to a bounded number spent");
        check(Crownfall5eBattleMaster.dc(7,18)==15 && Crownfall5eBattleMaster.dc(18,8)==13,
            "maneuver DC uses the chosen ability and proficiency");
        check(Crownfall5eBattleMaster.Maneuver.values().length==20
            && Crownfall5eBattleMaster.Maneuver.parse("Commander's Strike")==Crownfall5eBattleMaster.Maneuver.COMMANDERS_STRIKE
            && Crownfall5eBattleMaster.Maneuver.parse("Precision")==Crownfall5eBattleMaster.Maneuver.PRECISION_ATTACK,
            "all 20 maneuvers are registered and legacy Precision syntax still parses");
        final Crownfall5eSpellSlotsTest.FakeMob fighter=new Crownfall5eSpellSlotsTest.FakeMob();
        Crownfall5eCharacterData.save(fighter.mob,Crownfall5eCombat.CoreClass.FIGHTER,Crownfall5eCombat.xpForLevel(3));
        check(Crownfall5eSubclasses.choose(fighter.mob,"FIGHTER",3,"BATTLE_MASTER"),"choose Battle Master");
        fighter.mob.addTattoo("CROWNFALL5E_SUPERIORITY:2");
        check(Crownfall5eBattleMaster.status(fighter.mob).contains("2/4 d8")
            && Crownfall5eBattleMaster.status(fighter.mob).contains("PRECISION_ATTACK"),"read legacy dice and Precision by tattoo name");
        check(Crownfall5eBattleMaster.learn(fighter.mob,"Rally").contains("learned")
            && Crownfall5eBattleMaster.learn(fighter.mob,"Trip Attack").contains("learned")
            && Crownfall5eBattleMaster.learn(fighter.mob,"Ambush").contains("full"),"saved maneuver selections enforce the cap");
        Crownfall5eBattleMaster.restoreOnRest(fighter.mob,false);
        check(Crownfall5eBattleMaster.status(fighter.mob).contains("4/4 d8")
            && fighter.mob.findTattoo("CROWNFALL5E_SUPERIORITY:2")==null,"rest migrates and refills the legacy pool");
        System.out.println("All Battle Master tests passed.");
    }
}
