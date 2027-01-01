package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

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
    private static final ThreadLocal<MOB> CASTING=new ThreadLocal<MOB>();

    public enum Cost { ACTION, MAGIC, BONUS, REACTION, SURGE, SURGE_ACTION, WILD_ACTION }

    static final class Budget
    {
        private final EnumSet<Cost> used=EnumSet.noneOf(Cost.class);
        private final EnumSet<Cost> pending=EnumSet.noneOf(Cost.class);
        private boolean dodging, steadyAim, wildAction, stepOfTheWind;
        private long bonusMovementSequence=-1;
        private Cost dazedCost;
        private boolean dazedMovement;

        private static Cost activity(final Cost cost)
        {
            return cost==Cost.BONUS ? Cost.BONUS : Cost.ACTION;
        }

        boolean allowsDazedCost(final Cost cost)
        {
            if(cost==Cost.REACTION) return true;
            if(dazedMovement || (dazedCost!=null && dazedCost!=activity(cost))) return false;
            return activity(cost)!=Cost.ACTION || !(used.contains(Cost.ACTION) || pending.contains(Cost.ACTION));
        }

        boolean allowsDazedMovement()
        {
            return dazedCost==null && pending.stream().allMatch(cost->cost==Cost.REACTION);
        }

        boolean hasActed()
        {
            return !pending.isEmpty() || !used.isEmpty() || movement.moved();
        }
        final Crownfall5eMovement.Allowance movement=new Crownfall5eMovement.Allowance();
        final Crownfall5eMasteryTurn2024 mastery=new Crownfall5eMasteryTurn2024();

        boolean available(final Cost cost)
        {
            return !used.contains(cost) && !pending.contains(cost);
        }

        Cost reserve(final Cost cost)
        {
            final Cost payment;
            if(cost==Cost.ACTION && used.contains(Cost.SURGE) && available(Cost.SURGE_ACTION))
                payment=Cost.SURGE_ACTION;
            else if((cost==Cost.ACTION || cost==Cost.MAGIC) && !available(Cost.ACTION) && wildAction)
                payment=Cost.WILD_ACTION;
            else
                payment=cost==Cost.MAGIC ? Cost.ACTION : cost;
            if(!available(payment)) return null;
            pending.add(payment);
            return payment;
        }

        void finish(final Cost payment, final boolean spent)
        {
            if(pending.remove(payment) && spent)
            {
                used.add(payment);
                if(payment==Cost.BONUS) bonusMovementSequence=movement.sequence();
                else if(payment!=Cost.REACTION) bonusMovementSequence=-1;
                if(payment!=Cost.REACTION && dazedCost==null) dazedCost=activity(payment);
            }
        }
    }

    public static final class Use implements AutoCloseable
    {
        private final Budget budget;
        private final Cost payment;
        private boolean settled;

        private Use(final Budget budget, final Cost payment)
        {
            this.budget=budget;
            this.payment=payment;
        }

        public boolean managed() { return budget!=null; }

        public void spend() { finish(true); }

        private void finish(final boolean spent)
        {
            if(budget==null) return;
            synchronized(Crownfall5eInitiative.class)
            {
                if(!settled)
                {
                    budget.finish(payment,spent);
                    settled=true;
                }
            }
        }

        @Override public void close() { finish(false); }
    }

    private Crownfall5eInitiative() {}

    private static final class Entry
    {
        final MOB mob;
        final int initiative;
        final int joinsRound;
        final boolean reflexes;
        int normalRound;
        boolean reflexUsed;
        Budget budget=new Budget();
        long started, ended;
        long lastTurn;
        boolean active=true;
        boolean autoOpportunity=true;
        BooleanSupplier opportunityBlock;

        Entry(final MOB mob, final int roll, final int joinsRound)
        {
            this.mob=mob;
            initiative=roll+Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_DEXTERITY));
            this.joinsRound=joinsRound;
            reflexes=joinsRound==1 && Crownfall5eThief2024.level(mob)>=17;
        }
    }

    private static final class Encounter
    {
        final Room room;
        final List<Entry> order=new ArrayList<Entry>();
        Entry owner;
        int round=1;
        long turn;
        boolean npcActing, reflexTurn;

        Encounter(final Room room) { this.room=room; }
    }

    public static String enter(final MOB actor, final MOB opponent)
    {
        if(actor==opponent || opponent==null || !actor.mayPhysicallyAttack(opponent))
            return "Choose an opponent you can fight in this room.";
        if(enrolled(actor)) return status(actor);
        final boolean starting=!enrolled(opponent);
        final String result=enter(actor,opponent,initiativeRoll(actor),starting?initiativeRoll(opponent):0);
        if(enrolled(actor))
        {
            Crownfall5eRest.combat(actor);
            Crownfall5eBarbarian2024.onInitiative(actor);
            Crownfall5eBardFeatures.onInitiative(actor);
            Crownfall5eArchdruid.onInitiative(actor);
            if(starting && enrolled(opponent))
            {
                Crownfall5eRest.combat(opponent);
                Crownfall5eBarbarian2024.onInitiative(opponent);
                Crownfall5eBardFeatures.onInitiative(opponent);
                Crownfall5eArchdruid.onInitiative(opponent);
            }
        }
        if(starting && !opponent.isMonster() && enrolled(actor) && enrolled(opponent))
            opponent.tell("Crownfall initiative began. "+status(opponent));
        if(starting) startTurnFeatures(actor);
        return result;
    }

    private static void startTurnFeatures(final MOB participant)
    {
        final MOB owner;
        final long turn;
        synchronized(Crownfall5eInitiative.class)
        {
            final Encounter encounter=MEMBERS.get(participant);
            if(encounter==null) return;
            owner=encounter.owner.mob;
            turn=encounter.turn;
        }
        Crownfall5eWorldTree2024.startTurn(owner,turn);
        Crownfall5eChampion2024.startTurn(owner,turn);
        Crownfall5ePsiWarrior2024.startTurn(owner,turn);
    }

    private static int initiativeRoll(final MOB actor)
    {
        return Crownfall5eDiviner2024.roll(actor,Crownfall5eDiviner2024.Test.CHECK,Crownfall5eBarbarian2024.initiativeAdvantage(actor) || Crownfall5eChampion2024.athlete(actor) || Crownfall5eAssassin2024.initiativeAdvantage(actor),Crownfall5eConditions.incapacitated(actor))
            +Crownfall5eBattleMaster.checkBonus(actor,null,true);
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
        openTurn(encounter,encounter.order.get(0),false);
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

    private static void openTurn(final Encounter encounter, final Entry owner, final boolean reflex)
    {
        encounter.owner=owner;
        encounter.reflexTurn=reflex;
        if(reflex) owner.reflexUsed=true;
        else owner.normalRound=encounter.round;
        owner.budget=new Budget();
        owner.started++;
        encounter.turn=++nextTurn;
        owner.lastTurn=encounter.turn;
        encounter.npcActing=false;
    }

    private static void advance(final Encounter encounter)
    {
        encounter.owner.ended++;
        Entry next=null;
        int best=Integer.MIN_VALUE;
        boolean reflex=false;
        for(final Entry candidate:encounter.order)
        {
            if(candidate.joinsRound>encounter.round || !available(candidate.mob,encounter.room)) continue;
            final boolean bonusTurn=candidate.normalRound==encounter.round;
            if(bonusTurn && (encounter.round!=1 || !candidate.reflexes || candidate.reflexUsed)) continue;
            final int initiative=candidate.initiative-(bonusTurn?10:0);
            if(next==null || initiative>best)
            {
                next=candidate;
                best=initiative;
                reflex=bonusTurn;
            }
        }
        if(next!=null)
        {
            openTurn(encounter,next,reflex);
            return;
        }
        encounter.round++;
        for(final Entry candidate:encounter.order)
            if(available(candidate.mob,encounter.room))
            {
                openTurn(encounter,candidate,false);
                return;
            }
        close(encounter);
    }

    private static void close(final Encounter encounter)
    {
        ENCOUNTERS.remove(encounter.room);
        for(final Entry entry:encounter.order)
        {
            entry.active=false;
            MEMBERS.remove(entry.mob);
        }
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

    static synchronized boolean openingRound(final MOB source, final MOB target)
    {
        final Encounter encounter=MEMBERS.get(source);
        return encounter!=null && encounter.round==1 && MEMBERS.get(target)==encounter;
    }

    static synchronized boolean beforeFirstTurn(final MOB source, final MOB target)
    {
        return openingRound(source,target) && entry(MEMBERS.get(source),target).started==0;
    }

    static synchronized boolean surgeUsed(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        return encounter!=null && encounter.owner.mob==mob && encounter.owner.budget.used.contains(Cost.SURGE);
    }

    static synchronized boolean spentBonus(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        return encounter!=null && entry(encounter,mob).budget.used.contains(Cost.BONUS);
    }

    static synchronized long encounterTurn(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        return encounter==null ? 0 : encounter.turn;
    }

    static synchronized BooleanSupplier throughUpcomingTurn(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        if(encounter==null) return null;
        final Entry entry=entry(encounter,mob);
        final long ends=entry.ended+(entry==encounter.owner?2:1);
        final WeakReference<Entry> subject=new WeakReference<Entry>(entry);
        return ()->{
            synchronized(Crownfall5eInitiative.class)
            {
                final Entry owner=subject.get();
                return owner!=null && owner.active && owner.ended<ends;
            }
        };
    }

    static synchronized long lastOwnedTurn(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        return encounter==null?0:entry(encounter,mob).lastTurn;
    }

    static synchronized BooleanSupplier masteryBoundary(final MOB mob, final boolean throughNextTurn)
    {
        final Encounter encounter=MEMBERS.get(mob);
        if(encounter==null) return null;
        final Entry entry=entry(encounter,mob);
        final long turn=entry.started;
        final WeakReference<Entry> subject=new WeakReference<Entry>(entry);
        return ()->{
            synchronized(Crownfall5eInitiative.class)
            {
                final Entry owner=subject.get();
                return owner!=null && owner.active && (throughNextTurn ? owner.ended<=turn : owner.started==turn);
            }
        };
    }

    static synchronized boolean claimMastery(final MOB mob, final Crownfall5eWeaponMastery2024.Mastery mastery)
    {
        final Encounter encounter=MEMBERS.get(mob);
        return encounter!=null && encounter.owner.mob==mob && encounter.owner.budget.mastery.attempt(mastery,
            Crownfall5eWeaponMastery2024.Trigger.HIT,true,0,false,null,true,true).allowed;
    }

    static synchronized Crownfall5eMovement.Allowance movement(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        return encounter!=null && encounter.owner.mob==mob ? encounter.owner.budget.movement : null;
    }

    static synchronized void usedStepOfTheWind(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        if(encounter!=null && encounter.owner.mob==mob) encounter.owner.budget.stepOfTheWind=true;
    }

    static String fleetStep(final MOB mob, final int level, final boolean disengage)
    {
        synchronized(mob)
        {
            synchronized(Crownfall5eInitiative.class)
            {
                final Encounter encounter=MEMBERS.get(mob);
                if(encounter==null || encounter.owner.mob!=mob) return "Use Fleet Step on your initiative turn.";
                final Budget budget=encounter.owner.budget;
                if(budget.stepOfTheWind || budget.bonusMovementSequence!=budget.movement.sequence())
                    return "Fleet Step follows a bonus action other than Step of the Wind, once per turn.";
                if(disengage && !Crownfall5eMonk2024.spend(mob,level,1)) return "No Focus Points remaining.";
                budget.stepOfTheWind=true;
                budget.movement.dash();
                if(disengage) budget.movement.disengage();
            }
        }
        return "Fleet Step: you "+(disengage?"Dash and Disengage. ":"Dash. ")+Crownfall5eMovement.status(mob);
    }

    static synchronized List<MOB> opponentsInRoom(final MOB mob)
    {
        final List<MOB> candidates=new ArrayList<MOB>();
        final Encounter encounter=MEMBERS.get(mob);
        if(encounter!=null)
            for(final Entry entry:encounter.order)
                if(entry.mob!=mob && entry.joinsRound<=encounter.round) candidates.add(entry.mob);
        return candidates;
    }

    public static synchronized void suppressOpportunity(final MOB target)
    {
        suppressOpportunity(target,target);
    }

    static synchronized void suppressOpportunity(final MOB target, final MOB untilNextTurnOf)
    {
        final Encounter encounter=MEMBERS.get(target);
        final BooleanSupplier next=masteryBoundary(untilNextTurnOf,false);
        if(encounter==null || next==null) return;
        final Entry entry=entry(encounter,target);
        final BooleanSupplier existing=entry.opportunityBlock;
        entry.opportunityBlock=existing!=null && existing.getAsBoolean()
            ? ()->existing.getAsBoolean() || next.getAsBoolean() : next;
    }

    static synchronized boolean opportunitySuppressed(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        if(encounter==null) return false;
        final Entry entry=entry(encounter,mob);
        return !entry.autoOpportunity || (entry.opportunityBlock!=null && entry.opportunityBlock.getAsBoolean());
    }

    public static synchronized String opportunityMode(final MOB mob, final Boolean enabled)
    {
        final Encounter encounter=MEMBERS.get(mob);
        if(encounter==null) return "Join initiative to configure opportunity attacks.";
        final Entry entry=entry(encounter,mob);
        if(enabled!=null) entry.autoOpportunity=enabled.booleanValue();
        return "Automatic opportunity attacks: "+(entry.autoOpportunity?"on.":"off.");
    }

    public static boolean allowAction(final MOB actor)
    {
        if(Crownfall5eConditions.downed(actor))
        {
            actor.tell("You are unconscious at 0 HP.");
            return false;
        }
        if(Crownfall5eMartialConditions.incapacitated(actor) || Crownfall5eCleric2024.turned(actor))
        {
            actor.tell("You are incapacitated.");
            return false;
        }
        if(ownedTurn(actor)>=0) return true;
        actor.tell("Wait for your Crownfall turn.");
        return false;
    }

    /** Reserves a budget before resolving an effect. Closing without spending releases it. */
    public static Use reserve(final MOB mob, final Cost cost, final boolean report)
    {
        if(cost==Cost.REACTION && Crownfall5eAberrant2024.reactionsBlocked(mob))
        {
            if(report) mob.tell("Arms of Hadar prevents reactions.");
            return null;
        }
        if(Crownfall5eConditions.downed(mob))
        {
            if(report) mob.tell("You are unconscious at 0 HP.");
            return null;
        }
        if(Crownfall5eMartialConditions.incapacitated(mob) || Crownfall5eCleric2024.turned(mob))
        {
            if(report) mob.tell("You are incapacitated.");
            return null;
        }
        if(!enrolled(mob)) return new Use(null,null);
        final boolean dazed=Crownfall5eMartialConditions.dazedThisTurn(mob) || Crownfall5ePaladin2024.abjured(mob);
        final String error;
        if(Crownfall5eConditions.incapacitated(mob) || !CMLib.flags().isAliveAwakeMobile(mob,true))
            error="You cannot act right now.";
        else
        {
            synchronized(Crownfall5eInitiative.class)
            {
                final Encounter encounter=MEMBERS.get(mob);
                if(encounter==null) return new Use(null,null);
                final Entry entry=entry(encounter,mob);
                if(entry.joinsRound>encounter.round || (cost!=Cost.REACTION && entry!=encounter.owner))
                    error="Wait for your Crownfall turn.";
                else if(dazed && !entry.budget.allowsDazedCost(cost))
                    error="While Dazed, choose movement, an action, or a bonus action.";
                else
                {
                    final Cost payment=entry.budget.reserve(cost);
                    if(payment!=null) return new Use(entry.budget,payment);
                    switch(cost)
                    {
                    case BONUS: error="You have already used your bonus action this turn."; break;
                    case REACTION: error="You have already used your reaction. It returns at the start of your next turn."; break;
                    case MAGIC: error="You need your regular action for Magic."; break;
                    case SURGE: error="You can use Action Surge only once per turn."; break;
                    default: error="You have already used your action this turn."; break;
                    }
                }
            }
        }
        if(report) mob.tell(error);
        return null;
    }

    private static Entry entry(final Encounter encounter, final MOB mob)
    {
        for(final Entry entry:encounter.order)
            if(entry.mob==mob) return entry;
        throw new IllegalStateException("Combatant is missing from their initiative order");
    }

    public static synchronized String economy(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        if(encounter==null) return "Join Crownfall initiative to track actions.";
        final Entry entry=entry(encounter,mob);
        if(entry.joinsRound>encounter.round) return "You join initiative at the start of round "+entry.joinsRound+".";
        final Budget budget=entry.budget;
        return (entry==encounter.owner
            ? "Action: "+availability(budget.available(Cost.ACTION))+". Bonus action: "+availability(budget.available(Cost.BONUS))+". "
                +(budget.used.contains(Cost.SURGE) ? "Action Surge action: "+availability(budget.available(Cost.SURGE_ACTION))+". " : "")
            : "Wait for your Crownfall turn. ")
            +"Reaction: "+availability(budget.available(Cost.REACTION))+".";
    }

    private static String availability(final boolean available)
    {
        return available ? "available" : "spent";
    }

    static synchronized boolean atTurnStart(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        return encounter!=null && encounter.owner.mob==mob && !encounter.owner.budget.hasActed();
    }

    static synchronized boolean aim(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        if(encounter==null || encounter.owner.mob!=mob) return false;
        final Crownfall5eMovement.Allowance movement=encounter.owner.budget.movement;
        if(movement.moved() || (Crownfall5eAssassin2024.level(mob)<9 && !movement.lockSpeed())) return false;
        encounter.owner.budget.steadyAim=true;
        return true;
    }

    static synchronized boolean consumeAim(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        if(encounter==null || encounter.owner.mob!=mob || !encounter.owner.budget.steadyAim) return false;
        encounter.owner.budget.steadyAim=false;
        return true;
    }

    static synchronized boolean movementAllowed(final MOB mob, final boolean record, final boolean dazed)
    {
        final Encounter encounter=MEMBERS.get(mob);
        if(encounter==null || encounter.owner.mob!=mob) return false;
        final Budget budget=encounter.owner.budget;
        if(dazed && !budget.allowsDazedMovement()) return false;
        if(record) budget.dazedMovement=true;
        return true;
    }

    static synchronized void activateDodge(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        if(encounter!=null && encounter.owner.mob==mob)
            encounter.owner.budget.dodging=true;
    }

    static synchronized boolean dodging(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        return encounter!=null && entry(encounter,mob).budget.dodging;
    }

    public static String dodge(final MOB mob)
    {
        try(final Use use=reserve(mob,Cost.ACTION,true))
        {
            if(use==null) return null;
            if(!use.managed()) return "Join Crownfall initiative to take the Dodge action.";
            if(com.planet_ink.coffee_mud.Abilities.Misc.Crownfall5eSlowEffect2024.speed(mob)<=0)
                return "You need movement speed above zero to Dodge.";
            activateDodge(mob);
            use.spend();
            return "You Dodge until the start of your next turn.";
        }
    }

    public static boolean invokeSpell(final MOB mob, final BooleanSupplier invoke)
    {
        final MOB previous=CASTING.get();
        CASTING.set(mob);
        try { return invoke.getAsBoolean(); }
        finally
        {
            if(previous==null) CASTING.remove();
            else CASTING.set(previous);
        }
    }

    private static final ThreadLocal<MOB> REACTION_CAST=new ThreadLocal<>();

    static boolean invokeReactionSpell(final MOB mob, final BooleanSupplier invoke)
    {
        final MOB previous=REACTION_CAST.get();
        REACTION_CAST.set(mob);
        try { return invokeSpell(mob,invoke); }
        finally
        {
            if(previous==null) REACTION_CAST.remove();
            else REACTION_CAST.set(previous);
        }
    }

    public static boolean authorizedReactionSpell(final MOB mob) { return REACTION_CAST.get()==mob; }

    public static boolean allowSpellMessage(final MOB mob)
    {
        if(!enrolled(mob) || CASTING.get()==mob) return true;
        mob.tell("Use 5E CAST to cast spells in Crownfall initiative.");
        return false;
    }

    public static boolean allowAttack(final MOB actor, final MOB target)
    {
        if(Crownfall5eMartialConditions.incapacitated(actor) || Crownfall5eCleric2024.turned(actor))
        {
            actor.tell("You are incapacitated.");
            return false;
        }
        final String error;
        synchronized(Crownfall5eInitiative.class)
        {
            final Encounter source=MEMBERS.get(actor);
            final Encounter destination=MEMBERS.get(target);
            if(source==null && (destination==null || Crownfall5eBattleMaster.reactionStrike(actor,target))) return true;
            if(source==null) error="Join initiative before attacking that participant.";
            else if(source.owner.mob!=actor && !Crownfall5eMovement.isOpportunity(actor,target) && !Crownfall5eBerserker2024.isRetaliation(actor,target)
                && !Crownfall5eBattleMaster.reactionStrike(actor,target)) error="Wait for your Crownfall turn.";
            else if(source!=destination) error="Choose a target in your initiative encounter.";
            else return true;
        }
        actor.tell(error);
        return false;
    }

    private static String describe(final Encounter encounter)
    {
        final StringBuilder text=new StringBuilder("Round ").append(encounter.round).append(". Turn: ")
            .append(encounter.owner.mob.Name()).append(encounter.reflexTurn?" (Thief's Reflexes). Initiative order: ":". Initiative order: ");
        for(int i=0;i<encounter.order.size();i++)
        {
            final Entry entry=encounter.order.get(i);
            if(i>0) text.append(", ");
            text.append(entry.mob.Name()).append(" (").append(entry.initiative);
            if(encounter.round==1 && entry.reflexes && !entry.reflexUsed) text.append(", reflexes ").append(entry.initiative-10);
            text.append(entry.joinsRound>encounter.round?", joins round "+entry.joinsRound:"");
            text.append(')');
        }
        return text.append('.').toString();
    }

    public static synchronized String status(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        return encounter==null ? "You are not in Crownfall initiative. Use 5E INITIATIVE <opponent>." : describe(encounter);
    }

    static synchronized void wildAction(final MOB mob)
    {
        final Encounter encounter=MEMBERS.get(mob);
        if(encounter!=null && encounter.owner.mob==mob) encounter.owner.budget.wildAction=true;
    }

    public static String endTurn(final MOB mob)
    {
        return endTurn(mob,false);
    }

    private static String endTurn(final MOB mob, final boolean automatic)
    {
        if(!automatic && Crownfall5eConditions.downed(mob)) return "Initiative resolves your turn while you are unconscious.";
        final MOB next;
        final long ended;
        final String result;
        synchronized(Crownfall5eInitiative.class)
        {
            final Encounter encounter=MEMBERS.get(mob);
            if(encounter==null) return "You are not in Crownfall initiative.";
            if(encounter.owner.mob!=mob || encounter.npcActing) return "Only the current combatant can end their turn.";
            if(!encounter.owner.budget.pending.isEmpty()) return "Wait for your current action to resolve.";
            ended=encounter.turn;
            advance(encounter);
            if(!MEMBERS.containsKey(mob)) return "The initiative encounter ended.";
            next=encounter.owner.mob;
            result=describe(encounter);
        }
        Crownfall5eMartialConditions.endTurn(mob);
        Crownfall5ePsiWarrior2024.endFlight(mob);
        Crownfall5eWildSurges.endTurn(mob);
        Crownfall5eIllusionist2024.endTurn(mob,ended);
        Crownfall5eShadowMonk2024.endTurn(mob);
        Crownfall5eThief2024.endTurn(mob,ended);
        Crownfall5eBerserker2024.repeatSave(mob,false);
        startTurnFeatures(next);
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
            entry.active=false;
            encounter.order.remove(i);
            if(encounter.order.size()<2) close(encounter);
            else if(entry==encounter.owner) advance(encounter);
            break;
        }
        return true;
    }

    /** A managed NPC gets one native attack attempt, then hands off without a player command. */
    public static void tick(final MOB mob)
    {
        Crownfall5eFiend2024.tick(mob);
        Crownfall5eArchfey2024.tick(mob);
        Crownfall5eWildHeart2024.tick(mob);
        Crownfall5eZealot2024.tick(mob);
        Crownfall5eWarBond.tick(mob);
        final long owned=ownedTurn(mob);
        Crownfall5eWorldTree2024.tick(mob,owned);
        Crownfall5eChampion2024.startTurn(mob,owned);
        Crownfall5ePsiWarrior2024.startTurn(mob,owned);
        Crownfall5ePsiWarrior2024.tickFlight(mob);
        Crownfall5eWildSurges.turn(mob,owned);
        if(owned==0) Crownfall5eBerserker2024.repeatSave(mob,true);
        Crownfall5eMartialConditions.tick(mob,owned);
        Crownfall5ePaladin2024.senseTick(mob);
        Crownfall5eConditions.tick(mob,owned);
        com.planet_ink.coffee_mud.Abilities.Spells.Crownfall5eCelestialSpells.tickGuardian(mob,owned);
        if(owned==0 && Crownfall5eCleric2024.turned(mob))
        {
            Crownfall5eCleric2024.fleeTurn(mob);
            return;
        }
        if(owned>0 && Crownfall5eConditions.incapacitated(mob))
        {
            if(Crownfall5eCleric2024.turned(mob) && !Crownfall5eConditions.downed(mob)) Crownfall5eCleric2024.fleeTurn(mob);
            if(enrolled(mob)) endTurn(mob,true);
            return;
        }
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
            {
                if(Crownfall5eMobTopple2024.prone(mob)) Crownfall5eMobTopple2024.stand(mob);
                CMLib.combat().postAttack(mob,target,mob.fetchWieldedItem());
            }
        }
        finally
        {
            final MOB next;
            synchronized(Crownfall5eInitiative.class)
            {
                if(MEMBERS.get(mob)==encounter && encounter.turn==turn)
                {
                    advance(encounter);
                    next=MEMBERS.get(mob)==encounter ? encounter.owner.mob : null;
                }
                else next=null;
            }
            if(next!=null)
            {
                Crownfall5eMartialConditions.endTurn(mob);
                Crownfall5eWildSurges.endTurn(mob);
                Crownfall5eShadowMonk2024.endTurn(mob);
                Crownfall5eThief2024.endTurn(mob,turn);
                Crownfall5eBerserker2024.repeatSave(mob,false);
                startTurnFeatures(next);
            }
            if(next!=null && !next.isMonster()) next.tell("It is your Crownfall turn.");
        }
    }
}
