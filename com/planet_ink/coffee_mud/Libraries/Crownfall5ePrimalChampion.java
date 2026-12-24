package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Barbarian level-20 Primal Champion capstone (2014 5e). */
public final class Crownfall5ePrimalChampion
{
    private static final String APPLIED="CROWNfall5E_PRIMAL_CHAMPION_APPLIED";
    private static final int SCORE_BONUS=4;
    private static final int SCORE_CAP=24;

    private Crownfall5ePrimalChampion() {}

    public static boolean eligible(final String classID, final int level)
    {
        return (classID!=null) && classID.equalsIgnoreCase("BARBARIAN") && (level>=20);
    }

    /** Amount of the +4 increase that fits below the cap of 24. */
    public static int increase(final int currentScore)
    {
        if(currentScore>=SCORE_CAP) return 0;
        return Math.min(SCORE_BONUS,SCORE_CAP-currentScore);
    }

    public static int resultingScore(final int currentScore)
    {
        return currentScore+increase(currentScore);
    }

    /** Primal Champion raises only Strength/Constitution ASI caps to 24. */
    public static int abilityScoreCap(final String classID, final int level, final int abilityCode)
    {
        if(eligible(classID,level)
            && ((abilityCode==CharStats.STAT_STRENGTH)||(abilityCode==CharStats.STAT_CONSTITUTION)))
            return SCORE_CAP;
        return 20;
    }

    /** Retroactive hit-point increase from the Constitution modifier change. */
    public static int hitPointAdjustment(final int oldConstitution, final int newConstitution,
                                         final int characterLevel)
    {
        return (Crownfall5eCombat.abilityModifier(newConstitution)
              - Crownfall5eCombat.abilityModifier(oldConstitution))*Math.max(0,characterLevel);
    }

    /**
     * Apply the capstone to CoffeeMud's permanent base ability scores. A tattoo
     * prevents repeated application after subsequent 5E commands or relogging.
     * Returns null when ineligible/already applied, otherwise a player message.
     */
    public static String applyIfEligible(final MOB mob)
    {
        if(mob==null) return null;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        if(!eligible(record.characterClass==null?null:record.characterClass.name(),record.level)) return null;
        if(mob.findTattoo(APPLIED)!=null) return null;

        final int oldCon=mob.baseCharStats().getStat(CharStats.STAT_CONSTITUTION);
        final int oldStr=mob.baseCharStats().getStat(CharStats.STAT_STRENGTH);
        final int newStr=resultingScore(oldStr);
        final int newCon=resultingScore(oldCon);
        mob.baseCharStats().setStat(CharStats.STAT_STRENGTH,newStr);
        mob.baseCharStats().setStat(CharStats.STAT_CONSTITUTION,newCon);
        mob.recoverCharStats();

        final int hpAdjustment=hitPointAdjustment(oldCon,newCon,record.level);
        if(hpAdjustment!=0)
        {
            mob.baseState().setHitPoints(Math.max(1,mob.baseState().getHitPoints()+hpAdjustment));
            mob.recoverMaxState();
            mob.curState().adjHitPoints(hpAdjustment,mob.maxState());
        }
        else
            mob.recoverMaxState();

        mob.addTattoo(APPLIED);
        return "Primal Champion applied: Strength "+oldStr+" -> "+newStr+", Constitution "+oldCon+" -> "+newCon
            +" (maximum 24). Constitution-based maximum HP adjusted by "+hpAdjustment+". This capstone is permanent.";
    }

    public static boolean isApplied(final MOB mob)
    {
        return (mob!=null)&&(mob.findTattoo(APPLIED)!=null);
    }

    public static String status(final MOB mob)
    {
        if(mob==null) return "Primal Champion requires a Barbarian of level 20.";
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if(!eligible(r.characterClass==null?null:r.characterClass.name(),r.level))
            return "Primal Champion unlocks at Barbarian level 20.";
        if(!isApplied(mob)) return "Primal Champion is available and will be applied automatically by your next 5E command.";
        return "Primal Champion is applied. Strength and Constitution increases are permanent; both scores have a cap of 24.";
    }
}
