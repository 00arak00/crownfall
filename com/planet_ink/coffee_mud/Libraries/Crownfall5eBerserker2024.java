package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.*;
import com.planet_ink.coffee_mud.Items.interfaces.*;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.*;

public final class Crownfall5eBerserker2024
{
    private static final String CLASS="Barbarian", PRESENCE="Intimidating Presence";
    private static final Set<MOB> COUNTER=Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap<>()));
    private static final Map<MOB,Long> FRENZY=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Long> NATIVE_REACTIONS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,List<Fear>> FEAR=Collections.synchronizedMap(new WeakHashMap<>());
    private static final ThreadLocal<CMMsg> RETALIATION=new ThreadLocal<>();

    private static final class Fear
    {
        final WeakReference<MOB> source;
        final int dc;
        final BooleanSupplier boundary;
        final long expires=System.nanoTime()+TimeUnit.MINUTES.toNanos(1);
        long nextSave=System.nanoTime()+Crownfall5eActionTiming2024.ROUND_NANOS;

        Fear(final MOB source, final int dc, final BooleanSupplier boundary)
        {
            this.source=new WeakReference<>(source);
            this.dc=dc;
            this.boundary=boundary;
        }

        boolean expired()
        { return source.get()==null || (boundary==null?System.nanoTime()-expires>=0:!boundary.getAsBoolean()); }

        synchronized boolean repeat(final boolean nativeTurn)
        {
            final long now=System.nanoTime();
            if(nativeTurn && now-nextSave<0) return false;
            nextSave=now+Crownfall5eActionTiming2024.ROUND_NANOS;
            return true;
        }
    }

    private Crownfall5eBerserker2024() {}

    public static int level(final MOB mob)
    {
        if(mob==null || (mob.isMonster() && mob.playerStats()==null) || !"BERSERKER".equals(Crownfall5eSubclasses.selected(mob))) return 0;
        final int level=Crownfall5eBarbarian2024.level(mob);
        return level>=3?level:0;
    }

    static int frenzyDice(final int level, final boolean critical)
    {
        return level<3?0:Crownfall5eFeatures.rageDamage(level)*(critical?2:1);
    }

    static boolean frenzyEligible(final MOB mob, final long round)
    {
        return level(mob)>=3 && Crownfall5eInitiative.ownedTurn(mob)>=0
            && Crownfall5eRecklessAttack.exposed(mob,round) && Crownfall5eActiveFeatures.isRaging(mob);
    }

    static long claimFrenzy(final MOB mob, final long round)
    {
        final long owned=Crownfall5eInitiative.ownedTurn(mob);
        if(owned<0) return 0;
        final long window=owned>0?owned:-1-round;
        synchronized(FRENZY)
        {
            if(Long.valueOf(window).equals(FRENZY.get(mob))) return 0;
            FRENZY.put(mob,window);
            return window;
        }
    }

    static void releaseFrenzy(final MOB mob, final long window) { FRENZY.remove(mob,window); }

    public static boolean mindless(final MOB mob)
    {
        return level(mob)>=6 && Crownfall5eActiveFeatures.isRaging(mob);
    }

    static void enterRage(final MOB mob)
    {
        if(level(mob)<6) return;
        clearFear(mob);
        Crownfall5ePaladin2024.damaged(mob);
        Crownfall5eWildSurges.clearFear(mob);
        for(final Ability effect:Collections.list(mob.effects()))
        {
            if(effect.canBeUninvoked() && (effect.flags()&(Ability.FLAG_CHARMING|Ability.FLAG_FEARING))!=0)
                effect.unInvoke();
        }
    }

    public static String counter(final MOB mob, final boolean ready)
    {
        if(level(mob)<10) return "Retaliation requires Berserker level 10.";
        if(ready) COUNTER.add(mob);
        else COUNTER.remove(mob);
        return "Berserker Retaliation is "+(ready?"on.":"off.");
    }

    public static boolean isRetaliation(final MOB actor, final MOB target)
    {
        final CMMsg attack=RETALIATION.get();
        return attack!=null && attack.source()==actor && attack.target()==target;
    }

    private static boolean adjacent(final MOB actor, final MOB foe)
    {
        return actor!=foe && foe!=null && !foe.amDead() && !foe.amDestroyed()
            && Crownfall5eMobTopple2024.range(actor,foe)==0 && actor.mayIFight(foe);
    }

    static void damaged(final MOB mob, final MOB foe)
    {
        if(!COUNTER.contains(mob) || level(mob)<10 || !adjacent(mob,foe)
            || Crownfall5eConditions.incapacitated(mob) || !CMLib.flags().isAliveAwakeMobile(mob,true)) return;
        final Room room=mob.location();
        final Item wielded=mob.fetchWieldedItem();
        final Weapon weapon=wielded instanceof Weapon && Crownfall5eMovement.melee(wielded)
            ?(Weapon)wielded:CMClass.getWeapon("Natural");
        if(room==null || weapon==null) return;
        try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.REACTION,false))
        {
            if(use==null) return;
            final long round=Crownfall5eActiveFeatures.round();
            if(!use.managed() && Long.valueOf(round).equals(NATIVE_REACTIONS.get(mob))) return;
            final CMMsg attack=CMClass.getMsg(mob,foe,weapon,CMMsg.MSG_WEAPONATTACK,null);
            final CMMsg prior=RETALIATION.get();
            RETALIATION.set(attack);
            try
            {
                if(!room.okMessage(mob,attack) || attack.targetMinor()!=CMMsg.TYP_WEAPONATTACK
                    || attack.target()!=foe || attack.tool()!=weapon || !adjacent(mob,foe)) return;
                if(!use.managed()) synchronized(NATIVE_REACTIONS)
                {
                    if(Long.valueOf(round).equals(NATIVE_REACTIONS.get(mob))) return;
                    NATIVE_REACTIONS.put(mob,round);
                }
                use.spend();
                mob.tell("Retaliation: you make a melee attack against "+foe.name(mob)+".");
                room.send(mob,attack);
            }
            finally
            {
                if(prior==null) RETALIATION.remove();
                else RETALIATION.set(prior);
            }
        }
    }

    static int presenceDC(final int level, final int strength)
    {
        return 8+Crownfall5eCombat.proficiencyBonus(level)+Crownfall5eCombat.abilityModifier(strength);
    }

    public static String presence(final MOB mob, final String text)
    {
        final int level=level(mob);
        if(level<14) return "Intimidating Presence requires Berserker level 14.";
        if(text.equalsIgnoreCase("RESTORE"))
        {
            synchronized(mob)
            {
                if(uses(mob,level)>0) return "Intimidating Presence is already available.";
                if(!Crownfall5eResourceLedger2024.spend(mob,CLASS,"Rage",level,1)) return "You need a Rage use to restore Intimidating Presence.";
                Crownfall5eResourceLedger2024.restore(mob,CLASS,PRESENCE,level,1);
            }
            return "A Rage use restores Intimidating Presence.";
        }
        final Room room=mob.location();
        if(room==null || text.isEmpty()) return "Choose creatures for Intimidating Presence, separated by +.";
        final Set<MOB> targets=new LinkedHashSet<>();
        for(final String name:text.split("\\+",-1))
        {
            final MOB target=name.trim().isEmpty()?null:room.fetchInhabitant(name.trim());
            if(!Crownfall5eSpellcasting.inSpellRange(mob,target,5) || !mob.mayIFight(target))
                return "Choose creatures within 30 feet in this room.";
            targets.add(target);
        }
        if(Crownfall5eConditions.incapacitated(mob) || !CMLib.flags().isAliveAwakeMobile(mob,true))
            return "You cannot use Intimidating Presence while incapacitated.";
        try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
            final CMMsg message=CMClass.getMsg(mob,null,null,CMMsg.MSG_OK_VISUAL,"<S-NAME> unleash(es) a terrifying presence.");
            if(!room.okMessage(mob,message)) return "Intimidating Presence cannot take effect here.";
            if(!Crownfall5eResourceLedger2024.spend(mob,CLASS,PRESENCE,level,1))
                return "Intimidating Presence is spent. Finish a long rest or use 5E BERSERKER PRESENCE RESTORE.";
            Crownfall5eClassSpell.spendBonus(mob,use);
            room.send(mob,message);
            final int dc=presenceDC(level,mob.charStats().getStat(CharStats.STAT_STRENGTH));
            int affected=0;
            for(final MOB target:targets)
            {
                if(target.location()!=room || immuneToFear(target)
                    || Crownfall5eSpellcasting.rollSpellSave(target,Crownfall5eCombat.SavingThrow.WISDOM,dc,true)>=dc) continue;
                synchronized(FEAR)
                {
                    final List<Fear> marks=FEAR.computeIfAbsent(target,key->new ArrayList<>());
                    marks.removeIf(mark->mark.expired() || (mark.source.get()==mob && mark.boundary==null));
                    marks.add(new Fear(mob,dc,null));
                }
                target.tell("You are Frightened by "+mob.name(target)+"'s Intimidating Presence.");
                affected++;
            }
            return "Intimidating Presence frightens "+affected+" of "+targets.size()+" targets (Wisdom DC "+dc+").";
        }
    }

    static boolean immuneToFear(final MOB target)
    {
        return mindless(target) || Crownfall5eAuraOfProtection.fearImmunity(target)
            || Crownfall5eCharacterData.findByName(target,"CROWNFALL5E_IMMUNE:FRIGHTENED")!=null;
    }

    static void maneuverFear(final MOB source, final MOB target, final BooleanSupplier boundary)
    {
        synchronized(FEAR)
        {
            final List<Fear> marks=FEAR.computeIfAbsent(target,key->new ArrayList<>());
            marks.removeIf(mark->mark.expired() || (mark.source.get()==source && mark.boundary!=null));
            marks.add(new Fear(source,0,boundary));
        }
        target.tell("Menacing Attack leaves you Frightened.");
    }

    static boolean frightened(final MOB mob) { return !fears(mob).isEmpty(); }

    static void clearFear(final MOB mob) { FEAR.remove(mob); }

    private static List<Fear> fears(final MOB target)
    {
        synchronized(FEAR)
        {
            final List<Fear> marks=FEAR.get(target);
            if(marks==null) return Collections.emptyList();
            marks.removeIf(Fear::expired);
            if(marks.isEmpty()) FEAR.remove(target);
            return new ArrayList<>(marks);
        }
    }

    public static boolean seesFearSource(final MOB target)
    {
        for(final Fear mark:fears(target))
        {
            final MOB source=mark.source.get();
            if(source!=null && source.location()==target.location() && !immuneToFear(target)
                && CMLib.flags().canBeSeenBy(source,target)) return true;
        }
        return false;
    }

    public static boolean cannotApproach(final MOB target, final MOB opponent)
    {
        for(final Fear mark:fears(target))
            if(mark.source.get()==opponent && !immuneToFear(target)) return true;
        return false;
    }

    static void repeatSave(final MOB target, final boolean nativeTurn)
    {
        for(final Fear fear:fears(target))
        {
            if(fear.boundary!=null || !fear.repeat(nativeTurn) || target.amDead()) continue;
            if(Crownfall5eSpellcasting.rollSpellSave(target,Crownfall5eCombat.SavingThrow.WISDOM,fear.dc,true)<fear.dc) continue;
            synchronized(FEAR)
            {
                final List<Fear> marks=FEAR.get(target);
                if(marks==null || !marks.remove(fear)) continue;
                if(marks.isEmpty()) FEAR.remove(target);
            }
            target.tell("You overcome Intimidating Presence.");
        }
    }

    private static int uses(final MOB mob, final int level)
    {
        return Crownfall5eResourceLedger2024.current(mob,CLASS,PRESENCE,level);
    }

    static void rest(final MOB mob, final boolean longRest)
    {
        final int level=level(mob);
        if(longRest && level>=14)
            Crownfall5eResourceLedger2024.rest(mob,CLASS,PRESENCE,level,Crownfall5eResources2024.Rest.LONG);
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Berserker features require Barbarian level 3 and Path of the Berserker.";
        return "Berserker Frenzy: "+frenzyDice(level,false)+"d6 on the first Strength-based hit of your Reckless Rage turn."
            +(level>=6?" Mindless Rage: "+(mindless(mob)?"active":"inactive")+".":"")
            +(level>=10?" Retaliation: "+(COUNTER.contains(mob)?"on":"off")+".":"")
            +(level>=14?" Intimidating Presence: "+(uses(mob,level)>0?"available":"spent")+".":"");
    }
}
