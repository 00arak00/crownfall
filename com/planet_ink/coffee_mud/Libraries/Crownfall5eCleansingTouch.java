package com.planet_ink.coffee_mud.Libraries;

import java.util.HashSet;
import java.util.Set;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** 2014 Paladin level-14 Cleansing Touch adapter. */
public final class Crownfall5eCleansingTouch
{
    private Crownfall5eCleansingTouch() {}

    public static int usesForCharisma(final int charisma)
    {
        return Math.max(1,(charisma-10)/2);
    }

    public static boolean isSpellLike(final int classificationCode)
    {
        final int code=classificationCode & Ability.ALL_ACODES;
        return (code==Ability.ACODE_SPELL)||(code==Ability.ACODE_PRAYER)||(code==Ability.ACODE_CHANT);
    }

    public static boolean eligible(final String className, final int level)
    {
        return (className!=null)&&(className.equalsIgnoreCase("PALADIN"))&&(level>=14);
    }

    /**
     * End one selected spell-like effect on the Paladin or a grouped ally in the
     * same room. The resource is spent only if the native effect actually ends.
     */
    public static String cleanse(final MOB paladin, final MOB target, final String abilityID)
    {
        if((paladin==null)||(target==null)||(abilityID==null)||(abilityID.trim().length()==0))
            return "Specify a target and an active spell effect ID.";
        if((paladin.location()==null)||(paladin.location()!=target.location()))
            return "Cleansing Touch requires you or an ally in the same room.";
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(paladin);
        if(!eligible(record.characterClass==null?null:record.characterClass.name(),record.level))
            return "Cleansing Touch is available to Paladins at level 14 or higher.";
        if(target!=paladin)
        {
            final Set<MOB> group=paladin.getGroupMembers(new HashSet<MOB>());
            if(!group.contains(target))
                return "Cleansing Touch can affect only you or a willing grouped ally.";
        }
        if(target.amDead()||target.amDestroyed()) return "You cannot cleanse a defeated creature.";
        final Ability effect=target.fetchEffect(abilityID.trim());
        if(effect==null) return target.name()+" is not affected by "+abilityID+".";
        if(!isSpellLike(effect.classificationCode()))
            return abilityID+" is not classified as a spell, prayer, or chant effect.";
        final int charisma=paladin.charStats().getStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_CHARISMA);
        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(paladin,Crownfall5eInitiative.Cost.ACTION,true))
        {
            if(use==null) return "Cleansing Touch was not used.";
            if(!Crownfall5eFeatureData.spend(paladin,record.characterClass.name(),record.level,charisma,"Cleansing Touch",1))
                return "You have no Cleansing Touch uses remaining.";
            effect.unInvoke();
            if(target.fetchEffect(abilityID.trim())!=null)
            {
                Crownfall5eFeatureData.restore(paladin,record.characterClass.name(),record.level,charisma,"Cleansing Touch",1);
                return "That effect could not be ended by the native ability system.";
            }
            use.spend();
        }
        target.tell("A cleansing touch ends the effect of "+abilityID+".");
        return "You end "+abilityID+" on "+(target==paladin?"yourself":target.name())+".";
    }

    public static String status(final MOB paladin)
    {
        if(paladin==null) return "Cleansing Touch is unavailable.";
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(paladin);
        if(!eligible(record.characterClass==null?null:record.characterClass.name(),record.level))
            return "Cleansing Touch unlocks for Paladins at level 14.";
        final int charisma=paladin.charStats().getStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_CHARISMA);
        final int maximum=usesForCharisma(charisma);
        final Tattoo t=paladin.findTattooStartsWith("CROWNfall5E_RES:Cleansing_Touch:");
        final int current=(t==null)?maximum:readCurrent(t.getTattooName(),maximum);
        return "Cleansing Touch: "+current+"/"+maximum+" uses (long rest recovery). Use 5E CLEANSE [target] <ability ID>.";
    }

    private static int readCurrent(final String tattoo, final int fallback)
    {
        try { return Math.max(0,Math.min(fallback,Integer.parseInt(tattoo.substring("CROWNfall5E_RES:Cleansing_Touch:".length()).split(":")[0]))); }
        catch(final Exception e) { return fallback; }
    }
}
