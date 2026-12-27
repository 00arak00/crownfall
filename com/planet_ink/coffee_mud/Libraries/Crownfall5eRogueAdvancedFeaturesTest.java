package com.planet_ink.coffee_mud.Libraries;

/** Regression tests for Rogue Reliable Talent and Slippery Mind. */
public class Crownfall5eRogueAdvancedFeaturesTest
{
    private static int tests=0;
    private static void check(final boolean ok, final String label)
    { tests++; if(!ok) throw new RuntimeException("FAILED: "+label); }
    public static void main(final String[] args)
    {
        check(!Crownfall5eRogueFeatures.hasReliableTalent("ROGUE",6),"Reliable Talent absent at level 6");
        check(Crownfall5eRogueFeatures.hasReliableTalent("ROGUE",7),"Reliable Talent at level 7");
        check(!Crownfall5eRogueFeatures.hasReliableTalent("FIGHTER",20),"non-Rogue has no Reliable Talent");
        check(Crownfall5eRogueFeatures.reliableTalentDie(1,true,"ROGUE",11)==10,"proficient natural 1 becomes 10");
        check(Crownfall5eRogueFeatures.reliableTalentDie(9,true,"ROGUE",11)==10,"proficient 9 becomes 10");
        check(Crownfall5eRogueFeatures.reliableTalentDie(10,true,"ROGUE",11)==10,"10 remains 10");
        check(Crownfall5eRogueFeatures.reliableTalentDie(1,false,"ROGUE",11)==1,"unproficient check is unchanged");
        check(Crownfall5eRogueFeatures.reliableTalentDie(4,true,"ROGUE",6)==4,"feature does not apply before 7");
        check(Crownfall5eRogueFeatures.resolveReliableTalentRoll(4,17,true,false,true,"ROGUE",11)==17,"advantage selects higher after floor");
        check(Crownfall5eRogueFeatures.resolveReliableTalentRoll(4,17,false,true,true,"ROGUE",11)==10,"disadvantage selects lower after floor");
        check(Crownfall5eRogueFeatures.hasSlipperyMind("ROGUE",15,Crownfall5eCombat.SavingThrow.WISDOM),"Slippery Mind grants Wisdom save proficiency");
        check(!Crownfall5eRogueFeatures.hasSlipperyMind("ROGUE",14,Crownfall5eCombat.SavingThrow.WISDOM),"Slippery Mind absent before level 15");
        check(Crownfall5eRogueFeatures.hasSlipperyMind("ROGUE",15,Crownfall5eCombat.SavingThrow.CHARISMA),"Slippery Mind grants Charisma save proficiency");
        check(!Crownfall5eRogueFeatures.hasSlipperyMind("BARD",20,Crownfall5eCombat.SavingThrow.WISDOM),"non-Rogue has no Slippery Mind");
        check(!Crownfall5eRogueFeatures.hasElusive("ROGUE",17),"Elusive absent at level 17");
        check(Crownfall5eRogueFeatures.hasElusive("ROGUE",18),"Elusive at level 18");
        check(Crownfall5eRogueFeatures.hasElusive("ROGUE",20),"Elusive at level 20");
        check(!Crownfall5eRogueFeatures.hasElusive("FIGHTER",20),"non-Rogue has no Elusive");
        check(Crownfall5eRogueFeatures.suppressesAttackAdvantage("ROGUE",18,false),"active level-18 Rogue suppresses advantage");
        check(!Crownfall5eRogueFeatures.suppressesAttackAdvantage("ROGUE",18,true),"incapacitated Rogue does not suppress advantage");
        check(!Crownfall5eRogueFeatures.suppressesAttackAdvantage("ROGUE",17,false),"level-17 Rogue does not suppress advantage");
        check(!Crownfall5eRogueFeatures.suppressesAttackAdvantage("BARBARIAN",20,false),"non-Rogue does not suppress advantage");
        check(!Crownfall5eRogueFeatures.attackAdvantageAllowed(true,"ROGUE",18,false),"Elusive cancels source advantage");
        check(Crownfall5eRogueFeatures.attackAdvantageAllowed(true,"ROGUE",18,true),"incapacitated Rogue retains source advantage");
        check(Crownfall5eRogueFeatures.attackAdvantageAllowed(false,"ROGUE",18,false)==false,"Elusive does not create advantage");
        check(Crownfall5eRogueFeatures.attackAdvantageAllowed(true,"ROGUE",17,false),"pre-level-18 Rogue does not cancel advantage");
        System.out.println("Crownfall5eRogueAdvancedFeaturesTest: "+tests+" assertions passed.");
    }
}
