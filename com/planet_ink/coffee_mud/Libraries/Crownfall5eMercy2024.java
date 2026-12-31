package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.PhyStats;
import com.planet_ink.coffee_mud.Items.interfaces.DeadBody;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.Skill;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Libraries.Crownfall5ePaladin2024.Condition;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.interfaces.Tickable;

/** Warrior of Mercy actions, Flurry replacements, and on-hit effects. */
public final class Crownfall5eMercy2024
{
    static final String FLURRY="Flurry of Healing and Harm";
    static final String ULTIMATE="Hand of Ultimate Mercy";
    private static final String POISON="CrownfallPhysiciansTouchPoison";
    private static final long DAY_MILLIS=86_400_000L;
    private static final EnumSet<Condition> CURABLE=EnumSet.of(Condition.BLINDED,Condition.DEAFENED,
        Condition.PARALYZED,Condition.POISONED,Condition.STUNNED);
    private enum Harm { OFF, ON, FREE }
    private static final Map<MOB,State> STATES=new WeakHashMap<>();

    private static final class State
    {
        Harm harm=Harm.OFF;
        boolean poison=true;
        long lastHarm;
    }

    private Crownfall5eMercy2024() {}

    private static synchronized State state(final MOB monk, final boolean create)
    {
        return create?STATES.computeIfAbsent(monk,key->new State()):STATES.get(monk);
    }

    static int level(final MOB monk)
    {
        return monk!=null && "MERCY".equals(Crownfall5eSubclasses.selected(monk))?Crownfall5eMonk2024.level(monk):0;
    }

    public static boolean proficient(final MOB monk, final Skill skill)
    {
        return (skill==Skill.INSIGHT || skill==Skill.MEDICINE) && level(monk)>=3;
    }

    private static int amount(final MOB monk, final int dice, final int sides)
    {
        return Math.max(0,CMLib.dice().roll(dice,sides,0)+Crownfall5eMonk2024.modifier(monk,CharStats.STAT_WISDOM));
    }

    private static long turn(final MOB monk)
    {
        final long turn=Crownfall5eInitiative.encounterTurn(monk);
        return turn==0?-1-Crownfall5eActiveFeatures.round():turn;
    }

    private static void cure(final MOB target, final Condition condition)
    {
        final Crownfall5eMartialConditions.Kind kind=Crownfall5ePaladin2024.martial(condition);
        if(kind!=null) Crownfall5eMartialConditions.clear(target,kind);
        for(final Ability effect:Collections.list(target.effects()))
            if(effect!=null && effect.canBeUninvoked() && Crownfall5ePaladin2024.matches(effect,condition)) effect.unInvoke();
        target.recoverPhyStats();
        target.recoverCharStats();
    }

    static final class Healing
    {
        final MOB target;
        final Condition cure;

        Healing(final MOB target, final Condition cure)
        {
            this.target=target;
            this.cure=cure;
        }

        boolean valid(final MOB monk)
        {
            return Crownfall5ePaladin2024.canTouch(monk,target);
        }

        CMMsg approve(final MOB monk, final Room room)
        {
            if(room==null || !valid(monk)) return null;
            final CMMsg message=CMClass.getMsg(monk,target,null,CMMsg.MASK_MAGIC|CMMsg.MSG_OK_VISUAL,
                "<S-NAME> touch(es) <T-NAMESELF> with Hand of Healing.");
            return room.okMessage(monk,message) && monk.location()==room && message.target()==target
                && message.source()==monk && valid(monk)?message:null;
        }

        void apply(final MOB monk, final Room room, final CMMsg message, final int level)
        {
            final int restored=Crownfall5eConditions.healAmount(target,amount(monk,1,Crownfall5eMonkRules2024.die(level)));
            if(cure!=null) Crownfall5eMercy2024.cure(target,cure);
            room.send(monk,message);
            monk.tell("Hand of Healing restores "+restored+" HP to "+target.name(monk)
                +(cure==null?".":" and ends "+cure.name().toLowerCase(Locale.ROOT)+"."));
        }
    }

    private static Healing healing(final MOB monk, final int level, final String entry)
    {
        final String[] parts=entry.split("(?i)\\s+CURE\\s+",2);
        final Room room=monk.location();
        final String name=parts[0].trim();
        final MOB target=name.equalsIgnoreCase("SELF")?monk:room==null || name.isEmpty()?null:room.fetchInhabitant(name);
        if(!Crownfall5ePaladin2024.canTouch(monk,target)) throw new IllegalArgumentException("Choose a living creature you can touch.");
        Condition condition=null;
        if(parts.length>1)
        {
            if(level<6) throw new IllegalArgumentException("Physician's Touch requires Monk level 6.");
            try { condition=Condition.valueOf(parts[1].trim().toUpperCase(Locale.ROOT)); }
            catch(final IllegalArgumentException invalid) { condition=null; }
            if(!CURABLE.contains(condition))
                throw new IllegalArgumentException("Choose BLINDED, DEAFENED, PARALYZED, POISONED, or STUNNED.");
        }
        return new Healing(target,condition);
    }

    private static String heal(final MOB monk, final int level, final Healing healing)
    {
        try(final Use action=Crownfall5eInitiative.reserve(monk,Cost.MAGIC,true))
        {
            if(action==null) return null;
            final Room room=monk.location();
            final CMMsg message=healing.approve(monk,room);
            if(message==null) return "Something blocks Hand of Healing.";
            if(!Crownfall5eMonk2024.spend(monk,level,1)) return "Hand of Healing requires one Focus Point.";
            action.spend();
            healing.apply(monk,room,message,level);
            return null;
        }
    }

    static String payHealingFlurry(final MOB monk, final int level, final int replacements)
    {
        synchronized(monk)
        {
            final boolean enhanced=replacements>1;
            if(enhanced && (level<11 || !Crownfall5eResourceLedger2024.spend(monk,"Monk",FLURRY,level,1)))
                return "Only one Healing replacement is available without a Flurry of Healing and Harm use.";
            final String error=Crownfall5eMonkFocus2024.pay(monk,level,true,false);
            if(error!=null && enhanced) Crownfall5eResourceLedger2024.restore(monk,"Monk",FLURRY,level,1);
            return error;
        }
    }

    private static String flurry(final MOB monk, final int level, final String entries)
    {
        final List<Healing> healing=new ArrayList<>();
        for(final String entry:entries.split("\\+",-1)) healing.add(healing(monk,level,entry));
        final int max=level>=11?Crownfall5eMonkRules2024.strikes(level,true):1;
        if(healing.size()>max) return "Choose up to "+max+" Hand of Healing replacements.";
        if(!(CMLib.combat() instanceof MUDFight)) return "The active combat library does not support Flurry of Blows.";
        return ((MUDFight)CMLib.combat()).monkStrikes(monk,monk.getVictim(),level,true,healing);
    }

    static void harm(final MOB monk, final MOB target, final boolean flurry, final boolean critical, final int delivered)
    {
        final State state=state(monk,false);
        if(state==null || delivered<=0 || target.amDead() || target.amDestroyed() || target.location()!=monk.location()) return;
        final int level=level(monk);
        if(level<3) return;
        final long turn=turn(monk);
        final boolean free;
        final boolean poison;
        synchronized(monk)
        {
            if(state.harm==Harm.OFF || state.lastHarm==turn) return;
            free=flurry && level>=11 && Crownfall5eResourceLedger2024.spend(monk,"Monk",FLURRY,level,1);
            if(!free && (state.harm==Harm.FREE || !Crownfall5eMonk2024.spend(monk,level,1))) return;
            state.lastHarm=turn;
            poison=level>=6 && state.poison;
        }
        final int necrotic=amount(monk,critical?2:1,Crownfall5eMonkRules2024.die(level));
        monk.tell("Hand of Harm adds "+necrotic+" Necrotic damage"+(free?" using Flurry of Healing and Harm.":"."));
        if(necrotic>0)
            CMLib.combat().postDamage(monk,target,null,necrotic,CMMsg.MASK_MALICIOUS|CMMsg.TYP_UNDEAD,
                Weapon.TYPE_CORRUPTING,"Hand of Harm <DAMAGE> <T-NAMESELF>.");
        if(poison && !target.amDead() && !target.amDestroyed()
            && Crownfall5eCharacterData.findByName(target,"CROWNFALL5E_IMMUNE:POISONED")==null)
            poison(monk,target);
    }

    private static void poison(final MOB monk, final MOB target)
    {
        final BooleanSupplier until=Crownfall5eInitiative.throughUpcomingTurn(monk);
        final long expires=Crownfall5eActiveFeatures.round()+2;
        synchronized(target)
        {
            final Ability current=target.fetchEffect(POISON);
            final Poison effect=current instanceof Poison?(Poison)current:new Poison();
            effect.add(until!=null?until:()->Crownfall5eActiveFeatures.round()<expires);
            if(current==null)
            {
                effect.setSavable(false);
                target.addEffect(effect);
            }
        }
        target.tell("Physician's Touch leaves you Poisoned.");
    }

    static boolean poisoned(final MOB mob)
    {
        final Ability effect=mob.fetchEffect(POISON);
        return effect instanceof Poison && ((Poison)effect).active();
    }

    static boolean endPoison(final MOB mob)
    {
        final Ability effect=mob.fetchEffect(POISON);
        if(!(effect instanceof Poison)) return false;
        final boolean active=((Poison)effect).active();
        effect.unInvoke();
        return active;
    }

    private static final class Poison extends StdAbility
    {
        private final List<BooleanSupplier> boundaries=new ArrayList<>();
        @Override public String ID() { return POISON; }
        @Override public String name() { return "Physician's Touch"; }
        @Override public String displayText() { return active()?"(Poisoned)":""; }
        @Override public int classificationCode() { return Ability.ACODE_POISON; }
        synchronized void add(final BooleanSupplier test) { boundaries.add(test); }
        synchronized boolean active()
        {
            boundaries.removeIf(test->!test.getAsBoolean());
            return !boundaries.isEmpty();
        }

        @Override public boolean tick(final Tickable target, final int tickID)
        {
            if(!active())
            {
                unInvoke();
                return false;
            }
            return super.tick(target,tickID);
        }
    }

    static boolean recentDeath(final long age)
    {
        return age>=0 && age<=DAY_MILLIS;
    }

    /** A non-respawning NPC is destroyed on its next dead tick. Keep a detached copy with the corpse. */
    public static void preserveCorpse(final MOB dead, final DeadBody corpse)
    {
        if(corpse==null || !dead.isMonster() || corpse.getSavedMOB()!=dead
            || (dead.phyStats().rejuv()!=PhyStats.NO_REJUV && dead.basePhyStats().rejuv()>0)) return;
        final MOB saved=(MOB)dead.copyOf();
        CMLib.threads().unTickAll(saved);
        saved.setStartRoom(null);
        saved.setLocation(null);
        corpse.setSavedMOB(saved,false);
    }

    private static MOB returnable(final DeadBody corpse)
    {
        final MOB target=corpse.isPlayerCorpse()?CMLib.players().getPlayerAllHosts(corpse.getMobName()):corpse.getSavedMOB();
        if(target==null || target.amDestroyed()) return null;
        if(corpse.isPlayerCorpse())
            return target.session()!=null && !target.session().isStopped() && target.location()!=null?target:null;
        return target.amDead() || !CMLib.flags().isInTheGame(target,true)?target:null;
    }

    private static boolean revive(final MOB monk, final Room room, final DeadBody corpse, final MOB target)
    {
        if(corpse.isPlayerCorpse())
        {
            if(!CMLib.utensils().resurrect(monk,room,corpse,-1)) return false;
        }
        else
        {
            if(target!=corpse.getSavedMOB()) return false;
            corpse.setSavedMOB(null,true);
            final Ability age=corpse.fetchEffect("Age");
            if(age!=null) corpse.delEffect(age);
            for(int i=0;i<room.numItems();i++)
            {
                final Item item=room.getItem(i);
                if(item!=null && item.container()==corpse) item.setContainer(null);
            }
            corpse.destroy();
            // Death already dropped copies of ordinary carried gear. Leave that loot in the room.
            for(final Item item:Collections.list(target.items()))
                if(item!=null && !CMLib.flags().isKeptOverDeath(item)) item.destroy();
            target.bringToLife(room,false);
            room.show(target,null,CMMsg.MSG_OK_VISUAL,"<S-NAME> return(s) to life.");
        }
        Crownfall5eConditions.death(target);
        for(final Condition condition:CURABLE) cure(target,condition);
        target.curState().setHitPoints(Math.min(target.maxState().getHitPoints(),Math.max(1,amount(monk,4,10))));
        return true;
    }

    private static String ultimate(final MOB monk, final int level, final String name)
    {
        if(level<17) return "Hand of Ultimate Mercy requires Monk level 17.";
        final Room room=monk.location();
        final Item item=room==null || name.isEmpty()?null:room.findItem(name);
        if(!(item instanceof DeadBody) || item.owner()!=room || item.container()!=null || !CMLib.flags().canBeSeenBy(item,monk))
            return "Choose a visible corpse you can touch.";
        final DeadBody corpse=(DeadBody)item;
        try(final Use action=Crownfall5eInitiative.reserve(monk,Cost.MAGIC,true))
        {
            if(action==null) return null;
            synchronized(corpse)
            {
                if(corpse.amDestroyed() || corpse.owner()!=room || !recentDeath(System.currentTimeMillis()-corpse.getTimeOfDeath()))
                    return "Hand of Ultimate Mercy requires a corpse no more than 24 hours old.";
                final MOB target=returnable(corpse);
                if(target==null) return "That creature's spirit cannot return.";
                final CMMsg message=CMClass.getMsg(monk,corpse,null,CMMsg.MSG_OK_VISUAL|CMMsg.MASK_MAGIC,
                    "<S-NAME> touch(es) <T-NAMESELF> with Hand of Ultimate Mercy.");
                if(!room.okMessage(monk,message) || monk.location()!=room || corpse.owner()!=room || message.target()!=corpse)
                    return "Something blocks Hand of Ultimate Mercy.";
                synchronized(monk)
                {
                    if(!Crownfall5eResourceLedger2024.spend(monk,"Monk",ULTIMATE,level,1))
                        return "Hand of Ultimate Mercy requires a long rest.";
                    if(!Crownfall5eMonk2024.spend(monk,level,5))
                    {
                        Crownfall5eResourceLedger2024.restore(monk,"Monk",ULTIMATE,level,1);
                        return "Hand of Ultimate Mercy requires five Focus Points.";
                    }
                }
                if(!revive(monk,room,corpse,target))
                {
                    synchronized(monk)
                    {
                        Crownfall5eResourceLedger2024.restore(monk,"Monk",ULTIMATE,level,1);
                        Crownfall5eResourceLedger2024.restore(monk,"Monk","Focus Points",level,5);
                    }
                    return "That creature's spirit cannot return.";
                }
                action.spend();
                room.show(monk,target,CMMsg.MSG_OK_VISUAL,"<S-NAME> restore(s) <T-NAMESELF> to life with Hand of Ultimate Mercy.");
                return "Hand of Ultimate Mercy restores "+target.name(monk)+" to life at "+target.curState().getHitPoints()+" HP.";
            }
        }
    }

    private static String herbalism(final MOB monk, final int level, final List<String> args)
    {
        if(args.isEmpty()) return "Implements of Mercy grants Herbalism Kit, Insight and Medicine proficiency.";
        if(monk.isInCombat()) return "Use the Herbalism Kit outside combat.";
        Ability herbalism=monk.fetchAbility("Herbalism");
        if(herbalism==null)
        {
            herbalism=CMClass.getAbility("Herbalism");
            if(herbalism==null) return "Native Herbalism is unavailable.";
            herbalism.setProficiency(50+5*Crownfall5eCombat.proficiencyBonus(level));
        }
        herbalism.invoke(monk,new ArrayList<>(args),null,false,0);
        return null;
    }

    static void rest(final MOB monk, final int level)
    {
        if(level>=11) Crownfall5eResourceLedger2024.rest(monk,"Monk",FLURRY,level,Crownfall5eResources2024.Rest.LONG);
        if(level>=17) Crownfall5eResourceLedger2024.rest(monk,"Monk",ULTIMATE,level,Crownfall5eResources2024.Rest.LONG);
    }

    public static String command(final MOB monk, final List<String> args)
    {
        final int level=level(monk);
        if(level<3) return "This command requires a Warrior of Mercy.";
        final State state=state(monk,true);
        if(args.isEmpty())
        {
            synchronized(monk)
            {
                final int uses=level<11?0:Crownfall5eResourceLedger2024.current(monk,"Monk",FLURRY,level);
                final int max=level<11?0:Crownfall5eResourceLedger2024.maximum(monk,"Monk",FLURRY,level);
                return "Hand of Harm: "+state.harm+". "+(level<11?"":"Flurry of Healing and Harm: "+uses+"/"+max+". ")
                    +(level<17?"":"Hand of Ultimate Mercy: "+Crownfall5eResourceLedger2024.current(monk,"Monk",ULTIMATE,level)+"/1. ")
                    +"See 5E HELP.";
            }
        }
        if(Crownfall5eConditions.incapacitated(monk) || !CMLib.flags().isAliveAwakeMobile(monk,true))
            return "You cannot use Mercy features while incapacitated.";
        final String text=String.join(" ",args.subList(1,args.size())).trim();
        final String option=args.size()>1?args.get(1).toUpperCase(Locale.ROOT):"";
        try
        {
            switch(args.get(0).toUpperCase(Locale.ROOT))
            {
            case "HEAL":
                return heal(monk,level,healing(monk,level,text.isEmpty()?"SELF":text.toUpperCase(Locale.ROOT).startsWith("CURE ")?"SELF "+text:text));
            case "FLURRY":
                return flurry(monk,level,text);
            case "HARM":
                if(args.size()<2 || args.size()>3 || !Arrays.asList("ON","OFF","FREE").contains(option)) break;
                final Harm mode=Harm.valueOf(option);
                if(mode==Harm.FREE && level<11) return "Free Hand of Harm requires Monk level 11.";
                if(args.size()==3 && (level<6 || !(args.get(2).equalsIgnoreCase("POISON") || args.get(2).equalsIgnoreCase("CLEAN")))) break;
                synchronized(monk)
                {
                    state.harm=mode;
                    if(args.size()==3) state.poison=args.get(2).equalsIgnoreCase("POISON");
                }
                return "Hand of Harm: "+mode+".";
            case "ULTIMATE": return ultimate(monk,level,text);
            case "HERBALISM": return herbalism(monk,level,args.subList(1,args.size()));
            default: break;
            }
        }
        catch(final IllegalArgumentException invalid) { return invalid.getMessage(); }
        return "Use 5E MERCY HEAL [creature] [CURE condition], FLURRY <creature+creature>, HARM <ON|OFF|FREE> [POISON|CLEAN], ULTIMATE <corpse>, or HERBALISM.";
    }
}
