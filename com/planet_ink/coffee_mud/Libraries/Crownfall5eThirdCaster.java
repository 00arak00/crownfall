package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.List;

import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCharacterData.Record;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Shared spell choices for the two Intelligence-based one-third casters. */
public enum Crownfall5eThirdCaster
{
    KNIGHT(Crownfall5eEldritchKnight2024.CLASS,"Eldritch Knight","Fighter","CROWNFALL2024_KNIGHT_"),
    TRICKSTER(Crownfall5eArcaneTrickster2024.CLASS,"Arcane Trickster","Rogue","CROWNFALL2024_TRICKSTER_");

    private final String cls, name, core, prefix;

    Crownfall5eThirdCaster(final String cls, final String name, final String core, final String prefix)
    {
        this.cls=cls;
        this.name=name;
        this.core=core;
        this.prefix=prefix;
    }

    public static boolean isThirdCaster(final String cls)
    {
        return KNIGHT.cls.equalsIgnoreCase(cls) || TRICKSTER.cls.equalsIgnoreCase(cls);
    }

    public static String spellClass(final MOB mob, final Record record)
    {
        if(record.characterClass==null) return "";
        if(KNIGHT.level(mob)>0) return KNIGHT.cls;
        if(TRICKSTER.level(mob)>0) return TRICKSTER.cls;
        return record.characterClass.name();
    }

    private int level(final MOB mob)
    {
        return this==KNIGHT?Crownfall5eEldritchKnight2024.level(mob):Crownfall5eArcaneTrickster2024.level(mob);
    }

    static boolean eligible(final String cls, final int level, final Spell spell)
    {
        if(level<3 || !Crownfall5eEldritchKnight2024.wizardSpell(spell)) return false;
        final int[] slots=Crownfall5eSpellSlots.maximumSlots(cls,level);
        return spell.level==0 || (spell.level<=slots.length && slots[spell.level-1]>0);
    }

    private boolean granted(final Spell spell)
    {
        return this==TRICKSTER && spell.id.equals(Crownfall5eArcaneTrickster2024.HAND);
    }

    private boolean selectedCantrip(final MOB mob, final Spell spell)
    {
        return spell.level==0 && mob.findTattoo(prefix+"CANTRIP:"+spell.id)!=null;
    }

    boolean knows(final MOB mob, final Spell spell)
    {
        return eligible(cls,level(mob),spell) && (spell.level==0?granted(spell) || selectedCantrip(mob,spell)
            :Crownfall5ePreparedSpells.isPrepared(mob,spell.id));
    }

    String learn(final MOB mob, final String id)
    {
        final Spell spell=Crownfall5eSpellCatalog.find(id);
        final int level=level(mob);
        if(!eligible(cls,level,spell)) return "Choose a mapped Wizard spell at an available spell level.";
        if(granted(spell)) return "Arcane Trickster always knows Mage Hand.";
        synchronized(mob)
        {
            if(spell.level>0)
                return Crownfall5ePreparedSpells.prepare(mob,cls,level,spell.id)?spell.name+" is now prepared."
                    :"Your prepared spell choices are full or the spell is already prepared.";
            if(selectedCantrip(mob,spell) || cantrips(mob).size()>=Crownfall5eEldritchKnight2024.cantripLimit(level))
                return "Your cantrip choices are full or you already know that cantrip.";
            mob.addTattoo(prefix+"CANTRIP:"+spell.id);
            return spell.name+" is now an "+name+" cantrip.";
        }
    }

    String replace(final MOB mob, final String from, final String to)
    {
        final int level=level(mob);
        final Spell old=Crownfall5eSpellCatalog.find(from), spell=Crownfall5eSpellCatalog.find(to);
        if(!knows(mob,old) || granted(old) || !eligible(cls,level,spell) || (old.level==0)!=(spell.level==0))
            return "Choose a selected spell and a replacement of the same kind (cantrip or leveled spell).";
        synchronized(mob)
        {
            final String swap=prefix+(spell.level==0?"CANTRIP_SWAP:":"SPELL_SWAP:");
            final Tattoo used=Crownfall5eCharacterData.findByName(mob,swap);
            if(!knows(mob,old) || knows(mob,spell)) return "Choose a spell you have not selected.";
            if(level<4 || (used!=null && used.getTattooName().equalsIgnoreCase(swap+level)))
                return "You can replace one cantrip and one prepared spell per "+core+" level gained after level 3.";
            final String key=spell.level==0?prefix+"CANTRIP:":Crownfall5ePreparedSpells.PREFIX;
            if(!mob.delTattoo(key+old.id)) return "The original spell could not be replaced.";
            mob.addTattoo(key+spell.id);
            if(used!=null) mob.delTattoo(used.getTattooName());
            mob.addTattoo(swap+level);
            return old.name+" replaced with "+spell.name+".";
        }
    }

    private List<String> cantrips(final MOB mob)
    {
        final List<String> names=new ArrayList<>();
        for(final Spell spell:Crownfall5eSpellCatalog.all())
            if(selectedCantrip(mob,spell)) names.add(spell.name+" ("+spell.id+")");
        return names;
    }

    String status(final MOB mob)
    {
        final int level=level(mob);
        final List<String> cantrips=cantrips(mob);
        return (this==TRICKSTER?"Mage Hand is always known.\n":"")
            +name+" cantrips ("+cantrips.size()+"/"+Crownfall5eEldritchKnight2024.cantripLimit(level)+"): "+cantrips+".\n"
            +Crownfall5ePreparedSpells.summary(mob,cls,level);
    }
}
