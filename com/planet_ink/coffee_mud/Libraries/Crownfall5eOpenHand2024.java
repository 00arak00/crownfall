package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMProps;

/** Warrior of the Open Hand options for resolved attacks and the Monk's action budget. */
public final class Crownfall5eOpenHand2024
{
    static final String HEALING="Wholeness of Body";
    private enum Technique { OFF, ADDLE, PUSH, TOPPLE }
    private static final Map<MOB,State> STATES=new WeakHashMap<>();
    private static final class State
    {
        Technique technique=Technique.OFF;
        boolean ready;
        WeakReference<MOB> target=new WeakReference<>(null);
        long expiry;
    }

    private Crownfall5eOpenHand2024() {}

    private static synchronized State state(final MOB mob)
    {
        return STATES.computeIfAbsent(mob,key->new State());
    }

    static int level(final MOB mob)
    {
        if(mob==null || !"OPEN_HAND".equals(Crownfall5eSubclasses.selected(mob))) return 0;
        return Crownfall5eMonk2024.level(mob);
    }

    static void hit(final MOB monk, final MOB target, final boolean flurry)
    {
        final int level=level(monk);
        if(level<3 || target.amDead() || target.amDestroyed() || monk.location()!=target.location()) return;
        final Technique technique;
        synchronized(monk)
        {
            final State state=state(monk);
            technique=state.technique;
            if(level>=17 && state.ready && marked(state)==null && Crownfall5eMonk2024.spend(monk,level,4))
            {
                state.ready=false;
                state.target=new WeakReference<>(target);
                state.expiry=System.currentTimeMillis()+(long)level*Math.max(1,monk.location().getArea().getTimeObj().getHoursInDay())
                    *Math.max(1000L,CMProps.getMillisPerMudHour());
                monk.tell("Quivering Palm marks "+target.name(monk)+".");
            }
        }
        if(!flurry) return;
        final int dc=Crownfall5eMonk2024.focusDC(monk,level);
        switch(technique)
        {
        case ADDLE:
            Crownfall5eInitiative.suppressOpportunity(target);
            monk.tell("Open Hand Technique: Addle prevents "+target.name(monk)+" from making opportunity attacks.");
            break;
        case PUSH:
            if(Crownfall5eSpellcasting.rollSpellSave(target,SavingThrow.STRENGTH,dc)<dc && target.riding()==null)
                Crownfall5ePsiMotion.shift(monk,target,3,monk.location().maxRange(),"Open Hand Technique");
            break;
        case TOPPLE:
            if(Crownfall5eSpellcasting.rollSpellSave(target,SavingThrow.DEXTERITY,dc)<dc)
                Crownfall5eMobTopple2024.fall(monk,target,null,"<S-NAME> topple(s) <T-NAMESELF> with Open Hand Technique!");
            break;
        default: break;
        }
    }

    private static MOB marked(final State state)
    {
        final MOB target=state.target.get();
        return target!=null && !target.amDead() && !target.amDestroyed() && System.currentTimeMillis()<state.expiry
            ?target:null;
    }

    private static String release(final MOB monk, final int level, final MUDFight fight)
    {
        final MOB target;
        synchronized(monk)
        {
            final State state=state(monk);
            target=marked(state);
            if(target==null) return "No creature is marked by your Quivering Palm.";
            if(target.location()==null || !Objects.equals(CMLib.flags().getPlaneOfExistence(monk),
                CMLib.flags().getPlaneOfExistence(target))) return "Quivering Palm requires you and the target to be on the same plane.";
            if(!monk.mayIFight(target)) return "You cannot harm that target.";
            state.target.clear();
        }
        final int dc=Crownfall5eMonk2024.focusDC(monk,level);
        final boolean saved=Crownfall5eSpellcasting.rollSpellSave(target,SavingThrow.CONSTITUTION,dc)>=dc;
        final int damage=CMLib.dice().roll(10,12,0);
        fight.quiveringPalmDamage(monk,target,saved?damage/2:damage);
        return null;
    }

    static boolean replaceAttack(final MOB monk, final MUDFight fight)
    {
        final int level=level(monk);
        if(level<17) return false;
        final String error=release(monk,level,fight);
        if(error!=null) monk.tell(error);
        else monk.tell("Quivering Palm replaces one attack.");
        return error==null;
    }

    private static String heal(final MOB monk, final int level)
    {
        if(level<6) return "Wholeness of Body requires Open Hand level 6.";
        synchronized(monk)
        {
            if(monk.curState().getHitPoints()>=monk.maxState().getHitPoints()) return "You are already at full HP.";
            try(final Use bonus=Crownfall5eInitiative.reserve(monk,Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(monk,bonus)) return null;
                if(!Crownfall5eResourceLedger2024.spend(monk,"Monk",HEALING,level,1))
                    return "Wholeness of Body requires a long rest.";
                Crownfall5eClassSpell.spendBonus(monk,bonus);
                final int before=monk.curState().getHitPoints();
                final int die=Crownfall5eMonkRules2024.die(level);
                final int wisdom=Crownfall5eMonk2024.modifier(monk,CharStats.STAT_WISDOM);
                monk.curState().adjHitPoints(Math.max(1,CMLib.dice().roll(1,die,0)+wisdom),monk.maxState());
                return "Wholeness of Body restores "+(monk.curState().getHitPoints()-before)+" HP.";
            }
        }
    }

    public static String command(final MOB monk, final List<String> args)
    {
        final int level=level(monk);
        if(level<3) return "This command requires a Warrior of the Open Hand.";
        if(args.isEmpty())
        {
            synchronized(monk)
            {
                final State state=state(monk);
                final MOB target=marked(state);
                return "Open Hand Technique: "+state.technique
                    +(level<6?"":". Wholeness of Body: "+Crownfall5eResourceLedger2024.current(monk,"Monk",HEALING,level)
                        +"/"+Crownfall5eResourceLedger2024.maximum(monk,"Monk",HEALING,level))
                    +(level<17?"":". Quivering Palm: "+(target!=null?"marked "+target.name(monk):state.ready?"readied":"idle"))
                    +". See 5E HELP.";
            }
        }
        final String option=args.size()==2?args.get(1).toUpperCase(Locale.ROOT):"";
        switch(args.get(0).toUpperCase(Locale.ROOT))
        {
        case "TECHNIQUE":
            if(args.size()!=2) break;
            try
            {
                final Technique technique=Technique.valueOf(option);
                synchronized(monk) { state(monk).technique=technique; }
                return "Open Hand Technique: "+technique+".";
            }
            catch(final IllegalArgumentException invalid) { break; }
        case "HEAL":
            if(args.size()==1) return heal(monk,level);
            break;
        case "FLEET":
            if(args.size()>2 || (!option.isEmpty() && !option.equals("DISENGAGE"))) break;
            if(level<11) return "Fleet Step requires Open Hand level 11.";
            if(!Crownfall5eInitiative.allowAction(monk)) return null;
            return Crownfall5eInitiative.fleetStep(monk,level,!option.isEmpty());
        case "PALM":
            if(level<17) return "Quivering Palm requires Open Hand level 17.";
            synchronized(monk)
            {
                if(option.equals("READY")) { state(monk).ready=true; return "Quivering Palm readied for your next unarmed hit."; }
                if(option.equals("CLEAR"))
                {
                    state(monk).ready=false;
                    state(monk).target.clear();
                    return "Quivering Palm cleared harmlessly.";
                }
            }
            break;
        case "RELEASE":
            if(args.size()>2 || (!option.isEmpty() && !option.equals("ATTACK"))) break;
            if(level<17) return "Quivering Palm requires Open Hand level 17.";
            if(!(CMLib.combat() instanceof MUDFight)) return "The active combat library does not support Quivering Palm.";
            final MUDFight fight=(MUDFight)CMLib.combat();
            if(option.equals("ATTACK"))
            {
                final MOB opponent=monk.getVictim();
                if(opponent==null || opponent.location()!=monk.location()) return "Choose an opponent for the Attack action.";
                fight.attackWithQuiveringPalm(monk,opponent);
                return null;
            }
            try(final Use action=Crownfall5eInitiative.reserve(monk,Cost.ACTION,true))
            {
                if(action==null) return null;
                final String error=release(monk,level,fight);
                if(error!=null) return error;
                action.spend();
                return "You release Quivering Palm.";
            }
        default: break;
        }
        return "Use 5E OPENHAND TECHNIQUE <ADDLE|PUSH|TOPPLE|OFF>, HEAL, FLEET [DISENGAGE], PALM <READY|CLEAR>, or RELEASE [ATTACK].";
    }
}
