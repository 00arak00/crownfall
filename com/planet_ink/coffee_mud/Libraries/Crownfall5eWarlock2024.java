package com.planet_ink.coffee_mud.Libraries;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.CoreClass;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

/** The real-time Warlock rites and their long-rest usage ledger. */
public final class Crownfall5eWarlock2024
{
    private static final String WARLOCK="WARLOCK";
    static final String CUNNING="Magical Cunning";
    static final String CONTACT="Contact Patron";
    static final String DEPTHS="Gift of the Depths";
    private static final long RITE_TIME=TimeUnit.SECONDS.toNanos(60);
    private static final Map<MOB,Rite> RITES=Collections.synchronizedMap(new WeakHashMap<>());

    private static final class Rite
    {
        final String feature;
        final Room room;
        final int level;
        final long deadline;

        Rite(final String feature, final Room room, final int level, final long now)
        {
            this.feature=feature;
            this.room=room;
            this.level=level;
            deadline=now+RITE_TIME;
        }
    }

    private Crownfall5eWarlock2024() {}

    static int level(final MOB mob)
    {
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        return record.characterClass==CoreClass.WARLOCK ? record.level : 0;
    }

    static int recoveryLimit(final int level)
    {
        final int slots=Crownfall5eSpellSlots.warlockPactSlotCount(level);
        return level<2 ? 0 : level==20 ? slots : (slots+1)/2;
    }

    public static String status(final MOB mob, final int level)
    {
        final Rite rite=RITES.get(mob);
        if(rite!=null)
            return rite.feature+" in progress. Use 5E WARLOCK CANCEL to stop.";
        return level<2 ? "Magical Cunning unlocks at Warlock level 2."
            : CUNNING+": "+remaining(mob,CUNNING,level)+"/1"
                +(level>=9 ? ". "+CONTACT+": "+remaining(mob,CONTACT,level)+"/1" : "")+".";
    }

    public static String startRite(final MOB mob, final boolean contact)
    {
        return startRite(mob,contact,System.nanoTime());
    }

    static String startRite(final MOB mob, final boolean contact, final long now)
    {
        synchronized(mob)
        {
            final int level=level(mob);
            final String feature=contact?CONTACT:CUNNING;
            final int required=contact?9:2;
            if(level<required) return feature+" requires Warlock level "+required+".";
            if(RITES.containsKey(mob)) return "You are already performing a Warlock rite.";
            if(!ready(mob)) return "Perform this rite while alert, outside combat, and outside a rest or ritual.";
            if(remaining(mob,feature,level)==0) return feature+" is spent until you finish a long rest.";
            if(!contact && Crownfall5eSpellSlots.currentPactSlots(mob,WARLOCK,level)==Crownfall5eSpellSlots.warlockPactSlotCount(level))
                return "Your Pact Magic slots are already full.";
            if(contact) Crownfall5eConcentration.end(mob);
            RITES.put(mob,new Rite(feature,mob.location(),level,now));
            return "You begin "+feature+". Remain here for one minute.";
        }
    }

    private static boolean ready(final MOB mob)
    {
        return mob.location()!=null && !mob.isInCombat() && !Crownfall5eInitiative.enrolled(mob)
            && !Crownfall5eRest.isResting(mob) && !Crownfall5eConcentration.isCastingRitual(mob)
            && !Crownfall5eConditions.incapacitated(mob) && CMLib.flags().isAliveAwakeMobile(mob,true);
    }

    public static void interrupt(final MOB mob)
    {
        final Rite rite=RITES.remove(mob);
        if(rite!=null) mob.tell("Your "+rite.feature+" rite was interrupted.");
    }

    public static boolean contacting(final MOB mob)
    {
        final Rite rite=RITES.get(mob);
        return rite!=null && rite.feature.equals(CONTACT);
    }

    public static void tick(final MOB mob)
    {
        if(RITES.containsKey(mob)) tick(mob,System.nanoTime());
    }

    static void tick(final MOB mob, final long now)
    {
        synchronized(mob)
        {
            final Rite rite=RITES.get(mob);
            if(rite==null) return;
            if(rite.room!=mob.location() || rite.level!=level(mob) || !ready(mob))
            {
                interrupt(mob);
                return;
            }
            if(now-rite.deadline<0 || !RITES.remove(mob,rite)) return;
            if(remaining(mob,rite.feature,rite.level)==0) return;
            if(rite.feature.equals(CUNNING))
            {
                final int recovered=Crownfall5eSpellSlots.recoverPactSlots(mob,rite.level,recoveryLimit(rite.level));
                if(recovered==0)
                {
                    mob.tell("Your Pact Magic slots are full.");
                    return;
                }
                spend(mob,CUNNING,rite.level);
                mob.tell("Magical Cunning restores "+recovered+" Pact Magic "+(recovered==1?"slot.":"slots."));
                Crownfall5eCelestial2024.resilience(mob);
            }
            else if(spend(mob,CONTACT,rite.level))
                mob.tell("You contact your patron without spending a Pact Magic slot and automatically succeed on the saving throw. Ask your DM up to five questions.");
        }
    }

    static int remaining(final MOB mob, final String feature, final int level)
    {
        return Crownfall5eResourceLedger2024.current(mob,WARLOCK,feature,level);
    }

    static boolean spend(final MOB mob, final String feature, final int level)
    {
        return Crownfall5eResourceLedger2024.spend(mob,WARLOCK,feature,level,1);
    }

    static void onLongRest(final MOB mob, final int level)
    {
        for(final String feature : new String[]{CUNNING,CONTACT,DEPTHS})
            Crownfall5eResourceLedger2024.rest(mob,WARLOCK,feature,level,Crownfall5eResources2024.Rest.LONG);
    }
}
