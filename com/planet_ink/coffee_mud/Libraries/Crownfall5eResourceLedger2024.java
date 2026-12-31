package com.planet_ink.coffee_mud.Libraries;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;

/** Opt-in persistent 2024 resource ledger. Does not reinterpret 2014 resource tattoos. */
public final class Crownfall5eResourceLedger2024 {
    private static final String PREFIX="CROWNFALL2024_RES:";
    private static final Map<MOB,Object> RAGE_LOCKS=Collections.synchronizedMap(new WeakHashMap<>());
    private Crownfall5eResourceLedger2024() {}

    private static Object lock(final MOB mob, final String className, final String resource) {
        // Revivification can spend an ally's Rage from inside damage resolution.
        if("BARBARIAN".equalsIgnoreCase(className.trim()) && "RAGE".equalsIgnoreCase(resource.trim()))
            return RAGE_LOCKS.computeIfAbsent(mob,key->new Object());
        return mob;
    }
    private static boolean tracksSpent(final String className, final String resource) {
        return ("BARBARIAN".equalsIgnoreCase(className.trim()) && "WARRIOR OF THE GODS".equalsIgnoreCase(resource.trim()))
            || ("FIGHTER".equalsIgnoreCase(className.trim()) && "PSIONIC ENERGY".equalsIgnoreCase(resource.trim()))
            || ("MONK".equalsIgnoreCase(className.trim()) && wisdomBasedMonk(resource.trim()));
    }

    public static int clamp(int saved, int maximum) {
        if(maximum<0) throw new IllegalArgumentException("Negative maximum");
        return Math.max(0,Math.min(saved,maximum));
    }
    public static int spendAmount(int current,int maximum,int amount) {
        if(amount<=0||current<0||current>maximum) throw new IllegalArgumentException("Invalid spend");
        return current<amount ? -1 : current-amount;
    }
    private static String key(String className,String resource) {
        if(className==null||resource==null||!className.matches("[A-Za-z ]+")||!resource.matches("[A-Za-z ]+"))
            throw new IllegalArgumentException("Invalid resource key");
        return PREFIX+className.trim().toUpperCase(java.util.Locale.ROOT).replace(' ','_')+":"+
            resource.trim().toUpperCase(java.util.Locale.ROOT).replace(' ','_')+":";
    }
    private static boolean wisdomBasedMonk(final String resource) {
        return Crownfall5eOpenHand2024.HEALING.equalsIgnoreCase(resource)
            || Crownfall5eMercy2024.FLURRY.equalsIgnoreCase(resource);
    }
    private static int wisdom(MOB mob,String className,String resource) {
        return ("RANGER".equalsIgnoreCase(className) && !"Favored Enemy".equalsIgnoreCase(resource))
            || ("MONK".equalsIgnoreCase(className) && wisdomBasedMonk(resource))
            ? mob.charStats().getStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_WISDOM) : 10;
    }
    static int maximum(MOB mob,String className,String resource,int level) {
        return Crownfall5eResources2024.maximum(className,resource,level,wisdom(mob,className,resource));
    }
    public static int current(MOB mob,String className,String resource,int level) {
        if(mob==null) throw new IllegalArgumentException("MOB required");
        int max=maximum(mob,className,resource,level);
        Tattoo t=Crownfall5eCharacterData.findByName(mob,key(className,resource));
        if(t==null) return max;
        String value=t.getTattooName().substring(key(className,resource).length());
        try {
            final int stored=clamp(Integer.parseInt(value),max);
            return tracksSpent(className,resource)?max-stored:stored;
        }
        catch(NumberFormatException ex) { throw new IllegalStateException("Corrupt 2024 resource tattoo: "+resource,ex); }
    }
    private static void write(MOB mob,String className,String resource,int level,int value) {
        String prefix=key(className,resource);
        Tattoo old=Crownfall5eCharacterData.findByName(mob,prefix);
        while(old!=null) {
            if(!mob.delTattoo(old.getTattooName()))
                throw new IllegalStateException("Unable to replace existing 2024 resource: "+resource);
            old=Crownfall5eCharacterData.findByName(mob,prefix);
        }
        final int stored=tracksSpent(className,resource)?maximum(mob,className,resource,level)-value:value;
        mob.addTattoo(prefix+stored);
    }
    public static boolean spend(MOB mob,String className,String resource,int level,int amount) {
        if(mob==null) throw new IllegalArgumentException("MOB required");
        synchronized(lock(mob,className,resource)) {
            int max=maximum(mob,className,resource,level);
            int next=spendAmount(current(mob,className,resource,level),max,amount);
            if(next<0) return false;
            write(mob,className,resource,level,next);
            return true;
        }
    }

    /** Bounded partial recovery for features such as Perfect Focus. */
    static int restore(MOB mob,String className,String resource,int level,int amount) {
        if(mob==null || amount<0) throw new IllegalArgumentException("Invalid recovery");
        synchronized(lock(mob,className,resource)) {
            int now=current(mob,className,resource,level);
            int gained=Math.min(amount,maximum(mob,className,resource,level)-now);
            if(gained>0) write(mob,className,resource,level,now+gained);
            return gained;
        }
    }

    public static int rest(MOB mob,String className,String resource,int level,Crownfall5eResources2024.Rest type) {
        if(mob==null) throw new IllegalArgumentException("MOB required");
        synchronized(lock(mob,className,resource)) {
            int now=current(mob,className,resource,level);
            int gained=Crownfall5eResources2024.recovered(className,resource,level,now,type,wisdom(mob,className,resource));
            if(gained>0) write(mob,className,resource,level,now+gained);
            return gained;
        }
    }

    public static void initialize(MOB mob,String className,String resource,int level) {
        if(mob==null) throw new IllegalArgumentException("MOB required");
        synchronized(lock(mob,className,resource)) {
            int now=current(mob,className,resource,level);
            write(mob,className,resource,level,now);
        }
    }
}
