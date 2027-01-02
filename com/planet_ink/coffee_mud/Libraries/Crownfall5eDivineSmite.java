package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellSlots.CastResult;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

/** Paladin Divine Smite with a free long-rest use or a selected spell slot. */
public final class Crownfall5eDivineSmite
{
    private static final String READY="CROWNfall5E_DIVINE_SMITE_SLOT:";
    private Crownfall5eDivineSmite() {}

    public static boolean eligible(final MOB mob)
    {
        if(mob==null) return false;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        return (r.characterClass==Crownfall5eCombat.CoreClass.PALADIN && r.level>=2)
            || Crownfall5eSpellThief.prepared(mob,Crownfall5eSpellCatalog.find(Crownfall5ePaladin2024.SMITE_SPELL));
    }

    public static int diceCount(final int slotLevel)
    { return Math.max(1,Math.min(9,slotLevel))+1; }

    /** The spell adds one radiant d8 against undead or fiends. */
    public static int diceCount(final int slotLevel, final boolean undeadOrFiend)
    { return diceCount(slotLevel)+(undeadOrFiend?1:0); }

    static boolean isFiend(final MOB target)
    {
        if(target==null || target.charStats()==null || target.charStats().getMyRace()==null)
            return false;
        final String category=target.charStats().getMyRace().racialCategory();
        return "Demon".equalsIgnoreCase(category)
            || "Devil".equalsIgnoreCase(category)
            || "Fiend".equalsIgnoreCase(category)
            || "Demodand".equalsIgnoreCase(category)
            || "Yugoloth".equalsIgnoreCase(category);
    }

    public static int damageFromRoll(final int slotLevel, final int roll, final boolean critical)
    { return Math.max(0,roll) * (critical?2:1); }

    public static String ready(final MOB mob, final int slotLevel)
    {
        if(!eligible(mob)) return "Divine Smite requires a Paladin of level 2 or an Arcane Trickster who stole the spell.";
        if(!Crownfall5eSpellThief.allowCasting(mob,Crownfall5ePaladin2024.SMITE_SPELL)) return null;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        final String cls=Crownfall5eThirdCaster.spellClass(mob,r);
        final java.util.List<Crownfall5eSpellSlots.Slot> slots=Crownfall5eSpellSlots.load(mob,cls,r.level);
        if(slotLevel==0)
        {
            if(Crownfall5eArcaneTrickster2024.CLASS.equals(cls)) return "Choose a spell slot for the stolen Divine Smite.";
            if(Crownfall5eResourceLedger2024.current(mob,Crownfall5ePaladin2024.CLASS,Crownfall5ePaladin2024.SMITE,r.level)<1)
                return "Your free Divine Smite returns after a long rest.";
        }
        else if(slotLevel<1 || slotLevel>slots.size() || slots.get(slotLevel-1).current<1)
            return "You do not have a spell slot of that level available.";
        synchronized(mob)
        {
            cancel(mob);
            mob.addTattoo(READY+slotLevel);
        }
        return slotLevel==0?"Free Divine Smite readied for your next melee or unarmed hit."
            :"Divine Smite readied at spell slot level "+slotLevel+". The slot is spent on a qualifying hit.";
    }

    public static String cancel(final MOB mob)
    {
        if(mob==null) return "No character.";
        synchronized(mob)
        {
            Tattoo t=Crownfall5eCharacterData.findByName(mob,READY);
            while(t!=null)
            {
                if(!mob.delTattoo(t.getTattooName())) return "Unable to clear Divine Smite readiness.";
                t=Crownfall5eCharacterData.findByName(mob,READY);
            }
        }
        return "Divine Smite readiness cancelled.";
    }

    /** Returns bonus radiant damage, consuming the reserved slot only on a hit. */
    public static int consumeOnHit(final MOB mob, final MOB target, final boolean meleeWeapon, final boolean critical)
    {
        if(!meleeWeapon || !eligible(mob) || Crownfall5eConcentration.isCastingRitual(mob)) return 0;
        final int slotLevel;
        final CastResult result;
        synchronized(mob)
        {
            final Tattoo t=Crownfall5eCharacterData.findByName(mob,READY);
            if(t==null) return 0;
            try { slotLevel=Integer.parseInt(t.getTattooName().substring(READY.length())); }
            catch(final NumberFormatException e) { cancel(mob); return 0; }
            if(!Crownfall5eSpellThief.allowCasting(mob,Crownfall5ePaladin2024.SMITE_SPELL))
            {
                cancel(mob);
                return 0;
            }
            final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return 0;
                result=Crownfall5eClassSpell.resolve(mob,Crownfall5eThirdCaster.spellClass(mob,r),r.level,slotLevel,Crownfall5ePaladin2024.SMITE,()->true);
                if(Crownfall5eClassSpell.occurred(result))
                {
                    Crownfall5eClassSpell.spendBonus(mob,use);
                    Crownfall5eRest.cast(mob,null);
                }
            }
            if(result!=CastResult.TURN_LIMIT && result!=CastResult.NOT_YOUR_TURN) cancel(mob);
        }
        if(result==CastResult.TURN_LIMIT)
            mob.tell("Divine Smite remains readied. Only one spell can expend a slot per turn.");
        if(result!=CastResult.CAST || Crownfall5eSpellThief.negates(mob,target,
            Crownfall5eSpellCatalog.find(Crownfall5ePaladin2024.SMITE_SPELL),slotLevel)) return 0;
        final boolean bonusTarget=(target!=null)
            &&(CMLib.flags().isUndead(target)||isFiend(target));
        final int baseDice=diceCount(Math.max(1,slotLevel),bonusTarget);
        final int dice=baseDice*(critical?2:1);
        final int damage=CMLib.dice().roll(dice,8,0);
        if(slotLevel==0) mob.tell("Divine Smite was cast without expending a spell slot.");
        mob.tell("Divine Smite deals "+damage+" radiant damage ("+dice+"d8)"+
            (bonusTarget?" against an undead or fiend.":"."));
        return damage;
    }
}
