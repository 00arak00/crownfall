package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Rogue level-20 Stroke of Luck, with persistent once-per-short-or-long-rest use. */
public final class Crownfall5eStrokeOfLuck
{
    private static final String SPENT="CROWNfall5E_STROKE_SPENT";
    private static final String SAVE_READY="CROWNFALL5E_STROKE_SAVE_READY";
    private static final String ATTACK_READY="CROWNfall5E_STROKE_ATTACK_READY";

    private Crownfall5eStrokeOfLuck() {}

    public static boolean eligible(final String classID, final int level)
    {
        return (classID!=null) && classID.equalsIgnoreCase("ROGUE") && (level>=20);
    }

    /** Pure rule predicate: an armed missed attack can become a hit once per rest. */
    public static boolean canConvertMiss(final String classID, final int level,
                                         final boolean attackArmed, final boolean alreadySpent)
    {
        return eligible(classID,level) && attackArmed && !alreadySpent;
    }

    /** A failed ability check can be treated as a natural 20 when explicitly requested. */
    public static boolean canConvertFailedCheck(final String classID, final int level,
                                                final boolean failed, final boolean requested,
                                                final boolean alreadySpent)
    {
        return eligible(classID,level) && failed && requested && !alreadySpent;
    }

    public static int checkDie(final int natural, final boolean convertToTwenty)
    {
        if((natural<1)||(natural>20)) throw new IllegalArgumentException("d20 must be 1..20");
        return convertToTwenty?20:natural;
    }

    private static boolean hasTattoo(final MOB mob, final String name)
    {
        return (mob!=null)&&(mob.findTattoo(name)!=null);
    }

    private static void removeTattoo(final MOB mob, final String name)
    {
        if((mob!=null)&&(mob.findTattoo(name)!=null)) mob.delTattoo(name);
    }

    public static boolean isSpent(final MOB mob)
    {
        return hasTattoo(mob,SPENT);
    }

    public static boolean isAttackArmed(final MOB mob)
    {
        return hasTattoo(mob,ATTACK_READY);
    }

    private static boolean isEligible(final MOB mob)
    {
        if(mob==null) return false;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        return eligible(r.characterClass==null?null:r.characterClass.name(),r.level);
    }

    private static void markSpent(final MOB mob)
    {
        removeTattoo(mob,ATTACK_READY);
        removeTattoo(mob,SAVE_READY);
        if(!isSpent(mob)) mob.addTattoo(SPENT);
    }

    /** Arm attack conversion. The use is spent only when an attack actually misses. */
    public static String armAttack(final MOB mob)
    {
        if(!isEligible(mob)) return "Stroke of Luck requires Rogue level 20.";
        if(isSpent(mob)) return "You have already used Stroke of Luck; it returns after a short or long rest.";
        if(isAttackArmed(mob)) return "Stroke of Luck is already armed for your next missed attack.";
        removeTattoo(mob,SAVE_READY);
        mob.addTattoo(ATTACK_READY);
        return "Stroke of Luck is armed. Your next missed attack becomes a natural 20; the use is spent only if it triggers. Use 5E STROKE OFF to disarm.";
    }

    public static String cancelAttack(final MOB mob)
    {
        removeTattoo(mob,ATTACK_READY);
        removeTattoo(mob,SAVE_READY);
        return "Stroke of Luck disarmed.";
    }

    public static String armSave(final MOB mob)
    {
        if(!isEligible(mob)) return "Stroke of Luck requires Rogue level 20.";
        if(isSpent(mob)) return "Stroke of Luck returns after a short or long rest.";
        removeTattoo(mob,ATTACK_READY);
        if(!hasTattoo(mob,SAVE_READY)) mob.addTattoo(SAVE_READY);
        return "Stroke of Luck is armed for your next failed saving throw.";
    }

    static int save(final MOB mob, final int result, final int dc, final int modifier)
    {
        synchronized(mob)
        {
            if(result<dc && hasTattoo(mob,SAVE_READY) && consumeFailedCheck(mob,true,true))
            {
                mob.tell("Stroke of Luck changes the saving throw roll to 20.");
                return 20+modifier;
            }
        }
        return result;
    }

    /** Called only after the ordinary attack roll has determined a miss. */
    public static boolean consumeAttackMiss(final MOB mob)
    {
        if(!isEligible(mob)||!isAttackArmed(mob)||isSpent(mob)) return false;
        markSpent(mob);
        return true;
    }

    /** Called after a failed ability check with the STROKE option supplied. */
    public static boolean consumeFailedCheck(final MOB mob, final boolean failed, final boolean requested)
    {
        if(!isEligible(mob)||!canConvertFailedCheck("ROGUE",20,failed,requested,isSpent(mob))) return false;
        markSpent(mob);
        return true;
    }

    /** Stroke of Luck recovers on either short or long rest. */
    public static void restoreOnRest(final MOB mob)
    {
        removeTattoo(mob,SPENT);
        removeTattoo(mob,ATTACK_READY);
        removeTattoo(mob,SAVE_READY);
    }

    public static String status(final MOB mob)
    {
        if(!isEligible(mob)) return "Stroke of Luck unlocks at Rogue level 20.";
        return "Stroke of Luck: "+(isSpent(mob)?"used (recovers on a short or long rest)":(isAttackArmed(mob)?"ready for next missed attack":hasTattoo(mob,SAVE_READY)?"ready for next failed save":"available"))+". Use 5E STROKE ATTACK or SAVE, or add STROKE to 5E CHECK.";
    }
}
