package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Persistent prepared-spell selection for Cleric, Druid, Paladin, and Wizard. */
public final class Crownfall5ePreparedSpells
{
    static final String PREFIX="CROWNfall5E_PREPARED:";
    private Crownfall5ePreparedSpells() {}

    public static boolean isPreparedCaster(final String className)
    {
        if(className==null) return false;
        final String c=className.toUpperCase();
        return c.equals("CLERIC")||c.equals("DRUID")||c.equals("PALADIN")||c.equals("WIZARD")||Crownfall5eThirdCaster.isThirdCaster(c);
    }

    public static int capacity(final String className, final int level)
    {
        return isPreparedCaster(className) ? Crownfall5eSpellPreparation2024.leveledCapacity(className,level) : 0;
    }

    public static boolean canPrepare(final String className, final int level, final String abilityID)
    {
        return isPreparedCaster(className)
            && Crownfall5eSpellPreparation2024.canSelectLeveledSpell(className,level,Crownfall5eSpellCatalog.find(abilityID));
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
        if(mob==null || id==null || !canPrepare(className,level,id)) return false;
        synchronized(mob)
        {
            if(isPrepared(mob,id) || alwaysSubclassSpell(mob,className,level,id)
                || Crownfall5eWizardCapstones.alwaysPrepared(mob,className,level,id)
                || ordinaryList(mob,className,level).size()>=capacity(className,level)) return false;
            if(className.equalsIgnoreCase("WIZARD") && !Crownfall5eWizardSpellbook.knows(mob,id)) return false;
            mob.addTattoo(PREFIX+id);
            return true;
        }
    }

    public static boolean unprepare(final MOB mob, final String abilityID)
    {
        final String id=canonicalID(abilityID);
        if(mob==null || id==null) return false;
        synchronized(mob)
        {
            return mob.delTattoo(PREFIX+id);
        }
    }

    public static List<Crownfall5eSpellCatalog.Spell> prepared(final MOB mob)
    {
        final List<Crownfall5eSpellCatalog.Spell> result=new ArrayList<Crownfall5eSpellCatalog.Spell>();
        if(mob!=null)
            for(final Crownfall5eSpellCatalog.Spell spell:Crownfall5eSpellCatalog.all())
                if(isPrepared(mob,spell.id)) result.add(spell);
        return Collections.unmodifiableList(result);
    }

    private static boolean alwaysSubclassSpell(final MOB mob, final String className, final int level, final String id)
    {
        return "WIZARD".equalsIgnoreCase(className) &&
            ((level>=10 && Crownfall5eAbjurer2024.alwaysPrepared(mob,id)) || Crownfall5eIllusionist2024.alwaysPrepared(mob,id));
    }

    private static List<Crownfall5eSpellCatalog.Spell> ordinaryList(final MOB mob, final String className, final int level)
    {
        final List<Crownfall5eSpellCatalog.Spell> ordinary=new ArrayList<>();
        for(final Crownfall5eSpellCatalog.Spell spell:prepared(mob))
            if(!Crownfall5eWizardCapstones.alwaysPrepared(mob,className,level,spell.id)
                && !alwaysSubclassSpell(mob,className,level,spell.id)) ordinary.add(spell);
        return ordinary;
    }

    public static String summary(final MOB mob, final String className, final int level)
    {
        if(!isPreparedCaster(className)) return "Use 5E KNOWN to view Bard, Sorcerer, Ranger, and Warlock spell selections.";
        final List<Crownfall5eSpellCatalog.Spell> list=ordinaryList(mob,className,level);
        final StringBuilder b=new StringBuilder("Prepared spells ("+list.size()+"/"+capacity(className,level)+"):\n");
        if(list.isEmpty()) b.append("  None prepared. Use 5E PREPARE <ability ID>.\n");
        else for(final Crownfall5eSpellCatalog.Spell spell:list)
            b.append("  ").append(spell.name).append(" (level ").append(spell.level).append(") - ").append(spell.id).append('\n');
        if(className.equalsIgnoreCase("WIZARD"))
        {
            final String always=Crownfall5eWizardCapstones.alwaysPreparedStatus(mob,level);
            if(!always.isEmpty()) b.append(always).append('\n');
            if(Crownfall5eIllusionist2024.level(mob)>=6) b.append("Always prepared: Summon Beast and Summon Fey.\n");
            if(level>=10 && Crownfall5eAbjurer2024.spellBreaker(mob)) b.append("Always prepared: Counterspell and Dispel Magic.\n");
            b.append("Only spells in your spellbook can be prepared.\n");
        }
        if(Crownfall5eArcaneTrickster2024.CLASS.equalsIgnoreCase(className))
            b.append("Use 5E REPLACE <old ID> <new ID> when you gain a Rogue level.");
        else if(Crownfall5eEldritchKnight2024.CLASS.equalsIgnoreCase(className))
            b.append("Use 5E REPLACE <old ID> <new ID> when you gain a Fighter level.");
        else b.append("Use 5E REST LONG SWAP <old ID> <new ID> to replace preparations during a long rest.");
        if(className.equalsIgnoreCase("WIZARD") && level>=5)
            b.append("\nMemorize Spell allows one replacement with 5E REST SHORT SWAP <old ID> <new ID>.");
        return b.toString();
    }
}
