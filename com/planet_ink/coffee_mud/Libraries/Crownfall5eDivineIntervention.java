package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Common.interfaces.TimeClock;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

/** Cleric Divine Intervention for the 2014 5e rules adapter. */
public final class Crownfall5eDivineIntervention
{
    private static final String FAILED="CROWNfall5E_DIVINE_INTERVENTION_FAILED";
    private static final String LAST_SUCCESS="CROWNfall5E_DIVINE_INTERVENTION_SUCCESS_DAY:";
    private static final int SUCCESS_COOLDOWN_DAYS=7;

    private Crownfall5eDivineIntervention() {}

    public static boolean eligible(final String classID, final int level)
    {
        return (classID!=null)&&classID.equalsIgnoreCase("CLERIC")&&(level>=10);
    }

    /** At Cleric 20 the intervention succeeds without a percentile roll. */
    public static int successChancePercent(final int clericLevel)
    {
        if(clericLevel<10) return 0;
        return (clericLevel>=20)?100:clericLevel;
    }

    public static boolean succeeds(final int clericLevel, final int percentileRoll)
    {
        if((percentileRoll<1)||(percentileRoll>100)) throw new IllegalArgumentException("Percentile roll must be 1-100.");
        return (clericLevel>=20)||(clericLevel>=10&&percentileRoll<=successChancePercent(clericLevel));
    }

    /** Convert a CoffeeMud calendar date into a stable day index for cooldown comparisons. */
    public static long dayIndex(final int year, final int month, final int day,
                                final int monthsPerYear, final int daysPerMonth)
    {
        if((monthsPerYear<1)||(daysPerMonth<1)) throw new IllegalArgumentException("Calendar dimensions must be positive.");
        return (((long)year*(long)monthsPerYear)+(long)month)*(long)daysPerMonth+(long)day;
    }

    public static int cooldownRemaining(final long currentDay, final long successDay)
    {
        final long elapsed=currentDay-successDay;
        if(elapsed<0) return SUCCESS_COOLDOWN_DAYS;
        return (int)Math.max(0L,SUCCESS_COOLDOWN_DAYS-elapsed);
    }

    /** Execute an intervention attempt. A success requests DM adjudication; it does not invent a spell effect. */
    public static String attempt(final MOB mob)
    {
        if(mob==null) return "Divine Intervention requires a Cleric of level 10 or higher.";
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        final String classID=(record.characterClass==null)?null:record.characterClass.name();
        if(!eligible(classID,record.level)) return "Divine Intervention unlocks at Cleric level 10.";

        final TimeClock clock=CMLib.time().localClock(mob);
        if(clock==null) return "Divine Intervention cannot check the local MUD calendar right now.";
        final long today=dayIndex(clock.getYear(),clock.getMonth(),clock.getDayOfMonth(),
                                  clock.getMonthsInYear(),clock.getDaysInMonth());
        final Tattoo last=mob.findTattooStartsWith(LAST_SUCCESS);
        if(last!=null)
        {
            try
            {
                final long lastDay=Long.parseLong(last.getTattooName().substring(LAST_SUCCESS.length()));
                final int remaining=cooldownRemaining(today,lastDay);
                if(remaining>0) return "Your deity has already intervened. Divine Intervention is unavailable for "+remaining+" more in-game day(s).";
            }
            catch(final NumberFormatException e)
            {
                mob.delTattoo(last.getTattooName());
            }
        }
        if(mob.findTattoo(FAILED)!=null)
            return "Your previous request was not answered. Finish a long rest before trying Divine Intervention again.";

        final int roll;
        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.MAGIC,true))
        {
            if(use==null) return "Divine Intervention was not attempted.";
            roll=(record.level>=20)?1:CMLib.dice().roll(1,100,0);
            use.spend();
        }
        if(!succeeds(record.level,roll))
        {
            mob.addTattoo(FAILED);
            return "Your prayer goes unanswered ("+roll+"; needed "+successChancePercent(record.level)+" or lower). You may try again after a long rest.";
        }

        mob.addTattoo(LAST_SUCCESS+today);
        final String result=(record.level>=20)
            ? "Your deity answers your call automatically."
            : "Your deity answers your call ("+roll+"; needed "+successChancePercent(record.level)+" or lower).";
        return result+" Divine Intervention has succeeded; a DM/SysOp must adjudicate the requested intervention. No spell or effect is chosen automatically. You cannot use this feature again for 7 in-game days.";
    }

    /** A failed attempt refreshes after a long rest; a successful intervention retains its 7-day lockout. */
    public static void onLongRest(final MOB mob)
    {
        if(mob==null) return;
        final Tattoo failed=mob.findTattoo(FAILED);
        if(failed!=null) mob.delTattoo(failed.getTattooName());
    }

    public static String status(final MOB mob)
    {
        if(mob==null) return "Divine Intervention requires a Cleric of level 10 or higher.";
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        if(!eligible(record.characterClass==null?null:record.characterClass.name(),record.level))
            return "Divine Intervention unlocks at Cleric level 10.";
        if(mob.findTattoo(FAILED)!=null) return "Divine Intervention is available after your next long rest; your previous attempt failed.";
        final Tattoo last=mob.findTattooStartsWith(LAST_SUCCESS);
        if(last!=null)
        {
            try
            {
                final TimeClock clock=CMLib.time().localClock(mob);
                final long today=dayIndex(clock.getYear(),clock.getMonth(),clock.getDayOfMonth(),clock.getMonthsInYear(),clock.getDaysInMonth());
                final int remaining=cooldownRemaining(today,Long.parseLong(last.getTattooName().substring(LAST_SUCCESS.length())));
                if(remaining>0) return "Divine Intervention succeeded recently; "+remaining+" in-game day(s) remain before it can be used again.";
            }
            catch(final Exception e)
            {
                return "Divine Intervention is unlocked; its saved cooldown date could not be read.";
            }
        }
        return "Divine Intervention is ready. Success chance: "+successChancePercent(record.level)+"%"+(record.level>=20?" (automatic at level 20)":"")+". A successful request requires DM/SysOp adjudication.";
    }
}
