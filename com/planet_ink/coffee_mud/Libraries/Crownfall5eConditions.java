package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.Common.interfaces.PhyStats;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMProps;

/** Crownfall's temporary HP and zero-HP state, using native current HP. */
public final class Crownfall5eConditions
{
    private static final Map<MOB,State> STATES=new WeakHashMap<MOB,State>();
    private static final String SNAPSHOT="CROWNFALL5E_HEALTH_V1:";

    enum Outcome { CONTINUE, STABLE, REVIVED, DEAD }

    static final class State
    {
        int temporary, successes, failures;
        private Object temporarySource;
        boolean downed, stable, deathPending;
        long recoverAt, lastTurn, nextSaveAt;
        WeakReference<MOB> attacker;

        void offer(final int amount) { offer(amount,null); }

        boolean offer(final int amount, final Object source)
        {
            if(amount<temporary || (amount==temporary && (temporarySource==null || source!=null))) return false;
            temporary=amount;
            temporarySource=source;
            return true;
        }

        void clearTemporary()
        {
            temporary=0;
            temporarySource=null;
        }

        void clearTemporary(final Object source)
        {
            if(source!=null && temporarySource==source) clearTemporary();
        }

        int persistentTemporary() { return temporarySource==null?temporary:0; }

        int absorb(final int amount)
        {
            final int absorbed=Math.min(temporary,amount);
            temporary-=absorbed;
            if(temporary==0) temporarySource=null;
            return amount-absorbed;
        }

        Outcome roll(final int die) { return roll(die,0); }

        Outcome roll(final int die, final int modifier) { return roll(die,modifier,false); }

        Outcome roll(final int die, final int modifier, final boolean defyDeath)
        {
            if(die>=Crownfall5eChampion2024.revivalThreshold(defyDeath)) return Outcome.REVIVED;
            if(die==1) return fail(2);
            if(die+modifier<10) return fail(1);
            if(++successes<3) return Outcome.CONTINUE;
            stabilize();
            return Outcome.STABLE;
        }

        Outcome fail(final int count)
        {
            stable=false;
            failures+=count;
            deathPending=failures>=3;
            return deathPending?Outcome.DEAD:Outcome.CONTINUE;
        }

        void stabilize()
        {
            stable=true;
            successes=0;
            failures=0;
        }

        void regainHP()
        {
            downed=stable=deathPending=false;
            successes=failures=0;
            attacker=null;
        }
    }

    static final class Damage
    {
        final int lostHP;
        final boolean collapsed, death, downedHit;

        Damage(final int lostHP, final boolean collapsed, final boolean death, final boolean downedHit)
        {
            this.lostHP=lostHP;
            this.collapsed=collapsed;
            this.death=death;
            this.downedHit=downedHit;
        }
    }

    private Crownfall5eConditions() {}

    private static synchronized State state(final MOB mob, final boolean create)
    {
        if(!create && STATES.isEmpty()) return null;
        return create?STATES.computeIfAbsent(mob,key->new State()):STATES.get(mob);
    }

    static boolean massive(final int hp, final int damage, final int maximum)
    {
        return maximum<=0 || (long)damage-hp>=maximum;
    }

    public static boolean downed(final MOB mob)
    {
        if(mob==null) return false;
        final State state=state(mob,false);
        if(state==null) return false;
        synchronized(mob.curState()) { return state.downed && mob.curState().getHitPoints()==0; }
    }

    public static boolean incapacitated(final MOB mob)
    {
        return mob.amDead() || mob.amDestroyed() || Crownfall5eFiend2024.banished(mob) || Crownfall5eWildSurges.incapacitated(mob) || downed(mob) || Crownfall5eMartialConditions.incapacitated(mob) || Crownfall5eCleric2024.turned(mob)
            || (mob.phyStats().disposition()&PhyStats.IS_SLEEPING)!=0
            || (mob.phyStats().sensesMask()&PhyStats.CAN_NOT_MOVE)!=0;
    }

    public static int temporary(final MOB mob)
    {
        final State state=state(mob,false);
        if(state==null) return 0;
        synchronized(mob.curState()) { return state.temporary; }
    }

    public static void offerTemporary(final MOB mob, final int amount) { offerTemporary(mob,amount,null); }

    static boolean offerTemporary(final MOB mob, final int amount, final Object source)
    {
        if(amount<=0 || mob.amDead() || mob.amDestroyed()) return false;
        synchronized(mob.curState()) { return state(mob,true).offer(amount,source); }
    }

    static void clearTemporary(final MOB mob, final Object source)
    {
        final State state=state(mob,false);
        if(state!=null) synchronized(mob.curState()) { state.clearTemporary(source); }
    }

    public static void longRest(final MOB mob)
    {
        final State state=state(mob,false);
        if(state!=null)
            synchronized(mob.curState()) { state.clearTemporary(); }
    }

    public static boolean isSnapshot(final Tattoo tattoo)
    {
        return tattoo.getTattooName().startsWith(SNAPSHOT);
    }

    public static String savedHealth(final MOB mob)
    {
        if(mob.playerStats()==null) return null;
        final Tattoo old=Crownfall5eCharacterData.findByName(mob,SNAPSHOT);
        if(old!=null) return old.getTattooName(); // An offline MOB can be saved before login restores it.
        if(mob.amDead() || Crownfall5eCharacterData.load(mob).characterClass==null) return null;
        synchronized(mob.curState())
        {
            final State state=state(mob,false);
            final int hp=mob.curState().getHitPoints();
            final boolean down=hp==0 && state!=null && state.downed && !state.deathPending;
            if(hp<=0 && !down) return null; // Let CoffeeMud place players after native death.
            return SNAPSHOT+hp+":"+(state==null?0:state.persistentTemporary())+":"
                +(down?(state.stable?2:1):0)+":"+(down?state.successes:0)+":"+(down?state.failures:0)
                +":"+(down && state.stable?state.recoverAt:0);
        }
    }

    /** Persist the same health snapshot used by the normal player save. */
    static void checkpoint(final MOB mob, final boolean leaving)
    {
        if(mob.playerStats()==null || !mob.playerStats().isSavable()) return;
        synchronized(mob)
        {
            final String snapshot=savedHealth(mob);
            final boolean attached=snapshot!=null && Crownfall5eCharacterData.findByName(mob,SNAPSHOT)==null;
            if(attached) mob.addTattoo(snapshot);
            try { CMLib.database().DBUpdatePlayerMOBOnly(mob); }
            finally
            {
                if(attached && !leaving) mob.delTattoo(snapshot);
            }
        }
    }

    public static void rememberForReconnect(final MOB mob)
    {
        if(mob.playerStats()!=null && mob.session()!=null
        && Crownfall5eCharacterData.load(mob).characterClass!=null)
            checkpoint(mob,true);
    }

    public static void restoreAfterLogin(final MOB mob)
    {
        if(mob.playerStats()==null || mob.session()==null) return;
        final Tattoo tag=Crownfall5eCharacterData.findByName(mob,SNAPSHOT);
        if(tag==null || !mob.delTattoo(tag.getTattooName())) return;
        final String[] parts=tag.getTattooName().substring(SNAPSHOT.length()).split(":");
        if(parts.length!=6) return;
        try
        {
            final int hp=Integer.parseInt(parts[0]), temp=Integer.parseInt(parts[1]), phase=Integer.parseInt(parts[2]);
            final int successes=Integer.parseInt(parts[3]), failures=Integer.parseInt(parts[4]);
            final long recoverAt=Long.parseLong(parts[5]);
            if(hp<0 || temp<0 || phase<0 || phase>2 || (hp==0)!=(phase!=0)
            || successes<0 || successes>2 || failures<0 || failures>2 || recoverAt<0) return;
            synchronized(mob.curState())
            {
                final State state=state(mob,true);
                state.regainHP();
                state.clearTemporary();
                state.offer(temp);
                state.downed=phase!=0;
                state.stable=phase==2;
                state.successes=successes;
                state.failures=failures;
                state.recoverAt=recoverAt;
                state.lastTurn=0;
                state.nextSaveAt=System.nanoTime()+Crownfall5eActionTiming2024.ROUND_NANOS;
                mob.curState().setHitPoints(Math.min(hp,mob.maxState().getHitPoints()));
            }
        }
        catch(final NumberFormatException ignored) { }
    }

    static boolean awaitingLoginRestore(final MOB mob)
    {
        return Crownfall5eCharacterData.findByName(mob,SNAPSHOT)!=null;
    }

    static void death(final MOB mob)
    {
        synchronized(Crownfall5eConditions.class) { STATES.remove(mob); }
        final Tattoo tag=Crownfall5eCharacterData.findByName(mob,SNAPSHOT);
        if(tag!=null) mob.delTattoo(tag.getTattooName());
    }

    static Damage applyDamage(final MOB target, final MOB attacker, final int amount, final boolean critical)
    {
        final long turn=Crownfall5eInitiative.ownedTurn(target);
        final boolean eligible=turn!=0 && !target.isMonster() && Crownfall5eCharacterData.load(target).characterClass!=null;
        final int relentless=Crownfall5eActiveFeatures.isRaging(target)?Crownfall5eBarbarian2024.level(target):0;
        synchronized(target.curState())
        {
            State state=state(target,false);
            final int hp=target.curState().getHitPoints();
            final int maximum=target.maxState().getHitPoints();
            if(state!=null && hp>0 && state.downed) state.regainHP();
            if(amount<=0 || target.amDead() || (state!=null && state.deathPending))
                return new Damage(0,false,false,false);
            final int remainder=state==null?amount:state.absorb(amount);
            if(hp<=0)
            {
                if(state==null || !state.downed) return new Damage(0,false,false,false);
                state.attacker=new WeakReference<MOB>(attacker);
                if(massive(0,remainder,maximum)) state.deathPending=true;
                else state.fail(critical?2:1);
                return new Damage(0,false,state.deathPending,true);
            }
            if(remainder==0) return new Damage(0,false,false,false);
            if(remainder>=hp)
            {
                int recovered=Crownfall5eZealot2024.revivify(target);
                if(recovered==0 && relentless>=11 && !massive(hp,remainder,maximum))
                    recovered=Crownfall5eBarbarian2024.relentlessHP(target,relentless);
                if(recovered>0)
                {
                    target.curState().setHitPoints(Math.min(maximum,recovered));
                    return new Damage(hp,false,false,false);
                }
            }
            target.curState().adjHitPoints(-remainder,target.maxState());
            final int lost=Math.min(hp,remainder);
            if(target.curState().getHitPoints()>0) return new Damage(lost,false,false,false);
            if(!eligible) return new Damage(lost,false,true,false);
            if(state==null) state=state(target,true);
            state.downed=true;
            state.deathPending=massive(hp,remainder,maximum);
            state.attacker=new WeakReference<MOB>(attacker);
            state.lastTurn=Math.max(0L,turn);
            state.nextSaveAt=System.nanoTime()+Crownfall5eActionTiming2024.ROUND_NANOS;
            return new Damage(lost,!state.deathPending,state.deathPending,false);
        }
    }

    private static long recoveryDeadline()
    {
        return System.currentTimeMillis()+CMLib.dice().roll(1,4,0)*(long)CMProps.getMillisPerMudHour();
    }

    /** Save at the start of a new owned turn, or on native ticks after initiative ends. */
    static void tick(final MOB mob, final long ownedTurn)
    {
        final State state=state(mob,false);
        if(state==null || (mob.playerStats()!=null && awaitingLoginRestore(mob))) return;
        final long saveDeadline;
        synchronized(mob.curState())
        {
            if(!state.downed || state.deathPending || mob.amDead()) return;
            if(mob.curState().getHitPoints()>0)
            {
                state.regainHP();
                return;
            }
            if(state.stable)
            {
                if(System.currentTimeMillis()<state.recoverAt) return;
                saveDeadline=0;
            }
            else
            {
                if(ownedTurn<0 || (ownedTurn>0 ? state.lastTurn==ownedTurn : System.nanoTime()-state.nextSaveAt<0)) return;
                state.lastTurn=ownedTurn;
                saveDeadline=System.nanoTime()+Crownfall5eActionTiming2024.ROUND_NANOS;
                state.nextSaveAt=saveDeadline;
            }
        }
        if(saveDeadline!=0 && Crownfall5eCelestial2024.interceptDeathSave(mob)) return;
        final boolean defyDeath=saveDeadline!=0 && Crownfall5eChampion2024.defyDeath(mob);
        final Crownfall5eWildMagic2024.Roll roll=saveDeadline==0?new Crownfall5eWildMagic2024.Roll(0,0)
            :Crownfall5eWildMagic2024.roll(mob,Crownfall5eDiviner2024.Test.SAVE,defyDeath || Crownfall5eZealot2024.inspired(mob),false,null);
        final int die=roll.natural;
        final Outcome outcome;
        final MOB attacker;
        synchronized(mob.curState())
        {
            if(!state.downed || state.deathPending || mob.amDead() || mob.curState().getHitPoints()>0) return;
            if(die==0 ? !state.stable : (state.stable || state.nextSaveAt!=saveDeadline)) return;
            outcome=die==0?Outcome.REVIVED:state.roll(die,roll.modifier,defyDeath);
            attacker=state.attacker==null?null:state.attacker.get();
            if(outcome==Outcome.STABLE) state.recoverAt=recoveryDeadline();
            if(outcome==Outcome.REVIVED)
            {
                mob.curState().setHitPoints(1);
                state.regainHP();
            }
        }
        if(die>0) mob.tell("Death save: "+die+". "+status(mob));
        if(outcome==Outcome.REVIVED) mob.tell("You regain 1 HP and wake up.");
        if(outcome==Outcome.DEAD) CMLib.combat().postDeath(attacker,mob,null);
    }

    public static void healed(final MOB mob)
    {
        final State state=state(mob,false);
        if(state==null) return;
        synchronized(mob.curState())
        {
            if(!state.downed || mob.curState().getHitPoints()<=0 || state.deathPending) return;
            state.regainHP();
        }
        mob.tell("You regain consciousness.");
    }

    static void heal(final MOB mob, final int amount) { healAmount(mob,amount); }

    static int healAmount(final MOB mob, final int amount)
    {
        final int restored;
        synchronized(mob.curState())
        {
            final State state=state(mob,false);
            if(amount<=0 || mob.amDead() || (state!=null && state.deathPending)) return 0;
            final int before=mob.curState().getHitPoints();
            mob.curState().adjHitPoints(amount,mob.maxState());
            restored=mob.curState().getHitPoints()-before;
        }
        healed(mob);
        return restored;
    }

    static boolean searingRecovery(final MOB mob, final int hp)
    {
        synchronized(mob.curState())
        {
            final State state=state(mob,false);
            if(state==null || !state.downed || state.stable || state.deathPending || mob.amDead()
                || mob.curState().getHitPoints()!=0) return false;
            mob.curState().setHitPoints(hp);
            state.regainHP();
            return true;
        }
    }

    public static String status(final MOB mob)
    {
        final State state=state(mob,false);
        if(state==null) return "Temporary HP: 0.";
        synchronized(mob.curState())
        {
            final String health="Temporary HP: "+state.temporary+".";
            if(!state.downed) return health;
            if(state.deathPending) return "Death saves failed. "+health;
            return (state.stable?"Stable at 0 HP.":"Unconscious at 0 HP. Death saves: "+state.successes+" successes, "+state.failures+" failures.")
                +" "+health;
        }
    }

    public static String firstAid(final MOB actor, final MOB target)
    {
        if(target==null || actor==target || actor.location()==null || actor.location()!=target.location()
        || !CMLib.flags().canBeSeenBy(target,actor) || Crownfall5eMobTopple2024.range(actor,target)>0
        || !canStabilize(target)) return "Choose a nearby unconscious creature that needs stabilization.";
        if(incapacitated(actor)) return "You cannot administer first aid while incapacitated.";
        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(actor,Crownfall5eInitiative.Cost.ACTION,true))
        {
            if(use==null) return null;
            if(!canStabilize(target)) return "That creature no longer needs stabilization.";
            final int total=Crownfall5eDiviner2024.roll(actor,Crownfall5eDiviner2024.Test.CHECK,false,false)
                +Crownfall5eCombat.abilityModifier(actor.charStats().getStat(CharStats.STAT_WISDOM));
            use.spend();
            if(!stabilize(target,total)) return "First aid fails (Medicine "+total+" vs DC 10).";
            target.tell(actor.name(target)+" stabilizes you at 0 HP.");
            return "You stabilize "+target.name(actor)+" (Medicine "+total+" vs DC 10).";
        }
    }

    static boolean stabilize(final MOB mob, final int total)
    {
        final State state=state(mob,false);
        if(state==null || total<10) return false;
        synchronized(mob.curState())
        {
            if(!state.downed || state.stable || state.deathPending || mob.curState().getHitPoints()>0) return false;
            state.stabilize();
            state.recoverAt=recoveryDeadline();
            return true;
        }
    }

    static boolean canStabilize(final MOB mob)
    {
        final State state=state(mob,false);
        if(state==null) return false;
        synchronized(mob.curState()) { return state.downed && !state.stable && !state.deathPending && mob.curState().getHitPoints()==0; }
    }
}
