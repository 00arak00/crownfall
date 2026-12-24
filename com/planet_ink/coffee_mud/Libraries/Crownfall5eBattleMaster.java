package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;

/**
 * Battle Master maneuver adapter. Stage 36 implements Precision Attack as a
 * readyable superiority-die bonus on the next attack roll that would miss.
 * The resource and ready state are stored as MOB tattoos.
 */
public final class Crownfall5eBattleMaster
{
    private static final String DICE_PREFIX="CROWNfall5E_SUPERIORITY:";
    private static final String READY="CROWNfall5E_MANEUVER_READY:PRECISION";
    private Crownfall5eBattleMaster() {}

    public static int superiorityDieSize(final int fighterLevel)
    {
        if(fighterLevel<3) return 0;
        if(fighterLevel>=18) return 12;
        if(fighterLevel>=10) return 10;
        return 8;
    }

    public static int superiorityDiceMaximum(final int fighterLevel)
    {
        if(fighterLevel<3) return 0;
        if(fighterLevel>=15) return 6;
        if(fighterLevel>=7) return 5;
        return 4;
    }

    public static boolean shouldSpendPrecision(final int attackTotal, final int targetAC)
    {
        return attackTotal<targetAC;
    }

    public static int precisionTotal(final int attackTotal, final int superiorityRoll)
    {
        if(superiorityRoll<1) return attackTotal;
        return attackTotal+superiorityRoll;
    }

    private static int savedDice(final MOB mob)
    {
        final Tattoo t=mob.findTattooStartsWith(DICE_PREFIX);
        if(t==null) return -1;
        try { return Integer.parseInt(t.getTattooName().substring(DICE_PREFIX.length())); }
        catch(final Exception e) { return -1; }
    }

    private static void saveDice(final MOB mob, final int value)
    {
        Tattoo t=mob.findTattooStartsWith(DICE_PREFIX);
        while(t!=null) { mob.delTattoo(t.getTattooName()); t=mob.findTattooStartsWith(DICE_PREFIX); }
        mob.addTattoo(DICE_PREFIX+Math.max(0,value));
    }

    private static boolean eligible(final MOB mob)
    {
        if(mob==null) return false;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        return r.characterClass==Crownfall5eCombat.CoreClass.FIGHTER
            && r.level>=3
            && Crownfall5eSubclasses.selected(mob).equalsIgnoreCase("BATTLE_MASTER");
    }

    public static String status(final MOB mob)
    {
        if(!eligible(mob)) return "Precision Attack is available to Battle Master Fighters from level 3.";
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        final int max=superiorityDiceMaximum(r.level);
        int current=savedDice(mob);
        if(current<0) { current=max; saveDice(mob,current); }
        current=Math.min(max,Math.max(0,current));
        return "Superiority Dice: "+current+"/"+max+" d"+superiorityDieSize(r.level)+" (recover on a short or long rest).";
    }

    public static String readyPrecision(final MOB mob)
    {
        if(!eligible(mob)) return "Precision Attack is available to Battle Master Fighters from level 3.";
        final int max=superiorityDiceMaximum(Crownfall5eCharacterData.load(mob).level);
        int current=savedDice(mob);
        if(current<0) { current=max; saveDice(mob,current); }
        if(current<=0) return "You have no Superiority Dice remaining.";
        if(mob.findTattoo(READY)!=null) return "Precision Attack is already readied for your next attack that would miss.";
        mob.addTattoo(READY);
        return "Precision Attack readied. Your next attack that would miss can add a superiority die. "+status(mob);
    }

    public static String cancelPrecision(final MOB mob)
    {
        if(mob==null) return "No character.";
        if(mob.findTattoo(READY)!=null) mob.delTattoo(READY);
        return "Precision Attack readiness cancelled.";
    }

    /** Returns the added die result, or zero when not ready / already hitting. */
    public static int consumePrecisionBonus(final MOB mob, final int attackTotal, final int targetAC)
    {
        if(!eligible(mob) || (mob.findTattoo(READY)==null) || !shouldSpendPrecision(attackTotal,targetAC))
            return 0;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        final int max=superiorityDiceMaximum(r.level);
        int current=savedDice(mob);
        if(current<0) current=max;
        if(current<=0) { mob.delTattoo(READY); return 0; }
        final int roll=com.planet_ink.coffee_mud.core.CMLib.dice().roll(1,superiorityDieSize(r.level),0);
        saveDice(mob,current-1);
        mob.delTattoo(READY);
        mob.tell("Precision Attack adds "+roll+" to your attack roll.");
        return roll;
    }

    public static void restoreOnRest(final MOB mob)
    {
        if(!eligible(mob)) return;
        final int max=superiorityDiceMaximum(Crownfall5eCharacterData.load(mob).level);
        saveDice(mob,max);
        if(mob.findTattoo(READY)!=null) mob.delTattoo(READY);
    }
}
