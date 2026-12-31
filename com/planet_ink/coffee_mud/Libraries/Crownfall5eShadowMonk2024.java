package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.PhyStats;
import com.planet_ink.coffee_mud.Common.interfaces.TimeClock.TimeOfDay;
import com.planet_ink.coffee_mud.Exits.interfaces.Exit;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.interfaces.Environmental;
import com.planet_ink.coffee_mud.core.interfaces.Physical;
import com.planet_ink.coffee_mud.core.interfaces.Rideable;
import com.planet_ink.coffee_mud.core.interfaces.Tickable;

/** Warrior of Shadow effects and actions for CoffeeMud's room and combat-range model. */
public final class Crownfall5eShadowMonk2024
{
    public static final String DARKNESS="Spell_CrownfallShadowDarkness";
    private static final String CLOAK="CrownfallCloakOfShadows";
    private static final Map<MOB,WeakReference<Darkness>> FIELDS=new WeakHashMap<>();
    private static final Map<MOB,WeakReference<Cloak>> CLOAKS=new WeakHashMap<>();
    private static final Map<MOB,Long> ADVANTAGE=new WeakHashMap<>();
    private static final ThreadLocal<MOB> PHASING=new ThreadLocal<>();

    private Crownfall5eShadowMonk2024() {}

    static int level(final MOB monk)
    {
        if(monk==null || !"SHADOW".equals(Crownfall5eSubclasses.selected(monk))) return 0;
        return Crownfall5eMonk2024.level(monk);
    }

    static int darkvisionRange(final boolean existing)
    {
        return existing?24:12;
    }

    private static Room roomOf(final Environmental viewed, final Room fallback)
    {
        if(viewed instanceof Room) return (Room)viewed;
        if(viewed instanceof MOB) return ((MOB)viewed).location();
        return fallback;
    }

    static boolean darkvision(final MOB seer, final Environmental viewed)
    {
        if(level(seer)<3) return false;
        // CoffeeMud has a flag rather than numeric ancestry Darkvision.
        final Room room=roomOf(viewed,seer.location());
        if(room!=seer.location()) return false;
        return !(viewed instanceof MOB) || Crownfall5eMobTopple2024.range(seer,(MOB)viewed)
            <=darkvisionRange(CMLib.flags().canSeeInDark(seer));
    }

    static boolean magicalDark(final Room room)
    {
        if(room==null) return false;
        synchronized(FIELDS)
        {
            for(final WeakReference<Darkness> reference:FIELDS.values())
            {
                final Darkness field=reference.get();
                if(field!=null && field.room.get()==room) return true;
            }
        }
        return false;
    }

    static boolean obscured(final MOB viewer, final Environmental viewed)
    {
        if(viewer==null || viewer==viewed || viewed==null || viewer.location()==null) return false;
        final Room source=viewer.location(), target=roomOf(viewed,source);
        if(Crownfall5eInvocations.has(viewer,Crownfall5eInvocations.Option.DEVILS_SIGHT)
            && (!(viewed instanceof MOB) || Crownfall5eMobTopple2024.range(viewer,(MOB)viewed)<=24)) return false;
        synchronized(FIELDS)
        {
            for(final Map.Entry<MOB,WeakReference<Darkness>> entry:FIELDS.entrySet())
            {
                final Darkness effect=entry.getValue().get();
                final Room field=effect==null?null:effect.room.get();
                if(field!=null && (field==source || field==target) && entry.getKey()!=viewer) return true;
            }
        }
        return false;
    }

    private static boolean gloomy(final Room room)
    {
        if(room==null) return false;
        if(CMLib.flags().isInDark(room)) return true;
        if(room.getArea()==null || (room.domainType()&Room.INDOORS)!=0 || CMLib.flags().isLightSource(room)) return false;
        final TimeOfDay time=room.getArea().getTimeObj().getTODCode();
        return time==TimeOfDay.DAWN || time==TimeOfDay.DUSK;
    }

    private static long turn(final MOB mob)
    {
        final long owned=Crownfall5eInitiative.ownedTurn(mob);
        return owned==0?-1-Crownfall5eActiveFeatures.round():owned<0?0:owned;
    }

    static boolean takeAdvantage(final MOB mob, final boolean melee)
    {
        if(!melee) return false;
        final Long granted;
        synchronized(ADVANTAGE)
        {
            granted=ADVANTAGE.remove(mob);
        }
        return granted!=null && granted.longValue()==turn(mob);
    }

    private static int direction(final String name)
    {
        return CMLib.directions().getGoodDirectionCode(name);
    }

    private static Room nearby(final MOB monk, final String direction, final int steps)
    {
        final Room room=monk.location();
        if(room==null) return null;
        if(direction.equalsIgnoreCase("HERE")) return room;
        final int dir=direction(direction);
        if(dir<0 || room.maxRange()>steps) return null;
        final Room dest=room.getRoomInDir(dir);
        final Exit exit=room.getExitInDir(dir);
        return dest!=null && exit!=null && exit.isOpen() && CMLib.flags().canAccess(monk,dest)
            && (gloomy(room)?(darkvision(monk,room) && !obscured(monk,room)):CMLib.flags().canBeSeenBy(exit,monk))
            ?dest:null;
    }

    private static boolean canAct(final MOB monk)
    {
        return !Crownfall5eConditions.incapacitated(monk) && CMLib.flags().isAliveAwakeMobile(monk,true);
    }

    private static String darkness(final MOB monk, final int level, final Room dest)
    {
        if(dest==null) return "Choose HERE or a visible open exit for Darkness.";
        final Room origin=monk.location();
        try(final Use action=Crownfall5eInitiative.reserve(monk,Cost.MAGIC,true))
        {
            if(action==null) return null;
            final Darkness field=new Darkness(dest,turn(monk));
            final CMMsg cast=CMClass.getMsg(monk,dest,field,CMMsg.MASK_MAGIC|CMMsg.TYP_CAST_SPELL,
                "<S-NAME> conjure(s) magical darkness.");
            if(origin==null || !Crownfall5eInitiative.invokeSpell(monk,
                    ()->origin.okMessage(monk,cast) && (dest==origin || dest.okMessage(monk,cast)))
                || monk.location()!=origin || cast.source()!=monk || cast.target()!=dest
                || cast.sourceMinor()!=CMMsg.TYP_CAST_SPELL) return "Something blocks Darkness.";
            synchronized(monk)
            {
                if(!canAct(monk) || monk.location()!=origin) return "You cannot cast Darkness right now.";
                if(!Crownfall5eMonk2024.spend(monk,level,1)) return "Darkness requires one Focus Point.";
                final boolean invoked=Crownfall5eConcentration.invoke(monk,Crownfall5eSpellCatalog.find(DARKNESS),()->{
                    field.setInvoker(monk);
                    monk.addEffect(field);
                    if(monk.fetchEffect(DARKNESS)!=field) return false;
                    synchronized(FIELDS) { FIELDS.put(monk,new WeakReference<>(field)); }
                    Crownfall5eConcentration.effectAttached(field);
                    return true;
                });
                if(!invoked)
                {
                    Crownfall5eResourceLedger2024.restore(monk,"Monk","Focus Points",level,1);
                    return "Something blocks Darkness.";
                }
                action.spend();
            }
            Crownfall5eInitiative.invokeSpell(monk,()->{ origin.send(monk,cast); return true; });
            Crownfall5eRest.cast(monk,field);
            return "Shadow Arts casts Darkness for one Focus Point.";
        }
    }

    private static String moveDarkness(final MOB monk, final Room destination)
    {
        if(destination==null) return "Choose HERE or a visible open exit within 60 feet.";
        Crownfall5eConcentration.refresh(monk);
        final long turn=turn(monk);
        if(turn==0 || (turn>0 && !Crownfall5eInitiative.atTurnStart(monk)))
            return "Move Darkness at the start of your turn, before taking another action or moving.";
        synchronized(FIELDS)
        {
            final WeakReference<Darkness> reference=FIELDS.get(monk);
            final Darkness field=reference==null?null:reference.get();
            if(field==null) return "You are not concentrating on Shadow Arts Darkness.";
            if(field.created==turn || field.moved==turn) return "You can move Darkness once at the start of a later turn.";
            if(field.room.get()==destination) return "Your Darkness is already there.";
            field.room=new WeakReference<>(destination);
            field.moved=turn;
        }
        destination.showHappens(CMMsg.MSG_OK_VISUAL,"Magical darkness pours into the area.");
        return "You move your Darkness.";
    }

    private static String illusion(final MOB monk, final int level, final List<String> args)
    {
        if(args.isEmpty() || !(args.get(0).equalsIgnoreCase("IMAGE") || args.get(0).equalsIgnoreCase("SOUND")))
            return "Use 5E SHADOW ILLUSION IMAGE <object> or ILLUSION SOUND <description>.";
        final Crownfall5eIllusionist2024.Cast cast;
        try
        {
            cast=Crownfall5eIllusionist2024.shadowMinor(monk,args,Crownfall5eMonk2024.focusDC(monk,level));
        }
        catch(final IllegalArgumentException invalid) { return invalid.getMessage(); }
        try(final Use action=Crownfall5eInitiative.reserve(monk,Cost.MAGIC,true))
        {
            if(action==null) return null;
            final Ability tool=cast.castingAbility();
            if(!Crownfall5eInitiative.invokeSpell(monk,()->cast.create(tool))) return "Something blocks Minor Illusion.";
            action.spend();
            Crownfall5eRest.cast(monk,tool);
            return "Shadow Arts casts Minor Illusion.";
        }
    }

    private static String step(final MOB monk, final int level, final String place, final boolean improved)
    {
        if(level<6 || (improved && level<11)) return "Shadow Step requires Monk level 6, or level 11 for Improved Shadow Step.";
        if(monk.riding()!=null || (monk instanceof Rideable
            && ((Rideable)monk).numRiders()>0)) return "Dismount before using Shadow Step.";
        final Room origin=monk.location();
        if(origin==null) return "Choose a destination for Shadow Step.";
        final MOB foe=monk.getVictim();
        final boolean inCombat=foe!=null && foe.location()==origin;
        final boolean rangeMove=place.matches("[+-][0-9]{1,2}");
        final Room dest=rangeMove?origin:nearby(monk,place,12);
        if(dest==null || (dest==origin && !rangeMove) || (!improved && (!gloomy(origin) || !gloomy(dest)))
            || obscured(monk,dest)) return "Choose a visible shadow within 60 feet, or use an empowered step at level 11.";
        final int from=inCombat?Crownfall5eMobTopple2024.range(monk,foe):-1;
        final int delta=rangeMove?Integer.parseInt(place):0, to=from+delta;
        if(rangeMove && (from<0 || delta==0 || Math.abs(delta)>12 || to<0 || to>origin.maxRange()
            || !CMLib.flags().canBeSeenBy(foe,monk)
            || (foe.getVictim()!=null && foe.getVictim()!=monk))) return "Choose a visible combat position within 60 feet.";
        final CMMsg leave=CMClass.getMsg(monk,origin,null,CMMsg.MSG_LEAVE|CMMsg.MASK_MAGIC,
            "<S-NAME> vanish(es) into shadow.");
        final CMMsg enter=CMClass.getMsg(monk,dest,null,CMMsg.MSG_ENTER|CMMsg.MASK_MAGIC,
            "<S-NAME> step(s) out of shadow.");
        final CMMsg shift=CMClass.getMsg(monk,null,null,CMMsg.MSG_OK_VISUAL|CMMsg.MASK_MAGIC,
            "<S-NAME> teleport(s) through shadow.");
        try(final Use bonus=Crownfall5eInitiative.reserve(monk,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(monk,bonus)) return null;
            if((rangeMove?!origin.okMessage(monk,shift):(!origin.okMessage(monk,leave) || !dest.okMessage(monk,enter)
                || enter.target()!=dest || leave.sourceMinor()!=CMMsg.TYP_LEAVE || enter.targetMinor()!=CMMsg.TYP_ENTER))
                || monk.location()!=origin || !canAct(monk)
                || (rangeMove && Crownfall5eMobTopple2024.range(monk,foe)!=from))
                return "Something blocks Shadow Step.";
            if(improved && !Crownfall5eMonk2024.spend(monk,level,1)) return "Improved Shadow Step requires one Focus Point.";
            Crownfall5eClassSpell.spendBonus(monk,bonus);
            if(rangeMove)
            {
                monk.setRangeToTarget(to);
                if(foe.getVictim()==monk) foe.setRangeToTarget(to);
                origin.send(monk,shift);
            }
            else
            {
                Crownfall5eRest.moved(monk,origin,dest);
                origin.send(monk,leave);
                dest.bringMobHere(monk,false);
                if(monk.getVictim()!=null && monk.getVictim().location()!=dest) monk.makePeace(false);
                dest.send(monk,enter);
            }
            final long turn=turn(monk);
            synchronized(ADVANTAGE) { ADVANTAGE.put(monk,Long.valueOf(turn)); }
            if(improved && CMLib.combat() instanceof MUDFight)
                ((MUDFight)CMLib.combat()).shadowStrike(monk,monk.getVictim());
            return improved?"Improved Shadow Step teleports you.":"Shadow Step teleports you.";
        }
    }

    private static Cloak cloakEffect(final MOB monk)
    {
        synchronized(CLOAKS)
        {
            final WeakReference<Cloak> reference=CLOAKS.get(monk);
            return reference==null?null:reference.get();
        }
    }

    static boolean cloaked(final MOB monk)
    {
        final Cloak cloak=cloakEffect(monk);
        return cloak!=null && cloak.active();
    }

    static boolean unseen(final MOB subject, final MOB viewer)
    {
        return cloaked(subject) && !CMLib.flags().canBeSeenBy(subject,viewer);
    }

    static void endTurn(final MOB monk)
    {
        synchronized(ADVANTAGE) { ADVANTAGE.remove(monk); }
        final Cloak effect=cloakEffect(monk);
        if(effect!=null) effect.finishTurn(monk);
    }

    static void incapacitated(final MOB monk)
    {
        final Cloak effect=cloakEffect(monk);
        if(effect!=null) effect.unInvoke();
    }

    private static String cloak(final MOB monk, final int level)
    {
        if(level<17) return "Cloak of Shadows requires Monk level 17.";
        if(!gloomy(monk.location())) return "Cloak of Shadows requires dim light or darkness.";
        if(cloaked(monk)) return "Your Cloak of Shadows is already active.";
        try(final Use action=Crownfall5eInitiative.reserve(monk,Cost.MAGIC,true))
        {
            if(action==null) return null;
            if(!Crownfall5eMonk2024.spend(monk,level,3)) return "Cloak of Shadows requires three Focus Points.";
            final Cloak effect=new Cloak();
            effect.setInvoker(monk);
            monk.addEffect(effect);
            synchronized(CLOAKS) { CLOAKS.put(monk,new WeakReference<>(effect)); }
            monk.recoverPhyStats();
            action.spend();
            return "Cloak of Shadows shrouds you.";
        }
    }

    static boolean phasedStep(final MOB mob)
    {
        return PHASING.get()==mob;
    }

    private static String phase(final MOB monk, final String direction)
    {
        final Cloak cloak=cloakEffect(monk);
        if(cloak==null || !cloak.active()) return "Activate Cloak of Shadows first.";
        if(Crownfall5eInitiative.ownedTurn(monk)<=0) return "Phase through an occupied space on your initiative turn.";
        final Room source=monk.location();
        final int dir=direction(direction);
        final Room dest=source==null || dir<0?null:source.getRoomInDir(dir);
        if(dest==null || dest.numInhabitants()==0) return "Choose an occupied room through an open exit.";
        PHASING.set(monk);
        try
        {
            if(!CMLib.tracking().walk(monk,dir,false,false,true) || monk.location()!=dest)
                return "You could not phase through that space.";
            cloak.crossed(source,dest);
        }
        finally { PHASING.remove(); }
        return "You phase through an occupied space as difficult terrain.";
    }

    public static String command(final MOB monk, final List<String> args)
    {
        final int level=level(monk);
        if(level<3) return "This command requires a Warrior of Shadow.";
        if(args.isEmpty())
            return "Shadow Arts grants Darkvision and Minor Illusion. "+Crownfall5eConcentration.status(monk)
                +(cloaked(monk)?" Cloak of Shadows is active.":"")+" See 5E HELP.";
        if(!canAct(monk)) return "You cannot use shadow techniques while incapacitated.";
        final String where=args.size()==2?args.get(1):"HERE";
        switch(args.get(0).toUpperCase(Locale.ROOT))
        {
        case "DARKNESS": if(args.size()<=2) return darkness(monk,level,nearby(monk,where,12)); break;
        case "MOVE": if(args.size()<=2) return moveDarkness(monk,nearby(monk,where,12)); break;
        case "ILLUSION": return illusion(monk,level,args.subList(1,args.size()));
        case "STEP":
            if(args.size()==2) return step(monk,level,where,false);
            if(args.size()==3 && args.get(1).equalsIgnoreCase("EMPOWER")) return step(monk,level,args.get(2),true);
            break;
        case "CLOAK": if(args.size()==1) return cloak(monk,level); break;
        case "PHASE": if(args.size()==2) return phase(monk,where); break;
        default: break;
        }
        return "Use 5E SHADOW DARKNESS [direction], MOVE [direction], ILLUSION <IMAGE|SOUND> <description>, STEP [EMPOWER] <direction|signed steps>, CLOAK, or PHASE <direction>.";
    }

    private static final class Darkness extends StdAbility
    {
        private volatile WeakReference<Room> room;
        private final long created;
        private long moved;
        Darkness(final Room room, final long turn)
        {
            this.room=new WeakReference<>(room);
            created=turn;
            setSavable(false);
        }
        @Override public String ID() { return DARKNESS; }
        @Override public String name() { return "Darkness"; }
        @Override public int classificationCode() { return Ability.ACODE_SPELL|Ability.DOMAIN_EVOCATION; }
        @Override public String displayText() { return "(Concentrating on Darkness)"; }

        @Override public boolean tick(final Tickable ticking, final int tickID)
        {
            final MOB caster=invoker();
            if(caster!=null) Crownfall5eConcentration.refresh(caster);
            return affecting()!=null && affecting().fetchEffect(ID())==this && super.tick(ticking,tickID);
        }

        @Override public void unInvoke()
        {
            final MOB caster=invoker();
            synchronized(FIELDS)
            {
                final WeakReference<Darkness> reference=FIELDS.get(caster);
                if(reference!=null && reference.get()==this) FIELDS.remove(caster);
            }
            super.unInvoke();
        }
    }

    private static final class Cloak extends StdAbility
    {
        private final long expiry=System.nanoTime()+60_000_000_000L;
        private WeakReference<Room> occupied=new WeakReference<>(null), safe=new WeakReference<>(null);
        private long round=Crownfall5eActiveFeatures.round();
        Cloak() { setSavable(false); }
        @Override public String ID() { return CLOAK; }
        @Override public String name() { return "Cloak of Shadows"; }
        @Override public String displayText() { return active()?"(Cloak of Shadows)":""; }
        boolean active() { return System.nanoTime()-expiry<0; }

        @Override public void affectPhyStats(final Physical affected, final PhyStats stats)
        {
            if(active()) stats.setDisposition(stats.disposition()|PhyStats.IS_INVISIBLE);
        }

        synchronized void crossed(final Room from, final Room inside)
        {
            if(occupied.get()!=from) safe=new WeakReference<>(from);
            occupied=new WeakReference<>(inside);
        }

        synchronized void shunt(final MOB monk)
        {
            final Room origin=safe.get(), inside=occupied.get();
            occupied.clear();
            safe.clear();
            if(origin!=null && !origin.amDestroyed() && inside!=null && monk.location()==inside && inside.numInhabitants()>1)
            {
                origin.bringMobHere(monk,false);
                if(monk.getVictim()!=null && monk.getVictim().location()!=origin) monk.makePeace(false);
                monk.tell("You are shunted to the last open space.");
            }
        }

        void finishTurn(final MOB monk)
        {
            final boolean bright=!gloomy(monk.location());
            shunt(monk);
            if(bright) unInvoke();
        }

        @Override public boolean tick(final Tickable ticking, final int tickID)
        {
            final MOB monk=invoker();
            if(monk==null || !active() || monk.amDead() || Crownfall5eConditions.incapacitated(monk))
            {
                unInvoke();
                return false;
            }
            final long now=Crownfall5eActiveFeatures.round();
            if(!Crownfall5eInitiative.enrolled(monk) && now!=round) finishTurn(monk);
            round=now;
            return monk.fetchEffect(ID())==this && super.tick(ticking,tickID);
        }

        @Override public void unInvoke()
        {
            final MOB monk=invoker();
            super.unInvoke();
            if(monk!=null)
            {
                synchronized(CLOAKS)
                {
                    final WeakReference<Cloak> reference=CLOAKS.get(monk);
                    if(reference!=null && reference.get()==this) CLOAKS.remove(monk);
                }
                shunt(monk);
                monk.recoverPhyStats();
            }
        }
    }
}
