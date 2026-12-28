package com.planet_ink.coffee_mud.Libraries;

import java.util.function.BooleanSupplier;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

/** Divine Intervention uses completed long rests rather than a calendar timer. */
public final class Crownfall5eDivineIntervention
{
    private static final String COOLDOWN="CROWNFALL2024_INTERVENTION_RESTS:";
    private Crownfall5eDivineIntervention() {}

    static boolean eligible(final int level, final Crownfall5eSpellCatalog.Spell spell, final boolean wish)
    {
        if(spell==null || spell.castingTime.equals("Reaction")) return false;
        if(spell.id.equals(Crownfall5eRanger2024.MARK) || spell.id.equals(Crownfall5ePaladin2024.SMITE_SPELL)
        || spell.id.equals(Crownfall5ePaladin2024.STEED_SPELL)) return false;
        return wish ? level>=20 && spell.level<=8 : level>=10 && spell.level<=5 && spell.availableTo("CLERIC");
    }

    private static int remaining(final MOB mob)
    {
        final Tattoo tattoo=Crownfall5eCharacterData.findByName(mob,COOLDOWN);
        if(tattoo==null) return 0;
        try { return Math.max(0,Math.min(8,Integer.parseInt(tattoo.getTattooName().substring(COOLDOWN.length())))); }
        catch(final NumberFormatException invalid) { return 1; }
    }

    private static void write(final MOB mob, final int count)
    {
        final Tattoo tag=Crownfall5eCharacterData.findByName(mob,COOLDOWN);
        if(tag!=null) mob.delTattoo(tag.getTattooName());
        if(count>0) mob.addTattoo(COOLDOWN+count);
    }

    public static void onLongRest(final MOB mob)
    {
        synchronized(mob)
        {
            final int rests=remaining(mob);
            if(rests>0) write(mob,rests-1);
        }
    }

    public static String status(final MOB mob)
    {
        if(Crownfall5eCleric2024.level(mob)<10) return "Divine Intervention requires Cleric level 10.";
        final int rests=remaining(mob);
        return rests==0?"Divine Intervention is ready.":"Divine Intervention requires "+rests+" more completed long rest(s).";
    }

    public static String cast(final MOB mob, final Crownfall5eSpellCatalog.Spell spell, final boolean wish,
                              final BooleanSupplier invoke)
    {
        if(!eligible(Crownfall5eCleric2024.level(mob),spell,wish))
            return wish?"Choose a mapped non-reaction spell of level 8 or lower at Cleric level 20."
                :"Choose a mapped non-reaction Cleric spell of level 5 or lower at Cleric level 10.";
        if(Crownfall5eCleric2024.heavyArmorBlocksSpells(mob)) return "Your Heavy armor requires Protector training to cast.";
        if(!Crownfall5eClassSpell.canCast(mob)) return null;
        synchronized(mob)
        {
            if(remaining(mob)>0) return status(mob);
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.MAGIC,true))
            {
                if(use==null) return null;
                if(!Crownfall5eInitiative.invokeSpell(mob,invoke)) return "The spell did not take effect. Divine Intervention is still available.";
                write(mob,wish?CMLib.dice().roll(2,4,0):1);
                use.spend();
                Crownfall5eRest.cast(mob,null);
                return "Divine Intervention casts "+spell.name+" without expending a spell slot.";
            }
        }
    }
}
