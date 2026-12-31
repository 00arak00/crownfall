package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.*;
import java.util.function.BooleanSupplier;

import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Exits.interfaces.Exit;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Wearable;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.interfaces.Environmental;
import com.planet_ink.coffee_mud.core.interfaces.ItemPossessor;
import com.planet_ink.coffee_mud.core.interfaces.Rideable;

/** Maps telekinetic movement to CoffeeMud range steps, room exits and item locations. */
public final class Crownfall5ePsiMotion
{
    public static final String SPELL="Spell_CrownfallPsiTelekinesis";
    private static final Set<MOB> WILLING=Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap<>()));

    private Crownfall5ePsiMotion() {}

    public static String willing(final MOB mob, final boolean enabled)
    {
        if(enabled) WILLING.add(mob);
        else WILLING.remove(mob);
        return enabled?"You accept Telekinetic Movement.":"You decline Telekinetic Movement.";
    }

    private static boolean willing(final MOB caster, final MOB target)
    {
        return target!=caster && (WILLING.contains(target) || (target.isMonster() && target.playerStats()==null
            && caster.getGroupMembers(new HashSet<MOB>()).contains(target)));
    }

    private static int steps(final String where)
    {
        final String[] parts=where.toUpperCase(Locale.ROOT).split(":",-1);
        final int direction=parts[0].equals("PULL")?-1:parts[0].equals("PUSH")?1:0;
        if(direction==0 || parts.length>2) return 0;
        try
        {
            final int limit=parts.length==2?Integer.parseInt(parts[1]):6;
            return limit<1 || limit>6?0:direction*limit;
        }
        catch(final NumberFormatException invalid) { return 0; }
    }

    private static boolean mounted(final MOB mob)
    { return mob.riding()!=null || mob instanceof Rideable && ((Rideable)mob).numRiders()>0; }

    static int shiftedRange(final int from, final int delta, final int maximum)
    { return Math.max(0,Math.min(maximum,from+delta)); }

    static boolean shift(final MOB source, final MOB target, final int delta, final int maximum, final String name)
    {
        final Room room=source.location();
        if(room==null || mounted(target) || !Crownfall5ePsiWarrior2024.inRange(source,target,maximum)) return false;
        final int from=Crownfall5eMobTopple2024.range(source,target);
        if(from<0 || (target.getVictim()!=null && target.getVictim()!=source)) return false;
        final int to=shiftedRange(from,delta,maximum==12?Math.min(12,room.maxRange()):room.maxRange());
        if(to==from) return false;
        final CMMsg message=CMClass.getMsg(source,target,null,CMMsg.MSG_OK_VISUAL,
            "<T-NAME> shift(s) position under "+name+".");
        if(!room.okMessage(source,message) || source.location()!=room || target.location()!=room
            || Crownfall5eMobTopple2024.range(source,target)!=from || mounted(target)
            || (target.getVictim()!=null && target.getVictim()!=source)) return false;
        if(source.getVictim()==target) source.setRangeToTarget(to);
        if(target.getVictim()==source) target.setRangeToTarget(to);
        source.recoverPhyStats();
        target.recoverPhyStats();
        room.send(source,message);
        return true;
    }

    private static Room destination(final MOB source, final String direction)
    {
        final Room room=source.location();
        final int step=CMLib.directions().getGoodDirectionCode(direction);
        if(room==null || step<0 || room.maxRange()>6) return null;
        final Exit exit=room.getExitInDir(step);
        final Room next=room.getRoomInDir(step);
        return exit!=null && next!=null && next!=room && exit.isOpen()
            && CMLib.flags().canBeSeenBy(exit,source) && CMLib.flags().canBeSeenBy(next,source)
            && CMLib.flags().canAccess(source,next)?next:null;
    }

    public static Item findItem(final MOB caster, final String name)
    {
        final Room room=caster.location();
        if(room==null) return null;
        final int ownerAt=name.indexOf('/');
        if(ownerAt>=0)
        {
            final String ownerName=name.substring(0,ownerAt);
            final MOB owner=ownerName.equalsIgnoreCase("SELF")?caster:room.fetchInhabitant(ownerName);
            return owner==null?null:owner.findItem(name.substring(ownerAt+1));
        }
        final Item item=room.findItem(name);
        return item==null?caster.findItem(name):item;
    }

    private static boolean within(final MOB source, final Item item, final boolean spell, final String where)
    {
        if(item==null || item.amDestroyed() || item.container()!=null
            || CMLib.map().roomLocation(item)!=source.location() || !CMLib.flags().canBeSeenBy(item,source)
            || !CMLib.flags().isGettable(item) || item.phyStats().weight()>1000 || item instanceof com.planet_ink.coffee_mud.Items.interfaces.Container
            && ((com.planet_ink.coffee_mud.Items.interfaces.Container)item).hasContent()) return false;
        if(!spell && item.owner()!=source.location() && !(item.owner()==source && where.equalsIgnoreCase("GROUND"))) return false;
        if(!spell && (where.equalsIgnoreCase("HAND") || where.equalsIgnoreCase("GROUND")) && item.phyStats().weight()>5) return false;
        return !(item.owner() instanceof MOB) || Crownfall5ePsiWarrior2024.inRange(source,(MOB)item.owner(),spell?12:6);
    }

    private static boolean place(final MOB source, final Item item, final String where, final boolean spell, final int dc)
    {
        if(!within(source,item,spell,where)) return false;
        final Room room=source.location();
        final boolean hand=where.equalsIgnoreCase("HAND");
        final Room to=where.equalsIgnoreCase("GROUND") || hand?room:destination(source,where);
        if(to==null || (hand && item.owner()==source && item.amWearingAt(Wearable.WORN_HELD))) return false;
        final ItemPossessor previous=item.owner();
        final boolean held=hand && item.canWear(source,Wearable.WORN_HELD);
        if(hand && !held && !spell) return false;
        final CMMsg message=CMClass.getMsg(source,item,null,CMMsg.MSG_OK_VISUAL,"<S-NAME> move(s) <T-NAME> telekinetically.");
        if(!room.okMessage(source,message) || (to!=room && !to.okMessage(source,message))
            || source.location()!=room || item.owner()!=previous || !within(source,item,spell,where)) return false;
        if(previous instanceof MOB && previous!=source)
        {
            final MOB owner=(MOB)previous;
            if(!source.mayIFight(owner) || Crownfall5eWarBond.preventsDisarm(owner,item)) return false;
            if(Crownfall5eSpellcasting.rollSaveAgainstSpell(owner,SavingThrow.STRENGTH,dc,false,false)>=dc)
            {
                source.tell(owner.name(source)+" keeps hold of "+item.name(source)+".");
                return true;
            }
        }
        item.unWear();
        if(hand)
        {
            source.moveItemTo(item);
            if(held) item.wearAt(Wearable.WORN_HELD);
        }
        else to.moveItemTo(item);
        room.send(source,message);
        return true;
    }

    private static boolean moveCreature(final MOB source, final MOB target, final String where)
    {
        if(!Crownfall5ePsiWarrior2024.inRange(source,target,6) || !willing(source,target) || mounted(target)) return false;
        final int delta=steps(where);
        if(delta!=0) return shift(source,target,delta,6,"Telekinetic Movement");
        final Room from=source.location(), to=destination(source,where);
        if(to==null) return false;
        final CMMsg leave=CMClass.getMsg(target,from,null,CMMsg.MSG_LEAVE,null);
        final CMMsg enter=CMClass.getMsg(target,to,null,CMMsg.MSG_ENTER,null);
        if(!CMLib.flags().canAccess(target,to) || !from.okMessage(target,leave) || !to.okMessage(target,enter)
            || target.location()!=from || source.location()!=from || to!=destination(source,where)) return false;
        from.send(target,leave);
        if(target.location()!=from) return false;
        Crownfall5eInitiative.leave(target);
        target.makePeace(false);
        to.bringMobHere(target,false);
        to.send(target,enter);
        return target.location()==to;
    }

    public static String move(final MOB caster, final MOB target, final Item item, final String where)
    {
        if(Crownfall5ePsiWarrior2024.level(caster)==0) return Crownfall5ePsiWarrior2024.status(caster);
        synchronized(caster)
        {
            if(!Crownfall5ePsiWarrior2024.canAct(caster)) return "You cannot use Telekinetic Movement now.";
            if(!Crownfall5ePsiWarrior2024.available(caster,Crownfall5ePsiWarrior2024.Power.MOVEMENT))
                return "Telekinetic Movement is spent. Rest or use 5E PSI RECHARGE MOVEMENT.";
            try(final Use action=Crownfall5eInitiative.reserve(caster,Cost.MAGIC,true))
            {
                if(action==null) return null;
                final boolean moved=item!=null?place(caster,item,where,false,0)
                    :target!=null && moveCreature(caster,target,where);
                if(!moved) return "Choose a reachable loose item or willing creature and a valid destination.";
                Crownfall5ePsiWarrior2024.use(caster,Crownfall5ePsiWarrior2024.Power.MOVEMENT);
                action.spend();
                return "Telekinetic Movement succeeds.";
            }
        }
    }

    public static String telekinesis(final MOB caster, final MOB target, final Item item, final String where)
    {
        final int level=Crownfall5ePsiWarrior2024.level(caster);
        if(level<18) return "Telekinetic Master requires Psi Warrior level 18.";
        if(!Crownfall5ePsiWarrior2024.canAct(caster) || Crownfall5eConcentration.isCastingRitual(caster))
            return "You cannot use Telekinesis right now.";
        final int delta=steps(where);
        if(item==null && (target==null || target==caster || !Crownfall5ePsiWarrior2024.inRange(caster,target,12)
            || !caster.mayIFight(target) || mounted(target) || (delta==0 && !where.equalsIgnoreCase("HOLD"))
            || (Crownfall5eCharacterData.findByName(target,"CROWNFALL5E_SIZE:GARGANTUAN")!=null)))
            return "Choose a visible creature within 60 feet and HOLD, PUSH, or PULL.";
        if(item!=null && !within(caster,item,true,where)) return "Choose a visible object within the reach of Telekinesis.";
        synchronized(caster)
        {
            final Focus existing=focus(caster);
            final long turn=Crownfall5ePsiWarrior2024.turn(caster);
            if(turn==0 || (existing!=null && existing.used==turn)) return "Wait until your next turn to exert Telekinesis again.";
            if(existing==null && !Crownfall5ePsiWarrior2024.available(caster,Crownfall5ePsiWarrior2024.Power.MASTER))
                return "Telekinetic Master is spent. Long rest or use 5E PSI RECHARGE MASTER.";
            try(final Use action=Crownfall5eInitiative.reserve(caster,Cost.MAGIC,true))
            {
                if(action==null) return null;
                final Focus focus=existing==null?new Focus():existing;
                final int dc=Crownfall5ePsiWarrior2024.dc(level,Crownfall5ePsiWarrior2024.intelligence(caster));
                final BooleanSupplier exert=()->item!=null?place(caster,item,where,true,dc):grip(caster,target,focus,delta,dc);
                if(existing==null)
                {
                    final Room room=caster.location();
                    if(room==null) return "You need a destination for Telekinesis.";
                    final Environmental subject=item!=null?item:target;
                    final CMMsg cast=CMClass.getMsg(caster,subject,focus,CMMsg.MSG_OK_VISUAL|CMMsg.MASK_MAGIC,
                        "<S-NAME> use(s) Telekinesis.");
                    if(!room.okMessage(caster,cast)) return "Something blocks Telekinesis.";
                    final boolean invoked=Crownfall5eConcentration.invoke(caster,Crownfall5eSpellCatalog.find(SPELL),()->{
                        if(!exert.getAsBoolean()) return false;
                        focus.setSavable(false);
                        focus.setInvoker(caster);
                        caster.addEffect(focus);
                        Crownfall5eConcentration.effectAttached(focus);
                        room.send(caster,cast);
                        return true;
                    });
                    if(!invoked) return "Telekinesis cannot move that target.";
                    Crownfall5ePsiWarrior2024.use(caster,Crownfall5ePsiWarrior2024.Power.MASTER);
                }
                else
                {
                    if(!exert.getAsBoolean()) return "Telekinesis cannot move that target.";
                    if(item!=null) focus.grip=null;
                }
                focus.used=turn;
                action.spend();
                Crownfall5eRest.cast(caster,focus);
                return existing==null?"You cast Telekinesis without a spell slot.":"You exert Telekinesis again.";
            }
        }
    }

    private static boolean grip(final MOB caster, final MOB target, final Focus focus, final int delta, final int dc)
    {
        final Room room=caster.location();
        if(room==null || !Crownfall5ePsiWarrior2024.inRange(caster,target,12) || !caster.mayIFight(target)) return false;
        final CMMsg msg=CMClass.getMsg(caster,target,focus,CMMsg.MSG_OK_VISUAL|CMMsg.MASK_MAGIC,null);
        if(!room.okMessage(caster,msg) || caster.location()!=room || target.location()!=room) return false;
        focus.grip=null;
        if(Crownfall5eSpellcasting.rollSaveAgainstSpell(target,SavingThrow.STRENGTH,dc,false,false)>=dc)
        {
            caster.tell(target.name(caster)+" resists Telekinesis.");
            return true;
        }
        if(delta!=0) shift(caster,target,delta,12,"Telekinesis");
        final WeakReference<MOB> held=new WeakReference<>(target);
        focus.grip=held;
        final BooleanSupplier until=Crownfall5eInitiative.masteryBoundary(caster,true);
        final long expires=Crownfall5eActiveFeatures.round()+2;
        Crownfall5eMartialConditions.apply(target,Crownfall5eMartialConditions.Kind.RESTRAINED,
            ()->{
                final MOB subject=held.get();
                return subject!=null && focus.grip==held && caster.fetchEffect(SPELL)==focus && caster.location()==subject.location()
                    && (until==null?Crownfall5eActiveFeatures.round()<expires:until.getAsBoolean());
            },0);
        caster.tell("Telekinesis restrains "+target.name(caster)+".");
        target.tell("Telekinesis restrains you.");
        return true;
    }

    private static Focus focus(final MOB mob)
    {
        final Ability effect=mob.fetchEffect(SPELL);
        if(!(effect instanceof Focus)) return null;
        Crownfall5eConcentration.refresh(mob);
        return mob.fetchEffect(SPELL)==effect?(Focus)effect:null;
    }

    public static String strike(final MOB mob, final MOB target)
    {
        if(Crownfall5ePsiWarrior2024.level(mob)<18 || focus(mob)==null)
            return "Maintain Telekinesis from Telekinetic Master before making this bonus attack.";
        if(target==null || !(mob.fetchWieldedItem() instanceof Weapon) || !mob.mayPhysicallyAttack(target)
            || mob.location()==null || mob.location()!=target.location() || !Crownfall5ePsiWarrior2024.canAct(mob))
            return "Choose an enemy and wield a weapon.";
        final Weapon weapon=(Weapon)mob.fetchWieldedItem();
        try(final Use bonus=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(mob,bonus)) return null;
            final Room room=mob.location();
            final CMMsg swing=CMClass.getMsg(mob,target,weapon,CMMsg.MSG_WEAPONATTACK,null);
            if(!room.okMessage(mob,swing) || swing.targetMinor()!=CMMsg.TYP_WEAPONATTACK || swing.target()!=target
                || swing.tool()!=weapon || mob.location()!=room || target.location()!=room || focus(mob)==null)
                return "You cannot make that bonus weapon attack.";
            Crownfall5eClassSpell.spendBonus(mob,bonus);
            room.send(mob,swing);
            return "Telekinetic Master uses a bonus action for one weapon attack.";
        }
    }

    public static final class Focus extends StdAbility
    {
        long used;
        volatile WeakReference<MOB> grip;

        @Override public String ID() { return SPELL; }
        @Override public String name() { return "Telekinesis"; }
        @Override public String displayText() { return "(Telekinesis)"; }
        @Override public int classificationCode() { return Ability.ACODE_SPELL|Ability.DOMAIN_TRANSMUTATION; }

        @Override public void unInvoke()
        {
            grip=null;
            super.unInvoke();
        }
    }
}
