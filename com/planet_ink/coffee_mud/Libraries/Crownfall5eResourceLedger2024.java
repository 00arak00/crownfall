package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;

/** Opt-in persistent 2024 resource ledger. Does not reinterpret 2014 resource tattoos. */
public final class Crownfall5eResourceLedger2024 {
    private static final String PREFIX="CROWNFALL2024_RES:";
    private Crownfall5eResourceLedger2024() {}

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
    public static int current(MOB mob,String className,String resource,int level) {
        if(mob==null) throw new IllegalArgumentException("MOB required");
        int max=Crownfall5eResources2024.maximum(className,resource,level);
        Tattoo t=mob.findTattooStartsWith(key(className,resource));
        if(t==null) return max;
        String value=t.getTattooName().substring(key(className,resource).length());
        try { return clamp(Integer.parseInt(value),max); }
        catch(NumberFormatException ex) { throw new IllegalStateException("Corrupt 2024 resource tattoo: "+resource,ex); }
    }
    private static void write(MOB mob,String className,String resource,int value) {
        String prefix=key(className,resource);
        Tattoo old=mob.findTattooStartsWith(prefix);
        while(old!=null) { mob.delTattoo(old.getTattooName()); old=mob.findTattooStartsWith(prefix); }
        mob.addTattoo(prefix+value);
    }
    public static boolean spend(MOB mob,String className,String resource,int level,int amount) {
        if(mob==null) throw new IllegalArgumentException("MOB required");
        synchronized(mob) {
            int max=Crownfall5eResources2024.maximum(className,resource,level);
            int next=spendAmount(current(mob,className,resource,level),max,amount);
            if(next<0) return false;
            write(mob,className,resource,next);
            return true;
        }
    }

    public static int rest(MOB mob,String className,String resource,int level,Crownfall5eResources2024.Rest type) {
        if(mob==null) throw new IllegalArgumentException("MOB required");
        synchronized(mob) {
            int now=current(mob,className,resource,level);
            int gained=Crownfall5eResources2024.recovered(className,resource,level,now,type);
            if(gained>0) write(mob,className,resource,now+gained);
            return gained;
        }
    }

    public static void initialize(MOB mob,String className,String resource,int level) {
        if(mob==null) throw new IllegalArgumentException("MOB required");
        synchronized(mob) {
            int now=current(mob,className,resource,level);
            write(mob,className,resource,now);
        }
    }
}
