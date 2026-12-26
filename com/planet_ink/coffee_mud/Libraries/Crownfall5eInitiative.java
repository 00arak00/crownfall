package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

/** Explicitly enrolled combatants in a single room share a stable initiative order. */
public final class Crownfall5eInitiative
{
    private static final Map<Room,Encounter> ENCOUNTERS=new IdentityHashMap<Room,Encounter>();
    private static final Map<MOB,Encounter> MEMBERS=new IdentityHashMap<MOB,Encounter>();
    private static final Comparator<Entry> ORDER=Comparator.comparingInt((Entry e)->e.initiative).reversed();
    private static long nextTurn;

    private Crownfall5eInitiative() {}

    private static final class Entry
    {
        final MOB mob;
        final int initiative;
        final int joinsRound;

        Entry(final MOB mob, final int roll, final int joinsRound)
        {
            this.mob=mob;
            initiative=roll+Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_DEXTERITY));
            this.joinsRound=joinsRound;
        }
    }

    private static final class Encounter
    {
        final Room room;
        final List<Entry> order=new ArrayList<Entry>();
        Entry owner;
        int round=1;
        long turn;
        boolean npcActing;

        Encounter(final Room room) { this.room=room; }
    }

    public static String enter(final MOB actor, final MOB opponent)
    {
        if(actor==opponent || opponent==null || !actor.mayPhysicallyAttack(opponent))
            return "Choose an opponent you can fight in this room.";
        final boolean starting=!enrolled(actor) && !enrolled(opponent);
        final String result=enter(actor,opponent,CMLib.dice().roll(1,20,0),CMLib.dice().roll(1,20,0));
        if(starting && !opponent.isMonster() && enrolled(actor) && enrolled(opponent))
            opponent.tell("Crownfall initiative began. "+status(opponent));
        return result;
    }

    static synchronized String enter(final MOB actor, final MOB opponent, final int actorRoll, final int opponentRoll)
    {
        final Room room=actor.location();
        if(actor==opponent || room==null || !available(actor,room) || !available(opponent,room))
            return "Choose an opponent you can fight in this room.";
        if(MEMBERS.containsKey(actor)) return describe(MEMBERS.get(actor));
        final Encounter current=ENCOUNTERS.get(room);
        if(current!=null)
        {
            if(MEMBERS.get(opponent)!=current) return "Target a participant to join this room's initiative.";
            add(current,actor,actorRoll,current.round+1);
            return "You join at the start of round "+(current.round+1)+". "+describe(current);
        }
        if(MEMBERS.containsKey(opponent)) return "That opponent is already enrolled in initiative.";
        final Encounter encounter=new Encounter(room);
        ENCOUNTERS.put(room,encounter);
        add(encounter,actor,actorRoll,1);
        add(encounter,opponent,opponentRoll,1);
        openTurn(encounter,encounter.order.get(0));
        return describe(encounter);
    }

    private static void add(final Encounter encounter, final MOB mob, final int roll, final int round)
    {
        encounter.order.add(new Entry(mob,roll,round));
        encounter.order.sort(ORDER); // Stable ties keep enrollment order.
        MEMBERS.put(mob,encounter);
    }

    private static boolean available(final MOB mob, final Room room)
    {
        return mob!=null && mob.location()==room && !mob.amDead() && !mob.amDestroyed();
    }

    private static void openTurn(final Encounter encounter, final Entry owner)
    {
        encounter.owner=owner;
        encounter.turn=++nextTurn;
        encounter.npcActing=false;
    }

    private static void advance(final Encounter encounter, final int start)
    {
        for(int i=start;i<encounter.order.size();i++)
        {
            final Entry candidate=encounter.order.get(i);
            if(candidate.joinsRound<=encounter.round && available(candidate.mob,encounter.room))
            {
                openTurn(encounter,candidate);
                return;
            }
        }
        encounter.round++;
        for(final Entry candidate:encounter.order)
            if(available(candidate.mob,encounter.room))
            {
                openTurn(encounter,candidate);
                return;
            }
        close(encounter);
    }

    private static void close(final Encounter encounter)
    {
        ENCOUNTERS.remove(encounter.room);
        for(final Entry entry:encounter.order) MEMBERS.remove(entry.mob);
    }

    public static synchronized boolean enrolled(final MOB mob)
    {
        return MEMBERS.containsKey(mob);
    }

    /** Zero for native combat, negative off-turn, or a unique positive managed turn ID. */
    public static synchronized long ownedTurn(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        if(encounter==null) return 0;
        return encounter.owner.mob==mob ? encounter.turn : -1;
    }

    public static boolean allowAction(final MOB actor)
    {
        if(ownedTurn(actor)>=0) return true;
        actor.tell("Wait for your Crownfall turn.");
        return false;
    }

    public static boolean allowAttack(final MOB actor, final MOB target)
    {
        final String error;
        synchronized(Crownfall5eInitiative.class)
        {
            final Encounter source=MEMBERS.get(actor);
            final Encounter destination=MEMBERS.get(target);
            if(source==null && destination==null) return true;
            if(source==null) error="Join initiative before attacking that participant.";
            else if(source.owner.mob!=actor) error="Wait for your Crownfall turn.";
            else if(source!=destination) error="Choose a target in your initiative encounter.";
            else return true;
        }
        actor.tell(error);
        return false;
    }

    private static String describe(final Encounter encounter)
    {
        final StringBuilder text=new StringBuilder("Round ").append(encounter.round).append(". Turn: ")
            .append(encounter.owner.mob.Name()).append(". Initiative order: ");
        for(int i=0;i<encounter.order.size();i++)
        {
            final Entry entry=encounter.order.get(i);
            if(i>0) text.append(", ");
            text.append(entry.mob.Name()).append(" (").append(entry.initiative);
            if(entry.joinsRound>encounter.round) text.append(", joins round ").append(entry.joinsRound);
            text.append(')');
        }
        return text.append('.').toString();
    }

    public static synchronized String status(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        return encounter==null ? "You are not in Crownfall initiative. Use 5E INITIATIVE <opponent>." : describe(encounter);
    }

    public static String endTurn(final MOB mob)
    {
        final MOB next;
        final String result;
        synchronized(Crownfall5eInitiative.class)
        {
            final Encounter encounter=MEMBERS.get(mob);
            if(encounter==null) return "You are not in Crownfall initiative.";
            if(encounter.owner.mob!=mob || encounter.npcActing) return "Only the current combatant can end their turn.";
            advance(encounter,encounter.order.indexOf(encounter.owner)+1);
            if(!MEMBERS.containsKey(mob)) return "The initiative encounter ended.";
            next=encounter.owner.mob;
            result=describe(encounter);
        }
        if(next!=mob && !next.isMonster()) next.tell("It is your Crownfall turn.");
        return result;
    }

    /** Remove on death, logout or room departure, preserving the current round's remaining order. */
    public static synchronized boolean leave(final MOB mob)
    {
        final Encounter encounter=MEMBERS.remove(mob);
        if(encounter==null) return false;
        for(int i=0;i<encounter.order.size();i++)
        {
            final Entry entry=encounter.order.get(i);
            if(entry.mob!=mob) continue;
            encounter.order.remove(i);
            if(encounter.order.size()<2) close(encounter);
            else if(entry==encounter.owner) advance(encounter,i);
            break;
        }
        return true;
    }

    /** A managed NPC gets one native attack attempt, then hands off without a player command. */
    public static void tick(final MOB mob)
    {
        if(!mob.isMonster()) return;
        final Encounter encounter;
        final MOB target;
        final long turn;
        synchronized(Crownfall5eInitiative.class)
        {
            encounter=MEMBERS.get(mob);
            if(encounter==null || encounter.owner.mob!=mob || encounter.npcActing) return;
            encounter.npcActing=true;
            turn=encounter.turn;
            final MOB victim=mob.getVictim();
            MOB opponent=MEMBERS.get(victim)==encounter && available(victim,encounter.room) ? victim : null;
            if(opponent==null)
                for(final Entry entry:encounter.order)
                    if(entry.mob!=mob && !entry.mob.isMonster() && available(entry.mob,encounter.room))
                    {
                        opponent=entry.mob;
                        break;
                    }
            target=opponent;
        }
        try
        {
            if(target!=null && CMLib.flags().isAliveAwakeMobile(mob,true))
                CMLib.combat().postAttack(mob,target,mob.fetchWieldedItem());
        }
        finally
        {
            final MOB next;
            synchronized(Crownfall5eInitiative.class)
            {
                if(MEMBERS.get(mob)==encounter && encounter.turn==turn)
                {
                    advance(encounter,encounter.order.indexOf(encounter.owner)+1);
                    next=MEMBERS.get(mob)==encounter ? encounter.owner.mob : null;
                }
                else next=null;
            }
            if(next!=null && !next.isMonster()) next.tell("It is your Crownfall turn.");
        }
    }
}
