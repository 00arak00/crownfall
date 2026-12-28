package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.List;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;

/** Persistent class-feature resource ledger stored in MOB tattoos. */
public final class Crownfall5eFeatureData
{
    private static final String PREFIX="CROWNfall5E_RES:";
    private Crownfall5eFeatureData() {}

    public static final class Entry
    {
        public final String name;
        public final int current;
        public final int maximum;
        public final Crownfall5eFeatures.RestType refresh;
        Entry(String n,int c,int m,Crownfall5eFeatures.RestType r)
        { name=n; current=c; maximum=m; refresh=r; }
    }

    /** Load current resources, initializing newly unlocked pools at full. */
    public static List<Entry> load(final MOB mob, final String className, final int level, final int charisma)
    {
        final List<Crownfall5eFeatures.ResourceProfile> profiles=Crownfall5eFeatures.resources(className,level,charisma);
        final List<Entry> result=new ArrayList<Entry>();
        for(final Crownfall5eFeatures.ResourceProfile p:profiles)
        {
            if("Focus Points".equals(p.name) && "Monk".equalsIgnoreCase(className)) {
                result.add(new Entry(p.name,Crownfall5eResourceLedger2024.current(mob,"Monk",p.name,level),p.maximum,p.refresh));
                continue;
            }
            final Entry saved=find(mob,p.name);
            final int current=(saved==null)?p.maximum:Math.min(p.maximum,Math.max(0,saved.current));
            result.add(new Entry(p.name,current,p.maximum,p.refresh));
        }
        return result;
    }

    public static boolean spend(final MOB mob, final String className, final int level, final int charisma,
                                final String resource, final int amount)
    {
        if(amount<=0) throw new IllegalArgumentException("Spend amount must be positive.");
        if("Monk".equalsIgnoreCase(className) && "Focus Points".equalsIgnoreCase(resource))
            return Crownfall5eResourceLedger2024.spend(mob,"Monk","Focus Points",level,amount);
        // Archdruid spends no Wild Shape uses; preserve the existing tattoo ledger.
        if(Crownfall5eArchdruid.bypassesResourceSpend(className,level,resource,amount))
            return true;
        final List<Entry> entries=load(mob,className,level,charisma);
        boolean found=false; final List<Entry> changed=new ArrayList<Entry>();
        for(final Entry e:entries)
        {
            if(e.name.equalsIgnoreCase(resource))
            {
                found=true;
                if(e.current<amount) return false;
                changed.add(new Entry(e.name,e.current-amount,e.maximum,e.refresh));
            }
            else changed.add(e);
        }
        if(!found) throw new IllegalArgumentException("That resource is not available to this class at your level.");
        save(mob,changed);
        return true;
    }

    /** Restore up to amount points to a named resource without exceeding its current maximum. */
    public static int restore(final MOB mob, final String className, final int level, final int charisma,
                              final String resource, final int amount)
    {
        if(amount<=0) return 0;
        if("Monk".equalsIgnoreCase(className) && "Focus Points".equalsIgnoreCase(resource))
            return Crownfall5eResourceLedger2024.restore(mob,"Monk","Focus Points",level,amount);
        final List<Entry> entries=load(mob,className,level,charisma);
        final List<Entry> changed=new ArrayList<Entry>();
        int restored=0;
        boolean found=false;
        for(final Entry e:entries)
        {
            if(e.name.equalsIgnoreCase(resource))
            {
                found=true;
                restored=Math.min(amount,Math.max(0,e.maximum-e.current));
                changed.add(new Entry(e.name,e.current+restored,e.maximum,e.refresh));
            }
            else changed.add(e);
        }
        if(!found) throw new IllegalArgumentException("That resource is not available to this class at your level.");
        if(restored>0) save(mob,changed);
        return restored;
    }

    public static void rest(final MOB mob, final String className, final int level, final int charisma,
                            final Crownfall5eFeatures.RestType type)
    {
        if("Monk".equalsIgnoreCase(className)) {
            Crownfall5eResourceLedger2024.rest(mob,"Monk","Focus Points",level,type==Crownfall5eFeatures.RestType.LONG
                ?Crownfall5eResources2024.Rest.LONG:Crownfall5eResources2024.Rest.SHORT);
            return;
        }
        final List<Entry> entries=load(mob,className,level,charisma);
        final List<Entry> changed=new ArrayList<Entry>();
        for(final Entry e:entries)
            {
            final boolean partial=type==Crownfall5eFeatures.RestType.SHORT && "CLERIC".equalsIgnoreCase(className) && e.name.equals("Channel Divinity");
            final int current=partial?Math.min(e.maximum,e.current+1)
                :(type==Crownfall5eFeatures.RestType.LONG || e.refresh==Crownfall5eFeatures.RestType.SHORT)?e.maximum:e.current;
            changed.add(new Entry(e.name,current,e.maximum,e.refresh));
            }
        save(mob,changed);
    }

    public static void save(final MOB mob, final List<Entry> entries)
    {
        for(final Entry e:entries)
        {
            if("Focus Points".equalsIgnoreCase(e.name)) continue;
            final String key=PREFIX+e.name.replace(' ','_')+":";
            Tattoo old=Crownfall5eCharacterData.findByName(mob,key);
            while(old!=null)
            {
                if(!mob.delTattoo(old.getTattooName())) throw new IllegalStateException("Unable to replace resource "+e.name);
                old=Crownfall5eCharacterData.findByName(mob,key);
            }
            mob.addTattoo(key+e.current+":"+e.maximum+":"+e.refresh.name());
        }
    }

    private static Entry find(final MOB mob, final String resource)
    {
        final Tattoo t=Crownfall5eCharacterData.findByName(mob,PREFIX+resource.replace(' ','_')+":");
        if(t==null) return null;
        final String[] p=t.getTattooName().substring(PREFIX.length()).split(":");
        if(p.length!=4) return null;
        try { return new Entry(resource,Integer.parseInt(p[1]),Integer.parseInt(p[2]),Crownfall5eFeatures.RestType.valueOf(p[3])); }
        catch(final Exception e) { return null; }
    }
}
