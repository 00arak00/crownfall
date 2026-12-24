package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Persistent prepared-spell selection for Cleric, Druid, Paladin, and Wizard. */
public final class Crownfall5ePreparedSpells
{
    private static final String PREFIX="CROWNfall5E_PREPARED:";
    private Crownfall5ePreparedSpells() {}

    public static boolean isPreparedCaster(final String className)
    {
        if(className==null) return false;
        final String c=className.toUpperCase();
        return c.equals("CLERIC")||c.equals("DRUID")||c.equals("PALADIN")||c.equals("WIZARD");
    }

    public static int capacity(final String className, final int level)
    {
        return isPreparedCaster(className) ? Crownfall5eSpellPreparation2024.leveledCapacity(className,level) : 0;
    }

    public static boolean canPrepare(final String className, final int level, final String abilityID)
    {
        final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(abilityID);
        if(spell==null || spell.level<1 || !spell.availableTo(className) || !isPreparedCaster(className)) return false;
        final int[] slots=Crownfall5eSpellSlots.maximumSlots(className,level);
        return spell.level<=slots.length && slots[spell.level-1]>0;
    }

    private static String canonicalID(final String abilityID)
    {
        final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(abilityID);
        return spell==null ? null : spell.id;
    }

    public static boolean isPrepared(final MOB mob, final String abilityID)
    {
        final String id=canonicalID(abilityID);
        return mob!=null && id!=null && mob.findTattoo(PREFIX+id)!=null;
    }

    public static int count(final MOB mob)
    {
        if(mob==null) return 0;
        int count=0;
        for(final Crownfall5eSpellCatalog.Spell spell:Crownfall5eSpellCatalog.all())
            if(isPrepared(mob,spell.id)) count++;
        return count;
    }

    public static boolean prepare(final MOB mob, final String className, final int level,
                                  final String abilityID)
    {
        final String id=canonicalID(abilityID);
        if(mob==null || id==null || !canPrepare(className,level,id) || isPrepared(mob,id)) return false;
        if(className.equalsIgnoreCase("WIZARD") && !Crownfall5eWizardSpellbook.knows(mob,id)) return false;
        if(count(mob)>=capacity(className,level)) return false;
        mob.addTattoo(PREFIX+id);
        return true;
    }

    public static boolean unprepare(final MOB mob, final String abilityID)
    {
        final String id=canonicalID(abilityID);
        if(id==null || !isPrepared(mob,id)) return false;
        mob.delTattoo(PREFIX+id);
        return true;
    }

    public static List<Crownfall5eSpellCatalog.Spell> prepared(final MOB mob)
    {
        final List<Crownfall5eSpellCatalog.Spell> result=new ArrayList<Crownfall5eSpellCatalog.Spell>();
        if(mob!=null)
            for(final Crownfall5eSpellCatalog.Spell spell:Crownfall5eSpellCatalog.all())
                if(isPrepared(mob,spell.id)) result.add(spell);
        return Collections.unmodifiableList(result);
    }

    public static String summary(final MOB mob, final String className, final int level)
    {
        if(!isPreparedCaster(className)) return "Use 5E KNOWN to view Bard, Sorcerer, Ranger, and Warlock spell selections.";
        final List<Crownfall5eSpellCatalog.Spell> list=prepared(mob);
        final StringBuilder b=new StringBuilder("Prepared spells ("+list.size()+"/"+capacity(className,level)+"):\n");
        if(list.isEmpty()) b.append("  None prepared. Use 5E PREPARE <ability ID>.\n");
        else for(final Crownfall5eSpellCatalog.Spell spell:list)
            b.append("  ").append(spell.name).append(" (level ").append(spell.level).append(") - ").append(spell.id).append('\n');
        if(className.equalsIgnoreCase("WIZARD"))
            b.append("Only spells in your spellbook can be prepared.");
        else
            b.append("Prepared selections persist until you unprepare them.");
        return b.toString();
    }
}
