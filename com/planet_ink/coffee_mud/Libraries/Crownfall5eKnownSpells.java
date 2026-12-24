package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Known-spell tracking for 2014 5e Bard, Sorcerer, Ranger, and Warlock. */
public final class Crownfall5eKnownSpells
{
    private static final String PREFIX="CROWNfall5E_KNOWN:";
    private static final String CANTRIP_PREFIX="CROWNfall5E_KNOWN_CANTRIP:";
    private static final String REPLACED_LEVEL="CROWNfall5E_KNOWN_REPLACED_AT_LEVEL:";
    private Crownfall5eKnownSpells() {}

    public static boolean isKnownCaster(final String c)
    { return c!=null && (c.equalsIgnoreCase("BARD")||c.equalsIgnoreCase("SORCERER")||c.equalsIgnoreCase("RANGER")||c.equalsIgnoreCase("WARLOCK")); }

    private static int[] progression(final String c)
    {
        if(c.equalsIgnoreCase("BARD")) return new int[]{4,5,6,7,8,9,10,11,12,14,15,15,16,16,16,17,17,18,18,22};
        if(c.equalsIgnoreCase("SORCERER")) return new int[]{2,3,4,5,6,7,8,9,10,11,12,12,13,13,14,14,15,15,15,15};
        if(c.equalsIgnoreCase("WARLOCK")) return new int[]{2,3,4,5,6,7,8,9,10,10,11,11,12,12,13,13,14,14,15,15};
        if(c.equalsIgnoreCase("RANGER")) return new int[]{0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};
        return new int[0];
    }

    public static int leveledCapacity(final String c, final int level)
    {
        if(!isKnownCaster(c)) return 0;
        final int l=Math.max(1,Math.min(20,level));
        if(c.equalsIgnoreCase("RANGER"))
        {
            final int[] ranger={0,2,3,3,4,4,5,5,6,6,7,7,8,8,9,9,10,10,11,11};
            return ranger[l-1];
        }
        return progression(c)[l-1];
    }

    public static int cantripCapacity(final String c, final int level)
    {
        if(c==null) return 0;
        final int l=Math.max(1,Math.min(20,level));
        if(c.equalsIgnoreCase("BARD")) return l>=4?3:2;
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
        if(mob==null) return 0;
        int n=0;
        for(final Crownfall5eSpellCatalog.Spell s:Crownfall5eSpellCatalog.all())
            if((s.level==0)==cantrip && knows(mob,s.id)) n++;
        return n;
    }

    public static boolean canLearn(final MOB mob, final String c, final int level, final String abilityID)
    {
        final Crownfall5eSpellCatalog.Spell s=Crownfall5eSpellCatalog.find(abilityID);
        if(mob==null || !isKnownCaster(c) || s==null || !s.availableTo(c) || knows(mob,abilityID)) return false;
        if(s.level==0) return cantripCapacity(c,level)>count(mob,true);
        if(c.equalsIgnoreCase("WARLOCK"))
            return s.level<=Crownfall5eSpellSlots.warlockPactSlotLevel(level) && leveledCapacity(c,level)>count(mob,false);
        final int[] slots=Crownfall5eSpellSlots.maximumSlots(c,level);
        return s.level<=slots.length && slots[s.level-1]>0 && leveledCapacity(c,level)>count(mob,false);
    }

    public static boolean learn(final MOB mob, final String c, final int level, final String abilityID)
    {
        if(!canLearn(mob,c,level,abilityID)) return false;
        final Crownfall5eSpellCatalog.Spell s=Crownfall5eSpellCatalog.find(abilityID);
        mob.addTattoo(tattooPrefix(s)+s.id);
        return true;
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
        if(mob==null || !isKnownCaster(c) || level<2 || oldSpell==null || newSpell==null
            || oldSpell.level==0 || newSpell.level==0 || !knows(mob,oldAbilityID)
            || knows(mob,newAbilityID) || !newSpell.availableTo(c)) return false;
        final com.planet_ink.coffee_mud.Common.interfaces.Tattoo previous=mob.findTattooStartsWith(REPLACED_LEVEL);
        if(previous!=null)
        {
            try { if(Integer.parseInt(previous.getTattooName().substring(REPLACED_LEVEL.length()))==level) return false; }
            catch(final Exception e) { /* malformed marker is treated as absent */ }
        }
        if(c.equalsIgnoreCase("WARLOCK"))
            return newSpell.level<=Crownfall5eSpellSlots.warlockPactSlotLevel(level);
        final int[] slots=Crownfall5eSpellSlots.maximumSlots(c,level);
        return newSpell.level<=slots.length && slots[newSpell.level-1]>0;
    }

    public static boolean replace(final MOB mob, final String c, final int level, final String oldAbilityID, final String newAbilityID)
    {
        if(!canReplace(mob,c,level,oldAbilityID,newAbilityID)) return false;
        final Crownfall5eSpellCatalog.Spell oldSpell=Crownfall5eSpellCatalog.find(oldAbilityID);
        final Crownfall5eSpellCatalog.Spell newSpell=Crownfall5eSpellCatalog.find(newAbilityID);
        mob.delTattoo(tattooPrefix(oldSpell)+oldSpell.id);
        mob.addTattoo(tattooPrefix(newSpell)+newSpell.id);
        com.planet_ink.coffee_mud.Common.interfaces.Tattoo previous=mob.findTattooStartsWith(REPLACED_LEVEL);
        while(previous!=null) { mob.delTattoo(previous.getTattooName()); previous=mob.findTattooStartsWith(REPLACED_LEVEL); }
        mob.addTattoo(REPLACED_LEVEL+level);
        return true;
    }

    public static List<Crownfall5eSpellCatalog.Spell> spells(final MOB mob)
    {
        final List<Crownfall5eSpellCatalog.Spell> out=new ArrayList<Crownfall5eSpellCatalog.Spell>();
        if(mob!=null) for(final Crownfall5eSpellCatalog.Spell s:Crownfall5eSpellCatalog.all()) if(knows(mob,s.id)) out.add(s);
        return Collections.unmodifiableList(out);
    }

    public static String summary(final MOB mob, final String c, final int level)
    {
        final StringBuilder b=new StringBuilder("Known spells for "+c+": leveled "+count(mob,false)+"/"+leveledCapacity(c,level)+", cantrips "+count(mob,true)+"/"+cantripCapacity(c,level)+"\n");
        final List<Crownfall5eSpellCatalog.Spell> list=spells(mob);
        if(list.isEmpty()) b.append("  None recorded. Use 5E LEARN <ability ID> when the DM awards a spell.\n");
        else for(final Crownfall5eSpellCatalog.Spell s:list) b.append("  ").append(s.name).append(" (level ").append(s.level).append(") - ").append(s.id).append('\n');
        if(c.equalsIgnoreCase("WARLOCK")) b.append("Warlock spells use Pact Magic: all leveled spells consume a slot of your current Pact Magic level, recovered on a short or long rest. ");
        b.append("This tracks known-spell capacity; automatic level-up choices are not implemented; one manual replacement per level is supported for leveled spells. Subclass bonus spells and complete class spell lists are not implemented.");
        return b.toString();
    }
}
