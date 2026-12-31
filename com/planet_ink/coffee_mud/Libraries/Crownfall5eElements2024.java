package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eDraconic2024.Element;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.interfaces.Tickable;

/** 2024 Warrior of the Elements combat and movement features. */
public final class Crownfall5eElements2024
{
    private static final String ATTUNEMENT="CrownfallElementalAttunement";
    private static final String TYPES="ACID, COLD, FIRE, LIGHTNING, or THUNDER";
    private static final Map<MOB,State> STATES=new WeakHashMap<>();

    private static final class State
    {
        volatile long expiry;
        volatile int level;
        Element strike=Element.FIRE, resistance=Element.FIRE, stride=Element.FIRE;
        int push;
        Set<String> strideTargets=Collections.emptySet();
        boolean empowered=true;
        long empoweredTurn, strideTurn;
        Element activeStride;
        Set<String> activeTargets=Collections.emptySet();
        final Set<MOB> crossed=Collections.newSetFromMap(new WeakHashMap<MOB,Boolean>());
    }

    private Crownfall5eElements2024() {}

    private static synchronized State state(final MOB monk, final boolean create)
    {
        return create?STATES.computeIfAbsent(monk,key->new State()):STATES.get(monk);
    }

    static int level(final MOB monk)
    {
        if(monk==null || !"FOUR_ELEMENTS".equals(Crownfall5eSubclasses.selected(monk))) return 0;
        return Crownfall5eMonk2024.level(monk);
    }

    static Element element(final String value)
    {
        final Element element=Element.parse(value);
        return element==Element.POISON?null:element;
    }

    private static boolean active(final State state)
    {
        return state!=null && state.expiry!=0 && System.nanoTime()-state.expiry<0;
    }

    public static boolean locomotion(final MOB monk)
    {
        final State state=state(monk,false);
        return active(state) && state.level>=11;
    }

    public static int reachBonus(final MOB monk, final Item weapon)
    {
        return (weapon==null || (weapon instanceof Weapon && ((Weapon)weapon).weaponClassification()==Weapon.CLASS_NATURAL))
            && active(state(monk,false))?2:0;
    }

    private static long turn(final MOB monk)
    {
        final long owned=Crownfall5eInitiative.ownedTurn(monk);
        return owned==0?-1-Crownfall5eActiveFeatures.round():owned<0?0:owned;
    }

    private static boolean turnStart(final MOB monk)
    {
        return !Crownfall5eInitiative.enrolled(monk) || Crownfall5eInitiative.atTurnStart(monk);
    }

    private static String attune(final MOB monk, final int level, final Element resistance)
    {
        if(!turnStart(monk)) return "Activate Elemental Attunement at the start of your turn.";
        synchronized(monk)
        {
            final State state=state(monk,true);
            if(active(state)) return "Elemental Attunement is already active.";
            if(!Crownfall5eMonk2024.spend(monk,level,1)) return "Elemental Attunement requires one Focus Point.";
            if(resistance!=null) state.resistance=resistance;
            state.level=level;
            state.expiry=System.nanoTime()+600_000_000_000L;
            state.strideTurn=0;
            state.crossed.clear();
            final Ability previous=monk.fetchEffect(ATTUNEMENT);
            if(previous==null)
            {
                final Ability effect=new Attunement();
                effect.setInvoker(monk);
                effect.setSavable(false);
                monk.addEffect(effect);
            }
            monk.recoverPhyStats();
        }
        return "Elemental Attunement extends your unarmed reach for ten minutes.";
    }

    static void incapacitated(final MOB monk)
    {
        if(state(monk,false)==null) return;
        final Ability effect=monk.fetchEffect(ATTUNEMENT);
        if(effect!=null) effect.unInvoke();
    }

    private static final class Attunement extends StdAbility
    {
        @Override public String ID() { return ATTUNEMENT; }
        @Override public String name() { return "Elemental Attunement"; }
        @Override public String displayText() { return "(Elementally Attuned)"; }
        @Override public boolean tick(final Tickable ticking, final int tickID)
        {
            final MOB monk=invoker();
            if(monk==null || !active(state(monk,false)) || monk.amDead() || Crownfall5eConditions.incapacitated(monk)
                || level(monk)<3)
            {
                unInvoke();
                return false;
            }
            return super.tick(ticking,tickID);
        }

        @Override public void unInvoke()
        {
            final MOB monk=invoker();
            final State state=monk==null?null:state(monk,false);
            if(state!=null) state.expiry=0;
            super.unInvoke();
            if(monk!=null) monk.recoverPhyStats();
        }
    }

    static boolean resists(final MOB target, final int type, final int code, final boolean force)
    {
        final State state=state(target,false);
        if(force || !active(state) || state.level<17) return false;
        synchronized(target) { return active(state) && state.resistance.matches(type,code); }
    }

    static final class Strike
    {
        final Element element;
        final int push, empoweredDamage, dc;
        final long claim;

        Strike(final Element element, final int push, final int empoweredDamage, final int dc, final long claim)
        {
            this.element=element;
            this.push=push;
            this.empoweredDamage=empoweredDamage;
            this.dc=dc;
            this.claim=claim;
        }
    }

    static Strike hit(final MOB monk, final boolean critical)
    {
        final State state=state(monk,false);
        if(!active(state)) return null;
        final long turn=turn(monk);
        synchronized(monk)
        {
            if(!active(state)) return null;
            final long claim=state.level>=17 && state.empowered && turn!=0 && state.empoweredTurn!=turn?turn:0;
            if(claim!=0) state.empoweredTurn=claim;
            final int bonus=claim==0?0:CMLib.dice().roll(critical?2:1,Crownfall5eMonkRules2024.die(state.level),0);
            return new Strike(state.strike,state.push,bonus,Crownfall5eMonk2024.focusDC(monk,state.level),claim);
        }
    }

    static void completeStrike(final MOB monk, final MOB target, final Strike strike, final boolean landed, final int damage)
    {
        if(strike==null) return;
        if(!landed)
        {
            if(strike.claim!=0)
            {
                synchronized(monk)
                {
                    final State state=state(monk,false);
                    if(state!=null && state.empoweredTurn==strike.claim) state.empoweredTurn=0;
                }
            }
            return;
        }
        if(strike.empoweredDamage>0)
            monk.tell("Empowered Strikes adds "+strike.empoweredDamage+" damage to your unarmed hit.");
        final Room room=monk.location();
        if(strike.element==null || strike.push==0 || damage<=0 || room==null || target.amDead() || target.location()!=room) return;
        if(Crownfall5eSpellcasting.rollSpellSave(target,SavingThrow.STRENGTH,strike.dc)<strike.dc)
            Crownfall5ePsiMotion.shift(monk,target,strike.push,room.maxRange(),"Elemental Strikes");
    }

    private static boolean within(final Room room, final MOB from, final MOB to, final int steps)
    {
        if(to==null || to.amDead() || to.amDestroyed() || to.location()!=room || from.location()!=room) return false;
        if(from==to) return true;
        final int range=Crownfall5eMobTopple2024.range(from,to);
        return range<0?room.maxRange()<=steps:range<=steps;
    }

    private static String burst(final MOB monk, final int level, final Element element, final String center)
    {
        if(level<6) return "Elemental Burst requires Monk level 6.";
        if(element==null) return "Choose "+TYPES+".";
        final Room room=monk.location();
        if(room==null) return "Choose a point for Elemental Burst.";
        final MOB anchor=center.isEmpty() || center.equalsIgnoreCase("SELF")?monk:room.fetchInhabitant(center);
        if(!within(room,monk,anchor,24) || (anchor!=monk && !CMLib.flags().canBeSeenBy(anchor,monk)))
            return "Choose a visible point within 120 feet.";
        try(final Use action=Crownfall5eInitiative.reserve(monk,Cost.MAGIC,true))
        {
            if(action==null) return null;
            final CMMsg message=CMClass.getMsg(monk,anchor,null,CMMsg.MSG_OK_VISUAL|CMMsg.MASK_MAGIC,
                "<S-NAME> unleash(es) an Elemental Burst of "+element.name().toLowerCase(Locale.ROOT)+".");
            if(!room.okMessage(monk,message) || !within(room,monk,anchor,24)) return "Something blocks Elemental Burst.";
            if(!Crownfall5eMonk2024.spend(monk,level,2)) return "Elemental Burst requires two Focus Points.";
            action.spend();
            final List<MOB> targets=new ArrayList<>();
            for(int i=0;i<room.numInhabitants();i++)
            {
                final MOB target=room.fetchInhabitant(i);
                if(within(room,anchor,target,4) && (target==monk || monk.mayIFight(target))) targets.add(target);
            }
            room.send(monk,message);
            final int raw=CMLib.dice().roll(3,Crownfall5eMonkRules2024.die(level),0);
            final int dc=Crownfall5eMonk2024.focusDC(monk,level);
            for(final MOB target:targets)
            {
                if(target.amDead() || target.location()!=room) continue;
                final boolean saved=Crownfall5eSpellcasting.rollSpellSave(target,SavingThrow.DEXTERITY,dc)>=dc;
                damage(monk,target,element,Crownfall5eSpellcasting.dexterityHalfDamage(raw,saved,Crownfall5eMonkDefense.hasEvasion(target)),
                    "Elemental Burst");
            }
            return "Elemental Burst expends two Focus Points.";
        }
    }

    private static void damage(final MOB monk, final MOB target, final Element element, final int amount, final String feature)
    {
        if(amount>0) CMLib.combat().postDamage(monk,target,null,amount,CMMsg.MASK_MALICIOUS|element.message,element.weapon,
            feature+" <DAMAGE> <T-NAMESELF> with "+element.name().toLowerCase(Locale.ROOT)+".");
    }

    static void stepOfTheWind(final MOB monk)
    {
        final State state=state(monk,false);
        if(!active(state) || state.level<17) return;
        final long turn=turn(monk);
        if(turn==0) return;
        synchronized(monk)
        {
            state.strideTurn=turn;
            state.activeStride=state.stride;
            state.activeTargets=state.strideTargets;
            state.crossed.clear();
        }
    }

    public static int speedBonus(final MOB monk)
    {
        final State state=state(monk,false);
        if(!active(state) || state.level<17) return 0;
        final long turn=turn(monk);
        synchronized(monk) { return turn!=0 && state.strideTurn==turn?20:0; }
    }

    public static void advance(final MOB monk, final MOB target)
    {
        if(target!=null && Crownfall5eMobTopple2024.range(monk,target)==0)
            strideHit(monk,target,turn(monk));
    }

    /** Capture the active turn before native room movement clears the old encounter. */
    public static long roomStride(final MOB monk)
    {
        return speedBonus(monk)>0?turn(monk):0;
    }

    public static void entered(final MOB monk, final Room room, final long turn)
    {
        if(turn==0 || room==null || room.maxRange()>1 || monk.location()!=room) return;
        final State state=state(monk,false);
        if(!active(state)) return;
        for(final MOB target:Collections.list(room.inhabitants()))
            strideHit(monk,target,turn);
    }

    private static void strideHit(final MOB monk, final MOB target, final long turn)
    {
        final State state=state(monk,false);
        if(!active(state) || turn==0 || target==null || target==monk || target.amDead()
            || target.location()!=monk.location() || !monk.mayIFight(target)) return;
        final Element element;
        synchronized(monk)
        {
            if(state.strideTurn!=turn || (state.activeTargets.isEmpty()?monk.getVictim()!=target
                :!state.activeTargets.contains(target.name(monk).toLowerCase(Locale.ROOT))) || !state.crossed.add(target)) return;
            element=state.activeStride;
        }
        damage(monk,target,element,CMLib.dice().roll(1,Crownfall5eMonkRules2024.die(state.level),0),"Destructive Stride");
    }

    public static String command(final MOB monk, final List<String> args)
    {
        final int level=level(monk);
        if(level<3) return "This command requires a Warrior of the Elements.";
        final State state=state(monk,true);
        if(args.isEmpty())
        {
            synchronized(monk)
            {
                return "Elemental Attunement "+(active(state)?"active":"inactive")+". Strike: "
                    +(state.strike==null?"normal":state.strike)+"."
                    +(active(state) && level>=17?" Resistance: "+state.resistance+".":"")+" See 5E HELP.";
            }
        }
        if(Crownfall5eConditions.incapacitated(monk) || !CMLib.flags().isAliveAwakeMobile(monk,true))
            return "You cannot use elemental features while incapacitated.";
        final String option=args.size()>1?args.get(1):"";
        final Element element=element(option);
        switch(args.get(0).toUpperCase(Locale.ROOT))
        {
        case "ATTUNE":
            if(args.size()==1 || (level>=17 && args.size()==2 && element!=null)) return attune(monk,level,element);
            break;
        case "STRIKE":
            if(args.size()>4 || option.isEmpty() || (element==null && !option.equalsIgnoreCase("NORMAL"))) break;
            final String motion=args.size()>=3?args.get(2).toUpperCase(Locale.ROOT):"OFF";
            final int distance=args.size()==4?com.planet_ink.coffee_mud.core.CMath.s_int(args.get(3)):10;
            if(distance!=5 && distance!=10) return "Choose 5 or 10 feet of movement.";
            if(!"PUSH".equals(motion) && !"PULL".equals(motion) && !"OFF".equals(motion)) break;
            if(element==null && !"OFF".equals(motion)) break;
            synchronized(monk)
            {
                state.strike=element;
                state.push="PUSH".equals(motion)?distance/5:"PULL".equals(motion)?-distance/5:0;
            }
            return "Elemental Strikes set to "+(element==null?"normal":element)+" with movement "+motion+".";
        case "BURST":
            return burst(monk,level,element,args.size()>2?String.join(" ",args.subList(2,args.size())):"");
        case "RESIST":
            if(args.size()!=2 || element==null) break;
            if(level<17 || !active(state)) return "Resistance requires Elemental Epitome and active Elemental Attunement.";
            if(!turnStart(monk)) return "Choose your resistance at the start of your turn.";
            synchronized(monk) { state.resistance=element; }
            return "Elemental Epitome grants "+element+" resistance.";
        case "STRIDE":
            if(level<17) return "Destructive Stride requires Monk level 17.";
            if(element==null) break;
            final Set<String> targets=new HashSet<>();
            if(args.size()>2)
            {
                for(final String name:String.join(" ",args.subList(2,args.size())).split("\\+",-1))
                {
                    if(name.trim().isEmpty()) return "Separate creature names with +.";
                    targets.add(name.trim().toLowerCase(Locale.ROOT));
                }
            }
            synchronized(monk)
            {
                state.stride=element;
                state.strideTargets=targets;
            }
            return "Destructive Stride set to "+element+" for your next Step of the Wind.";
        case "EMPOWER":
            if(level<17) return "Empowered Strikes requires Monk level 17.";
            if(args.size()!=2 || !("ON".equalsIgnoreCase(option) || "OFF".equalsIgnoreCase(option))) break;
            synchronized(monk) { state.empowered=option.equalsIgnoreCase("ON"); }
            return "Empowered Strikes is "+option.toLowerCase(Locale.ROOT)+".";
        case "ELEMENTALISM":
            return Crownfall5eElementalism.cast(monk,args.subList(1,args.size()));
        default: break;
        }
        return "Use 5E ELEMENTS ATTUNE [resistance], STRIKE <element|NORMAL> [PUSH|PULL|OFF] [5|10], BURST <element> [center], RESIST <element>, STRIDE <element> [creature+creature], EMPOWER <ON|OFF>, or ELEMENTALISM <mode>.";
    }
}
