package com.planet_ink.coffee_mud.Libraries;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

public final class Crownfall5eSorcerer2024
{
    static final String CLASS="SORCERER", POINTS="Sorcery Points", INNATE="Innate Sorcery";
    private static final Map<MOB,State> STATES=Collections.synchronizedMap(new WeakHashMap<>());

    static final class State
    {
        volatile long until;
        long lastLeveled=Long.MIN_VALUE, quickened=Long.MIN_VALUE, freeOption=Long.MIN_VALUE;
        boolean casting;
    }

    private Crownfall5eSorcerer2024() {}

    static State state(final MOB mob) { return STATES.computeIfAbsent(mob,key->new State()); }

    public static int level(final MOB mob)
    {
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        return record.characterClass==Crownfall5eCombat.CoreClass.SORCERER?record.level:0;
    }

    static long turn(final MOB mob)
    {
        final long turn=Crownfall5eInitiative.ownedTurn(mob);
        return turn==0?Long.MIN_VALUE+1+Crownfall5eActiveFeatures.round():turn;
    }

    public static boolean active(final MOB mob)
    {
        final State state=STATES.get(mob);
        return state!=null && state.until>System.nanoTime() && level(mob)>0;
    }

    public static int saveBonus(final MOB mob) { return active(mob)?1:0; }

    static int points(final MOB mob, final int level)
    {
        for(final Crownfall5eFeatureData.Entry entry:Crownfall5eFeatureData.load(mob,CLASS,level,0))
            if(POINTS.equals(entry.name)) return entry.current;
        return 0;
    }

    static boolean spend(final MOB mob, final int level, final int amount)
    {
        return amount==0 || Crownfall5eFeatureData.spend(mob,CLASS,level,0,POINTS,amount);
    }

    static int restore(final MOB mob, final int level, final int amount)
    {
        return Crownfall5eFeatureData.restore(mob,CLASS,level,0,POINTS,amount);
    }

    static int charisma(final MOB mob)
    {
        return Math.max(1,Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_CHARISMA)));
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "These features require a Sorcerer.";
        return POINTS+" "+points(mob,level)+"/"+(level<2?0:level)+". "+INNATE+" "+
            Crownfall5eResourceLedger2024.current(mob,CLASS,INNATE,level)+"/2 ("+(active(mob)?"active":"inactive")+").";
    }

    public static String innate(final MOB mob)
    {
        final int level=level(mob);
        if(level<1) return "Innate Sorcery requires a Sorcerer.";
        if(Crownfall5eConditions.incapacitated(mob)) return "You are incapacitated.";
        synchronized(mob)
        {
            final State state=state(mob);
            if(state.casting) return "Wait for the current spell to resolve.";
            if(active(mob)) return "Innate Sorcery is already active.";
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
                final boolean usePoints=Crownfall5eResourceLedger2024.current(mob,CLASS,INNATE,level)==0;
                if(usePoints)
                {
                    if(level<7 || !spend(mob,level,2)) return "No Innate Sorcery uses remain.";
                }
                else if(!Crownfall5eResourceLedger2024.spend(mob,CLASS,INNATE,level,1)) return "No Innate Sorcery uses remain.";
                state.until=System.nanoTime()+60_000_000_000L;
                Crownfall5eClassSpell.spendBonus(mob,use);
                return "Innate Sorcery is active for one minute"+(usePoints?" (2 Sorcery Points spent)": "")+".";
            }
        }
    }

    static int slotCost(final int level, final int slot)
    {
        final int[] minimum={2,3,5,7,9};
        final int[] cost={2,3,5,6,7};
        return slot>=1 && slot<=5 && level>=minimum[slot-1]?cost[slot-1]:0;
    }

    public static String font(final MOB mob, final int slot, final boolean create)
    {
        final int level=level(mob);
        if(level<2) return "Font of Magic requires Sorcerer level 2.";
        if(!Crownfall5eInitiative.allowAction(mob) || Crownfall5eConditions.incapacitated(mob)) return null;
        synchronized(mob)
        {
            if(state(mob).casting) return "Wait for the current spell to resolve.";
            if(!create)
            {
                if(slot<1 || slot>9) return "Choose an available spell slot.";
                if(points(mob,level)>=level) return "Your Sorcery Points are already full.";
                if(!Crownfall5eSpellSlots.spend(mob,CLASS,level,slot)) return "Choose an available spell slot.";
                return "Font of Magic restores "+restore(mob,level,slot)+" Sorcery Point(s).";
            }
            final int cost=slotCost(level,slot);
            if(cost==0) return "You cannot create that spell-slot level.";
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
                if(points(mob,level)<cost) return "You need "+cost+" Sorcery Points.";
                if(!Crownfall5eSpellSlots.createFontSlot(mob,level,slot)) return "The spell slot could not be created.";
                spend(mob,level,cost);
                Crownfall5eClassSpell.spendBonus(mob,use);
                return "Font of Magic creates one level-"+slot+" spell slot for "+cost+" Sorcery Points.";
            }
        }
    }

    static void onLongRest(final MOB mob, final int level)
    {
        Crownfall5eResourceLedger2024.rest(mob,CLASS,INNATE,level,Crownfall5eResources2024.Rest.LONG);
        STATES.remove(mob);
        Crownfall5eSorcerousRestoration.onLongRest(mob);
        Crownfall5eDraconic2024.rest(mob);
        Crownfall5eAberrant2024.rest(mob);
        Crownfall5eClockwork2024.rest(mob);
        Crownfall5eWildMagic2024.rest(mob);
    }

    public static void endInnate(final MOB mob)
    {
        final State state=STATES.get(mob);
        if(state!=null) state.until=0;
    }
}
