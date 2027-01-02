package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;

/** Arcane Trickster spellcasting and the spectral hand. */
public final class Crownfall5eArcaneTrickster2024
{
    public static final String CLASS="ARCANE_TRICKSTER";
    public static final String HAND="Spell_CrownfallMageHand";
    private static final ThreadLocal<MOB> AMBUSH=new ThreadLocal<>();
    private static final Map<MOB,Hand> HANDS=Collections.synchronizedMap(new WeakHashMap<>());

    private static final class Hand
    {
        final WeakReference<Room> room;
        final long expires=System.nanoTime()+TimeUnit.MINUTES.toNanos(1);
        final boolean invisible;
        WeakReference<MOB> anchor;
        WeakReference<MOB> trip=new WeakReference<>(null);

        Hand(final Room room, final MOB anchor, final boolean invisible)
        {
            this.room=new WeakReference<>(room);
            this.anchor=new WeakReference<>(anchor);
            this.invisible=invisible;
        }
    }

    private Crownfall5eArcaneTrickster2024() {}

    public static int level(final MOB actor)
    {
        if(actor==null || !CLASS.equals(Crownfall5eSubclasses.selected(actor))) return 0;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(actor);
        return record.characterClass==Crownfall5eCombat.CoreClass.ROGUE && record.level>=3?record.level:0;
    }

    public static boolean knows(final MOB actor, final Spell spell)
    { return Crownfall5eThirdCaster.TRICKSTER.knows(actor,spell); }

    public static String status(final MOB actor)
    {
        return Crownfall5eThirdCaster.TRICKSTER.status(actor)+Crownfall5eSpellThief.preparedSummary(actor);
    }
    public static String learn(final MOB actor, final String id) { return Crownfall5eThirdCaster.TRICKSTER.learn(actor,id); }
    public static String replace(final MOB actor, final String from, final String to)
    { return Crownfall5eThirdCaster.TRICKSTER.replace(actor,from,to); }

    public static boolean invoke(final MOB actor, final BooleanSupplier cast)
    {
        final MOB previous=AMBUSH.get();
        if(level(actor)>=9 && (CMLib.flags().isInvisible(actor) || actor.fetchEffect("Thief_Hide")!=null
            || Crownfall5eArchfey2024.invisible(actor))) AMBUSH.set(actor);
        else AMBUSH.remove();
        try { return cast.getAsBoolean(); }
        finally
        {
            if(previous==null) AMBUSH.remove();
            else AMBUSH.set(previous);
        }
    }

    static boolean ambush(final MOB source, final MOB target)
    {
        final MOB caster=AMBUSH.get();
        return caster!=null && caster!=target && (source==null || caster==source);
    }

    public static boolean bonusAvailable(final MOB actor, final Use use)
    { return Crownfall5eClassSpell.bonusAvailable(actor,use); }

    public static void spendBonus(final MOB actor, final Use use)
    { Crownfall5eClassSpell.spendBonus(actor,use); }

    private static boolean inRange(final MOB actor, final MOB target)
    { return actor==target || Crownfall5eSpellcasting.inSpellRange(actor,target,6); }

    private static MOB anchor(final MOB actor, final String name)
    {
        if(name.isEmpty() || name.equalsIgnoreCase("SELF")) return actor;
        final Room room=actor.location();
        final MOB target=room==null?null:room.fetchInhabitant(name);
        return inRange(actor,target) && CMLib.flags().canBeSeenBy(target,actor)?target:null;
    }

    static boolean nearHand(final MOB anchor, final MOB target)
    {
        if(anchor==null || target==null || target.amDead() || target.amDestroyed() || target.location()!=anchor.location())
            return false;
        if(anchor==target) return true;
        final int distance=Crownfall5eMobTopple2024.range(anchor,target);
        return distance>=0 && distance<=1;
    }

    private static Hand active(final MOB actor)
    {
        final Hand hand=HANDS.get(actor);
        if(hand==null) return null;
        final MOB anchor=hand.anchor.get();
        if(System.nanoTime()-hand.expires<0 && actor.location()!=null && hand.room.get()==actor.location() && inRange(actor,anchor))
            return hand;
        HANDS.remove(actor,hand);
        return null;
    }

    public static boolean castHand(final MOB actor, final Ability ability, final List<String> args)
    {
        final Room room=actor.location();
        if(room==null || !Crownfall5eClassSpell.canCast(actor)) return false;
        final boolean invisible=!args.isEmpty() && args.get(0).equalsIgnoreCase("INVISIBLE");
        if(invisible && level(actor)==0)
        {
            actor.tell("An invisible Mage Hand requires Arcane Trickster.");
            return false;
        }
        final MOB anchor=anchor(actor,String.join(" ",args.subList(invisible?1:0,args.size())));
        if(anchor==null)
        {
            actor.tell("Choose SELF or a visible creature within 30 feet.");
            return false;
        }
        final CMMsg msg=CMClass.getMsg(actor,null,ability,CMMsg.MSG_CAST_VERBAL_SPELL,invisible
            ?"<S-NAME> gesture(s) and cast(s) a spell.":"<S-NAME> conjure(s) a spectral hand.");
        if(!room.okMessage(actor,msg)) return false;
        room.send(actor,msg);
        HANDS.put(actor,new Hand(room,anchor,invisible));
        actor.tell("Your "+(invisible?"invisible ":"")+"Mage Hand appears for one minute.");
        return true;
    }

    public static void tick(final MOB actor) { active(actor); }

    public static String control(final MOB actor, final List<String> args)
    {
        final Hand hand=active(actor);
        if(hand==null) return "You have no active Mage Hand.";
        final MOB anchor=hand.anchor.get();
        if(args.isEmpty()) return "Your "+(hand.invisible?"invisible ":"")+"Mage Hand is near "+anchor.name()+".";
        final String command=args.get(0).toUpperCase(Locale.ROOT);
        final String name=String.join(" ",args.subList(1,args.size()));
        final int level=level(actor);
        final Room room=actor.location();
        if(anchor==null) return "Your Mage Hand has expired.";
        if(command.equals("TRIP"))
        {
            if(level<13) return "Versatile Trickster requires Rogue level 13.";
            if(name.equalsIgnoreCase("OFF"))
            {
                hand.trip=new WeakReference<>(null);
                return "Versatile Trickster target cleared.";
            }
            final MOB target=name.isEmpty()?null:room.fetchInhabitant(name);
            if(target==actor || !nearHand(anchor,target) || !inRange(actor,target) || !actor.mayIFight(target)
                || !Crownfall5eMobMovementMastery2024.sizeEligible(target))
                return "Choose another Large or smaller creature within 5 feet of the hand.";
            hand.trip=new WeakReference<>(target);
            return "Versatile Trickster readied for "+target.name()+".";
        }
        if(Crownfall5eConditions.incapacitated(actor) || !CMLib.flags().isAliveAwakeMobile(actor,true))
            return "You cannot control Mage Hand right now.";
        switch(command)
        {
        case "PICK": case "DISARM": case "POCKET":
            if(level==0) return "Sleight of Hand through Mage Hand requires Arcane Trickster.";
            return Crownfall5eThief2024.sleightWithMageHand(actor,level,command,name,anchor);
        case "MOVE": case "GET": break;
        default: return "Use 5E MAGEHAND MOVE, GET, PICK, DISARM, POCKET, or TRIP.";
        }
        final MOB position=command.equals("MOVE")?anchor(actor,name):null;
        if(command.equals("MOVE") && position==null) return "Choose SELF or a visible creature within 30 feet.";
        final Item item=command.equals("GET") && !name.isEmpty()?room.findItem(name):null;
        if(command.equals("GET") && (item==null || anchor!=actor || item.phyStats().weight()>10 || item.container()!=null
            || !CMLib.flags().canBeSeenBy(item,actor) || !CMLib.flags().isGettable(item)))
            return "Move the hand to SELF and choose a visible loose item weighing 10 pounds or less.";
        try(final Use use=Crownfall5eInitiative.reserve(actor,level>0?Cost.BONUS:Cost.ACTION,true))
        {
            if(use==null || (level>0 && !bonusAvailable(actor,use))) return null;
            if(item!=null && !CMLib.commands().postGet(actor,null,item,false)) return "The hand could not retrieve the item.";
            if(position!=null) hand.anchor=new WeakReference<>(position);
            if(level>0) spendBonus(actor,use);
            else use.spend();
            return position==null?"Mage Hand retrieves "+item.name()+".":"Mage Hand moves to "+position.name()+".";
        }
    }

    static void trip(final MOB actor, final MOB primary, final Weapon weapon, final int dc)
    {
        if(level(actor)<13) return;
        final Hand hand=active(actor);
        if(hand==null) return;
        final MOB target=hand.trip.get();
        if(target==null || target==primary || !nearHand(hand.anchor.get(),target) || !inRange(actor,target)
            || !actor.mayIFight(target) || !Crownfall5eMobMovementMastery2024.sizeEligible(target)) return;
        if(Crownfall5eSpellcasting.rollSpellSave(target,Crownfall5eCombat.SavingThrow.DEXTERITY,dc)<dc)
            Crownfall5eMobTopple2024.fall(actor,target,weapon,"<S-NAME> distract(s) <T-NAMESELF> with Mage Hand and trip(s) them!");
        else target.tell("You resist Versatile Trickster's Trip.");
    }
}
