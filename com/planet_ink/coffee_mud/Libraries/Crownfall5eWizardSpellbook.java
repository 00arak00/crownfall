package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Persistent 2014-5e Wizard spellbook registry. Learning is an explicit campaign award. */
public final class Crownfall5eWizardSpellbook
{
    private static final String PREFIX="CROWNfall5E_WIZBOOK:";
    private Crownfall5eWizardSpellbook() {}

    public static boolean isWizard(final String className)
    { return className!=null && className.equalsIgnoreCase("WIZARD"); }

    /** A wizard starts with six first-level spells and gains two book entries per wizard level. */
    public static int bookCapacity(final int level)
    { return 6 + (2 * (Math.max(1,Math.min(20,level))-1)); }

    public static boolean knows(final MOB mob, final String abilityID)
    {
        final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(abilityID);
        return mob!=null && spell!=null && mob.findTattoo(PREFIX+spell.id)!=null;
    }

    public static int count(final MOB mob)
    {
        if(mob==null) return 0;
        int n=0;
        for(final Crownfall5eSpellCatalog.Spell s:Crownfall5eSpellCatalog.all())
            if(knows(mob,s.id)) n++;
        return n;
    }

    public static boolean canLearn(final MOB mob, final int level, final String abilityID)
    {
        final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(abilityID);
        if(mob==null || spell==null || !spell.availableTo("WIZARD") || spell.level<1 || knows(mob,abilityID)) return false;
        final int[] slots=Crownfall5eSpellSlots.maximumSlots("WIZARD",level);
        return spell.level<=slots.length && slots[spell.level-1]>0 && count(mob)<bookCapacity(level);
    }

    public static boolean learn(final MOB mob, final int level, final String abilityID)
    {
        if(!canLearn(mob,level,abilityID)) return false;
        final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(abilityID);
        mob.addTattoo(PREFIX+spell.id);
        return true;
    }

    public static List<Crownfall5eSpellCatalog.Spell> spells(final MOB mob)
    {
        final List<Crownfall5eSpellCatalog.Spell> result=new ArrayList<Crownfall5eSpellCatalog.Spell>();
        if(mob!=null)
            for(final Crownfall5eSpellCatalog.Spell s:Crownfall5eSpellCatalog.all())
                if(knows(mob,s.id)) result.add(s);
        return Collections.unmodifiableList(result);
    }

    public static String summary(final MOB mob, final int level)
    {
        final StringBuilder b=new StringBuilder("Wizard spellbook ("+count(mob)+"/"+bookCapacity(level)+"):\n");
        final List<Crownfall5eSpellCatalog.Spell> list=spells(mob);
        if(list.isEmpty()) b.append("  Empty. Use 5E LEARN <ability ID> when a spell is awarded to your spellbook.\n");
        else for(final Crownfall5eSpellCatalog.Spell s:list)
            b.append("  ").append(s.name).append(" (level ").append(s.level).append(") - ").append(s.id).append('\n');
        b.append("Learning is a campaign award; this command does not generate scrolls, gold costs, or copying time.");
        return b.toString();
    }
}
