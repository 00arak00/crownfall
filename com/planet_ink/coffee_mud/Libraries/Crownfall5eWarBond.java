package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.Abilities.Properties.Prop_CrownfallWarBond;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.core.interfaces.ItemPossessor;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Items.interfaces.Wearable;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMProps;

public final class Crownfall5eWarBond
{
    private static final String PREFIX="CROWNFALL2024_WAR_BOND:";
    private static final String MARKER="Prop_CrownfallWarBond";
    private static final Map<MOB,Ritual> RITUALS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<String,WeakReference<Weapon>> WEAPONS=new java.util.HashMap<>();

    private static final class Ritual
    {
        final WeakReference<Weapon> weapon;
        final int slot;
        final long due;

        Ritual(final Weapon weapon, final int slot)
        {
            this.weapon=new WeakReference<>(weapon);
            this.slot=slot;
            this.due=System.currentTimeMillis()+Math.max(1000L,CMProps.getMillisPerMudHour());
        }
    }

    private Crownfall5eWarBond() {}

    private static String token(final MOB mob, final int slot)
    {
        final String prefix=PREFIX+slot+":";
        final Tattoo tag=Crownfall5eCharacterData.findByName(mob,prefix);
        return tag==null?"":tag.getTattooName().substring(prefix.length());
    }

    private static String token(final Item weapon)
    {
        final Ability effect=weapon.fetchEffect(MARKER);
        return effect==null?"":effect.text().split(":",2)[0];
    }

    private static boolean bonded(final Weapon weapon)
    {
        final Ability marker=weapon.fetchEffect(MARKER);
        if(marker==null) return false;
        final String[] bond=marker.text().split(":",2);
        if(bond.length<2) return true;
        final MOB owner=CMLib.players().getLoadPlayerAllHosts(bond[1]);
        return owner!=null && (bond[0].equals(token(owner,1)) || bond[0].equals(token(owner,2)));
    }

    public static String status(final MOB mob)
    {
        return "War Bond: slot 1 "+(token(mob,1).isEmpty()?"open":"bound")+", slot 2 "
            +(token(mob,2).isEmpty()?"open":"bound")+(RITUALS.containsKey(mob)?". A bond ritual is in progress.":".");
    }

    private static boolean available(final MOB mob, final Weapon weapon)
    {
        return weapon!=null && !weapon.amDestroyed() && weapon.container()==null
            && (weapon.owner()==mob || (mob.location()!=null && weapon.owner()==mob.location()))
            && CMLib.flags().canBeSeenBy(weapon,mob);
    }

    public static String begin(final MOB mob, final int slot, final Weapon weapon)
    {
        if(Crownfall5eEldritchKnight2024.level(mob)==0) return "War Bond requires Eldritch Knight level 3.";
        if(slot<1 || slot>2) return "Choose War Bond slot 1 or 2.";
        if(mob.isInCombat() || Crownfall5eInitiative.enrolled(mob) || Crownfall5eConditions.incapacitated(mob)) return "Bond a weapon outside combat.";
        if(!available(mob,weapon) || weapon.weaponClassification()==Weapon.CLASS_NATURAL) return "Choose a weapon within reach.";
        synchronized(mob)
        {
            if(!token(mob,slot).isEmpty()) return "Release the weapon in that slot before bonding another.";
            if(bonded(weapon)) return "That weapon already has a War Bond.";
            if(RITUALS.containsKey(mob)) return "A War Bond ritual is already in progress.";
            RITUALS.put(mob,new Ritual(weapon,slot));
            return "War Bond ritual started for "+weapon.name(mob)+". Keep it within reach for one MUD hour. You may take a short rest.";
        }
    }

    public static void interrupt(final MOB mob)
    {
        if(RITUALS.remove(mob)!=null) mob.tell("Your War Bond ritual is interrupted.");
    }

    public static void tick(final MOB mob)
    {
        final Ritual ritual=RITUALS.get(mob);
        if(ritual==null) return;
        final Weapon weapon=ritual.weapon.get();
        if(Crownfall5eEldritchKnight2024.level(mob)==0 || mob.isInCombat() || Crownfall5eInitiative.enrolled(mob)
            || Crownfall5eConditions.incapacitated(mob) || !available(mob,weapon))
        {
            interrupt(mob);
            return;
        }
        if(System.currentTimeMillis()<ritual.due || !RITUALS.remove(mob,ritual)) return;
        synchronized(mob)
        {
            synchronized(weapon)
            {
                if(!available(mob,weapon) || bonded(weapon) || !token(mob,ritual.slot).isEmpty())
                {
                    mob.tell("War Bond could not be completed.");
                    return;
                }
                final String token=UUID.randomUUID().toString().toUpperCase(java.util.Locale.ROOT);
                final Ability effect=new Prop_CrownfallWarBond();
                final Ability old=weapon.fetchEffect(MARKER);
                if(old!=null) weapon.delEffect(old);
                effect.setMiscText(token+":"+mob.Name());
                weapon.addNonUninvokableEffect(effect);
                mob.addTattoo(PREFIX+ritual.slot+":"+token);
                remember(token,weapon);
            }
        }
        mob.tell("War Bond binds "+weapon.name(mob)+" in slot "+ritual.slot+".");
    }

    private static synchronized void remember(final String token, final Weapon weapon)
    {
        WEAPONS.values().removeIf(ref->ref.get()==null);
        WEAPONS.put(token,new WeakReference<>(weapon));
    }

    private static synchronized Weapon cached(final String token)
    {
        final WeakReference<Weapon> ref=WEAPONS.get(token);
        final Weapon weapon=ref==null?null:ref.get();
        return weapon!=null && !weapon.amDestroyed() && token.equals(token(weapon))?weapon:null;
    }

    private static Weapon find(final String token, final ItemPossessor owner)
    {
        for(final Enumeration<Item> items=owner.items();items.hasMoreElements();)
        {
            final Item item=items.nextElement();
            if(item instanceof Weapon && !item.amDestroyed() && token.equals(token(item))) return (Weapon)item;
        }
        return null;
    }

    private static Weapon locate(final MOB mob, final String token)
    {
        Weapon weapon=cached(token);
        if(weapon!=null) return weapon;
        weapon=find(token,mob);
        if(weapon!=null) return weapon;
        for(final Enumeration<Room> rooms=CMLib.map().rooms();rooms.hasMoreElements();)
        {
            final Room room=rooms.nextElement();
            weapon=find(token,room);
            if(weapon!=null) return weapon;
            for(final Enumeration<MOB> residents=room.inhabitants();residents.hasMoreElements();)
            {
                weapon=find(token,residents.nextElement());
                if(weapon!=null) return weapon;
            }
        }
        return null;
    }

    public static boolean preventsDisarm(final MOB owner, final Item item)
    {
        if(item==null || item.owner()!=owner || Crownfall5eEldritchKnight2024.level(owner)==0 || Crownfall5eConditions.incapacitated(owner) || CMLib.flags().isSleeping(owner)) return false;
        final String token=token(item);
        return !token.isEmpty() && (token.equals(token(owner,1)) || token.equals(token(owner,2)));
    }

    public static String release(final MOB mob, final int slot)
    {
        final String token=token(mob,slot);
        if(token.isEmpty()) return "That War Bond slot is empty.";
        final Weapon weapon=locate(mob,token);
        synchronized(mob)
        {
            if(!mob.delTattoo(PREFIX+slot+":"+token)) return "That War Bond could not be released.";
            if(weapon!=null)
                synchronized(weapon)
                {
                    if(token.equals(token(weapon))) weapon.delEffect(weapon.fetchEffect(MARKER));
                }
            return "War Bond released.";
        }
    }

    public static String summon(final MOB mob, final int slot)
    {
        if(Crownfall5eEldritchKnight2024.level(mob)==0 || Crownfall5eConditions.incapacitated(mob)
            || !CMLib.flags().isAliveAwakeMobile(mob,true)) return "You cannot summon a War Bond weapon now.";
        final String token=token(mob,slot);
        if(token.isEmpty()) return "That War Bond slot is empty.";
        final Weapon item=locate(mob,token);
        if(item==null || item.owner()==null || !Objects.equals(CMLib.flags().getPlaneOfExistence(mob),CMLib.flags().getPlaneOfExistence(item)))
            return "Your bonded weapon is unavailable on this plane.";
        if(item.owner()==mob && (item.amWearingAt(Wearable.WORN_WIELD) || item.amWearingAt(Wearable.WORN_HELD)))
            return "Your bonded weapon is already in hand.";
        try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
        {
            synchronized(mob)
            {
                if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
                synchronized(item)
                {
                    if(!token.equals(token(mob,slot)) || !token.equals(token(item))) return "That War Bond has changed.";
                    final long hand=item.canWear(mob,Wearable.WORN_WIELD)?Wearable.WORN_WIELD
                        :item.canWear(mob,Wearable.WORN_HELD)?Wearable.WORN_HELD:0;
                    if(hand==0) return "Free a hand before summoning your bonded weapon.";
                    final Room to=mob.location(), from=CMLib.map().roomLocation(item);
                    final ItemPossessor owner=item.owner();
                    final CMMsg msg=CMClass.getMsg(mob,item,CMClass.getAbility("Spell_Teleport"),
                        CMMsg.MSG_OK_VISUAL|CMMsg.MASK_MAGIC,"<S-NAME> summon(s) <T-NAME> into a hand.");
                    if(to==null || from==null || !to.okMessage(mob,msg) || (from!=to && !from.okMessage(mob,msg))
                        || mob.location()!=to || item.owner()!=owner || CMLib.map().roomLocation(item)!=from
                        || !item.canWear(mob,hand) || !Objects.equals(CMLib.flags().getPlaneOfExistence(mob),CMLib.flags().getPlaneOfExistence(item)))
                        return "Something blocks the War Bond summon.";
                    item.unWear();
                    item.setContainer(null);
                    if(owner!=mob) mob.moveItemTo(item);
                    if(item.owner()!=mob) return "The bonded weapon did not arrive.";
                    item.wearAt(hand);
                    mob.recoverPhyStats();
                    Crownfall5eClassSpell.spendBonus(mob,use);
                    remember(token,item);
                    to.send(mob,msg);
                    return "War Bond summons "+item.name(mob)+".";
                }
            }
        }
    }
}
