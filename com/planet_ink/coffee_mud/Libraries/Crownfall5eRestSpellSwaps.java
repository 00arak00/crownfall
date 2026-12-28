package com.planet_ink.coffee_mud.Libraries;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Applies leveled spell replacements requested as part of completing a rest. */
public final class Crownfall5eRestSpellSwaps
{
    private Crownfall5eRestSpellSwaps() {}

    public static int apply(final MOB mob, final String className, final int level,
                            final Crownfall5eFeatures.RestType rest, final List<String> spellIDs)
    {
        return check(mob,className,level,rest,spellIDs,true);
    }

    static void validate(final MOB mob, final String className, final int level,
                         final Crownfall5eFeatures.RestType rest, final List<String> spellIDs)
    {
        check(mob,className,level,rest,spellIDs,false);
    }

    private static int check(final MOB mob, final String className, final int level,
                             final Crownfall5eFeatures.RestType rest, final List<String> spellIDs, final boolean apply)
    {
        final boolean ranger="RANGER".equalsIgnoreCase(className);
        final boolean wizard="WIZARD".equalsIgnoreCase(className);
        final boolean shortRest=rest==Crownfall5eFeatures.RestType.SHORT;
        if(!ranger && !Crownfall5ePreparedSpells.isPreparedCaster(className))
            throw new IllegalArgumentException("Only Clerics, Druids, Paladins, Rangers, and Wizards replace spells on a long rest.");
        if(shortRest && (!wizard || level<5))
            throw new IllegalArgumentException("Short-rest swaps require Memorize Spell (Wizard level 5 or higher).");
        if(spellIDs.isEmpty() || spellIDs.size()%2!=0)
            throw new IllegalArgumentException("Supply one or more pairs of old and new spell IDs after SWAP.");
        if(shortRest && spellIDs.size()>2)
            throw new IllegalArgumentException("Memorize Spell can replace only one spell per short rest.");
        if((ranger || "PALADIN".equalsIgnoreCase(className)) && spellIDs.size()>2)
            throw new IllegalArgumentException("Paladins and Rangers can replace only one spell per long rest.");

        final String prefix=ranger ? Crownfall5eKnownSpells.PREFIX : Crownfall5ePreparedSpells.PREFIX;
        final Set<String> outgoing=new LinkedHashSet<String>();
        final Set<String> incoming=new LinkedHashSet<String>();
        synchronized(mob)
        {
            for(int i=0;i<spellIDs.size();i+=2)
            {
                final Spell oldSpell=Crownfall5eSpellCatalog.find(spellIDs.get(i));
                final Spell newSpell=Crownfall5eSpellCatalog.find(spellIDs.get(i+1));
                if(oldSpell==null || oldSpell.level<1 || mob.findTattoo(prefix+oldSpell.id)==null
                    || Crownfall5eWizardCapstones.alwaysPrepared(mob,className,level,oldSpell.id)
                    || (wizard && level>=10 && Crownfall5eAbjurer2024.alwaysPrepared(mob,oldSpell.id))
                    || (wizard && Crownfall5eIllusionist2024.alwaysPrepared(mob,oldSpell.id)))
                    throw new IllegalArgumentException(spellIDs.get(i)+" must be a leveled spell on your current list.");
                if(!Crownfall5eSpellPreparation2024.canSelectLeveledSpell(className,level,newSpell))
                    throw new IllegalArgumentException(spellIDs.get(i+1)+" must be a mapped leveled spell available to your class and level.");
                if(wizard && !Crownfall5eWizardSpellbook.knows(mob,newSpell.id))
                    throw new IllegalArgumentException(newSpell.name+" must be in your spellbook.");
                if(mob.findTattoo(prefix+newSpell.id)!=null
                    || Crownfall5eWizardCapstones.alwaysPrepared(mob,className,level,newSpell.id)
                    || (wizard && level>=10 && Crownfall5eAbjurer2024.alwaysPrepared(mob,newSpell.id))
                    || (wizard && Crownfall5eIllusionist2024.alwaysPrepared(mob,newSpell.id)))
                    throw new IllegalArgumentException(newSpell.name+" is already on your list.");
                if(!outgoing.add(prefix+oldSpell.id) || !incoming.add(prefix+newSpell.id))
                    throw new IllegalArgumentException("Each spell can appear only once in the swap pairs.");
            }
            if(apply) replace(mob,outgoing,incoming);
        }
        return outgoing.size();
    }

    private static void replace(final MOB mob, final Set<String> outgoing, final Set<String> incoming)
    {
        try
        {
            for(final String tattoo:incoming)
            {
                mob.addTattoo(tattoo);
                if(mob.findTattoo(tattoo)==null)
                    throw new IllegalStateException("Unable to record the new spell selection.");
            }
            for(final String tattoo:outgoing)
                if(!mob.delTattoo(tattoo))
                    throw new IllegalStateException("Unable to remove the old spell selection.");
        }
        catch(final RuntimeException failure)
        {
            // Restore the original selection if a write fails partway through the swap.
            for(final String tattoo:outgoing)
                if(mob.findTattoo(tattoo)==null)
                    mob.addTattoo(tattoo);
            for(final String tattoo:incoming)
                mob.delTattoo(tattoo);
            throw new IllegalStateException("Unable to save the spell swap.",failure);
        }
    }
}
