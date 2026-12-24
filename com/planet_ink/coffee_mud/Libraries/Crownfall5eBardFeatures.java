package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Bard features for the 2014 5e rules adapter. */
public final class Crownfall5eBardFeatures
{
    private static final String SUPERIOR_INSPIRATION_ENCOUNTER="CROWNfall5E_SUPERIOR_INSPIRATION_ENCOUNTER";

    private Crownfall5eBardFeatures() {}

    public static boolean hasSuperiorInspiration(final String classID, final int level)
    {
        return (classID!=null) && classID.equalsIgnoreCase("BARD") && (level>=20);
    }

    /** Superior Inspiration restores one use only when the Bard begins with none. */
    public static int superiorInspirationRecoveryAmount(final int currentUses, final int maximumUses)
    {
        if((currentUses<0)||(maximumUses<0))
            throw new IllegalArgumentException("Bardic Inspiration uses cannot be negative.");
        return (currentUses==0)&&(maximumUses>0)?1:0;
    }

    /**
     * CoffeeMud has no separate initiative callback in this adapter. The first
     * top-level weapon attack of an encounter is the encounter-start boundary,
     * matching the current Monk Perfect Self adapter. Both combatants are checked.
     * A marker is set even when uses remain, so spending the last die later in the
     * same encounter cannot incorrectly trigger the capstone mid-fight.
     * Returns the number of uses restored.
     */
    public static int onCombatStarted(final MOB mob)
    {
        if((mob==null)||(mob.playerStats()==null)) return 0;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if(!hasSuperiorInspiration(r.characterClass==null?null:r.characterClass.name(),r.level)) return 0;
        if(mob.findTattoo(SUPERIOR_INSPIRATION_ENCOUNTER)!=null) return 0;
        mob.addTattoo(SUPERIOR_INSPIRATION_ENCOUNTER);
        final int cha=mob.charStats().getStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_CHARISMA);
        for(final Crownfall5eFeatureData.Entry e:Crownfall5eFeatureData.load(mob,"BARD",r.level,cha))
        {
            if(e.name.equalsIgnoreCase("Bardic Inspiration"))
            {
                final int amount=superiorInspirationRecoveryAmount(e.current,e.maximum);
                return (amount==0)?0:Crownfall5eFeatureData.restore(mob,"BARD",r.level,cha,"Bardic Inspiration",amount);
            }
        }
        return 0;
    }

    /** Remove the per-encounter guard after CoffeeMud reports combat has ended. */
    public static void clearEncounterIfOutOfCombat(final MOB mob)
    {
        if((mob==null)||mob.isInCombat()) return;
        final Tattoo marker=mob.findTattoo(SUPERIOR_INSPIRATION_ENCOUNTER);
        if(marker!=null) mob.delTattoo(marker.getTattooName());
    }

    public static String status(final MOB mob)
    {
        if(mob==null) return "Superior Inspiration requires a Bard of level 20.";
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if(!hasSuperiorInspiration(r.characterClass==null?null:r.characterClass.name(),r.level))
            return "Superior Inspiration unlocks at Bard level 20.";
        final int cha=mob.charStats().getStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_CHARISMA);
        for(final Crownfall5eFeatureData.Entry e:Crownfall5eFeatureData.load(mob,"BARD",r.level,cha))
            if(e.name.equalsIgnoreCase("Bardic Inspiration"))
                return "Superior Inspiration is active. Bardic Inspiration: "+e.current+"/"+e.maximum+" uses. If you begin an encounter with zero uses, you regain one.";
        return "Superior Inspiration is unlocked, but the Bardic Inspiration resource pool is unavailable.";
    }
}
