package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.interfaces.Environmental;
import com.planet_ink.coffee_mud.core.interfaces.Tickable;

public final class Crownfall5eFeyStep2024
{
    private static final String CHARM="CrownfallMirthfulFeyStep";
    private static final Map<MOB,List<Darkness>> DARKNESS=new WeakHashMap<>();

    private Crownfall5eFeyStep2024() {}

    static void mirthful(final MOB owner, final MOB fey, final MOB target, final int dc)
    {
        if(!owner.mayIFight(target) || !fey.mayIFight(target) || !CMLib.flags().canBeSeenBy(target,fey)) return;
        if(Crownfall5eArchfey2024.charmImmune(target) || Crownfall5eBerserker2024.mindless(target) || Crownfall5eCharacterData.findByName(target,"CROWNFALL5E_IMMUNE:CHARMED")!=null)
        {
            owner.tell(target.name()+" is immune to being Charmed.");
            return;
        }
        final int save=Crownfall5eSpellcasting.rollSpellSave(target,Crownfall5eCombat.SavingThrow.WISDOM,dc,true);
        if(save>=dc)
        {
            owner.tell(target.name()+" resists Mirthful Fey Step (Wisdom "+save+" vs. DC "+dc+").");
            return;
        }
        synchronized(target)
        {
            Charm effect=(Charm)target.fetchEffect(CHARM);
            if(effect==null)
            {
                effect=new Charm();
                effect.setSavable(false);
                target.addEffect(effect);
            }
            effect.refresh(owner,fey,System.nanoTime());
        }
        if(target.getVictim()==owner || target.getVictim()==fey) target.makePeace(false);
        target.tell("Mirthful Fey Step leaves you Charmed by the fey and its summoner.");
        owner.tell(target.name()+" is Charmed by Mirthful Fey Step (Wisdom "+save+" vs. DC "+dc+").");
    }

    public static boolean charmedBy(final MOB target, final MOB charmer)
    {
        if(target==null || charmer==null || target==charmer) return false;
        final Ability effect=target.fetchEffect(CHARM);
        return effect instanceof Charm && ((Charm)effect).includes(charmer,System.nanoTime());
    }

    public static void damaged(final MOB target)
    {
        final Ability effect=target.fetchEffect(CHARM);
        if(effect instanceof Charm && ((Charm)effect).clear())
            target.tell("Damage breaks the charm from Mirthful Fey Step.");
    }

    static boolean inStepRange(final int range)
    {
        return range>=-1 && range<=6;
    }

    static boolean inCube(final int range)
    {
        return range>=0 && range<=1;
    }

    static void tricksy(final MOB fey, final MOB center, final long turn)
    {
        final Room room=fey.location();
        final Darkness zone=new Darkness(room,turn);
        zone.inside.add(fey);
        zone.inside.add(center);
        for(int i=0;i<room.numInhabitants();i++)
        {
            final MOB creature=room.fetchInhabitant(i);
            if(creature!=null && inCube(Crownfall5eMobTopple2024.range(center,creature)))
                zone.inside.add(creature);
        }
        synchronized(DARKNESS) { DARKNESS.computeIfAbsent(fey,key->new ArrayList<>()).add(zone); }
        room.showHappens(CMMsg.MSG_OK_VISUAL,"Tricksy Fey Step fills a ten-foot cube with magical darkness.");
    }

    static void endTurn(final MOB fey, final long turn)
    {
        synchronized(DARKNESS)
        {
            final List<Darkness> zones=DARKNESS.get(fey);
            if(zones==null) return;
            zones.removeIf(zone->zone.created!=turn);
            if(zones.isEmpty()) DARKNESS.remove(fey);
        }
    }

    static void dismiss(final MOB fey)
    {
        synchronized(DARKNESS) { DARKNESS.remove(fey); }
    }

    public static boolean obscures(final MOB seer, final Environmental viewed)
    {
        if(seer==null || seer==viewed || seer.location()==null) return false;
        final Room room=seer.location();
        if(viewed instanceof MOB && ((MOB)viewed).location()!=room) return false;
        boolean blocked=false;
        synchronized(DARKNESS)
        {
            for(final List<Darkness> zones:DARKNESS.values())
            {
                for(final Darkness zone:zones)
                {
                    if(zone.room.get()==room && (zone.inside.contains(seer) || (viewed instanceof MOB && zone.inside.contains(viewed))))
                    {
                        blocked=true;
                        break;
                    }
                }
                if(blocked) break;
            }
        }
        if(!blocked || !Crownfall5eInvocations.has(seer,Crownfall5eInvocations.Option.DEVILS_SIGHT)) return blocked;
        // Devil's Sight works through darkness within 120 feet.
        return viewed instanceof MOB && Crownfall5eMobTopple2024.range(seer,(MOB)viewed)>24;
    }

    private static final class Darkness
    {
        final WeakReference<Room> room;
        final long created;
        final Set<MOB> inside=Collections.newSetFromMap(new WeakHashMap<MOB,Boolean>());

        Darkness(final Room room, final long created)
        {
            this.room=new WeakReference<>(room);
            this.created=created;
        }
    }

    private static final class Bond
    {
        final WeakReference<MOB> owner, fey;
        final long deadline;

        Bond(final MOB owner, final MOB fey, final long now)
        {
            this.owner=new WeakReference<>(owner);
            this.fey=new WeakReference<>(fey);
            deadline=now+60_000_000_000L;
        }

        boolean expired(final long now) { return now-deadline>=0 || (owner.get()==null && fey.get()==null); }
    }

    private static final class Charm extends StdAbility
    {
        private final List<Bond> bonds=new ArrayList<>();

        @Override public String ID() { return CHARM; }
        @Override public String name() { return "Mirthful Fey Step"; }
        @Override public long flags() { return Ability.FLAG_CHARMING|Ability.FLAG_MINDALTERING; }
        @Override public synchronized String displayText()
        {
            final long now=System.nanoTime();
            return bonds.stream().anyMatch(bond->!bond.expired(now))?"(Charmed)":"";
        }

        synchronized void refresh(final MOB owner, final MOB fey, final long now)
        {
            bonds.removeIf(bond->bond.expired(now) || (bond.owner.get()==owner && bond.fey.get()==fey));
            bonds.add(new Bond(owner,fey,now));
        }

        synchronized boolean includes(final MOB mob, final long now)
        {
            return bonds.stream().anyMatch(bond->!bond.expired(now) && (bond.owner.get()==mob || bond.fey.get()==mob));
        }

        synchronized boolean clear()
        {
            if(bonds.isEmpty()) return false;
            bonds.clear();
            return true;
        }

        @Override public boolean okMessage(final Environmental host, final CMMsg msg)
        {
            if(msg.source()==affecting() && msg.target() instanceof MOB
                && (msg.sourceMajor(CMMsg.MASK_MALICIOUS) || msg.targetMajor(CMMsg.MASK_MALICIOUS)
                    || msg.sourceMinor()==CMMsg.TYP_WEAPONATTACK || msg.targetMinor()==CMMsg.TYP_DAMAGE)
                && includes((MOB)msg.target(),System.nanoTime()))
            {
                msg.source().tell("You cannot harm a creature that has you Charmed.");
                return false;
            }
            return super.okMessage(host,msg);
        }

        @Override public boolean tick(final Tickable ticking, final int tickID)
        {
            final MOB target=(MOB)affecting();
            if(target==null) return false;
            synchronized(target)
            {
                synchronized(this)
                {
                    final long now=System.nanoTime();
                    bonds.removeIf(bond->bond.expired(now));
                    if(!bonds.isEmpty()) return true;
                }
                target.delEffect(this);
                return false;
            }
        }
    }
}
