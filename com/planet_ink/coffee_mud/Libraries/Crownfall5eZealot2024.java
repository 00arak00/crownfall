package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

public final class Crownfall5eZealot2024
{
    private static final String CLASS="BARBARIAN";
    static final String WARRIOR="Warrior of the Gods";
    static final String PRESENCE="Zealous Presence";
    static final String FORM="Rage of the Gods";
    private static final String NECROTIC="CROWNFALL2024_ZEALOT:NECROTIC";
    private static final String FOCUS="CROWNFALL2024_ZEALOT:FOCUS";
    static final long FORM_NANOS=10*Crownfall5eActionTiming2024.ROUND_NANOS;
    private static final Map<MOB,State> STATES=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,List<BooleanSupplier>> INSPIRED=Collections.synchronizedMap(new WeakHashMap<>());

    private static final class State
    {
        long furyTurn;
        boolean focusSpent;
        volatile long formUntil;
        long reactionRound=-1;
        volatile WeakReference<MOB> rescue;
    }

    static final class Fury
    {
        final long turn;
        final int damage;
        final int type;

        Fury(final long turn, final int damage, final int type)
        {
            this.turn=turn;
            this.damage=damage;
            this.type=type;
        }
    }

    private Crownfall5eZealot2024() {}

    private static State state(final MOB mob)
    {
        return STATES.computeIfAbsent(mob,key->new State());
    }

    static int level(final MOB mob)
    {
        if(mob==null || (mob.isMonster() && mob.playerStats()==null) || !"ZEALOT".equals(Crownfall5eSubclasses.selected(mob))) return 0;
        final int level=Crownfall5eBarbarian2024.level(mob);
        return level>=3?level:0;
    }

    static void beginRage(final MOB mob)
    {
        if(level(mob)<6) return;
        synchronized(mob) { state(mob).focusSpent=false; }
    }

    static int furyType(final MOB mob)
    {
        return mob.findTattoo(NECROTIC)==null?Weapon.TYPE_LASERING:Weapon.TYPE_CORRUPTING;
    }

    public static String furyMode(final MOB mob, final String mode)
    {
        if(level(mob)==0) return "Divine Fury requires Zealot level 3.";
        if(mode.equalsIgnoreCase("NECROTIC")) mob.addTattoo(NECROTIC);
        else if(mode.equalsIgnoreCase("RADIANT")) mob.delTattoo(NECROTIC);
        else return "Choose RADIANT or NECROTIC for Divine Fury.";
        return "Divine Fury is set to "+damageName(furyType(mob))+".";
    }

    static String damageName(final int type)
    {
        return type==Weapon.TYPE_CORRUPTING?"Necrotic":"Radiant";
    }

    static Fury divineFury(final MOB mob, final MOB target, final boolean critical)
    {
        final int level=level(mob);
        final long owned=Crownfall5eInitiative.ownedTurn(mob);
        if(level==0 || owned<0 || Crownfall5eMovement.isOpportunity(mob,target)) return null;
        synchronized(mob)
        {
            if(!Crownfall5eActiveFeatures.isRaging(mob)) return null;
            final State state=state(mob);
            final long turn=owned>0?owned:-1-Crownfall5eActiveFeatures.round();
            if(state.furyTurn==turn) return null;
            state.furyTurn=turn;
            return new Fury(turn,CMLib.dice().roll(critical?2:1,6,level/2),furyType(mob));
        }
    }

    static void releaseFury(final MOB mob, final Fury fury)
    {
        synchronized(mob)
        {
            final State state=STATES.get(mob);
            if(state!=null && state.furyTurn==fury.turn) state.furyTurn=0;
        }
    }

    public static String heal(final MOB mob, final int dice)
    {
        final int level=level(mob);
        if(level==0) return "Warrior of the Gods requires Zealot level 3.";
        if(dice<=0 || dice>Crownfall5eResourceLedger2024.maximum(mob,CLASS,WARRIOR,level))
            return "Choose a positive number of available Warrior of the Gods dice.";
        synchronized(mob)
        {
            if(!canAct(mob)) return "You cannot use Warrior of the Gods while incapacitated.";
            try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
                if(!Crownfall5eResourceLedger2024.spend(mob,CLASS,WARRIOR,level,dice))
                    return "You only have "+uses(mob,WARRIOR,level)+" Warrior of the Gods dice left.";
                Crownfall5eClassSpell.spendBonus(mob,use);
            }
        }
        final int healed=Crownfall5eConditions.healAmount(mob,CMLib.dice().roll(dice,12,0));
        return "Warrior of the Gods restores "+healed+" HP. Dice remaining: "+uses(mob,WARRIOR,level)+".";
    }

    public static String focusMode(final MOB mob, final boolean ready)
    {
        if(level(mob)<6) return "Fanatical Focus requires Zealot level 6.";
        if(ready) mob.addTattoo(FOCUS);
        else mob.delTattoo(FOCUS);
        return "Fanatical Focus automatic reroll is "+(ready?"on.":"off.");
    }

    static int focus(final MOB mob, final Crownfall5eCombat.SavingThrow save, final int result, final int dc,
                     final int modifier, final boolean advantage, final boolean disadvantage)
    {
        if(result>=dc || mob.findTattoo(FOCUS)==null) return result;
        final int level=level(mob);
        if(level<6) return result;
        synchronized(mob)
        {
            if(!Crownfall5eActiveFeatures.isRaging(mob) || state(mob).focusSpent) return result;
            state(mob).focusSpent=true;
        }
        final int rerolled=Crownfall5eCombat.rollD20(advantage,disadvantage)+modifier+Crownfall5eFeatures.rageDamage(level);
        final int total=save==Crownfall5eCombat.SavingThrow.STRENGTH?Crownfall5eBarbarian2024.strengthTotal(mob,rerolled):rerolled;
        mob.tell("Fanatical Focus rerolls your save to "+total+" (DC "+dc+").");
        return total;
    }

    private static int uses(final MOB mob, final String resource, final int level)
    {
        return Crownfall5eResourceLedger2024.current(mob,CLASS,resource,level);
    }

    private static boolean spendRage(final MOB mob, final int level)
    {
        return Crownfall5eResourceLedger2024.spend(mob,CLASS,"Rage",level,1);
    }

    private static boolean canAct(final MOB mob)
    {
        return !Crownfall5eConditions.incapacitated(mob) && CMLib.flags().isAliveAwakeMobile(mob,true);
    }

    public static String presence(final MOB mob, final String selection)
    {
        final int level=level(mob);
        if(level<10) return "Zealous Presence requires Zealot level 10.";
        if(selection.equalsIgnoreCase("RESTORE"))
        {
            synchronized(mob)
            {
                if(uses(mob,PRESENCE,level)>0) return "Zealous Presence is already available.";
                if(!spendRage(mob,level)) return "You need a Rage use to restore Zealous Presence.";
                Crownfall5eResourceLedger2024.restore(mob,CLASS,PRESENCE,level,1);
                return "A Rage use restores Zealous Presence.";
            }
        }
        final Room room=mob.location();
        final Set<MOB> targets=new LinkedHashSet<>();
        for(final String name:selection.split("\\+",-1))
        {
            final MOB target=room==null || name.trim().isEmpty()?null:room.fetchInhabitant(name.trim());
            if(!Crownfall5eSpellcasting.inSpellRange(mob,target,12))
                return "Choose up to ten other creatures within 60 feet, separated by +.";
            targets.add(target);
        }
        if(targets.size()>10) return "Zealous Presence can inspire at most ten other creatures.";
        final BooleanSupplier boundary;
        synchronized(mob)
        {
            if(!canAct(mob)) return "You cannot use Zealous Presence while incapacitated.";
            try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
                if(!Crownfall5eResourceLedger2024.spend(mob,CLASS,PRESENCE,level,1))
                    return "Zealous Presence is spent. Finish a long rest or use 5E ZEALOT PRESENCE RESTORE.";
                Crownfall5eClassSpell.spendBonus(mob,use);
                final BooleanSupplier managed=Crownfall5eInitiative.masteryBoundary(mob,false);
                final long round=Crownfall5eActiveFeatures.round();
                boundary=managed!=null?managed:()->Crownfall5eActiveFeatures.round()==round;
            }
        }
        synchronized(INSPIRED)
        {
            for(final MOB target:targets)
            {
                final List<BooleanSupplier> blessings=INSPIRED.computeIfAbsent(target,key->new ArrayList<>());
                blessings.removeIf(expiry->!expiry.getAsBoolean());
                blessings.add(boundary);
            }
        }
        return "Zealous Presence grants Advantage on attacks and saving throws to "+targets.size()+" chosen creature(s).";
    }

    static boolean inspired(final MOB mob)
    {
        synchronized(INSPIRED)
        {
            final List<BooleanSupplier> blessings=INSPIRED.get(mob);
            if(blessings==null) return false;
            blessings.removeIf(expiry->!expiry.getAsBoolean());
            if(!blessings.isEmpty()) return true;
            INSPIRED.remove(mob);
            return false;
        }
    }

    public static String rageOfTheGods(final MOB mob)
    {
        synchronized(mob)
        {
            final int level=level(mob);
            if(level<14) return "Rage of the Gods requires Zealot level 14.";
            if(uses(mob,FORM,level)==0) return "Rage of the Gods is spent until a long rest.";
            return Crownfall5eActiveFeatures.activateRage(mob,null,true);
        }
    }

    static void beginForm(final MOB mob, final int level)
    {
        Crownfall5eResourceLedger2024.spend(mob,CLASS,FORM,level,1);
        state(mob).formUntil=System.nanoTime()+FORM_NANOS;
        mob.recoverPhyStats();
        mob.tell("Rage of the Gods grants divine flight and resistance for up to one minute.");
    }

    public static boolean flying(final MOB mob)
    {
        final State state=STATES.get(mob);
        return state!=null && state.formUntil!=0 && System.nanoTime()-state.formUntil<0
            && mob.curState().getHitPoints()>0 && !mob.amDead();
    }

    static void tick(final MOB mob)
    {
        final State state=STATES.get(mob);
        if(state!=null && state.formUntil!=0 && !flying(mob)) endForm(mob);
        inspired(mob);
    }

    public static void endForm(final MOB mob)
    {
        final State state=STATES.get(mob);
        if(state!=null && state.formUntil!=0)
        {
            state.formUntil=0;
            mob.recoverPhyStats();
        }
    }

    static boolean resistsType(final int type, final int code, final boolean force)
    {
        return !force && (type==Weapon.TYPE_CORRUPTING || code==CMMsg.TYP_UNDEAD
            || Crownfall5eCelestial2024.radiant(type,code) || Crownfall5eGreatOldOne2024.psychicDamage(type,code));
    }

    static boolean resists(final MOB mob, final int type, final int code, final boolean force)
    {
        return resistsType(type,code,force) && flying(mob);
    }

    public static String rescue(final MOB mob, final MOB target, final boolean clear)
    {
        if(level(mob)<14) return "Revivification requires Zealot level 14.";
        if(clear)
        {
            state(mob).rescue=null;
            return "Revivification is off.";
        }
        if(target!=mob && !Crownfall5eSpellcasting.inSpellRange(mob,target,6))
            return "Choose yourself or a creature within 30 feet.";
        state(mob).rescue=new WeakReference<>(target);
        return "Revivification is readied for "+target.name(mob)+".";
    }

    static int revivify(final MOB target)
    {
        final Room room=target.location();
        if(room==null || STATES.isEmpty()) return 0;
        for(final Enumeration<MOB> occupants=room.inhabitants();occupants.hasMoreElements();)
        {
            final MOB donor=occupants.nextElement();
            final State state=STATES.get(donor);
            final WeakReference<MOB> patient=state==null?null:state.rescue;
            if(patient==null || patient.get()!=target || !flying(donor) || !canAct(donor)
                || (donor!=target && !Crownfall5eSpellcasting.inSpellRange(donor,target,6))) continue;
            final int level=level(donor);
            if(level<14) continue;
            try(final Use use=Crownfall5eInitiative.reserve(donor,Cost.REACTION,false))
            {
                if(use==null) continue;
                synchronized(state)
                {
                    final long round=Crownfall5eActiveFeatures.round();
                    if(!use.managed() && state.reactionRound==round) continue;
                    if(!spendRage(donor,level)) continue;
                    if(!use.managed()) state.reactionRound=round;
                    use.spend();
                }
                donor.tell("Revivification spends a Rage use to keep "+target.name(donor)+" at "+level+" HP.");
                if(donor!=target) target.tell(donor.name(target)+" uses Revivification to keep you standing.");
                return level;
            }
        }
        return 0;
    }

    static void rest(final MOB mob, final boolean longRest)
    {
        final int level=level(mob);
        if(!longRest || level==0) return;
        for(final String resource:new String[]{WARRIOR,PRESENCE,FORM})
            Crownfall5eResourceLedger2024.rest(mob,CLASS,resource,level,Crownfall5eResources2024.Rest.LONG);
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Zealot features require Barbarian level 3 and Path of the Zealot.";
        final State state=STATES.get(mob);
        return "Divine Fury: "+damageName(furyType(mob))+". Warrior of the Gods: "+uses(mob,WARRIOR,level)+"d12."
            +(level<6?"":" Fanatical Focus: "+(mob.findTattoo(FOCUS)==null?"off":state!=null && state.focusSpent
                && Crownfall5eActiveFeatures.isRaging(mob)?"spent this Rage":"on")+".")
            +(level<10?"":" Zealous Presence: "+(uses(mob,PRESENCE,level)>0?"available":"spent")+".")
            +(level<14?"":" Rage of the Gods: "+(flying(mob)?"active":uses(mob,FORM,level)>0?"available":"spent")+".");
    }
}
