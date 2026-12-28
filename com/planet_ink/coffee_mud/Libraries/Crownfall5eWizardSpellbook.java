package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.CoreClass;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eFeatures.RestType;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** The Wizard's research, transcriptions, and separate cantrip selections. */
public final class Crownfall5eWizardSpellbook
{
    private static final String PREFIX="CROWNfall5E_WIZBOOK:";
    private static final String SAVANT="CROWNFALL2024_WIZARD_SAVANT:";
    private static final String COPIED="CROWNFALL2024_WIZARD_COPY:";
    private static final String CANTRIP="CROWNFALL2024_WIZARD_CANTRIP:";
    private static final String CANTRIP_LIST="CROWNFALL2024_WIZARD_CANTRIPS_SELECTED";

    private Crownfall5eWizardSpellbook() {}

    public static boolean isWizard(final String className)
    { return "WIZARD".equalsIgnoreCase(className); }

    public static int bookCapacity(final int level)
    { return 6+2*(Math.max(1,Math.min(20,level))-1); }

    public static int cantripCapacity(final int level)
    { return level<1 ? 0 : level>=10 ? 5 : level>=4 ? 4 : 3; }

    public static boolean knows(final MOB mob, final String id)
    {
        final Spell spell=Crownfall5eSpellCatalog.find(id);
        return mob!=null && spell!=null && spell.level>0
            && (mob.findTattoo(PREFIX+spell.id)!=null || mob.findTattoo(COPIED+spell.id)!=null || savantSpell(mob,spell.id));
    }

    private static boolean savantSpell(final MOB mob, final String id)
    {
        for(int award=1;award<=9;award++)
            if(mob.findTattoo(SAVANT+award+":"+id)!=null) return true;
        return false;
    }

    static boolean savantUsed(final MOB mob, final int award)
    {
        return Crownfall5eCharacterData.findByName(mob,SAVANT+award+":")!=null;
    }

    static boolean addSavant(final MOB mob, final Spell spell, final int award)
    {
        if(savantUsed(mob,award) || knows(mob,spell.id)) return false;
        mob.addTattoo(SAVANT+award+":"+spell.id);
        return savantSpell(mob,spell.id);
    }

    public static int count(final MOB mob) { return spells(mob).size(); }

    private static int researchCount(final MOB mob)
    {
        int count=0;
        for(final Spell spell:Crownfall5eSpellCatalog.all())
            if(mob.findTattoo(PREFIX+spell.id)!=null) count++;
        return count;
    }

    public static boolean canLearn(final MOB mob, final int level, final String abilityID)
    {
        return canCopy(mob,level,abilityID) && researchCount(mob)<bookCapacity(level);
    }

    static boolean canCopy(final MOB mob, final int level, final String abilityID)
    {
        final Spell spell=Crownfall5eSpellCatalog.find(abilityID);
        return mob!=null && !knows(mob,abilityID) && Crownfall5eSpellPreparation2024.canSelectLeveledSpell("WIZARD",level,spell);
    }

    public static boolean learn(final MOB mob, final int level, final String abilityID)
    {
        if(mob==null) return false;
        synchronized(mob)
        {
            if(!canLearn(mob,level,abilityID)) return false;
            mob.addTattoo(PREFIX+Crownfall5eSpellCatalog.find(abilityID).id);
            return true;
        }
    }

    static boolean copy(final MOB mob, final int level, final String id)
    {
        synchronized(mob)
        {
            if(!canCopy(mob,level,id)) return false;
            mob.addTattoo(COPIED+Crownfall5eSpellCatalog.find(id).id);
            return knows(mob,id);
        }
    }

    public static boolean knowsCantrip(final MOB mob, final String id)
    {
        final Spell spell=Crownfall5eSpellCatalog.find(id);
        if(!wizardCantrip(spell)) return false;
        // Older characters used their native mapped Wizard cantrips directly.
        return mob.findTattoo(CANTRIP_LIST)==null?mob.fetchAbility(spell.id)!=null:mob.findTattoo(CANTRIP+spell.id)!=null;
    }

    private static boolean wizardCantrip(final Spell spell)
    { return spell!=null && spell.level==0 && spell.availableTo("WIZARD"); }

    private static Set<String> cantrips(final MOB mob)
    {
        final Set<String> result=new LinkedHashSet<>();
        for(final Spell spell:Crownfall5eSpellCatalog.all())
            if(knowsCantrip(mob,spell.id)) result.add(spell.id);
        return result;
    }

    private static void startCantripList(final MOB mob)
    {
        if(mob.findTattoo(CANTRIP_LIST)!=null) return;
        for(final String id:cantrips(mob)) mob.addTattoo(CANTRIP+id);
        mob.addTattoo(CANTRIP_LIST);
    }

    public static boolean learnCantrip(final MOB mob, final int level, final String id)
    {
        final Spell spell=Crownfall5eSpellCatalog.find(id);
        if(mob==null || !wizardCantrip(spell)) return false;
        synchronized(mob)
        {
            if(knowsCantrip(mob,id) || cantrips(mob).size()>=cantripCapacity(level)) return false;
            startCantripList(mob);
            mob.addTattoo(CANTRIP+spell.id);
            return true;
        }
    }

    static void validateCantripSwap(final MOB mob, final CoreClass cls, final int level,
                                    final RestType type, final List<String> pair)
    {
        if(cls!=CoreClass.WIZARD || level<1 || type!=RestType.LONG || pair.size()!=2)
            throw new IllegalArgumentException("Choose one Wizard cantrip replacement during a long rest.");
        final Spell next=Crownfall5eSpellCatalog.find(pair.get(1));
        if(!knowsCantrip(mob,pair.get(0)) || !wizardCantrip(next) || knowsCantrip(mob,next.id))
            throw new IllegalArgumentException("Choose a known cantrip and a different mapped Wizard cantrip you do not know.");
    }

    static String swapCantrip(final MOB mob, final CoreClass cls, final int level, final List<String> pair)
    {
        synchronized(mob)
        {
            validateCantripSwap(mob,cls,level,RestType.LONG,pair);
            final Spell old=Crownfall5eSpellCatalog.find(pair.get(0));
            final Spell next=Crownfall5eSpellCatalog.find(pair.get(1));
            startCantripList(mob);
            mob.addTattoo(CANTRIP+next.id);
            mob.delTattoo(CANTRIP+old.id);
            return "Wizard cantrip replaced: "+old.name+" with "+next.name+".";
        }
    }

    public static List<Spell> spells(final MOB mob)
    {
        final List<Spell> result=new ArrayList<>();
        if(mob!=null)
            for(final Spell spell:Crownfall5eSpellCatalog.all())
                if(knows(mob,spell.id)) result.add(spell);
        return Collections.unmodifiableList(result);
    }

    public static String summary(final MOB mob, final int level)
    {
        final List<Spell> entries=spells(mob);
        int savant=0;
        for(final Spell entry:entries) if(savantSpell(mob,entry.id)) savant++;
        final int research=researchCount(mob);
        final StringBuilder text=new StringBuilder("Wizard spellbook (")
            .append(research).append('/').append(bookCapacity(level)).append(" research entries, ")
            .append(entries.size()-research-savant).append(" transcribed");
        if(savant>0) text.append(", ").append(savant).append(" Savant");
        text.append("):\n");
        if(entries.isEmpty()) text.append("  Empty. Use 5E LEARN <ability ID> to record a spell.\n");
        for(final Spell spell:entries)
            text.append("  ").append(spell.name).append(" (level ").append(spell.level).append(") - ").append(spell.id).append('\n');
        final Set<String> known=cantrips(mob);
        return text.append("Wizard cantrips (").append(known.size()).append('/').append(cantripCapacity(level))
            .append("): ").append(known).append(".\nUse 5E REST LONG CANTRIP <old ID> <new ID> to replace one.").toString();
    }
}
