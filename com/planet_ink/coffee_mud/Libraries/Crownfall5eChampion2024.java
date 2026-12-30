package com.planet_ink.coffee_mud.Libraries;

import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

public final class Crownfall5eChampion2024
{
    private static final String INSPIRED="CROWNFALL2024_HEROIC_INSPIRATION";
    private static final Map<MOB,State> STATES=Collections.synchronizedMap(new WeakHashMap<>());

    public enum Roll { ATTACK, CHECK, SAVE, DAMAGE, FEATURE, ANY, OFF }

    private static final class State
    {
        long lastTurn;
        Roll reroll=Roll.OFF;
        volatile int shift;
    }

    private Crownfall5eChampion2024() {}

    static int level(final MOB mob)
    {
        if(mob==null || (mob.isMonster() && mob.playerStats()==null) || !"CHAMPION".equals(Crownfall5eSubclasses.selected(mob)))
            return 0;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        return record.characterClass==Crownfall5eCombat.CoreClass.FIGHTER && record.level>=3?record.level:0;
    }

    private static State state(final MOB mob)
    {
        return STATES.computeIfAbsent(mob,key->new State());
    }

    public static boolean athlete(final MOB mob) { return level(mob)>=3; }

    static boolean defyDeath(final MOB mob) { return level(mob)>=18; }

    static int revivalThreshold(final boolean defyDeath) { return defyDeath?18:20; }

    static int rally(final int hp, final int maximum, final int constitution)
    {
        return hp>0 && hp<=maximum/2?Math.max(0,5+Crownfall5eCombat.abilityModifier(constitution)):0;
    }

    static void startTurn(final MOB mob, final long owned)
    {
        if(mob==null || owned<0 || mob.amDead() || mob.amDestroyed() || mob.location()==null) return;
        final int level=level(mob);
        if(level<10 || (owned==0 && level<18 && !mob.isInCombat())) return;
        if(owned>0 && Crownfall5eInitiative.ownedTurn(mob)!=owned) return;
        final long turn=owned>0?owned:-1-Crownfall5eActiveFeatures.round();
        final boolean granted;
        synchronized(mob)
        {
            final State state=state(mob);
            if(state.lastTurn==turn) return;
            state.lastTurn=turn;
            granted=(owned>0 || mob.isInCombat()) && mob.findTattoo(INSPIRED)==null;
            if(granted) mob.addTattoo(INSPIRED);
        }
        if(granted) mob.tell("Heroic Warrior grants Heroic Inspiration.");
        if(level>=18)
        {
            final int healed;
            synchronized(mob.curState())
            {
                final int amount=rally(mob.curState().getHitPoints(),mob.maxState().getHitPoints(),
                    mob.charStats().getStat(CharStats.STAT_CONSTITUTION));
                healed=amount==0?0:Crownfall5eConditions.healAmount(mob,amount);
            }
            if(healed>0) mob.tell("Heroic Rally restores "+healed+" HP.");
        }
    }

    public static String inspiration(final MOB mob, final String mode)
    {
        if(level(mob)<10) return "Heroic Warrior requires Champion level 10.";
        final Roll requested;
        try { requested=Roll.valueOf(mode.toUpperCase(Locale.ROOT)); }
        catch(final IllegalArgumentException ex) { return "Choose ATTACK, CHECK, SAVE, DAMAGE, FEATURE, ANY, or OFF."; }
        synchronized(mob) { state(mob).reroll=requested; }
        return requested==Roll.OFF?"Heroic Inspiration reroll cleared."
            :"Heroic Inspiration is readied for the next "+requested.name().toLowerCase(Locale.ROOT)+" roll.";
    }

    public static boolean rerolls(final MOB mob, final Roll roll)
    {
        final State state=STATES.get(mob);
        if(state==null) return false;
        synchronized(mob)
        {
            if((state.reroll!=roll && state.reroll!=Roll.ANY) || level(mob)<10 || !mob.delTattoo(INSPIRED)) return false;
            state.reroll=Roll.OFF;
        }
        mob.tell("Heroic Inspiration rerolls one die. The replacement stands.");
        return true;
    }

    static int rollD20(final MOB mob, final Roll roll, final boolean advantage, final boolean disadvantage)
    {
        int first=CMLib.dice().roll(1,20,0);
        int second=advantage==disadvantage?0:CMLib.dice().roll(1,20,0);
        if(rerolls(mob,roll))
        {
            if(second==0 || first<=second) first=CMLib.dice().roll(1,20,0);
            else second=CMLib.dice().roll(1,20,0);
        }
        return second==0?first:advantage?Math.max(first,second):Math.min(first,second);
    }

    static int rollDie(final MOB mob, final Roll kind, final int sides)
    {
        final int rolled=CMLib.dice().roll(1,sides,0);
        return rerolls(mob,kind)?CMLib.dice().roll(1,sides,0):rolled;
    }

    public static String shift(final MOB mob, final boolean retreat, final int steps)
    {
        if(!athlete(mob)) return "Remarkable Athlete requires Champion level 3.";
        if(steps<0) return "Choose a nonnegative number of range steps.";
        synchronized(mob) { state(mob).shift=retreat?-steps:steps; }
        return steps==0?"Remarkable Athlete movement cleared."
            :"Remarkable Athlete will "+(retreat?"retreat":"advance")+" up to "+steps+" range steps immediately after your next critical hit.";
    }

    static void critical(final MOB mob)
    {
        final State state=STATES.get(mob);
        if(state==null || !athlete(mob)) return;
        final int steps;
        synchronized(mob)
        {
            steps=state.shift;
            state.shift=0;
        }
        if(steps==0) return;
        final int moved=Crownfall5eMovement.athleteShift(mob,steps<0,Math.abs(steps));
        if(moved>0) mob.tell("Remarkable Athlete moves you "+moved+" feet without provoking opportunity attacks.");
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Champion features require Fighter level 3 and the Champion subclass.";
        final State state=STATES.get(mob);
        return "Remarkable Athlete: "+(state!=null && state.shift!=0?"movement readied":"movement ready to declare")+"."
            +(level<10?"":" Heroic Inspiration: "+(mob.findTattoo(INSPIRED)==null?"unavailable":"available")+".")
            +(level<18?"":" Survivor: Defy Death and Heroic Rally.");
    }
}
