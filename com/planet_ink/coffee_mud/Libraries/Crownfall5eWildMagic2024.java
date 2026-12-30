package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.IntUnaryOperator;

import com.planet_ink.coffee_mud.Libraries.Crownfall5eDiviner2024.Test;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

public final class Crownfall5eWildMagic2024
{
    private static final String TIDES="CROWNFALL2024_TIDES_SPENT";
    private static final String TAMED="CROWNFALL2024_TAMED_SURGE_SPENT";
    private static final String DISABLED="CROWNFALL2024_WILD_SURGE_OFF";
    private static final Map<MOB,State> STATES=Collections.synchronizedMap(new WeakHashMap<>());

    private static final class State
    {
        volatile Test tides;
        volatile Bend bend;
        volatile int tame;
        long castTurn=Long.MIN_VALUE, nativeReaction=Long.MIN_VALUE;
        volatile Choice choice;
    }

    private static final class Bend
    {
        final WeakReference<MOB> target;
        final Test kind;
        final int sign;

        Bend(final MOB target, final Test kind, final int sign)
        {
            this.target=new WeakReference<>(target);
            this.kind=kind;
            this.sign=sign;
        }
    }

    private static final class Choice
    {
        final int first, second;
        final long until;

        Choice(final int first, final int second, final long now)
        {
            this.first=first;
            this.second=second;
            until=now+12_000_000_000L;
        }
    }

    public static final class Roll
    {
        public final int natural, modifier;
        public Roll(final int natural, final int modifier) { this.natural=natural; this.modifier=modifier; }
        public int total() { return natural+modifier; }
    }

    private Crownfall5eWildMagic2024() {}

    public static int level(final MOB mob)
    {
        if(mob==null || (mob.isMonster() && mob.playerStats()==null)) return 0;
        final int level=Crownfall5eSorcerer2024.level(mob);
        return level>=3 && "WILD_MAGIC".equals(Crownfall5eSubclasses.selected(mob))?level:0;
    }

    private static State state(final MOB mob) { return STATES.computeIfAbsent(mob,key->new State()); }

    private static Test test(final String choice)
    {
        try { return Test.valueOf(choice.toUpperCase(Locale.ROOT)); }
        catch(final IllegalArgumentException invalid) { return null; }
    }

    private static boolean matches(final Test ready, final Test actual)
    {
        return ready!=null && (ready==Test.ANY || ready==actual);
    }

    public static String tides(final MOB mob, final String choice)
    {
        if(level(mob)==0) return "Tides of Chaos requires Wild Magic Sorcerer level 3.";
        synchronized(mob)
        {
            if(choice.equalsIgnoreCase("OFF"))
            {
                state(mob).tides=null;
                return "Tides of Chaos declaration cleared.";
            }
            if(mob.findTattoo(TIDES)!=null) return "Tides of Chaos is spent until a slotted Sorcerer spell or a long rest.";
            final Test ready=test(choice);
            if(ready==null) return "Choose ATTACK, CHECK, SAVE, ANY, or OFF.";
            state(mob).tides=ready;
            return "Tides of Chaos is ready for your next "+ready.name().toLowerCase(Locale.ROOT)+" test.";
        }
    }

    public static boolean takeTides(final MOB mob, final Test kind)
    {
        final State state=STATES.get(mob);
        if(state==null || state.tides==null || level(mob)==0) return false;
        synchronized(mob)
        {
            if(!matches(state.tides,kind) || mob.findTattoo(TIDES)!=null) return false;
            state.tides=null;
            mob.addTattoo(TIDES);
        }
        mob.tell("Tides of Chaos grants advantage.");
        return true;
    }

    public static String bend(final MOB mob, final String mode, final String kind, final MOB target)
    {
        if(level(mob)<6) return "Bend Luck requires Wild Magic Sorcerer level 6.";
        synchronized(mob)
        {
            if(mode.equalsIgnoreCase("OFF"))
            {
                state(mob).bend=null;
                return "Bend Luck declaration cleared.";
            }
            final int sign=mode.equalsIgnoreCase("PLUS")?1:mode.equalsIgnoreCase("MINUS")?-1:0;
            final Test test=test(kind);
            if(sign==0 || test==null) return "Choose PLUS or MINUS followed by ATTACK, CHECK, SAVE, or ANY.";
            if(target==null || target==mob || target.location()!=mob.location() || !CMLib.flags().canBeSeenBy(target,mob))
                return "Choose another visible creature in your room for Bend Luck.";
            state(mob).bend=new Bend(target,test,sign);
            return "Bend Luck is ready for "+target.name()+".";
        }
    }

    public static int bendBonus(final MOB roller, final Test kind)
    {
        if(roller==null || STATES.isEmpty()) return 0;
        final Room room=roller.location();
        if(room==null) return 0;
        final List<MOB> candidates=new ArrayList<>();
        synchronized(STATES) { candidates.addAll(STATES.keySet()); }
        for(final MOB owner:candidates)
        {
            if(owner==null || owner==roller) continue;
            final State state=STATES.get(owner);
            final Bend bend=state==null?null:state.bend;
            if(bend==null || bend.target.get()!=roller || !matches(bend.kind,kind)
                || owner.location()!=room || level(owner)<6 || Crownfall5eConditions.incapacitated(owner)
                || !CMLib.flags().canBeSeenBy(roller,owner)) continue;
            try(final Use use=Crownfall5eInitiative.reserve(owner,Cost.REACTION,false))
            {
                if(use==null) continue;
                final int amount;
                synchronized(owner)
                {
                    final long window=Crownfall5eActiveFeatures.round();
                    if(state.bend!=bend || (!use.managed() && state.nativeReaction==window)
                        || !Crownfall5eSorcerer2024.spend(owner,level(owner),1)) continue;
                    state.bend=null;
                    if(!use.managed()) state.nativeReaction=window;
                    use.spend();
                    amount=bend.sign*CMLib.dice().roll(1,4,0);
                }
                final String modifier=(amount>0?"+":"")+amount;
                owner.tell("Bend Luck applies "+modifier+" to "+roller.name()+"'s roll.");
                roller.tell(owner.name()+" applies "+modifier+" to your roll with Bend Luck.");
                return amount;
            }
        }
        return 0;
    }

    public static Roll roll(final MOB mob, final Test kind, final boolean advantage, final boolean disadvantage,
                            final IntUnaryOperator after)
    {
        final int replacement=Crownfall5eDiviner2024.replacement(mob,kind);
        if(replacement!=0) return new Roll(replacement,0);
        final boolean tides=takeTides(mob,kind);
        final boolean balanced=Crownfall5eClockwork2024.balance(mob,advantage || tides,disadvantage);
        final int natural=Crownfall5eChampion2024.rollD20(mob,Crownfall5eChampion2024.Roll.valueOf(kind.name()),
            !balanced && (advantage || tides),!balanced && disadvantage);
        final int die=Crownfall5eClockwork2024.floor(mob,natural);
        return new Roll(after==null?die:Crownfall5eClockwork2024.floor(mob,after.applyAsInt(die)),bendBonus(mob,kind));
    }

    public static String surgeMode(final MOB mob, final boolean enabled)
    {
        if(level(mob)==0) return "Wild Magic Surge requires Wild Magic Sorcerer level 3.";
        if(enabled) mob.delTattoo(DISABLED);
        else mob.addTattoo(DISABLED);
        return enabled?"Optional Wild Magic Surge checks are on.":"Optional Wild Magic Surge checks are off. Spent Tides still triggers a surge.";
    }

    public static String tame(final MOB mob, final int row)
    {
        if(level(mob)<18) return "Tamed Surge requires Wild Magic Sorcerer level 18.";
        synchronized(mob)
        {
            if(row==0)
            {
                state(mob).tame=0;
                return "Tamed Surge declaration cleared.";
            }
            if(row<1 || row>24) return "Choose a row from 1 to 24. Use 5E WILD TABLE to see the rows.";
            if(mob.findTattoo(TAMED)!=null) return "Tamed Surge is spent until a long rest.";
            state(mob).tame=row;
            return "Tamed Surge is ready for row "+row+" on your next slotted Sorcerer spell.";
        }
    }

    public static boolean pending(final MOB mob)
    {
        final State state=STATES.get(mob);
        return state!=null && state.choice!=null;
    }

    public static void onSlotCast(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return;
        final long turn=Crownfall5eInitiative.encounterTurn(mob);
        final long key=turn>0?turn:-1-Crownfall5eActiveFeatures.round();
        afterCast(mob,level,key,sides->CMLib.dice().roll(1,sides,0));
    }

    static void afterCast(final MOB mob, final int level, final long turn, final IntUnaryOperator dice)
    {
        final int row;
        final boolean spent;
        synchronized(mob)
        {
            final State state=state(mob);
            if(state.castTurn==turn) return;
            state.castTurn=turn;
            spent=mob.findTattoo(TIDES)!=null;
            if(spent) mob.delTattoo(TIDES);
            row=level>=18 && mob.findTattoo(TAMED)==null?state.tame:0;
            if(row!=0)
            {
                state.tame=0;
                mob.addTattoo(TAMED);
            }
        }
        if(spent) mob.tell("Tides of Chaos refreshes and triggers Wild Magic Surge.");
        if(row>0)
        {
            mob.tell("Tamed Surge chooses row "+row+".");
            Crownfall5eWildSurges.apply(mob,row,dice);
        }
        else if(spent || (mob.findTattoo(DISABLED)==null && dice.applyAsInt(20)==20)) surge(mob,dice,false);
    }

    static int row(final int roll)
    {
        if(roll<1 || roll>100) throw new IllegalArgumentException("Expected a d100 result.");
        return (roll-1)/4+1;
    }

    static void surge(final MOB mob, final IntUnaryOperator dice, final boolean repeat)
    {
        int first=dice.applyAsInt(100);
        if(repeat && first<=4) first=5+dice.applyAsInt(96)-1;
        final int level=level(mob);
        if(level>=14)
        {
            int second=dice.applyAsInt(100);
            if(repeat && second<=4) second=5+dice.applyAsInt(96)-1;
            if(row(first)!=row(second) && mob.session()!=null && !mob.session().isStopped())
            {
                synchronized(mob)
                {
                    state(mob).choice=new Choice(first,second,System.nanoTime());
                }
                mob.tell("Controlled Chaos rolled "+first+" and "+second+". Use 5E WILD PICK 1 or 2 within 12 seconds.");
                return;
            }
        }
        mob.tell("Wild Magic Surge rolls "+first+".");
        Crownfall5eWildSurges.apply(mob,row(first),dice);
    }

    public static String pick(final MOB mob, final int option)
    {
        if(option!=1 && option!=2) return "Use 5E WILD PICK 1 or 2.";
        final Choice choice;
        synchronized(mob)
        {
            final State state=STATES.get(mob);
            choice=state==null?null:state.choice;
            if(choice==null) return "There is no pending Controlled Chaos choice.";
            state.choice=null;
        }
        final int chosen=option==2 && System.nanoTime()-choice.until<0?choice.second:choice.first;
        mob.tell("Controlled Chaos uses "+chosen+".");
        Crownfall5eWildSurges.apply(mob,row(chosen),sides->CMLib.dice().roll(1,sides,0));
        return null;
    }

    public static void tick(final MOB mob)
    {
        final State state=STATES.get(mob);
        final Choice choice=state==null?null:state.choice;
        if(choice!=null && System.nanoTime()-choice.until>=0) pick(mob,1);
    }

    static void rest(final MOB mob)
    {
        if(level(mob)==0) return;
        mob.delTattoo(TIDES);
        mob.delTattoo(TAMED);
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Wild Magic requires Sorcerer level 3 and the Wild Magic subclass.";
        final State state=STATES.get(mob);
        final Choice choice=state==null?null:state.choice;
        return "Optional surge checks: "+(mob.findTattoo(DISABLED)==null?"on":"off")
            +". Tides of Chaos: "+(mob.findTattoo(TIDES)!=null?"spent":state!=null && state.tides!=null?"ready for "+state.tides:"available")+"."
            +(level>=6?" Bend Luck: "+(state!=null && state.bend!=null?"readied":"available")+".":"")
            +(level>=14?" Controlled Chaos is active.":"")
            +(choice==null?"":" Choose "+choice.first+" (1) or "+choice.second+" (2).")
            +(level>=18?" Tamed Surge: "+(mob.findTattoo(TAMED)!=null?"spent":state!=null && state.tame>0?"row "+state.tame:"available")+".":"");
    }
}
