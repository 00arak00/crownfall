package com.planet_ink.coffee_mud.Libraries;

import java.util.HashSet;
import java.util.Set;

import com.planet_ink.coffee_mud.Abilities.Misc.Crownfall5eSlowEffect2024;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.interfaces.Rideable;

/** Movement and reach expressed in CoffeeMud's combat range steps. */
public final class Crownfall5eMovement
{
    private static final int STEP=Crownfall5eMovementMastery2024.FEET_PER_STEP;
    private static final ThreadLocal<CMMsg> OPPORTUNITY=new ThreadLocal<CMMsg>();
    private static final ThreadLocal<MOB> WITHDRAWING=new ThreadLocal<MOB>();
    private static final ThreadLocal<MOB> POUNCING=new ThreadLocal<MOB>();
    private static final ThreadLocal<ExtraMove> EXTRA=new ThreadLocal<>();

    private static final class ExtraMove
    {
        final MOB mover, exempt;
        final boolean safe;

        ExtraMove(final MOB mover, final MOB exempt, final boolean safe)
        { this.mover=mover; this.exempt=exempt; this.safe=safe; }
    }

    private static boolean extra(final MOB mob)
    { return EXTRA.get()!=null && EXTRA.get().mover==mob; }

    private Crownfall5eMovement() {}

    static final class Allowance
    {
        private int spent, dashes;
        private boolean disengaged, moved, speedLocked;
        synchronized int remaining(final int speed) { return speedLocked?0:Math.max(0,(1+dashes)*speed-spent); }
        private long sequence;
        synchronized long sequence() { return sequence; }
        synchronized boolean moved() { return moved; }
        synchronized int feetSpent() { return spent; }
        synchronized boolean speedLocked() { return speedLocked; }
        synchronized void markMoved() { moved=true; sequence++; }
        synchronized boolean lockSpeed()
        {
            if(moved) return false;
            speedLocked=true;
            return true;
        }
        synchronized boolean spend(final int speed, final int feet)
        {
            if(feet<0 || remaining(speed)<feet) return false;
            spent+=feet;
            return true;
        }
        synchronized void dash() { dashes++; }
        synchronized void disengage() { disengaged=true; }
        synchronized boolean disengaged() { return disengaged; }
    }

    public static String status(final MOB mob)
    {
        final Allowance move=Crownfall5eInitiative.movement(mob);
        return move==null ? "Movement is available on your Crownfall turn."
            : "Movement: "+move.remaining(Crownfall5eSlowEffect2024.speed(mob))+" feet remaining.";
    }

    public static String action(final MOB mob, final boolean dash, final boolean bonus)
    {
        if(!Crownfall5eInitiative.enrolled(mob)) return "Join initiative to use "+(dash?"Dash.":"Disengage.");
        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,
            bonus?Crownfall5eInitiative.Cost.BONUS:Crownfall5eInitiative.Cost.ACTION,true))
        {
            if(use==null || !addAction(mob,dash)) return null;
            use.spend();
            return dash ? "You Dash. "+status(mob) : "You Disengage for the rest of your turn.";
        }
    }

    static boolean addAction(final MOB mob, final boolean dash)
    {
        final Allowance move=Crownfall5eInitiative.movement(mob);
        if(move==null) return false;
        if(dash) move.dash();
        else move.disengage();
        return true;
    }

    static boolean dashAndDisengage(final MOB mob)
    {
        final Allowance move=Crownfall5eInitiative.movement(mob);
        if(move==null) return false;
        move.dash();
        move.disengage();
        return true;
    }

    static boolean aberrantEscape(final MOB mob)
    {
        final Allowance move=Crownfall5eInitiative.movement(mob);
        if(move!=null) return move.spend(Crownfall5eSlowEffect2024.speed(mob),5);
        if(mob.curState().getMovement()<5) return false;
        mob.curState().adjMovement(-5,mob.maxState());
        return true;
    }

    private static int stepCost(final MOB mob)
    {
        return (Crownfall5eMobTopple2024.prone(mob)?2*STEP:STEP)+(Crownfall5eShadowMonk2024.phasedStep(mob)?STEP:0);
    }

    public static boolean canStep(final MOB mob)
    {
        if(!Crownfall5eInitiative.enrolled(mob)) return true;
        if(!Crownfall5eInitiative.allowAction(mob)) return false;
        final Allowance move=Crownfall5eInitiative.movement(mob);
        if(move!=null && !move.speedLocked() && movementAllowed(mob,false) && mob.riding()==null && (!(mob instanceof Rideable) || ((Rideable)mob).numRiders()==0)
        && CMLib.flags().isAliveAwakeMobile(mob,true)
        && (POUNCING.get()==mob || WITHDRAWING.get()==mob || move.remaining(Crownfall5eSlowEffect2024.speed(mob))>=stepCost(mob))) return true;
        mob.tell("You cannot move or have insufficient movement remaining.");
        return false;
    }

    public static boolean stand(final MOB mob, final int speed)
    {
        if(!Crownfall5eInitiative.allowAction(mob)) return false;
        final Allowance move=Crownfall5eInitiative.movement(mob);
        if(move==null || !movementAllowed(mob,false) || speed<=0 || !move.spend(speed,speed/2)) return false;
        move.markMoved();
        return movementAllowed(mob,true);
    }

    public static boolean canChangeRange(final MOB mob, final boolean retreat)
    {
        final MOB opponent=mob.getVictim();
        if(mob.location()==null || opponent==null || opponent.location()!=mob.location()
        || (!extra(mob) && !Crownfall5eInitiative.enrolled(opponent))) return false;
        if(!retreat && (Crownfall5ePaladin2024.cannotApproach(mob,opponent) || Crownfall5eBerserker2024.cannotApproach(mob,opponent)))
        {
            mob.tell("You are Frightened and cannot willingly approach that foe.");
            return false;
        }
        final int range=mob.rangeToTarget();
        return range>=0 && (retreat ? range<mob.location().maxRange() : range>0)
            && (extra(mob)?extraMoveAllowed(mob):canStep(mob));
    }

    private static boolean extraMoveAllowed(final MOB mob)
    {
        final Allowance move=Crownfall5eInitiative.movement(mob);
        return mob.riding()==null && (!(mob instanceof Rideable) || ((Rideable)mob).numRiders()==0)
            && !Crownfall5eConditions.incapacitated(mob) && CMLib.flags().isAliveAwakeMobile(mob,true)
            && (move==null || (!move.speedLocked() && movementAllowed(mob,false)))
            && Crownfall5eSlowEffect2024.speed(mob)>=2*stepCost(mob);
    }

    /** Call only after native room/exit approvals and before the actual movement. */
    public static boolean moveStep(final MOB mob, final boolean retreat, final boolean leavesRoom)
    {
        if(!leavesRoom && extra(mob))
        {
            if(!canChangeRange(mob,retreat)) return false;
            final ExtraMove extra=EXTRA.get();
            if(retreat && !extra.safe)
            {
                final Room room=mob.location();
                final MOB victim=mob.getVictim();
                final int range=mob.rangeToTarget();
                provoke(mob,false,extra.exempt);
                if(mob.location()!=room || mob.getVictim()!=victim || mob.rangeToTarget()!=range || !extraMoveAllowed(mob)) return false;
            }
            final Allowance move=Crownfall5eInitiative.movement(mob);
            if(move==null) return true;
            if(!movementAllowed(mob,true)) return false;
            move.markMoved();
            return true;
        }
        if(!Crownfall5eInitiative.enrolled(mob)) return true;
        if(!(leavesRoom?canStep(mob):canChangeRange(mob,retreat))) return false;
        final Allowance move=Crownfall5eInitiative.movement(mob);
        if(move==null) return false;
        final Room room=mob.location();
        final MOB victim=mob.getVictim();
        final int range=mob.rangeToTarget();
        if((leavesRoom || retreat) && !move.disengaged() && WITHDRAWING.get()!=mob)
            provoke(mob,leavesRoom,null);
        if(mob.amDead() || mob.amDestroyed() || mob.location()!=room || Crownfall5eInitiative.movement(mob)!=move
        || !CMLib.flags().isAliveAwakeMobile(mob,true)) return false;
        if(!leavesRoom && (victim!=mob.getVictim() || range!=mob.rangeToTarget())) return false;
        if(POUNCING.get()==mob || WITHDRAWING.get()==mob || move.spend(Crownfall5eSlowEffect2024.speed(mob),stepCost(mob)))
        {
            move.markMoved();
            final boolean allowed=movementAllowed(mob,true);
            if(allowed && !leavesRoom) Crownfall5eBattleMaster.moved(mob);
            return allowed;
        }
        mob.tell("You have insufficient movement remaining.");
        return false;
    }

    public static String changeRange(final MOB mob, final boolean retreat, final int steps)
    {
        if(!Crownfall5eInitiative.enrolled(mob)) return "Join initiative to track movement.";
        if(!Crownfall5eInitiative.allowAction(mob)) return null;
        final int moved=changeRangeSteps(mob,retreat,steps);
        return moved==0 ? "You did not change combat range."
            : "You move "+(moved*STEP)+" feet. "+status(mob);
    }

    private static int changeRangeSteps(final MOB mob, final boolean retreat, final int steps)
    {
        int moved=0;
        for(int i=0;i<steps && canChangeRange(mob,retreat);i++)
        {
            final Room room=mob.location();
            final int range=mob.rangeToTarget();
            final CMMsg msg=CMClass.getMsg(mob,mob.getVictim(),retreat?CMMsg.MSG_RETREAT:CMMsg.MSG_ADVANCE,
                retreat?"<S-NAME> retreat(s) from <T-NAMESELF>.":"<S-NAME> advance(s) toward <T-NAMESELF>.");
            if(!room.okMessage(mob,msg)) break;
            room.send(mob,msg);
            if(mob.location()!=room || mob.rangeToTarget()!=range+(retreat?1:-1)) break;
            moved++;
        }
        return moved;
    }

    static int athleteShift(final MOB mob, final boolean retreat, final int steps)
    {
        return extraShift(mob,retreat,steps,null,true);
    }

    static int maneuverShift(final MOB mob, final MOB exempt)
    {
        return extraShift(mob,true,Integer.MAX_VALUE,exempt,false);
    }

    private static int extraShift(final MOB mob, final boolean retreat, final int steps, final MOB exempt, final boolean safe)
    {
        final ExtraMove previous=EXTRA.get();
        EXTRA.set(new ExtraMove(mob,exempt,safe));
        try
        {
            final int capped=Math.min(steps,Crownfall5eSlowEffect2024.speed(mob)/(2*stepCost(mob)));
            return changeRangeSteps(mob,retreat,capped)*STEP;
        }
        finally
        {
            if(previous==null) EXTRA.remove();
            else EXTRA.set(previous);
        }
    }

    static boolean switchPlaces(final MOB mob, final MOB ally)
    {
        final Room room=mob.location();
        final Allowance move=Crownfall5eInitiative.movement(mob);
        final MOB anchor=mob.getVictim();
        if(room==null || move==null || anchor==null || ally.getVictim()!=anchor || ally.location()!=room
            || anchor.location()!=room || mob.riding()!=null || ally.riding()!=null || !movementAllowed(mob,false)) return false;
        final int first=mob.rangeToTarget(), second=ally.rangeToTarget();
        final int speed=Crownfall5eSlowEffect2024.speed(mob);
        if(first<0 || second<0 || Math.abs(first-second)>1 || move.remaining(speed)<STEP) return false;
        final CMMsg swap=CMClass.getMsg(mob,ally,null,CMMsg.MSG_OK_VISUAL,"<S-NAME> switch(es) positions with <T-NAMESELF>.");
        if(!room.okMessage(mob,swap) || mob.location()!=room || ally.location()!=room || anchor.location()!=room
            || mob.getVictim()!=anchor || ally.getVictim()!=anchor || mob.rangeToTarget()!=first || ally.rangeToTarget()!=second
            || Crownfall5eInitiative.movement(mob)!=move || !movementAllowed(mob,false) || !move.spend(speed,STEP)) return false;
        movementAllowed(mob,true);
        move.markMoved();
        mob.setRangeToTarget(second);
        ally.setRangeToTarget(first);
        if(anchor.getVictim()==mob) anchor.setRangeToTarget(second);
        if(anchor.getVictim()==ally) anchor.setRangeToTarget(first);
        mob.recoverPhyStats(); ally.recoverPhyStats(); anchor.recoverPhyStats();
        room.send(mob,swap);
        return true;
    }

    private static boolean movementAllowed(final MOB mob, final boolean record)
    {
        return !Crownfall5eConditions.incapacitated(mob) && Crownfall5eInitiative.movementAllowed(mob,record,
            Crownfall5eMartialConditions.dazedThisTurn(mob) || Crownfall5ePaladin2024.abjured(mob));
    }

    static int withdrawSteps(final MOB mob, final int requested)
    {
        final Allowance move=Crownfall5eInitiative.movement(mob);
        return move==null || move.speedLocked()?0:Math.min(requested,Crownfall5eSlowEffect2024.speed(mob)/(2*stepCost(mob)));
    }

    static void withdraw(final MOB mob, final int requested)
    {
        final int steps=withdrawSteps(mob,requested);
        if(steps<=0) return;
        WITHDRAWING.set(mob);
        try { mob.tell(changeRange(mob,true,steps)); }
        finally { WITHDRAWING.remove(); }
    }

    public static String pounce(final MOB mob, final boolean retreat, final int requested)
    {
        if(Crownfall5eBarbarian2024.level(mob)<7 || !Crownfall5eInitiative.enrolled(mob))
            return "Instinctive Pounce requires Barbarian level 7 in initiative.";
        final int steps=Math.min(requested,Crownfall5eSlowEffect2024.speed(mob)/(2*stepCost(mob)));
        if(steps<=0) return "You do not have enough Speed to pounce.";
        if(Crownfall5eActiveFeatures.isRaging(mob)) return "Instinctive Pounce is part of entering Rage.";
        POUNCING.set(mob);
        try
        {
            if(!canChangeRange(mob,retreat)) return "Choose a reachable combat range to pounce.";
            final String result=Crownfall5eActiveFeatures.activateRage(mob);
            return Crownfall5eActiveFeatures.isRaging(mob)?result+" Instinctive Pounce. "+changeRange(mob,retreat,steps):result;
        }
        finally { POUNCING.remove(); }
    }

    public static boolean melee(final Item weapon)
    {
        return !(weapon instanceof Weapon) || (((Weapon)weapon).weaponClassification()!=Weapon.CLASS_RANGED
            && ((Weapon)weapon).weaponClassification()!=Weapon.CLASS_THROWN);
    }

    public static int reach(final Item weapon)
    {
        if(weapon==null) return 0;
        switch(Crownfall5eMasteryChoices2024.canonical(weapon.ID()))
        {
        case "GLAIVE": case "HALBERD": case "LANCE": case "PIKE": case "WHIP": return 1;
        default: return 0;
        }
    }

    public static int reach(final MOB mob, final Item weapon)
    {
        return reach(weapon)+Crownfall5eWorldTree2024.reachBonus(mob,weapon)+Crownfall5eElements2024.reachBonus(mob,weapon);
    }

    static boolean crossesReach(final int current, final int reach, final boolean leavesRoom)
    {
        return current>=0 && current<=reach && (leavesRoom || current+1>reach);
    }

    public static boolean isOpportunity(final MOB attacker, final MOB target)
    {
        final CMMsg msg=OPPORTUNITY.get();
        return msg!=null && msg.source()==attacker && msg.target()==target;
    }

    private static void provoke(final MOB mover, final boolean leavesRoom, final MOB exempt)
    {
        final Room room=mover.location();
        final Set<MOB> allies=mover.getGroupMembers(new HashSet<MOB>());
        for(final MOB attacker:Crownfall5eInitiative.opponentsInRoom(mover))
        {
            if(mover.amDead() || mover.location()!=room) return;
            if(attacker==exempt || allies.contains(attacker) || attacker.location()!=room || !attacker.mayPhysicallyAttack(mover)
            || !CMLib.flags().canBeSeenBy(mover,attacker) || Crownfall5eInitiative.opportunitySuppressed(attacker)) continue;
            final Item wielded=attacker.fetchWieldedItem();
            final Item held=attacker.fetchHeldItem();
            final Item weapon=wielded!=null && melee(wielded) ? wielded
                : held instanceof Weapon && melee(held) ? held : null;
            if(!crossesReach(Crownfall5eMobTopple2024.range(attacker,mover),reach(attacker,weapon),leavesRoom)) continue;
            try(final Crownfall5eInitiative.Use reaction=Crownfall5eInitiative.reserve(attacker,Crownfall5eInitiative.Cost.REACTION,false))
            {
                if(reaction==null || !reaction.managed()) continue;
                final CMMsg attack=CMClass.getMsg(attacker,mover,weapon,CMMsg.MSG_WEAPONATTACK,null);
                final CMMsg previous=OPPORTUNITY.get();
                OPPORTUNITY.set(attack);
                try
                {
                    if(!room.okMessage(attacker,attack) || attack.targetMinor()!=CMMsg.TYP_WEAPONATTACK
                    || mover.location()!=room || attacker.location()!=room) continue;
                    reaction.spend();
                    attacker.tell("You make an opportunity attack against "+mover.name(attacker)+".");
                    mover.tell(attacker.name(mover)+" makes an opportunity attack against you.");
                    room.send(attacker,attack);
                }
                finally
                {
                    if(previous==null) OPPORTUNITY.remove();
                    else OPPORTUNITY.set(previous);
                }
            }
        }
    }
}
