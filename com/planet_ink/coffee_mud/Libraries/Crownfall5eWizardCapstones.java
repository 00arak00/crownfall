package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Persistent 2024 Wizard Spell Mastery and Signature Spells. */
public final class Crownfall5eWizardCapstones
{
    private static final String MASTERY_PREFIX="CROWNfall5E_MASTERY:";
    private static final String SIGNATURE_PREFIX="CROWNfall5E_SIGNATURE:";
    private static final String SPENT_PREFIX="CROWNfall5E_SIGNATURE_SPENT:";

    private Crownfall5eWizardCapstones() {}

    public static boolean eligible(final String className, final int level, final int featureLevel)
    { return "WIZARD".equalsIgnoreCase(className) && level>=featureLevel; }

    private static boolean actionSpell(final Spell spell)
    {
        return spell!=null && spell.availableTo("WIZARD")
            && (spell.castingTime.equals("Action") || spell.castingTime.equals("Action or ritual"));
    }

    public static boolean validMasteryPair(final Spell first, final Spell second)
    {
        return actionSpell(first) && actionSpell(second) && first.level==1 && second.level==2;
    }

    public static boolean validSignaturePair(final Spell first, final Spell second)
    {
        return first!=null && second!=null && first.level==3 && second.level==3
            && first.availableTo("WIZARD") && second.availableTo("WIZARD") && !first.id.equalsIgnoreCase(second.id);
    }

    private static boolean selected(final MOB mob, final String prefix, final Spell spell)
    {
        return mob!=null && spell!=null && mob.findTattoo(prefix+spell.id)!=null && Crownfall5eWizardSpellbook.knows(mob,spell.id);
    }

    public static boolean isMasterySpell(final MOB mob, final String id)
    {
        final Spell spell=Crownfall5eSpellCatalog.find(id);
        return actionSpell(spell) && (spell.level==1 || spell.level==2) && selected(mob,MASTERY_PREFIX,spell);
    }

    public static boolean isSignatureSpell(final MOB mob, final String id)
    {
        final Spell spell=Crownfall5eSpellCatalog.find(id);
        return spell!=null && spell.level==3 && spell.availableTo("WIZARD") && selected(mob,SIGNATURE_PREFIX,spell);
    }

    public static boolean alwaysPrepared(final MOB mob, final String className, final int level, final String id)
    {
        return (eligible(className,level,18) && isMasterySpell(mob,id))
            || (eligible(className,level,20) && isSignatureSpell(mob,id));
    }

    public static boolean isFreeCast(final MOB mob, final String id, final int spellLevel, final String className, final int level)
    {
        if(!alwaysPrepared(mob,className,level,id)) return false;
        return spellLevel<=2 || !isSignatureSpent(mob,id);
    }

    public static boolean setMastery(final MOB mob, final int level, final String firstID, final String secondID)
    {
        final Spell first=Crownfall5eSpellCatalog.find(firstID);
        final Spell second=Crownfall5eSpellCatalog.find(secondID);
        if(mob==null || level<18 || !validMasteryPair(first,second)) return false;
        synchronized(mob)
        {
            if(!Crownfall5eWizardSpellbook.knows(mob,first.id) || !Crownfall5eWizardSpellbook.knows(mob,second.id)) return false;
            // A legacy reaction spell can be replaced during setup while valid existing choices stay selected.
            for(final Spell spell:Crownfall5eSpellCatalog.all())
                if(isMasterySpell(mob,spell.id) && spell!=first && spell!=second) return false;
            clear(mob,MASTERY_PREFIX);
            mastery(mob,first);
            mastery(mob,second);
            return true;
        }
    }

    private static void mastery(final MOB mob, final Spell spell)
    {
        mob.addTattoo(MASTERY_PREFIX+spell.id);
        Crownfall5ePreparedSpells.unprepare(mob,spell.id);
    }

    static void validateSwap(final MOB mob, final int level, final List<String> pair)
    {
        if(level<18 || pair.size()!=2) throw new IllegalArgumentException("Choose one Mastery spell to replace at Wizard level 18 or higher.");
        final Spell old=Crownfall5eSpellCatalog.find(pair.get(0));
        final Spell next=Crownfall5eSpellCatalog.find(pair.get(1));
        if(old==null || !isMasterySpell(mob,old.id) || !actionSpell(next) || next.level!=old.level
            || isMasterySpell(mob,next.id) || !Crownfall5eWizardSpellbook.knows(mob,next.id))
            throw new IllegalArgumentException("Choose an active Mastery spell and a different same-level action spell from your spellbook.");
    }

    static String swap(final MOB mob, final int level, final List<String> pair)
    {
        synchronized(mob)
        {
            validateSwap(mob,level,pair);
            final Spell old=Crownfall5eSpellCatalog.find(pair.get(0));
            final Spell next=Crownfall5eSpellCatalog.find(pair.get(1));
            mastery(mob,next);
            mob.delTattoo(MASTERY_PREFIX+old.id);
            Crownfall5ePreparedSpells.unprepare(mob,old.id);
            return "Spell Mastery now grants "+next.name+" in place of "+old.name+".";
        }
    }

    public static boolean setSignatures(final MOB mob, final int level, final String firstID, final String secondID)
    {
        final Spell first=Crownfall5eSpellCatalog.find(firstID);
        final Spell second=Crownfall5eSpellCatalog.find(secondID);
        if(mob==null || level<20 || !validSignaturePair(first,second)) return false;
        synchronized(mob)
        {
            if(!Crownfall5eWizardSpellbook.knows(mob,first.id) || !Crownfall5eWizardSpellbook.knows(mob,second.id)) return false;
            if(Crownfall5eCharacterData.findByName(mob,SIGNATURE_PREFIX)!=null) return false;
            for(final Spell spell:new Spell[]{first,second})
            {
                mob.addTattoo(SIGNATURE_PREFIX+spell.id);
                Crownfall5ePreparedSpells.unprepare(mob,spell.id);
            }
            return true;
        }
    }

    public static boolean castSignature(final MOB mob, final String id, final BooleanSupplier invoke)
    {
        synchronized(mob)
        {
            if(!isSignatureSpell(mob,id) || isSignatureSpent(mob,id) || !invoke.getAsBoolean()) return false;
            mob.addTattoo(spentKey(id));
            return true;
        }
    }

    public static void restoreOnRest(final MOB mob)
    {
        if(mob!=null)
            for(final Spell spell:Crownfall5eSpellCatalog.all())
                if(spell.level==3 && spell.availableTo("WIZARD")) mob.delTattoo(spentKey(spell.id));
    }

    private static void clear(final MOB mob, final String prefix)
    {
        for(final Spell spell:Crownfall5eSpellCatalog.all()) mob.delTattoo(prefix+spell.id);
    }

    private static String spentKey(final String id) { return SPENT_PREFIX+id.toUpperCase(Locale.ROOT); }

    private static boolean isSignatureSpent(final MOB mob, final String id)
    {
        return mob.findTattoo(spentKey(id))!=null;
    }

    public static String alwaysPreparedStatus(final MOB mob, final int level)
    {
        final List<String> result=new ArrayList<>();
        for(final Spell spell:Crownfall5eSpellCatalog.all())
            if(alwaysPrepared(mob,"WIZARD",level,spell.id)) result.add(spell.name);
        return result.isEmpty()?"":"Always prepared: "+String.join(", ",result)+".";
    }

    public static String status(final MOB mob, final int level)
    {
        if(level<18) return "Wizard Spell Mastery unlocks at level 18.";
        final List<String> mastery=new ArrayList<>();
        final List<String> signatures=new ArrayList<>();
        boolean legacy=false;
        for(final Spell spell:Crownfall5eSpellCatalog.all())
        {
            if(isMasterySpell(mob,spell.id)) mastery.add(spell.name);
            else if(selected(mob,MASTERY_PREFIX,spell)) legacy=true;
            if(level>=20 && isSignatureSpell(mob,spell.id))
                signatures.add(spell.name+(isSignatureSpent(mob,spell.id)?" [spent]":" [ready]"));
        }
        final StringBuilder report=new StringBuilder("Spell Mastery: ").append(mastery).append('.');
        if(legacy || mastery.size()<2) report.append(" Set any missing choices with 5E MASTERY <level-1 action spell> <level-2 action spell>.");
        else report.append(" Replace one with 5E REST LONG MASTERY <old ID> <new ID>.");
        if(level>=20) report.append("\nSignature Spells: ").append(signatures).append('.');
        return report.toString();
    }
}
