package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;

/** Compatibility helpers and cleanup for legacy Monk effects; live Focus actions use Crownfall5eMonkFocus2024. */
public final class Crownfall5eMonkFeatures
{
    private static final String FLURRY="CROWNfall5E_MONK_FLURRY_PENDING";
    private static final String PATIENT="CROWNfall5E_MONK_PATIENT_DEFENSE";
    private static final String EMPTY_BODY="CROWNfall5E_MONK_EMPTY_BODY";
    private Crownfall5eMonkFeatures() {}

    /** Diamond Soul: a 2014 Monk gains proficiency in every saving throw at level 14. */
    public static boolean hasDiamondSoul(final String classID, final int level)
    {
        if(classID==null) return false;
        final String id=classID.replace(" ","").replace("_","").replace("-","").toLowerCase(java.util.Locale.ROOT);
        return id.equals("monk") && level>=14;
    }

    public static String martialArtsDie(final int level)
    {
        return "1d"+martialArtsDieSize(level);
    }

    public static int martialArtsDieSize(final int level)
    {
        return Crownfall5eMonkRules2024.die(level);
    }

    public static boolean isMonk(final MOB mob)
    {
        if(mob==null) return false;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        return r.characterClass==Crownfall5eCombat.CoreClass.MONK && r.level>=2;
    }

    /** Perfect Self is the 2014 Monk level-20 capstone. */
    public static boolean hasPerfectSelf(final String classID, final int level)
    {
        if(classID==null) return false;
        final String id=classID.replace(" ","").replace("_","").replace("-","").toLowerCase(java.util.Locale.ROOT);
        return id.equals("monk") && level>=20;
    }

    /** Historic 2014 calculation retained for compatibility tests only. */
    public static int perfectSelfRecoveryAmount(final int currentKi)
    {
        return currentKi==0?4:0;
    }

    public static boolean hasEmptyBody(final String classID, final int level)
    {
        if(classID==null) return false;
        final String id=classID.replace(" ","").replace("_","").replace("-","").toLowerCase(java.util.Locale.ROOT);
        return id.equals("monk") && level>=18;
    }

    /** Pure 5e resistance arithmetic, rounding down. */
    public static int halveDamage(final int damage)
    {
        return Math.max(0,damage)/2;
    }

    /** Halve the next weapon-damage event while Empty Body is marked active. */
    public static int applyEmptyBodyWeaponResistance(final MOB defender, final int damage)
    {
        if((defender==null)||(damage<=0)) return Math.max(0,damage);
        final Tattoo active=defender.findTattoo(EMPTY_BODY);
        if(active==null) return damage;
        defender.delTattoo(active.getTattooName());
        return halveDamage(damage);
    }


    /** Step of the Wind adapter: spend Ki and delegate movement to native RUN.
     * CoffeeMud has no D&D bonus-action/disengage scheduler, so this is a movement adapter,
     * not a guaranteed doubled-speed Dash or opportunity-attack-free Disengage.
     */
    public static boolean isStepOfWindEligible(final boolean monk, final int level)
    {
        return monk && (level>=2);
    }

    /** Stillness of Mind unlocks at Monk 7 and can end charm/fear effects. */
    public static boolean hasStillnessOfMind(final String classID, final int level)
    {
        if(classID==null) return false;
        final String id=classID.replace(" ","").replace("_","").replace("-","").toLowerCase(java.util.Locale.ROOT);
        return id.equals("monk") && level>=7;
    }

    /**
     * Remove recognized CoffeeMud charm and fear effects. This is deliberately an
     * explicit allow-list: confusion and other mind-affecting effects are not removed.
     * Returns the number of effects ended.
     */
    public static int useStillnessOfMind(final MOB mob)
    {
        if(mob==null) return -1;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if(!hasStillnessOfMind(r.characterClass==null?null:r.characterClass.name(),r.level)) return -1;
        final String[] effectIDs={"Spell_Charm","Song_Charm","Chant_CharmAnimal","Chant_CharmArea",
            "Spell_Fear","Paladin_Fear","Chant_SummonFear","Prayer_AuraFear"};
        int removed=0;
        for(final String id : effectIDs)
        {
            final com.planet_ink.coffee_mud.Abilities.interfaces.Ability effect=mob.fetchEffect(id);
            if(effect!=null)
            {
                effect.unInvoke();
                removed++;
            }
        }
        return removed;
    }

    /** Clear pending one-action approximations on a long rest. */
    public static void clearTemporaryEffects(final MOB mob)
    {
        if(mob==null) return;
        Tattoo t=mob.findTattoo(FLURRY);
        if(t!=null) mob.delTattoo(t.getTattooName());
        t=mob.findTattoo(PATIENT);
        if(t!=null) mob.delTattoo(t.getTattooName());
        t=mob.findTattoo(EMPTY_BODY);
        if(t!=null)
        {
            mob.delTattoo(t.getTattooName());
            final com.planet_ink.coffee_mud.Abilities.interfaces.Ability invis=mob.fetchEffect("Spell_Invisibility");
            if(invis!=null) invis.unInvoke();
        }
    }
}
