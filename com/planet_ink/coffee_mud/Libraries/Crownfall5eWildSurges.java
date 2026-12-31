package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.IntUnaryOperator;

import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.PhyStats;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.RawMaterial;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMProps;
import com.planet_ink.coffee_mud.core.interfaces.Environmental;
import com.planet_ink.coffee_mud.core.interfaces.Physical;
import com.planet_ink.coffee_mud.core.interfaces.Tickable;

public final class Crownfall5eWildSurges
{
    private static final String ID="CrownfallWildSurge";
    private static final long MINUTE=60_000_000_000L;
    private static final Map<MOB,List<WeakReference<MOB>>> TARGETS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final ThreadLocal<Cast> CAST=new ThreadLocal<>();
    private static final Set<MOB> LIGHT_SOURCES=Collections.newSetFromMap(new WeakHashMap<MOB,Boolean>());

    private enum Mark
    {
        REPEAT, REGENERATION, SAVE_PRESSURE, ODDITY, QUICK, PHASE, MAXIMIZE, RESIST, PLANT, BLINK,
        INVISIBLE, SHIELD, IGNITION, REBIRTH, FEAR, LIGHT, PIERCING
    }

    private static final String[] ROWS={
        "Recurring surges","Friendly visitor","Regeneration","Weakened spell saves","Strange appearance",
        "Rapid casting","Astral phase","Maximum spell damage","Damage resistance","Potted plant",
        "Short teleports","Invisibility","Spectral shield","Extra action","Random spell",
        "Igniting touch","Revival","Frightened","Teleport","Poisoned creature","Bright aura",
        "Life drain","Lightning arcs","Piercing vulnerability","Recovery"
    };

    private Crownfall5eWildSurges() {}

    public static String table()
    {
        final StringBuilder text=new StringBuilder("Wild Magic Surge rows");
        for(int i=0;i<ROWS.length;i++) text.append('\n').append(i+1).append(" (").append(4*i+1).append('-').append(4*i+4)
            .append(") ").append(ROWS[i]);
        return text.toString();
    }

    private static Surge effect(final MOB mob)
    {
        if(mob==null) return null;
        final Ability effect=mob.fetchEffect(ID);
        return effect instanceof Surge?(Surge)effect:null;
    }

    private static Surge give(final MOB mob, final Mark mark, final long duration)
    {
        final long turn=key(mob);
        synchronized(mob)
        {
            Surge effect=effect(mob);
            if(effect==null)
            {
                effect=new Surge();
                effect.setSavable(false);
                mob.addEffect(effect);
            }
            effect.set(mark,duration,turn);
            return effect;
        }
    }

    private static boolean active(final MOB mob, final Mark mark)
    {
        final Surge effect=effect(mob);
        return effect!=null && effect.active(mark);
    }

    private static long key(final MOB mob)
    {
        final long owned=Crownfall5eInitiative.ownedTurn(mob);
        return owned==0?-1-Crownfall5eActiveFeatures.round():owned;
    }

    private static boolean nearby(final MOB a, final MOB b, final int range)
    {
        return b!=null && !b.amDead() && !b.amDestroyed() && a.location()!=null && a.location()==b.location()
            && Crownfall5eMobTopple2024.range(a,b)<=range;
    }

    public static String targets(final MOB mob, final List<MOB> selected)
    {
        if(Crownfall5eWildMagic2024.level(mob)==0) return "Wild surge targets require a Wild Magic Sorcerer.";
        if(selected.isEmpty()) { TARGETS.remove(mob); return "Wild surge targets cleared."; }
        if(selected.size()>3 || selected.contains(null)) return "Choose up to three creatures in this room.";
        final List<WeakReference<MOB>> refs=new ArrayList<>();
        for(final MOB target:selected) refs.add(new WeakReference<>(target));
        TARGETS.put(mob,refs);
        return "Wild surge targets selected.";
    }

    private static List<MOB> selected(final MOB mob, final boolean allies, final int range)
    {
        final List<MOB> result=new ArrayList<>();
        final List<WeakReference<MOB>> refs=TARGETS.get(mob);
        if(refs==null) return result;
        final Set<MOB> group=mob.getGroupMembers(new HashSet<>());
        for(final WeakReference<MOB> ref:refs)
        {
            final MOB target=ref.get();
            if(target!=mob && nearby(mob,target,range) && CMLib.flags().canBeSeenBy(target,mob)
                && (allies?group.contains(target):mob.mayIFight(target))
                && !result.contains(target)) result.add(target);
        }
        return result;
    }

    private static MOB ally(final MOB mob)
    {
        final List<MOB> selected=selected(mob,true,60);
        if(!selected.isEmpty()) return selected.get(0);
        for(final MOB member:mob.getGroupMembers(new HashSet<>()))
            if(member!=mob && nearby(mob,member,60)) return member;
        return null;
    }

    private static MOB randomCreature(final MOB mob, final IntUnaryOperator dice)
    {
        final Room room=mob.location();
        if(room==null) return mob;
        final List<MOB> choices=new ArrayList<>();
        for(int i=0;i<room.numInhabitants();i++)
        {
            final MOB target=room.fetchInhabitant(i);
            if(nearby(mob,target,12) && (target==mob || mob.mayIFight(target))) choices.add(target);
        }
        return choices.isEmpty()?mob:choices.get(dice.applyAsInt(choices.size())-1);
    }

    private static void duration(final MOB mob, final Mark mark, final String message)
    {
        give(mob,mark,MINUTE);
        mob.recoverPhyStats();
        mob.tell(message);
    }

    static void apply(final MOB mob, final int row, final IntUnaryOperator dice)
    {
        mob.tell("Wild Magic Surge: "+ROWS[row-1]+".");
        switch(row)
        {
        case 1: give(mob,Mark.REPEAT,MINUTE); break;
        case 2: visitor(mob,dice.applyAsInt(4)); break;
        case 3: give(mob,Mark.REGENERATION,MINUTE); break;
        case 4: give(mob,Mark.SAVE_PRESSURE,MINUTE); break;
        case 5: oddity(mob,dice.applyAsInt(8)); break;
        case 6: give(mob,Mark.QUICK,MINUTE); break;
        case 7:
            give(mob,Mark.PHASE,MINUTE).phaseBoundary=Crownfall5eInitiative.throughUpcomingTurn(mob);
            mob.recoverPhyStats();
            break;
        case 8: give(mob,Mark.MAXIMIZE,MINUTE); break;
        case 9: give(mob,Mark.RESIST,MINUTE); break;
        case 10: give(mob,Mark.PLANT,MINUTE); mob.recoverPhyStats(); break;
        case 11: give(mob,Mark.BLINK,MINUTE); break;
        case 12:
            duration(mob,Mark.INVISIBLE,"Wild magic makes you invisible.");
            for(final MOB ally:selected(mob,true,6)) duration(ally,Mark.INVISIBLE,"Wild magic makes you invisible.");
            break;
        case 13: give(mob,Mark.SHIELD,MINUTE); break;
        case 14:
            Crownfall5eInitiative.wildAction(mob);
            mob.tell("Wild magic grants an extra action this turn.");
            break;
        case 15: randomSpell(mob,dice.applyAsInt(10),dice); break;
        case 16: give(mob,Mark.IGNITION,MINUTE); break;
        case 17: give(mob,Mark.REBIRTH,60*MINUTE); break;
        case 18:
        {
            final MOB source=mob.getVictim();
            final MOB foe=source!=null?source:randomCreature(mob,dice);
            if(Crownfall5eBerserker2024.immuneToFear(mob)) break;
            final Surge mark=give(mob,Mark.FEAR,MINUTE);
            mark.fear=new WeakReference<>(foe==mob?null:foe);
            mark.fearBoundary=Crownfall5eInitiative.throughUpcomingTurn(mob);
            break;
        }
        case 19: give(mob,Mark.BLINK,6_000_000_000L).singleBlink=true; break;
        case 20:
        {
            final long deadline=System.nanoTime()+dice.applyAsInt(4)*60*MINUTE;
            Crownfall5eMartialConditions.apply(randomCreature(mob,dice),Crownfall5eMartialConditions.Kind.POISONED,
                ()->System.nanoTime()-deadline<0,0);
            break;
        }
        case 21:
            duration(mob,Mark.LIGHT,"Brilliant light surrounds you.");
            synchronized(LIGHT_SOURCES) { LIGHT_SOURCES.add(mob); }
            break;
        case 22: strike(mob,true); break;
        case 23: strike(mob,false); break;
        case 24:
            if(mob.location()!=null)
                for(final java.util.Enumeration<MOB> all=mob.location().inhabitants();all.hasMoreElements();)
                {
                    final MOB target=all.nextElement();
                    if(nearby(mob,target,6) && (target==mob || mob.mayIFight(target))) give(target,Mark.PIERCING,MINUTE);
                }
            break;
        case 25: recovery(mob,dice.applyAsInt(6)); break;
        default: throw new IllegalArgumentException("Invalid Wild Magic Surge row.");
        }
    }

    private static void oddity(final MOB mob, final int result)
    {
        final Surge effect=give(mob,Mark.ODDITY,result==8?1440*MINUTE:MINUTE);
        effect.oddity=result;
        mob.recoverPhyStats();
        mob.tell("Wild magic leaves you with "+Surge.ODDITIES[result-1]+".");
    }

    private static void visitor(final MOB owner, final int result)
    {
        final Room room=owner.location();
        if(room==null) return;
        final MOB visitor=CMClass.getMOB("GenMob");
        if(visitor==null) return;
        final String name=new String[]{"a clockwork duodrone","a curious flumph","a clockwork monodrone","a luminous unicorn"}[result-1];
        visitor.setName(name);
        visitor.setDisplayText(name+" watches peacefully.");
        visitor.setSavable(false);
        visitor.basePhyStats().setRejuv(PhyStats.NO_REJUV);
        final Ability noXP=CMClass.getAbility("Prop_ModExperience","0");
        if(noXP!=null) visitor.addNonUninvokableEffect(noXP);
        visitor.addTattoo("SYSTEM_SUMMONED");
        visitor.recoverPhyStats();
        visitor.bringToLife(room,true);
        final Visitor effect=new Visitor();
        effect.startTickDown(owner,visitor,ticks(60));
        room.show(owner,visitor,CMMsg.MSG_OK_VISUAL,"<T-NAME> appears in a ripple of wild magic.");
    }

    private static int ticks(final int seconds) { return (int)Math.ceil(seconds*1000.0/CMProps.getTickMillis())+1; }

    private static final class Visitor extends StdAbility
    {
        private final long expires=System.nanoTime()+MINUTE;
        @Override public String ID() { return "CrownfallWildVisitor"; }
        @Override public boolean tick(final Tickable ticking, final int tickID)
        {
            if(System.nanoTime()-expires>=0) { unInvoke(); return false; }
            return super.tick(ticking,tickID);
        }
        @Override public void unInvoke()
        {
            final Physical target=affecting();
            super.unInvoke();
            if(target!=null && !target.amDestroyed()) target.destroy();
        }
    }

    private static void strike(final MOB mob, final boolean drain)
    {
        final List<MOB> targets=selected(mob,false,6);
        if(targets.isEmpty() && nearby(mob,mob.getVictim(),6)) targets.add(mob.getVictim());
        int drained=0;
        for(final MOB target:targets)
        {
            final int hp=target.curState().getHitPoints();
            damage(mob,target,CMLib.dice().roll(drain?1:4,10,0),drain?CMMsg.TYP_UNDEAD:CMMsg.TYP_ELECTRIC,
                drain?Weapon.TYPE_CORRUPTING:Weapon.TYPE_STRIKING);
            drained+=Math.max(0,hp-target.curState().getHitPoints());
        }
        if(drain && drained>0) Crownfall5eConditions.heal(mob,drained);
    }

    private static void damage(final MOB mob, final MOB target, final int amount, final int code, final int type)
    {
        CMLib.combat().postDamage(mob,target,null,amount,CMMsg.MASK_ALWAYS|code,type,"Wild magic <DAMAGES> <T-NAME>.");
    }

    private static void recovery(final MOB mob, final int result)
    {
        final MOB ally=ally(mob);
        switch(result)
        {
        case 1: Crownfall5eConditions.heal(mob,CMLib.dice().roll(2,10,0)); break;
        case 2: if(ally!=null) Crownfall5eConditions.heal(ally,CMLib.dice().roll(2,10,0)); break;
        case 3: Crownfall5eSpellSlots.restoreLowest(mob); break;
        case 4: if(ally!=null) Crownfall5eSpellSlots.restoreLowest(ally); break;
        case 5: Crownfall5eSorcerer2024.restore(mob,Crownfall5eSorcerer2024.level(mob),20); break;
        case 6:
            final Surge effect=give(mob,Mark.ODDITY,1440*MINUTE);
            effect.oddity=9;
            effect.oddityUntil=System.nanoTime()+MINUTE;
            mob.recoverPhyStats();
            mob.tell("All eight strange transformations appear at once.");
            break;
        default: break;
        }
    }

    private static void randomSpell(final MOB mob, final int result, final IntUnaryOperator dice)
    {
        if(mob.location()==null) return;
        if(result==2)
        {
            final int raw=CMLib.dice().roll(8,6,0);
            final int dc=Crownfall5eSpellcasting.spellSaveDC("SORCERER",Crownfall5eSorcerer2024.level(mob),mob.charStats().getStat(CharStats.STAT_CHARISMA));
            final List<MOB> targets=Collections.list(mob.location().inhabitants());
            for(final MOB target:targets)
                if(nearby(mob,target,4) && (target==mob || mob.mayIFight(target)))
                    damage(mob,target,Crownfall5eSpellcasting.rollSaveAgainstSpell(target,SavingThrow.DEXTERITY,dc,false,false)>=dc?raw/2:raw,
                        CMMsg.TYP_FIRE,Weapon.TYPE_BURNING);
            return;
        }
        if(result==7)
        {
            final MOB target=mob.getVictim();
            if(nearby(mob,target,24) && mob.mayIFight(target) && !shield(target))
                damage(mob,target,CMLib.dice().roll(7,4,7),CMMsg.TYP_CAST_SPELL,Weapon.TYPE_BURSTING);
            return;
        }
        final String[] ids={"Spell_Confusion","","Spell_MindFog","Spell_Fly","Spell_Grease",
            "Spell_Levitate","","Spell_MirrorImage","Spell_PolymorphSelf","Spell_DetectInvisible"};
        final Ability ability=CMClass.getAbility(ids[result-1]);
        if(ability==null) return;
        final MOB target=result==4?randomCreature(mob,dice):mob;
        final List<String> args=result==9?new ArrayList<>(Arrays.asList("Goat")):new ArrayList<>();
        ability.setProficiency(100);
        Crownfall5eInitiative.invokeSpell(mob,()->ability.invoke(mob,args,target,true,0));
    }

    public static boolean quick(final MOB mob) { return active(mob,Mark.QUICK); }
    public static boolean shield(final MOB mob) { return active(mob,Mark.SHIELD); }
    public static boolean phased(final MOB mob) { return active(mob,Mark.PHASE); }
    public static boolean incapacitated(final MOB mob) { return phased(mob) || active(mob,Mark.PLANT); }
    static void clearFear(final MOB mob)
    {
        final Surge effect=effect(mob);
        if(effect!=null) effect.take(Mark.FEAR);
    }

    static boolean hasFear(final MOB mob)
    {
        final Surge effect=effect(mob);
        return effect!=null && effect.active(Mark.FEAR);
    }

    public static boolean afraid(final MOB mob)
    {
        final Surge effect=effect(mob);
        if(effect==null || !effect.active(Mark.FEAR) || effect.fear==null) return false;
        final MOB source=effect.fear.get();
        return source!=null && source.location()==mob.location() && CMLib.flags().canBeSeenBy(source,mob);
    }
    public static boolean perception(final MOB mob)
    {
        final Surge effect=effect(mob);
        return effect!=null && effect.active(Mark.ODDITY) && (effect.oddity==6
            || (effect.oddity==9 && System.nanoTime()-effect.oddityUntil<0));
    }

    public static int received(final MOB mob, final int type, final int amount)
    {
        if(phased(mob)) return 0;
        return active(mob,Mark.PLANT) || (type==Weapon.TYPE_PIERCING && active(mob,Mark.PIERCING))
            ?(int)Math.min(Integer.MAX_VALUE,2L*amount):amount;
    }

    public static boolean unseen(final MOB attacker, final MOB defender)
    {
        return active(attacker,Mark.INVISIBLE) && !CMLib.flags().canBeSeenBy(attacker,defender);
    }

    public static void dropped(final MOB mob)
    {
        final Surge effect=effect(mob);
        if(effect!=null && effect.take(Mark.PLANT)) mob.recoverPhyStats();
    }

    public static boolean resists(final MOB mob) { return active(mob,Mark.RESIST); }

    public static boolean revive(final MOB mob)
    {
        final Surge effect=effect(mob);
        if(effect==null || !effect.take(Mark.REBIRTH)) return false;
        mob.curState().setHitPoints(Math.max(1,mob.maxState().getHitPoints()));
        mob.tell("Wild magic brings you back to life.");
        return true;
    }

    public static void action(final MOB mob)
    {
        final Surge effect=effect(mob);
        if(effect!=null && effect.take(Mark.INVISIBLE)) mob.recoverPhyStats();
    }

    public static final class Cast
    {
        final MOB mob;
        boolean pressure, maximize;

        Cast(final MOB mob) { this.mob=mob; }

        public boolean invoke(final BooleanSupplier spell)
        {
            final Surge effects=effect(mob);
            if(effects==null) return spell.getAsBoolean();
            final Cast previous=CAST.get();
            CAST.set(this);
            boolean cast=false;
            try
            {
                cast=spell.getAsBoolean();
                return cast;
            }
            finally
            {
                if(cast)
                {
                    if(pressure) effects.take(Mark.SAVE_PRESSURE);
                    if(maximize) effects.take(Mark.MAXIMIZE);
                }
                if(previous==null) CAST.remove();
                else CAST.set(previous);
            }
        }
    }

    public static Cast cast(final MOB mob) { return new Cast(mob); }

    public static boolean disadvantage(final MOB caster)
    {
        final Cast cast=CAST.get();
        if(cast==null || cast.mob!=caster || !active(caster,Mark.SAVE_PRESSURE)) return false;
        cast.pressure=true;
        return true;
    }

    public static boolean maximize(final MOB caster)
    {
        final Cast cast=CAST.get();
        if(cast==null || cast.mob!=caster || !active(caster,Mark.MAXIMIZE)) return false;
        cast.maximize=true;
        return true;
    }

    public static String blink(final MOB mob, final String direction)
    {
        final Surge effect=effect(mob);
        if(effect==null || !effect.active(Mark.BLINK)) return "No teleport surge is active.";
        if(Crownfall5eConditions.incapacitated(mob)) return "You cannot teleport while incapacitated.";
        final Room room=mob.location();
        final int exit=CMLib.directions().getGoodDirectionCode(direction);
        if(room==null || exit<0 || room.getRoomInDir(exit)==null || room.getExitInDir(exit)==null || !room.getExitInDir(exit).isOpen())
            return "Choose a visible, open adjacent exit.";
        if(effect.singleBlink)
        {
            if(!CMLib.tracking().walk(mob,exit,false,false)) return null;
            effect.take(Mark.BLINK);
        }
        else
        {
            try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(mob,use) || !CMLib.tracking().walk(mob,exit,false,false)) return null;
                Crownfall5eClassSpell.spendBonus(mob,use);
            }
        }
        return "Wild magic carries you through the adjacent exit.";
    }

    static void turn(final MOB mob, final long owned)
    {
        if(owned<0) return;
        final Surge effect=effect(mob);
        if(effect==null) return;
        final long turn=owned==0?-1-Crownfall5eActiveFeatures.round():owned;
        if(effect.current==Long.MIN_VALUE) effect.current=turn;
        if(effect.current==turn) return;
        effect.current=turn;
        final boolean plant=effect.take(Mark.PLANT);
        final boolean phase=effect.active(Mark.PHASE) && effect.phaseBoundary==null && ++effect.phaseTurns>=2 && effect.take(Mark.PHASE);
        if(plant || phase) mob.recoverPhyStats();
        if(effect.active(Mark.FEAR) && effect.fearBoundary==null && ++effect.fearTurns>=2) effect.take(Mark.FEAR);
        if(effect.active(Mark.REGENERATION)) Crownfall5eConditions.heal(mob,5);
        if(owned==0 && effect.active(Mark.LIGHT) && mob.location()!=null)
        {
            for(final java.util.Enumeration<MOB> all=mob.location().inhabitants();all.hasMoreElements();)
            {
                final MOB target=all.nextElement();
                if(target!=mob && nearby(mob,target,1) && mob.mayIFight(target))
                {
                    final long deadline=System.nanoTime()+6_000_000_000L;
                    Crownfall5eMartialConditions.apply(target,Crownfall5eMartialConditions.Kind.BLINDED,()->System.nanoTime()-deadline<0,0);
                }
            }
        }
        if(effect.active(Mark.REPEAT) && !Crownfall5eWildMagic2024.pending(mob))
            Crownfall5eWildMagic2024.surge(mob,sides->CMLib.dice().roll(1,sides,0),true);
    }

    static void endTurn(final MOB mob)
    {
        final List<MOB> sources;
        synchronized(LIGHT_SOURCES)
        {
            if(LIGHT_SOURCES.isEmpty()) return;
            sources=new ArrayList<>(LIGHT_SOURCES);
        }
        for(final MOB source:sources)
        {
            if(!active(source,Mark.LIGHT))
            {
                synchronized(LIGHT_SOURCES) { if(!active(source,Mark.LIGHT)) LIGHT_SOURCES.remove(source); }
                continue;
            }
            if(source!=mob && nearby(source,mob,1) && source.mayIFight(mob))
            {
                final BooleanSupplier boundary=Crownfall5eInitiative.throughUpcomingTurn(mob);
                final long deadline=System.nanoTime()+6_000_000_000L;
                Crownfall5eMartialConditions.apply(mob,Crownfall5eMartialConditions.Kind.BLINDED,
                    boundary==null?()->System.nanoTime()-deadline<0:boundary,0);
                return;
            }
        }
    }

    private static final class Surge extends StdAbility
    {
        static final String[] ODDITIES={"faint phantom music","a larger appearance","a feather beard","a booming voice",
            "illusory butterflies","a third eye","pink bubbles","vivid blue skin"};
        private final long[] until=new long[Mark.values().length];
        private long current=Long.MIN_VALUE, oddityUntil;
        private int phaseTurns, fearTurns, oddity;
        private BooleanSupplier phaseBoundary, fearBoundary;
        private WeakReference<MOB> fear;
        private boolean singleBlink;

        @Override public String ID() { return ID; }

        @Override public synchronized String displayText()
        {
            if(active(Mark.PLANT)) return "(Potted plant)";
            if(active(Mark.PHASE)) return "(Astral phase)";
            if(active(Mark.ODDITY) && oddity>0) return "("+(oddity==9?"Wild transformations":ODDITIES[oddity-1])+")";
            return "";
        }

        synchronized void set(final Mark mark, final long duration, final long turn)
        {
            until[mark.ordinal()]=System.nanoTime()+duration;
            if(mark==Mark.BLINK) singleBlink=false;
            if(mark==Mark.PHASE) phaseTurns=0;
            if(mark==Mark.FEAR) fearTurns=0;
            if(mark==Mark.PLANT || mark==Mark.REGENERATION || mark==Mark.REPEAT || mark==Mark.PHASE || mark==Mark.FEAR)
                current=turn;
        }

        synchronized boolean active(final Mark mark)
        {
            return until[mark.ordinal()]!=0 && System.nanoTime()-until[mark.ordinal()]<0;
        }

        synchronized boolean take(final Mark mark)
        {
            final boolean available=active(mark);
            until[mark.ordinal()]=0;
            return available;
        }

        @Override public void affectPhyStats(final Physical affected, final PhyStats stats)
        {
            if(active(Mark.PHASE)) stats.setDisposition(stats.disposition()|PhyStats.IS_NOT_SEEN);
            if(active(Mark.INVISIBLE)) stats.setDisposition(stats.disposition()|PhyStats.IS_INVISIBLE);
            if(active(Mark.LIGHT)) stats.setDisposition(stats.disposition()|PhyStats.IS_LIGHTSOURCE);
            if(active(Mark.ODDITY) && (oddity==2 || (oddity==9 && System.nanoTime()-oddityUntil<0)))
                stats.setHeight(Math.max(1,stats.height()*3/2));
        }

        @Override public boolean okMessage(final Environmental host, final CMMsg msg)
        {
            if(active(Mark.PHASE) && msg.target()==affecting() && msg.source()!=affecting()
                && msg.targetMinor()!=CMMsg.TYP_LOOK && msg.targetMinor()!=CMMsg.TYP_EXAMINE) return false;
            return super.okMessage(host,msg);
        }

        @Override public void executeMsg(final Environmental host, final CMMsg msg)
        {
            if(msg.source()!=affecting()) return;
            if(msg.sourceMinor()==CMMsg.TYP_CAST_SPELL || (msg.targetMinor()==CMMsg.TYP_DAMAGE && msg.value()>0)) action(msg.source());
            if(msg.target() instanceof Item && active(Mark.IGNITION)
                && (msg.sourceMinor()==CMMsg.TYP_GET || msg.sourceMinor()==CMMsg.TYP_HOLD || msg.sourceMinor()==CMMsg.TYP_WEAR))
            {
                final Item item=(Item)msg.target();
                final int material=item.material()&RawMaterial.MATERIAL_MASK;
                if((item.owner() instanceof Room || item.owner()==msg.source()) && !CMLib.flags().isABonusItems(item)
                    && item.fetchEffect("Burning")==null && (material==RawMaterial.MATERIAL_WOODEN || material==RawMaterial.MATERIAL_CLOTH
                    || material==RawMaterial.MATERIAL_PAPER || material==RawMaterial.MATERIAL_VEGETATION))
                {
                    final Ability fire=CMClass.getAbility("Burning");
                    if(fire!=null) fire.startTickDown(msg.source(),item,CMLib.dice().roll(1,4,0));
                }
            }
        }

        @Override public boolean tick(final Tickable ticking, final int tickID)
        {
            final MOB mob=(MOB)affecting();
            if(mob==null) return false;
            final boolean phase=phaseBoundary!=null && !phaseBoundary.getAsBoolean() && take(Mark.PHASE);
            if(fearBoundary!=null && !fearBoundary.getAsBoolean()) take(Mark.FEAR);
            boolean changed=phase, live=false;
            final long now=System.nanoTime();
            synchronized(this)
            {
                for(int i=0;i<until.length;i++)
                {
                    if(until[i]!=0 && now-until[i]>=0) { until[i]=0; changed=true; }
                    if(until[i]!=0) live=true;
                }
            }
            if(!live)
            {
                synchronized(mob)
                {
                    synchronized(this)
                    {
                        for(final long deadline:until) if(deadline!=0) return true;
                        mob.delEffect(this);
                    }
                }
            }
            if(changed) mob.recoverPhyStats();
            return live;
        }
    }
}
