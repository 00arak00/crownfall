package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

import static com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow.*;

public final class Crownfall5eRogue2024
{
    enum Rider
    {
        POISON(1,5,CONSTITUTION,Crownfall5eMartialConditions.Kind.POISONED),
        TRIP(1,5,DEXTERITY,null),
        WITHDRAW(1,5,null,null),
        STEALTH_ATTACK(1,9,null,null),
        DAZE(2,14,CONSTITUTION,Crownfall5eMartialConditions.Kind.DAZED),
        KNOCKOUT(6,14,CONSTITUTION,Crownfall5eMartialConditions.Kind.UNCONSCIOUS),
        OBSCURE(3,14,DEXTERITY,Crownfall5eMartialConditions.Kind.BLINDED);

        final int cost, level;
        final Crownfall5eCombat.SavingThrow save;
        final Crownfall5eMartialConditions.Kind condition;
        Rider(final int cost, final int level, final Crownfall5eCombat.SavingThrow save,
              final Crownfall5eMartialConditions.Kind condition)
        {
            this.cost=cost;
            this.level=level;
            this.save=save;
            this.condition=condition;
        }
    }

    private static final class State
    {
        long used=Long.MIN_VALUE;
        boolean managed;
        List<Rider> ready=Collections.emptyList();
        int withdrawSteps=1;
        boolean pending;
    }

    private static final Map<MOB,State> STATES=new WeakHashMap<>();
    private Crownfall5eRogue2024() {}

    private static synchronized State state(final MOB mob)
    {
        return STATES.computeIfAbsent(mob,key->new State());
    }

    static boolean eligible(final boolean qualifying, final boolean advantage, final boolean disadvantage,
                            final boolean ally)
    {
        return qualifying && !disadvantage && (advantage || ally);
    }

    static int damageDice(final int dice, final int cost, final boolean critical)
    {
        return Math.max(0,dice-cost)*(critical?2:1);
    }

    public static String steadyAim(final MOB mob)
    {
        if(!Crownfall5eRogueFeatures.isRogueAtLeast(mob,3)) return "Steady Aim requires Rogue level 3.";
        if(!Crownfall5eInitiative.enrolled(mob)) return "Join initiative to use Steady Aim.";
        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.BONUS,true))
        {
            if(use==null) return null;
            if(!Crownfall5eInitiative.aim(mob)) return "Steady Aim requires that you have not moved this turn.";
            use.spend();
            return Crownfall5eAssassin2024.level(mob)>=9?"Roving Aim gives your next attack advantage and leaves you free to move."
            :"Steady Aim gives your next attack advantage. Your Speed is 0 until your turn ends.";
        }
    }

    private static boolean hasPoisonersKit(final MOB source)
    {
        for(final Enumeration<Item> items=source.items();items.hasMoreElements();)
        {
            final Item item=items.nextElement();
            final String name=item.Name().toLowerCase(Locale.ROOT).replace('’','\'');
            if(item.ID().equalsIgnoreCase("PoisonersKit")
            || name.equals("poisoner's kit") || name.equals("a poisoner's kit")) return true;
        }
        return false;
    }

    static boolean stealthReadied(final MOB mob)
    {
        final State state=state(mob);
        synchronized(state) { return state.ready.contains(Rider.STEALTH_ATTACK); }
    }

    public static String ready(final MOB mob, final List<String> args)
    {
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        if(record.characterClass!=Crownfall5eCombat.CoreClass.ROGUE || record.level<5)
            return "Cunning Strike requires Rogue level 5.";
        Crownfall5eAssassin2024.grantTools(mob);
        final State state=state(mob);
        synchronized(state)
        {
            if(args.isEmpty()) return "Cunning Strike readied: "+state.ready+". Options: TRIP, POISON, WITHDRAW [steps], STEALTH, DAZE, KNOCKOUT, OBSCURE, OFF.";
            if(args.size()==1 && args.get(0).equalsIgnoreCase("OFF"))
            {
                state.ready=Collections.emptyList();
                return "Cunning Strike cleared.";
            }
            final List<Rider> choices=new ArrayList<>();
            int dice=0;
            int steps=1;
            for(int i=0;i<args.size();i++)
            {
                final Rider rider;
                try { rider=args.get(i).equalsIgnoreCase("STEALTH")?Rider.STEALTH_ATTACK:Rider.valueOf(args.get(i).toUpperCase(Locale.ROOT)); }
                catch(final IllegalArgumentException e) { return "Unknown Cunning Strike option. Use 5E CUNNING STRIKE."; }
                if(record.level<rider.level) return rider+" requires Rogue level "+rider.level+".";
                if(rider==Rider.STEALTH_ATTACK && Crownfall5eThief2024.level(mob)<9) return "Stealth Attack requires a Thief of level 9.";
                if(choices.contains(rider)) return "Choose different Cunning Strike effects.";
                if(rider==Rider.POISON && !hasPoisonersKit(mob)) return "Poison requires a poisoner's kit.";
                if(rider==Rider.WITHDRAW && i+1<args.size() && args.get(i+1).matches("[0-9]+"))
                {
                    try { steps=Integer.parseInt(args.get(++i)); }
                    catch(final NumberFormatException e) { return "Choose a valid number of Withdraw steps."; }
                    if(steps<1) return "Choose at least one Withdraw step.";
                }
                choices.add(rider);
                dice+=rider.cost;
            }
            if(choices.size()>(record.level>=11?2:1) || dice>Crownfall5eActiveFeatures.sneakAttackDice(record.level))
                return "You do not have enough options or Sneak Attack dice for that Cunning Strike.";
            state.ready=choices;
            state.withdrawSteps=steps;
            return "Cunning Strike readied: "+choices+".";
        }
    }

    static boolean adjacentAlly(final MOB source, final MOB target, final Room room)
    {
        final Set<MOB> group=source.getGroupMembers(new HashSet<>());
        for(int i=0;i<room.numInhabitants();i++)
        {
            final MOB ally=room.fetchInhabitant(i);
            if(ally!=null && ally!=source && ally!=target && group.contains(ally)
            && Crownfall5eMobTopple2024.range(ally,target)==0 && !Crownfall5eConditions.incapacitated(ally))
                return true;
        }
        return false;
    }

    static Hit sneakAttack(final MOB source, final MOB target, final Weapon weapon, final boolean advantage, final boolean disadvantage)
    {
        final Room room=source.location();
        if(weapon==null || room==null || room!=target.location() || !Crownfall5eRogueFeatures.isRogueAtLeast(source,1)) return null;
        final Crownfall5eCombat.WeaponProfile profile=Crownfall5eCombat.weaponProfileForID(weapon.ID());
        final boolean qualifying=weapon.weaponClassification()==Weapon.CLASS_RANGED || (profile!=null && profile.finesse);
        if(!eligible(qualifying,advantage,disadvantage,qualifying && !advantage && !disadvantage && adjacentAlly(source,target,room))) return null;
        final int level=Crownfall5eCharacterData.load(source).level;
        final long current=Crownfall5eInitiative.encounterTurn(source);
        final boolean managed=current>0;
        final long turn=managed?current:Crownfall5eActiveFeatures.round();
        final State state=state(source);
        final List<Rider> riders=new ArrayList<>();
        final int steps;
        synchronized(state)
        {
            if(state.pending || (state.used==turn && state.managed==managed)) return null;
            state.pending=true;
            steps=state.withdrawSteps;
            riders.addAll(state.ready);
        }
        int cost=0;
        for(final java.util.Iterator<Rider> it=riders.iterator();it.hasNext();)
        {
            final Rider rider=it.next();
            if(level<rider.level || cost+rider.cost>Crownfall5eActiveFeatures.sneakAttackDice(level)
            || (rider==Rider.TRIP && !Crownfall5eMobMovementMastery2024.sizeEligible(target))
            || (rider==Rider.POISON && !hasPoisonersKit(source))
            || (rider==Rider.STEALTH_ATTACK && !Crownfall5eThief2024.stealthEligible(source))
            || (rider==Rider.WITHDRAW && (!managed || source.rangeToTarget()<0 || source.rangeToTarget()>=room.maxRange()
                                        || Crownfall5eMovement.withdrawSteps(source,steps)==0))
            || ((rider==Rider.DAZE || rider==Rider.OBSCURE) && !Crownfall5eInitiative.enrolled(target)))
                it.remove();
            else cost+=rider.cost;
        }
        final int dice=Crownfall5eActiveFeatures.sneakAttackDice(level)-cost;
        final int assassin=Crownfall5eAssassin2024.level(source);
        final boolean opening=assassin>=3 && Crownfall5eInitiative.openingRound(source,target);
        return new Hit(state,riders,steps,turn,managed,dice,Crownfall5eAssassin2024.openingBonus(assassin,opening),
            Crownfall5eAssassin2024.deathStrike(source,target,assassin,opening));
    }

    static final class Hit implements AutoCloseable
    {
        private final State state;
        private final List<Rider> riders;
        private final int steps, dice;
        private final long turn;
        private final boolean managed;
        final int openingBonus;
        final boolean deathStrike;

        Hit(final State state, final List<Rider> riders, final int steps, final long turn, final boolean managed, final int dice, final int openingBonus, final boolean deathStrike)
        {
            this.state=state;
            this.riders=riders;
            this.steps=steps;
            this.dice=dice;
            this.turn=turn;
            this.managed=managed;
            this.openingBonus=openingBonus;
            this.deathStrike=deathStrike;
        }

        int damage(final boolean critical) { return openingBonus+(dice>0 ? CMLib.dice().roll(damageDice(dice,0,critical),6,0) : 0); }

        void delivered(final MOB source, final MOB target, final Weapon weapon)
        {
            synchronized(state)
            {
                state.used=turn;
                state.managed=managed;
            }
            final int dc=8+Crownfall5eMonk2024.modifier(source,CharStats.STAT_DEXTERITY)
                +Crownfall5eCombat.proficiencyBonus(Crownfall5eCharacterData.load(source).level);
            for(final Rider rider:riders)
            {
                if(rider==Rider.STEALTH_ATTACK)
                {
                    Crownfall5eThief2024.stealthHit(source);
                    continue;
                }
                if(rider==Rider.WITHDRAW)
                {
                    Crownfall5eMovement.withdraw(source,steps);
                    continue;
                }
                if(target.amDead() || target.amDestroyed() || source.location()!=target.location()) continue;
                if(rider==Rider.TRIP) Crownfall5eArcaneTrickster2024.trip(source,target,weapon,dc);
                if(Crownfall5eSpellcasting.rollSpellSave(target,rider.save,dc)>=dc)
                {
                    target.tell("You resist Cunning Strike: "+rider+".");
                    continue;
                }
                if(rider==Rider.TRIP)
                    Crownfall5eMobTopple2024.fall(source,target,weapon,"<S-NAME> trip(s) <T-NAMESELF> with Cunning Strike!");
                else
                {
                    final boolean repeat=rider==Rider.POISON || rider==Rider.KNOCKOUT;
                    final java.util.function.Consumer<MOB> failedSave=rider==Rider.POISON?Crownfall5eAssassin2024.poisonFailure(source):null;
                    if(failedSave!=null) failedSave.accept(target);
                    if(target.amDead() || target.amDestroyed()) continue;
                    Crownfall5eMartialConditions.apply(target,rider.condition,
                        repeat?null:Crownfall5eInitiative.throughUpcomingTurn(target),repeat?dc:0,failedSave);
                    target.tell("Cunning Strike inflicts "+rider.condition+".");
                }
            }
        }

        @Override public void close()
        {
            synchronized(state) { state.pending=false; }
        }
    }
}
