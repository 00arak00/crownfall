package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Stage 37 Barbarian Reckless Attack, using explicit one-attack windows. */
public final class Crownfall5eRecklessAttack
{
    private static final String READY="CROWNfall5E_RECKLESS_READY";
    private static final String EXPOSED="CROWNfall5E_RECKLESS_EXPOSED";
    private Crownfall5eRecklessAttack() {}

    public static boolean eligible(final MOB mob)
    {
        if(mob==null) return false;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        return (r.characterClass==Crownfall5eCombat.CoreClass.BARBARIAN)&&(r.level>=2);
    }

    public static String ready(final MOB mob)
    {
        if(!eligible(mob)) return "Reckless Attack requires a Barbarian of level 2 or higher.";
        if(mob.findTattoo(READY)!=null) return "Reckless Attack is already readied.";
        mob.addTattoo(READY);
        return "Reckless Attack readied for your next Strength-based melee attack. That attack has advantage; until your next incoming attack, attacks against you have advantage.";
    }

    public static String cancel(final MOB mob)
    {
        if(mob==null) return "No character.";
        final Tattoo ready=mob.findTattoo(READY);
        if(ready!=null) mob.delTattoo(ready.getTattooName());
        return "Reckless Attack readiness cancelled.";
    }

    public static boolean isReadied(final MOB mob)
    {
        return (mob!=null)&&(mob.findTattoo(READY)!=null);
    }

    /** Consume the readiness only when the actual attack is Strength-based melee. */
    public static boolean consumeForMeleeAttack(final MOB mob, final boolean strengthMelee)
    {
        if(!strengthMelee||!isReadied(mob)) return false;
        mob.delTattoo(READY);
        final Tattoo old=mob.findTattoo(EXPOSED);
        if(old==null) mob.addTattoo(EXPOSED);
        return true;
    }

    /** The first subsequent attack against the exposed Barbarian receives advantage. */
    public static boolean consumeExposure(final MOB defender)
    {
        if((defender==null)||(defender.findTattoo(EXPOSED)==null)) return false;
        defender.delTattoo(EXPOSED);
        return true;
    }

    public static int advantage(final int first, final int second)
    {
        return Math.max(Math.max(1,Math.min(20,first)),Math.max(1,Math.min(20,second)));
    }
}
