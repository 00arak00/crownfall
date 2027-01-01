package com.planet_ink.coffee_mud.Libraries;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Abilities.interfaces.Trap;
import com.planet_ink.coffee_mud.Commands.interfaces.Command;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Exits.interfaces.Exit;
import com.planet_ink.coffee_mud.Items.interfaces.Container;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.Directions;
import com.planet_ink.coffee_mud.core.interfaces.Physical;

public final class Crownfall5eThief2024
{
    private static final ThreadLocal<Check> CHECK=new ThreadLocal<>();
    private static final ThreadLocal<MOB> CLIMBING=new ThreadLocal<>();
    private static final Map<MOB,Long> STEALTH=new WeakHashMap<>();

    private static final class Check
    {
        final MOB actor;
        final String ability;
        final boolean success;
        final Physical target;
        Check(final MOB actor, final String ability, final boolean success, final Physical target)
        {
            this.actor=actor;
            this.ability=ability;
            this.success=success;
            this.target=target;
        }
    }

    private Crownfall5eThief2024() {}

    static int level(final MOB actor)
    {
        if(actor==null) return 0;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(actor);
        return record.characterClass==Crownfall5eCombat.CoreClass.ROGUE
            && "THIEF".equals(Crownfall5eSubclasses.selected(actor))?record.level:0;
    }

    public static boolean fastHandsActive(final MOB actor, final String ability)
    {
        final Check check=CHECK.get();
        return check!=null && check.actor==actor && check.ability.equals(ability);
    }

    public static Boolean fastHandsResult(final MOB actor, final String ability)
    {
        return fastHandsActive(actor,ability)?Boolean.valueOf(CHECK.get().success):null;
    }

    public static boolean allowsFastHandsMessage(final MOB actor, final CMMsg message)
    {
        final Check check=CHECK.get();
        if(check==null || check.actor!=actor || message.source()!=actor || message.target()!=check.target) return false;
        switch(message.sourceMinor())
        {
        case CMMsg.TYP_OPEN: case CMMsg.TYP_CLOSE:
            return check.ability.equals("UTILIZE");
        case CMMsg.TYP_JUSTICE: case CMMsg.TYP_DELICATE_HANDS_ACT:
            return message.tool() instanceof Ability && ((Ability)message.tool()).ID().equals(check.ability);
        case CMMsg.TYP_LOCK: case CMMsg.TYP_UNLOCK:
            return check.ability.equals("Thief_Pick");
        default: return false;
        }
    }

    private static boolean tools(final MOB actor)
    {
        for(final Item item:java.util.Collections.list(actor.items()))
        {
            final String name=item.Name().replace('’','\'').toLowerCase(Locale.ROOT);
            if(item.ID().equalsIgnoreCase("ThievesTools") || name.equals("thieves' tools") || name.equals("a set of thieves' tools"))
                return true;
        }
        return false;
    }

    static int check(final MOB actor, final int stat, final int level, final boolean proficient)
    {
        final int first=Crownfall5eRogueFeatures.reliableTalentDie(CMLib.dice().roll(1,20,0),proficient,"ROGUE",level);
        final int roll=Crownfall5eMartialConditions.poisoned(actor)?
            Math.min(first,Crownfall5eRogueFeatures.reliableTalentDie(CMLib.dice().roll(1,20,0),proficient,"ROGUE",level)):first;
        return roll+Crownfall5eCombat.skillCheckBonus(actor.charStats().getStat(stat),level,proficient,false);
    }

    private static Physical object(final MOB actor, final String name)
    {
        final Room room=actor.location();
        if(name.isEmpty() || room==null) return null;
        final int dir=CMLib.directions().getGoodDirectionCode(name);
        if(dir>=0 && room.getExitInDir(dir)!=null) return room.getExitInDir(dir);
        final Item held=actor.findItem(name);
        return held!=null?held:room.findItem(name);
    }

    private static String sleight(final MOB actor, final int level, final String mode, final String name)
    {
        return sleight(actor,level,mode,name,null);
    }

    static String sleightWithMageHand(final MOB actor, final int level, final String mode, final String name, final MOB hand)
    {
        return sleight(actor,level,mode,name,hand);
    }

    private static String sleight(final MOB actor, final int level, final String mode, final String name, final MOB hand)
    {
        final Room room=actor.location();
        if(room==null || name.isEmpty()) return "Choose a target for Fast Hands.";
        final boolean pocket=mode.equals("POCKET");
        if(hand!=null && !pocket && hand!=actor) return "Move the hand to SELF to reach room objects.";
        if(!pocket && !tools(actor)) return "Picking locks and disarming traps require thieves' tools.";
        final Physical target=pocket?room.fetchInhabitant(name)
            :mode.equals("DISARM") && name.equalsIgnoreCase("ROOM")?room:object(actor,name);
        if(target==null || !CMLib.flags().canBeSeenBy(target,actor)) return "Choose a visible target you can reach.";
        final String id;
        final int dc;
        switch(mode)
        {
        case "PICK":
            if(!(target instanceof Exit && ((Exit)target).hasALock() && ((Exit)target).isLocked())
                && !(target instanceof Container && ((Container)target).hasALock() && ((Container)target).isLocked()))
                return "Choose a locked exit or container.";
            id="Thief_Pick";
            dc=10+Math.min(20,target.phyStats().level()/2);
            break;
        case "DISARM":
            final Trap trap=CMLib.utensils().fetchMyTrap(target);
            if(trap==null || trap.disabled()) return "There is no active trap on that target.";
            id="Thief_RemoveTraps";
            dc=10+Math.min(20,target.phyStats().level()/2);
            break;
        default:
            final MOB victim=(MOB)target;
            if(victim==actor || !(hand==null?Crownfall5ePaladin2024.canTouch(actor,victim):Crownfall5eArcaneTrickster2024.nearHand(hand,victim)))
                return "Choose another creature within reach.";
            id="Thief_Swipe";
            dc=10+Crownfall5eCombat.abilityModifier(victim.charStats().getStat(CharStats.STAT_WISDOM));
            break;
        }
        Ability ability=actor.fetchAbility(id);
        final boolean trained=!pocket || ability!=null;
        if(ability==null) ability=CMClass.getAbility(id);
        if(ability==null) return "The native Fast Hands ability is unavailable.";
        try(final Use bonus=Crownfall5eInitiative.reserve(actor,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(actor,bonus)) return null;
            final boolean success=check(actor,CharStats.STAT_DEXTERITY,level,trained)>=dc;
            final Check previous=CHECK.get();
            CHECK.set(new Check(actor,id,success,target));
            try
            {
                Crownfall5eClassSpell.spendBonus(actor,bonus);
                final boolean applied=ability.invoke(actor,new ArrayList<>(Arrays.asList(name)),target,false,0);
                final boolean resolved=mode.equals("PICK")?(target instanceof Exit?!((Exit)target).isLocked():!((Container)target).isLocked())
                    :mode.equals("DISARM")?(CMLib.utensils().fetchMyTrap(target)==null || CMLib.utensils().fetchMyTrap(target).disabled()):applied;
                final String feature=hand==null?"Fast Hands":"Mage Hand";
                return feature+": "+mode.toLowerCase(Locale.ROOT)+(resolved?" succeeded.":" did not succeed.");
            }
            finally
            {
                if(previous==null) CHECK.remove();
                else CHECK.set(previous);
            }
        }
    }

    private static String utilize(final MOB actor, final List<String> args)
    {
        if(args.size()<2) return "Use 5E THIEF USE <OPEN|CLOSE|PUSH|PULL|GET> <object>.";
        final String verb=args.get(0).toUpperCase(Locale.ROOT);
        if(!Arrays.asList("OPEN","CLOSE","PUSH","PULL","GET").contains(verb))
            return "Choose OPEN, CLOSE, PUSH, PULL, or GET for Utilize.";
        final Physical target=object(actor,String.join(" ",args.subList(1,args.size())));
        if(target==null || !CMLib.flags().canBeSeenBy(target,actor)) return "Choose a visible object in reach.";
        if(verb.equals("GET") && (!(target instanceof Item) || actor.isMine(target)))
            return "Choose an object you can pick up.";
        final Command cmd=CMClass.getCommand(verb.substring(0,1)+verb.substring(1).toLowerCase(Locale.ROOT));
        if(cmd==null || !cmd.securityCheck(actor)) return "That object interaction is unavailable.";
        try(final Use bonus=Crownfall5eInitiative.reserve(actor,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(actor,bonus)) return null;
            final List<String> command=new ArrayList<>(args);
            command.set(0,verb);
            final Check previous=CHECK.get();
            CHECK.set(new Check(actor,"UTILIZE",true,target));
            try { cmd.execute(actor,command,0); }
            finally
            {
                if(previous==null) CHECK.remove();
                else CHECK.set(previous);
            }
            Crownfall5eClassSpell.spendBonus(actor,bonus);
            return "Fast Hands uses your bonus action for Utilize.";
        }
        catch(final IOException failed) { return "The object interaction was interrupted."; }
    }

    public static boolean climbing(final MOB actor) { return CLIMBING.get()==actor; }

    private static String climb(final MOB actor, final String direction)
    {
        final Room room=actor.location();
        final int dir=CMLib.directions().getGoodDirectionCode(direction);
        if(room==null || (dir!=Directions.UP && dir!=Directions.DOWN) || room.getRoomInDir(dir)==null
            || room.getExitInDir(dir)==null || !room.getExitInDir(dir).isOpen())
            return "Choose an open vertical exit.";
        if(actor.riding()!=null || Crownfall5eMobTopple2024.prone(actor) || !Crownfall5eMovement.canStep(actor))
            return "You need to be standing and unmounted to climb.";
        CLIMBING.set(actor);
        try
        {
            actor.recoverPhyStats();
            return CMLib.tracking().walk(actor,dir,false,false,true)
                ?"Second-Story Work lets you climb at your normal Speed.":"The climb was blocked.";
        }
        finally { CLIMBING.remove();actor.recoverPhyStats(); }
    }

    static int jumpDistance(final int strength, final int dexterity, final boolean running)
    {
        return Math.max(strength,dexterity)/(running?1:2);
    }

    private static String jump(final MOB actor, final boolean retreat, final int feet, final boolean running)
    {
        final Crownfall5eMovement.Allowance move=Crownfall5eInitiative.movement(actor);
        if(move==null || actor.riding()!=null || Crownfall5eMobTopple2024.prone(actor))
            return "Jump along a combat line on your initiative turn while standing and unmounted.";
        if(running && move.feetSpent()<10) return "Move at least ten feet before a running jump.";
        final int maximum=jumpDistance(actor.charStats().getStat(CharStats.STAT_STRENGTH),
            actor.charStats().getStat(CharStats.STAT_DEXTERITY),running);
        if(feet<5 || feet%5!=0 || feet>maximum) return "Choose a multiple of five feet within your "+maximum+"-foot jump.";
        return Crownfall5eMovement.changeRange(actor,retreat,feet/5);
    }

    public static boolean holdHideForWeapon(final MOB actor, final CMMsg msg)
    {
        return msg.source()==actor && msg.sourceMinor()==CMMsg.TYP_WEAPONATTACK
            && msg.targetMinor()==CMMsg.TYP_WEAPONATTACK && level(actor)>=9
            && Crownfall5eInitiative.ownedTurn(actor)>0 && Crownfall5eRogue2024.stealthReadied(actor);
    }

    static boolean stealthEligible(final MOB actor)
    {
        return level(actor)>=9 && Crownfall5eInitiative.ownedTurn(actor)>0 && actor.fetchEffect("Thief_Hide")!=null;
    }

    static void stealthHit(final MOB actor)
    {
        final long turn=Crownfall5eInitiative.ownedTurn(actor);
        synchronized(STEALTH) { STEALTH.put(actor,Long.valueOf(turn)); }
        actor.tell("Stealth Attack preserves your hiding if you end the turn behind cover.");
    }

    static void finishWeapon(final MOB actor, final CMMsg msg)
    {
        if(!holdHideForWeapon(actor,msg)) return;
        final long turn=Crownfall5eInitiative.ownedTurn(actor);
        synchronized(STEALTH)
        {
            if(Long.valueOf(turn).equals(STEALTH.get(actor))) return;
        }
        reveal(actor);
    }

    static void endTurn(final MOB actor, final long turn)
    {
        final Long pending;
        synchronized(STEALTH) { pending=STEALTH.remove(actor); }
        if(pending!=null && pending.longValue()==turn && actor.findTattoo("CROWNFALL5E_COVER:THREE_QUARTERS")==null
            && actor.findTattoo("CROWNFALL5E_COVER:TOTAL")==null) reveal(actor);
    }

    private static void reveal(final MOB actor)
    {
        final Ability effect=actor.fetchEffect("Thief_Hide");
        if(effect!=null)
        {
            effect.unInvoke();
            actor.recoverPhyStats();
            actor.recoverCharStats();
        }
    }

    public static String command(final MOB actor, final List<String> args)
    {
        final int level=level(actor);
        if(level<3) return "This command requires a Thief Rogue.";
        if(Crownfall5eConditions.incapacitated(actor) || !CMLib.flags().isAliveAwakeMobile(actor,true))
            return "You cannot act while incapacitated.";
        final String mode=args.isEmpty()?"":args.get(0).toUpperCase(Locale.ROOT);
        final String target=args.size()<2?"":String.join(" ",args.subList(1,args.size()));
        switch(mode)
        {
        case "PICK": case "DISARM": case "POCKET": return sleight(actor,level,mode,target);
        case "USE": return utilize(actor,args.subList(1,args.size()));
        case "MAGIC": return Crownfall5eThiefItems.magic(actor,target);
        case "SCROLL": return Crownfall5eThiefItems.scroll(actor,level,target);
        case "ATTUNE": case "UNATTUNE": return Crownfall5eThiefItems.attune(actor,level,target,mode.equals("ATTUNE"));
        case "CLIMB": return climb(actor,target);
        case "JUMP":
            if(args.size()>=2 && args.size()<=3 && args.get(1).matches("[+-][0-9]{1,2}")
                && (args.size()==2 || args.get(2).equalsIgnoreCase("RUN")))
                return jump(actor,args.get(1).charAt(0)=='+',Math.abs(Integer.parseInt(args.get(1))),args.size()==3);
            break;
        default: break;
        }
        return "Use 5E THIEF PICK, DISARM, POCKET, USE, MAGIC, SCROLL, ATTUNE, UNATTUNE, CLIMB, or JUMP <signed feet> [RUN].";
    }
}
