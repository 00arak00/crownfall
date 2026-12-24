package com.planet_ink.coffee_mud.Libraries;

import java.util.HashSet;
import java.util.Set;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/**
 * Stage 46: Paladin Aura of Protection for Crownfall 5e saving throws.
 *
 * CoffeeMud does not expose tactical distance in feet to this rules adapter.
 * The runtime bridge therefore uses same-room membership plus CoffeeMud group
 * membership as a documented approximation of the 10-foot aura boundary.
 */
public final class Crownfall5eAuraOfProtection
{
    private Crownfall5eAuraOfProtection() {}

    /** 2014 5e Aura of Protection: level 6+, Charisma modifier, minimum +1. */
    public static int bonus(final int paladinLevel, final int charismaScore)
    {
        if(paladinLevel < 6)
            return 0;
        return Math.max(1,Crownfall5eCombat.abilityModifier(charismaScore));
    }

    /**
     * Returns the strongest eligible allied Paladin aura affecting recipient.
     * Only same-room members of the recipient's CoffeeMud group are considered.
     * The recipient's own aura is included. This deliberately does not stack
     * multiple auras, matching the 5e rule that multiple Aura of Protection
     * bonuses do not add together.
     */
    public static int bonusFor(final MOB recipient)
    {
        if((recipient == null) || (recipient.location() == null))
            return 0;
        final Set<MOB> group=new HashSet<MOB>();
        group.add(recipient);
        group.addAll(recipient.getGroupMembers(new HashSet<MOB>()));
        int best=0;
        for(final MOB member : group)
        {
            if((member == null) || (member.location() != recipient.location()))
                continue;
            final Crownfall5eCharacterData.Record data=Crownfall5eCharacterData.load(member);
            if((data.characterClass == null)
            ||(!data.characterClass.name().equalsIgnoreCase("Paladin")))
                continue;
            final int charisma=member.charStats().getStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_CHARISMA);
            best=Math.max(best,bonus(data.level,charisma));
        }
        return best;
    }
}
