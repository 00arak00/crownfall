package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

/** Stage 38: ready-on-hit Paladin Divine Smite using existing spell-slot ledger. */
public final class Crownfall5eDivineSmite
{
    private static final String READY="CROWNfall5E_DIVINE_SMITE_SLOT:";
    private Crownfall5eDivineSmite() {}

    public static boolean eligible(final MOB mob)
    {
        if(mob==null) return false;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        return r.characterClass==Crownfall5eCombat.CoreClass.PALADIN && r.level>=2;
    }

    public static int diceCount(final int slotLevel)
    { return Math.min(5,Math.max(0,slotLevel)+1); }

    /** 2014 5e adds one radiant d8 against undead or fiends. */
    public static int diceCount(final int slotLevel, final boolean undeadOrFiend)
    { return diceCount(slotLevel)+(undeadOrFiend?1:0); }

    private static boolean isFiend(final MOB target)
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
        if(!eligible(mob)) return "Divine Smite requires a Paladin of level 2 or higher.";
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        final java.util.List<Crownfall5eSpellSlots.Slot> slots=Crownfall5eSpellSlots.load(mob,"PALADIN",r.level);
        if(slotLevel<1 || slotLevel>slots.size() || slots.get(slotLevel-1).current<1)
            return "You do not have a spell slot of that level available.";
        cancel(mob);
        mob.addTattoo(READY+slotLevel);
        return "Divine Smite readied at spell slot level "+slotLevel+". The slot is spent only when your next melee weapon hit lands.";
    }

    public static String cancel(final MOB mob)
    {
        if(mob==null) return "No character.";
        Tattoo t=mob.findTattooStartsWith(READY);
        while(t!=null) { mob.delTattoo(t.getTattooName()); t=mob.findTattooStartsWith(READY); }
        return "Divine Smite readiness cancelled.";
    }

    /** Returns bonus radiant damage, consuming the reserved slot only on a hit. */
    public static int consumeOnHit(final MOB mob, final MOB target, final boolean meleeWeapon, final boolean critical)
    {
        if(!meleeWeapon || !eligible(mob)) return 0;
        final Tattoo t=mob.findTattooStartsWith(READY);
        if(t==null) return 0;
        int slotLevel;
        try { slotLevel=Integer.parseInt(t.getTattooName().substring(READY.length())); }
        catch(final Exception e) { cancel(mob); return 0; }
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if(!Crownfall5eSpellSlots.spend(mob,"PALADIN",r.level,slotLevel)) { cancel(mob); return 0; }
        cancel(mob);
        final boolean bonusTarget=(target!=null)
            &&(CMLib.flags().isUndead(target)||isFiend(target));
        final int baseDice=diceCount(slotLevel,bonusTarget);
        final int dice=baseDice*(critical?2:1);
        final int damage=CMLib.dice().roll(dice,8,0);
        mob.tell("Divine Smite deals "+damage+" radiant damage ("+dice+"d8)"+
            (bonusTarget?" against an undead or fiend.":"."));
        return damage;
    }
}
