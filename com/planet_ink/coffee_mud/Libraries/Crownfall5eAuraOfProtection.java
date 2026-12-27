package com.planet_ink.coffee_mud.Libraries;

import java.util.HashSet;
import java.util.Set;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Aura of Protection and Aura of Courage for the Crownfall saving throw pipeline. */
public final class Crownfall5eAuraOfProtection
{
    private Crownfall5eAuraOfProtection() {}

    public static int bonus(final int paladinLevel, final int charismaScore)
    {
        return paladinLevel>=6?Math.max(1,Crownfall5eCombat.abilityModifier(charismaScore)):0;
    }

    private static Set<MOB> group(final MOB recipient)
    {
        final Set<MOB> group=new HashSet<>(recipient.getGroupMembers(new HashSet<>()));
        group.add(recipient);
        return group;
    }

    private static int distance(final MOB member, final MOB recipient)
    {
        if(member==null || member.location()!=recipient.location() || Crownfall5eConditions.incapacitated(member)) return -1;
        final int range=member==recipient?0:Crownfall5eMobTopple2024.range(member,recipient);
        // Room and group membership are the fallback when the pair has no tactical range.
        return range<0?0:range*Crownfall5eMovementMastery2024.FEET_PER_STEP;
    }

    public static int bonusFor(final MOB recipient)
    {
        if(recipient==null || recipient.location()==null) return 0;
        int best=0;
        for(final MOB member:group(recipient))
        {
            if(member==null) continue;
            final int level=Crownfall5ePaladin2024.level(member);
            if(level<6) continue;
            final int feet=distance(member,recipient);
            if(feet<0) continue;
            final int charisma=member.charStats().getStat(CharStats.STAT_CHARISMA);
            best=Math.max(best,Crownfall5ePaladinAuras.savingThrowBonus("PALADIN",level,charisma,true,feet));
        }
        return best;
    }

    public static boolean fearImmunity(final MOB recipient)
    {
        if(recipient==null || recipient.location()==null) return false;
        for(final MOB member:group(recipient))
        {
            if(member==null) continue;
            final int level=Crownfall5ePaladin2024.level(member);
            if(level<10) continue;
            final int feet=distance(member,recipient);
            if(feet>=0 && Crownfall5ePaladinAuras.immuneToFrightened("PALADIN",level,true,feet))
                return true;
        }
        return false;
    }
}
