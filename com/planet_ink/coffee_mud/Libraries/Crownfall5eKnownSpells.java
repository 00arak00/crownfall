package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Known-spell tracking for Bard, Sorcerer, Ranger, and Warlock. */
public final class Crownfall5eKnownSpells
{
    static final String PREFIX="CROWNfall5E_KNOWN:";
    private static final String CANTRIP_PREFIX="CROWNfall5E_KNOWN_CANTRIP:";
    private static final String REPLACED_CANTRIP="CROWNFALL2024_WARLOCK_CANTRIP_REPLACED:";
    private static final String REPLACED_LEVEL="CROWNfall5E_KNOWN_REPLACED_AT_LEVEL:";
    private Crownfall5eKnownSpells() {}

    public static boolean isKnownCaster(final String c)
    { return c!=null && (c.equalsIgnoreCase("BARD")||c.equalsIgnoreCase("SORCERER")||c.equalsIgnoreCase("RANGER")||c.equalsIgnoreCase("WARLOCK")); }

    public static int leveledCapacity(final String c, final int level)
    {
        return isKnownCaster(c) ? Crownfall5eSpellPreparation2024.leveledCapacity(c,level) : 0;
    }

    public static int cantripCapacity(final String c, final int level)
    {
        if(c==null) return 0;
        final int l=Math.max(1,Math.min(20,level));
        if(c.equalsIgnoreCase("BARD")) return l>=10?4:(l>=4?3:2);
        if(c.equalsIgnoreCase("SORCERER")) return l>=10?6:(l>=4?5:4);
        if(c.equalsIgnoreCase("WARLOCK")) return l>=10?4:(l>=4?3:2);
        return 0;
    }

    private static String tattooPrefix(final Crownfall5eSpellCatalog.Spell s)
    { return s.level==0?CANTRIP_PREFIX: PREFIX; }

    public static boolean knows(final MOB mob, final String abilityID)
    {
        final Crownfall5eSpellCatalog.Spell s=Crownfall5eSpellCatalog.find(abilityID);
        return mob!=null && s!=null && mob.findTattoo(tattooPrefix(s)+s.id)!=null;
    }

    public static int count(final MOB mob, final boolean cantrip)
    {
        return count(mob,null,20,cantrip);
    }

    private static int count(final MOB mob, final String className, final int level, final boolean cantrip)
    {
        if(mob==null) return 0;
        int n=0;
        for(final Crownfall5eSpellCatalog.Spell s:Crownfall5eSpellCatalog.all())
            if((s.level==0)==cantrip && (className==null || Crownfall5eBardFeatures.spellList(className,level,s)) && knows(mob,s.id)
                && (!"WARLOCK".equalsIgnoreCase(className) || (!Crownfall5eFiend2024.prepared(mob,s.id) && !Crownfall5eArchfey2024.prepared(mob,s.id) && !Crownfall5eGreatOldOne2024.prepared(mob,s.id)
                    && !Crownfall5eCelestial2024.prepared(mob,s.id)))
                && (!"SORCERER".equalsIgnoreCase(className) || !(Crownfall5eDraconic2024.alwaysPrepared(mob,s.id) || Crownfall5eAberrant2024.alwaysPrepared(mob,s.id) || Crownfall5eClockwork2024.prepared(mob,s.id)))) n++;
        return n;
    }

    public static boolean canLearn(final MOB mob, final String c, final int level, final String abilityID)
    {
        final Crownfall5eSpellCatalog.Spell s=Crownfall5eSpellCatalog.find(abilityID);
        if(mob==null || !isKnownCaster(c) || s==null || !Crownfall5eBardFeatures.spellList(c,level,s) || knows(mob,abilityID)
            || ("SORCERER".equalsIgnoreCase(c) && (Crownfall5eDraconic2024.alwaysPrepared(mob,s.id) || Crownfall5eAberrant2024.alwaysPrepared(mob,s.id) || Crownfall5eClockwork2024.prepared(mob,s.id)))) return false;
        if("WARLOCK".equalsIgnoreCase(c) && (Crownfall5eFiend2024.prepared(mob,s.id) || Crownfall5eArchfey2024.prepared(mob,s.id)
            || Crownfall5eGreatOldOne2024.prepared(mob,s.id) || Crownfall5eCelestial2024.prepared(mob,s.id))) return false;
        if(s.level==0) return cantripCapacity(c,level)>count(mob,c,level,true);
        return Crownfall5eSpellPreparation2024.canSelectLeveledSpell(c,level,s)
            && leveledCapacity(c,level)>count(mob,c,level,false);
    }

    public static boolean learn(final MOB mob, final String c, final int level, final String abilityID)
    {
        if(mob==null) return false;
        synchronized(mob)
        {
            if(!canLearn(mob,c,level,abilityID)) return false;
            final Crownfall5eSpellCatalog.Spell s=Crownfall5eSpellCatalog.find(abilityID);
            mob.addTattoo(tattooPrefix(s)+s.id);
            return true;
        }
    }

    /**
     * Known-spell replacement is available to known casters when they gain a level.
     * The DM/player must invoke this command at the level-up; the tattoo ledger limits
     * the character to one replacement at a given 5e level.
     */
    public static boolean canReplace(final MOB mob, final String c, final int level, final String oldAbilityID, final String newAbilityID)
    {
        final Crownfall5eSpellCatalog.Spell oldSpell=Crownfall5eSpellCatalog.find(oldAbilityID);
        final Crownfall5eSpellCatalog.Spell newSpell=Crownfall5eSpellCatalog.find(newAbilityID);
        if(mob==null || !isKnownCaster(c) || "RANGER".equalsIgnoreCase(c) || level<2 || oldSpell==null || newSpell==null
            || !Crownfall5eBardFeatures.spellList(c,level,oldSpell) || !knows(mob,oldAbilityID)
            || knows(mob,newAbilityID) || ("SORCERER".equalsIgnoreCase(c)
                && ((Crownfall5eDraconic2024.alwaysPrepared(mob,newSpell.id) || (Crownfall5eAberrant2024.alwaysPrepared(mob,newSpell.id) || Crownfall5eClockwork2024.prepared(mob,newSpell.id))) || (Crownfall5eDraconic2024.alwaysPrepared(mob,oldSpell.id) || (Crownfall5eAberrant2024.alwaysPrepared(mob,oldSpell.id) || Crownfall5eClockwork2024.prepared(mob,oldSpell.id))))) || !Crownfall5eBardFeatures.spellList(c,level,newSpell)) return false;
        if("WARLOCK".equalsIgnoreCase(c) && (Crownfall5eFiend2024.prepared(mob,oldSpell.id) || Crownfall5eFiend2024.prepared(mob,newSpell.id)
            || Crownfall5eArchfey2024.prepared(mob,oldSpell.id) || Crownfall5eArchfey2024.prepared(mob,newSpell.id)
            || Crownfall5eGreatOldOne2024.prepared(mob,oldSpell.id) || Crownfall5eGreatOldOne2024.prepared(mob,newSpell.id)
            || Crownfall5eCelestial2024.prepared(mob,oldSpell.id) || Crownfall5eCelestial2024.prepared(mob,newSpell.id))) return false;
        final boolean cantrip=oldSpell.level==0;
        if(cantrip!= (newSpell.level==0) || (cantrip && (!"WARLOCK".equalsIgnoreCase(c)
            || Crownfall5eInvocations.protectsCantrip(mob,oldSpell.id)))) return false;
        final String key=cantrip?REPLACED_CANTRIP:REPLACED_LEVEL;
        final com.planet_ink.coffee_mud.Common.interfaces.Tattoo previous=Crownfall5eCharacterData.findByName(mob,key);
        if(previous!=null)
        {
            try { if(Integer.parseInt(previous.getTattooName().substring(key.length()))==level) return false; }
            catch(final Exception e) { /* malformed marker is treated as absent */ }
        }
        return cantrip || Crownfall5eSpellPreparation2024.canSelectLeveledSpell(c,level,newSpell);
    }

    public static boolean replace(final MOB mob, final String c, final int level, final String oldAbilityID, final String newAbilityID)
    {
        if(mob==null) return false;
        synchronized(mob)
        {
            if(!canReplace(mob,c,level,oldAbilityID,newAbilityID)) return false;
            final Crownfall5eSpellCatalog.Spell oldSpell=Crownfall5eSpellCatalog.find(oldAbilityID);
            final Crownfall5eSpellCatalog.Spell newSpell=Crownfall5eSpellCatalog.find(newAbilityID);
            mob.delTattoo(tattooPrefix(oldSpell)+oldSpell.id);
            mob.addTattoo(tattooPrefix(newSpell)+newSpell.id);
            final String key=oldSpell.level==0?REPLACED_CANTRIP:REPLACED_LEVEL;
            final com.planet_ink.coffee_mud.Common.interfaces.Tattoo previous=Crownfall5eCharacterData.findByName(mob,key);
            if(previous!=null) mob.delTattoo(previous.getTattooName());
            mob.addTattoo(key+level);
            return true;
        }
    }

    public static List<Crownfall5eSpellCatalog.Spell> spells(final MOB mob)
    {
        final List<Crownfall5eSpellCatalog.Spell> out=new ArrayList<Crownfall5eSpellCatalog.Spell>();
        if(mob!=null) for(final Crownfall5eSpellCatalog.Spell s:Crownfall5eSpellCatalog.all()) if(knows(mob,s.id)) out.add(s);
        return Collections.unmodifiableList(out);
    }

    public static String summary(final MOB mob, final String c, final int level)
    {
        final StringBuilder b=new StringBuilder("Known spells for "+c+": leveled "+count(mob,c,level,false)+"/"+leveledCapacity(c,level)+", cantrips "+count(mob,c,level,true)+"/"+cantripCapacity(c,level)+"\n");
        final List<Crownfall5eSpellCatalog.Spell> list=spells(mob);
        if(list.isEmpty()) b.append("  None recorded. Use 5E LEARN <ability ID> when the DM awards a spell.\n");
        else for(final Crownfall5eSpellCatalog.Spell s:list)
        {
            b.append("  ").append(s.name).append(" (level ").append(s.level).append(") - ").append(s.id);
            if(!Crownfall5eBardFeatures.spellList(c,level,s)) b.append(" [Legacy record outside your 2024 class list]");
            b.append('\n');
        }
        if(c.equalsIgnoreCase("WARLOCK")) b.append("Warlock spells use Pact Magic: all leveled spells consume a slot of your current Pact Magic level, recovered on a short or long rest. ");
        if(c.equalsIgnoreCase("RANGER"))
            b.append("Use 5E REST LONG SWAP <old ID> <new ID> to replace one leveled spell during a long rest.");
        else
            b.append("Use 5E REPLACE <old ID> <new ID> to replace one leveled spell when you gain a 5e level.");
        return b.toString();
    }
}
