package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.PhyStats;
import com.planet_ink.coffee_mud.Items.interfaces.Armor;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Shield;
import com.planet_ink.coffee_mud.Items.interfaces.Wearable;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.Directions;
import com.planet_ink.coffee_mud.core.interfaces.Physical;

import static com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow.CONSTITUTION;

/** Player choices and delivered-hit, damage, and turn hooks for Monk core features. */
public final class Crownfall5eMonk2024
{
    private static final String BODY_AND_MIND="CROWNFALL5E_BODY_AND_MIND";
    private static final Map<MOB,State> STATES=new WeakHashMap<>();

    private static final class State
    {
        volatile boolean stunning, force, reroll;
        boolean stunManaged;
        long stunTurn=Long.MIN_VALUE;
        volatile long defenseUntil;
    }

    private Crownfall5eMonk2024() {}

    private static synchronized State state(final MOB mob, final boolean create)
    {
        return create ? STATES.computeIfAbsent(mob,key->new State()) : STATES.get(mob);
    }

    static int level(final MOB mob)
    {
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        return record.characterClass==Crownfall5eCombat.CoreClass.MONK ? record.level : 0;
    }

    static boolean spend(final MOB mob, final int level, final int points)
    {
        return Crownfall5eResourceLedger2024.spend(mob,"Monk","Focus Points",level,points);
    }

    static int modifier(final MOB mob, final int ability)
    {
        return Crownfall5eCombat.abilityModifier(mob.charStats().getStat(ability));
    }

    static int focusDC(final MOB mob, final int level)
    {
        return 8+modifier(mob,CharStats.STAT_WISDOM)+Crownfall5eCombat.proficiencyBonus(level);
    }

    public static String command(final MOB mob, final List<String> args)
    {
        final String action=args.get(0).toUpperCase(Locale.ROOT);
        final int level=level(mob);
        if(action.equals("ACROBATIC")) return acrobatic(mob,level,args);
        synchronized(mob)
        {
            switch(action)
            {
            case "STUN": case "FORCE": case "SURVIVOR":
            {
                final int required=action.equals("STUN")?5:action.equals("FORCE")?6:14;
                if(level<required) return action+" requires Monk level "+required+".";
                if(args.size()!=2 || !(args.get(1).equalsIgnoreCase("ON") || args.get(1).equalsIgnoreCase("OFF")))
                    return "Use 5E FOCUS "+action+" ON or OFF.";
                final boolean enabled=args.get(1).equalsIgnoreCase("ON");
                final State state=state(mob,true);
                if(action.equals("STUN")) state.stunning=enabled;
                else if(action.equals("FORCE")) state.force=enabled;
                else state.reroll=enabled;
                return action+(enabled?" enabled.":" disabled.");
            }
            case "SUPERIOR":
            {
                if(args.size()!=1 || level<18) return "Superior Defense requires Monk level 18.";
                if(Crownfall5eConditions.incapacitated(mob) || !Crownfall5eInitiative.atTurnStart(mob))
                    return "Use Superior Defense at the start of your Crownfall turn.";
                final State state=state(mob,true);
                if(state.defenseUntil>System.currentTimeMillis()) return "Superior Defense is already active.";
                if(!spend(mob,level,3)) return "Superior Defense requires 3 Focus Points.";
                state.defenseUntil=System.currentTimeMillis()+60_000L;
                return "Superior Defense grants resistance to every damage type except Force for up to one minute.";
            }
            case "BODY":
                if(args.size()!=1 || level<20) return "Body and Mind requires Monk level 20.";
                if(mob.findTattoo(BODY_AND_MIND)!=null) return "Body and Mind has already been applied.";
                for(final int ability:new int[]{CharStats.STAT_DEXTERITY,CharStats.STAT_WISDOM})
                {
                    final int score=mob.baseCharStats().getStat(ability);
                    if(score<25) mob.baseCharStats().setStat(ability,Math.min(25,score+4));
                }
                mob.addTattoo(BODY_AND_MIND);
                mob.recoverCharStats();
                mob.recoverPhyStats();
                return "Body and Mind increases your Dexterity and Wisdom by up to 4 (maximum 25).";
            default:
                return null;
            }
        }
    }

    static void stunningStrike(final MOB source, final MOB target, final Weapon weapon, final boolean unarmed)
    {
        final State state=state(source,false);
        if(state==null || (!unarmed && !Crownfall5eMonkFocus2024.monkWeapon(weapon))) return;
        final int level=level(source);
        if(level<5 || target.amDead() || target.amDestroyed() || target.location()!=source.location()) return;
        final long turn=Crownfall5eInitiative.encounterTurn(source);
        final boolean managed=turn>0;
        final long key=managed ? turn : Crownfall5eActiveFeatures.round();
        synchronized(source)
        {
            if(!state.stunning || (state.stunManaged==managed && state.stunTurn==key) || !spend(source,level,1)) return;
            state.stunTurn=key;
            state.stunManaged=managed;
        }
        final int dc=focusDC(source,level);
        final boolean saved=Crownfall5eSpellcasting.rollSpellSave(target,CONSTITUTION,dc)>=dc;
        java.util.function.BooleanSupplier expires=Crownfall5eInitiative.masteryBoundary(source,false);
        if(expires==null) expires=()->Crownfall5eActiveFeatures.round()==key;
        Crownfall5eMartialConditions.apply(target,saved ? Crownfall5eMartialConditions.Kind.STAGGERED :
            Crownfall5eMartialConditions.Kind.STUNNED,expires,0);
        target.tell(saved ? "You resist Stunning Strike, but your Speed is halved." : "Stunning Strike stuns you.");
    }

    static boolean forceStrike(final MOB mob, final boolean unarmed)
    {
        final State state=unarmed?state(mob,false):null;
        return state!=null && state.force && level(mob)>=6;
    }

    static int rerollSave(final MOB mob, final int result, final int dc, final int modifier)
    {
        final State state=state(mob,false);
        if(result>=dc || state==null || !state.reroll) return result;
        final int level=level(mob);
        if(level<14 || !spend(mob,level,1)) return result;
        mob.tell("You spend 1 Focus Point to reroll with Disciplined Survivor.");
        return Crownfall5eCombat.rollD20(false,false)+modifier;
    }

    static int resist(final MOB mob, final boolean force, final int damage)
    {
        final State state=state(mob,false);
        if(state==null || state.defenseUntil<=System.currentTimeMillis()) return damage;
        if(Crownfall5eConditions.incapacitated(mob))
        {
            endDefense(mob);
            return damage;
        }
        return !force && damage>0 ? damage/2 : damage;
    }

    static void endDefense(final MOB mob)
    {
        final State state=state(mob,false);
        if(state!=null) state.defenseUntil=0;
    }

    private static String acrobatic(final MOB mob, final int level, final List<String> args)
    {
        if(level<9 || !unarmored(mob) || !Crownfall5eInitiative.enrolled(mob))
            return "Acrobatic Movement requires an unarmored Monk of level 9 in initiative.";
        if(args.size()!=2) return "Use 5E FOCUS ACROBATIC <direction>.";
        final int dir=CMLib.directions().getGoodDirectionCode(args.get(1));
        final Room room=mob.location();
        final Room next=dir<0 || room==null ? null : room.getRoomInDir(dir);
        if(next==null || room.getExitInDir(dir)==null || !room.getExitInDir(dir).isOpen())
            return "Choose an open exit.";
        final boolean water=CMLib.flags().isWaterySurfaceRoom(next) || CMLib.flags().isWaterySurfaceRoom(room);
        if(!water && dir!=Directions.UP && dir!=Directions.DOWN)
            return "Choose a vertical or water-surface exit.";
        if(!Crownfall5eMovement.canStep(mob) || Crownfall5eMobTopple2024.prone(mob)) return "You cannot step that way.";
        final Ability footing=new StdAbility()
        {
            @Override public String ID() { return "Crownfall5eAcrobaticFooting"; }

            @Override public void affectPhyStats(final Physical host, final PhyStats stats)
            {
                stats.setDisposition(stats.disposition()|(water?PhyStats.IS_FLYING:PhyStats.IS_CLIMBING));
            }
        };
        footing.setSavable(false);
        mob.addEffect(footing);
        mob.recoverPhyStats();
        try
        {
            return CMLib.tracking().walk(mob,dir,false,false) ? "You cross with Acrobatic Movement." : "You cannot cross that exit.";
        }
        finally
        {
            mob.delEffect(footing);
            mob.recoverPhyStats();
        }
    }

    public static int speedBonus(final MOB mob)
    {
        final int level=level(mob);
        return level>=2 && unarmored(mob) ? 10+5*((level-2)/4) : 0;
    }

    static boolean unarmored(final MOB mob)
    {
        for(final Enumeration<Item> items=mob.items();items.hasMoreElements();)
        {
            final Item item=items.nextElement();
            if(!item.amWearingAt(Wearable.IN_INVENTORY)
            && (item instanceof Shield || (item instanceof Armor && item.amWearingAt(Wearable.WORN_TORSO))))
                return false;
        }
        return true;
    }

    static void restore(final MOB mob)
    {
        if(mob.amDead() || mob.amDestroyed() || level(mob)<10) return;
        final List<Ability> effects=new ArrayList<>();
        for(final Enumeration<Ability> e=mob.effects();e.hasMoreElements();)
        {
            final Ability ability=e.nextElement();
            if(ability!=null && ability.canBeUninvoked()
            && ((ability.flags()&(Ability.FLAG_CHARMING|Ability.FLAG_FEARING))!=0
                || (ability.classificationCode()&Ability.ALL_ACODES)==Ability.ACODE_POISON))
                effects.add(ability);
        }
        if(!effects.isEmpty()) effects.get(0).unInvoke();
        else if(!Crownfall5eMartialConditions.endPoison(mob)) return;
        mob.tell("You end a condition with Self-Restoration.");
    }
}
