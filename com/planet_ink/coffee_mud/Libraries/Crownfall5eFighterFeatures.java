package com.planet_ink.coffee_mud.Libraries;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;

/** Live Fighter Attack-action and combat feature adapters. */
public final class Crownfall5eFighterFeatures
{
    private Crownfall5eFighterFeatures() {}
    private static final Map<MOB,Map<MOB,BooleanSupplier>> STUDIED=new WeakHashMap<>();

    static void missed(final MOB attacker, final MOB target)
    {
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(attacker);
        if(record.characterClass!=Crownfall5eCombat.CoreClass.FIGHTER || record.level<13) return;
        final BooleanSupplier boundary=Crownfall5eInitiative.masteryBoundary(attacker,true);
        final long expires=Crownfall5eActiveFeatures.round()+2;
        synchronized(STUDIED)
        {
            final Map<MOB,BooleanSupplier> targets=STUDIED.computeIfAbsent(attacker,key->new WeakHashMap<>());
            targets.values().removeIf(expiry->!expiry.getAsBoolean());
            targets.put(target,boundary!=null?boundary:()->Crownfall5eActiveFeatures.round()<expires);
        }
    }

    static boolean studied(final MOB attacker, final MOB target)
    {
        final BooleanSupplier expiry;
        synchronized(STUDIED)
        {
            final Map<MOB,BooleanSupplier> targets=STUDIED.get(attacker);
            if(targets==null) return false;
            expiry=targets.remove(target);
            if(targets.isEmpty()) STUDIED.remove(attacker);
        }
        if(expiry==null || !expiry.getAsBoolean()) return false;
        attacker.tell("Studied Attacks grants advantage on this roll.");
        return true;
    }

    /**
     * Number of attacks in a Fighter's Attack action.
     */
    public static int attacksPerAction(final int fighterLevel)
    {
        return attacksPerAction("FIGHTER",fighterLevel);
    }

    /**
     * Extra Attack progression used by the native Attack-action adapter.
     */
    public static int attacksPerAction(final String classID, final int classLevel)
    {
        if((classID==null)||(classLevel<1)) return 0;
        final String id=classID.trim().toUpperCase(java.util.Locale.ROOT);
        if(id.equals("FIGHTER"))
        {
            if(classLevel>=20) return 4;
            if(classLevel>=11) return 3;
            if(classLevel>=5) return 2;
            return 1;
        }
        if(id.equals("BARBARIAN")||id.equals("MONK")||id.equals("PALADIN")||id.equals("RANGER"))
            return classLevel>=5?2:1;
        return 0;
    }

    /** Additional weapon attacks beyond the first attack in one Attack action. */
    public static int additionalAttacksPerAction(final String classID, final int classLevel)
    {
        return Math.max(0,attacksPerAction(classID,classLevel)-1);
    }

    public static int actionSurgeUses(final int fighterLevel)
    {
        if(fighterLevel<2) return 0;
        return fighterLevel>=17?2:1;
    }

    public static boolean eligibleForActionSurge(final String className, final int fighterLevel,
                                                  final boolean hasCombatTarget)
    {
        return "FIGHTER".equalsIgnoreCase(className) && (fighterLevel>=2) && hasCombatTarget;
    }

    /** Spend one use after the host has accepted the additional attack message. */
    public static boolean spendActionSurge(final MOB mob)
    {
        if(mob==null) return false;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if((r.characterClass!=Crownfall5eCombat.CoreClass.FIGHTER)||(r.level<2)) return false;
        final int cha=mob.charStats().getStat(CharStats.STAT_CHARISMA);
        return Crownfall5eFeatureData.spend(mob,"FIGHTER",r.level,cha,"Action Surge",1);
    }

    public static String status(final MOB mob)
    {
        if(mob==null) return "No character.";
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if((r.characterClass!=Crownfall5eCombat.CoreClass.FIGHTER)||(r.level<2))
            return "Action Surge unlocks at Fighter level 2.";
        for(final Crownfall5eFeatureData.Entry e:Crownfall5eFeatureData.load(mob,"FIGHTER",r.level,
                mob.charStats().getStat(CharStats.STAT_CHARISMA)))
            if(e.name.equalsIgnoreCase("Action Surge"))
                return "Action Surge: "+e.current+"/"+e.maximum+" uses remaining (short rest).";
        return "Action Surge resource is unavailable.";
    }
}
