package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.List;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** 2014 5e single-class spell-slot progression and persistent slot accounting. */
public final class Crownfall5eSpellSlots
{
    private static final String PREFIX="CROWNfall5E_SLOT:";
    private static final String PACT_PREFIX="CROWNfall5E_PACT_SLOT:";
    private static final int[][] FULL={
        {},{2},{3},{4,2},{4,3},{4,3,2},{4,3,3},{4,3,3,1},{4,3,3,2},{4,3,3,3,1},
        {4,3,3,3,2},{4,3,3,3,2,1},{4,3,3,3,2,1},{4,3,3,3,2,1,1},
        {4,3,3,3,2,1,1},{4,3,3,3,2,1,1,1},{4,3,3,3,2,1,1,1},
        {4,3,3,3,2,1,1,1,1},{4,3,3,3,3,1,1,1,1},{4,3,3,3,3,2,1,1,1},{4,3,3,3,3,2,2,1,1}
    };
    private static final int[][] HALF={
        {},{}, {2},{3},{3},{4,2},{4,2},{4,3},{4,3},{4,3,2},{4,3,2},
        {4,3,3},{4,3,3},{4,3,3,1},{4,3,3,1},{4,3,3,2},{4,3,3,2},
        {4,3,3,3},{4,3,3,3},{4,3,3,3,1},{4,3,3,3,1}
    };
    public static final class Slot
    {
        public final int level,maximum,current;
        Slot(int l,int m,int c){level=l;maximum=m;current=c;}
    }
    private Crownfall5eSpellSlots(){}

    public static int[] maximumSlots(final String className, final int level)
    {
        final String c=className==null?"":className.toUpperCase();
        final int lv=Math.max(1,Math.min(20,level));
        if(c.equals("WARLOCK")) return new int[0]; // Pact Magic is tracked separately.
        if(c.equals("PALADIN")||c.equals("RANGER")) return HALF[lv].clone();
        if(c.equals("BARD")||c.equals("CLERIC")||c.equals("DRUID")||c.equals("SORCERER")||c.equals("WIZARD")) return FULL[lv].clone();
        return new int[0];
    }
    public static int warlockPactSlotCount(final int level)
    { final int l=Math.max(1,Math.min(20,level)); return l>=17?4:(l>=11?3:(l>=2?2:1)); }
    public static int warlockPactSlotLevel(final int level)
    { final int l=Math.max(1,Math.min(20,level)); return l>=9?5:(l>=7?4:(l>=5?3:(l>=3?2:1))); }

    /** Current persistent Warlock Pact Magic slot count. */
    public static int currentPactSlots(final MOB mob, final String className, final int level)
    {
        if(mob==null || className==null || !className.equalsIgnoreCase("WARLOCK")) return 0;
        final int max=warlockPactSlotCount(level);
        final Tattoo t=mob.findTattooStartsWith(PACT_PREFIX);
        if(t==null) return max;
        try { return Math.max(0,Math.min(max,Integer.parseInt(t.getTattooName().substring(PACT_PREFIX.length())))); }
        catch(final Exception e) { return max; }
    }

    public static boolean spendPactSlot(final MOB mob, final String className, final int level)
    {
        if(currentPactSlots(mob,className,level)<1) return false;
        savePactSlots(mob,currentPactSlots(mob,className,level)-1);
        return true;
    }

    /** Warlock Pact Magic slots recover on a short or long rest. */
    public static void restoreShortRest(final MOB mob, final String className, final int level)
    {
        if(mob!=null && className!=null && className.equalsIgnoreCase("WARLOCK"))
            savePactSlots(mob,warlockPactSlotCount(level));
    }

    private static void savePactSlots(final MOB mob, final int current)
    {
        Tattoo t=mob.findTattooStartsWith(PACT_PREFIX);
        while(t!=null) { mob.delTattoo(t.getTattooName()); t=mob.findTattooStartsWith(PACT_PREFIX); }
        mob.addTattoo(PACT_PREFIX+current);
    }

    public static List<Slot> load(final MOB mob, final String className, final int level)
    {
        final int[] max=maximumSlots(className,level); final List<Slot> out=new ArrayList<Slot>();
        for(int i=0;i<max.length;i++)
        {
            final int n=i+1; final Tattoo t=mob.findTattooStartsWith(PREFIX+n+":");
            int cur=max[i];
            if(t!=null) try { cur=Math.max(0,Math.min(max[i],Integer.parseInt(t.getTattooName().substring((PREFIX+n+":").length())))); } catch(final Exception e) { cur=max[i]; }
            out.add(new Slot(n,max[i],cur));
        }
        return out;
    }
    public static boolean spend(final MOB mob, final String className, final int level, final int slotLevel)
    {
        final int[] max=maximumSlots(className,level);
        if(slotLevel<1||slotLevel>max.length||max[slotLevel-1]<1) return false;
        final List<Slot> slots=load(mob,className,level); final Slot s=slots.get(slotLevel-1);
        if(s.current<1) return false;
        saveOne(mob,slotLevel,s.current-1); return true;
    }
    public static void restoreLongRest(final MOB mob)
    {
        for(int i=1;i<=9;i++) { Tattoo t=mob.findTattooStartsWith(PREFIX+i+":"); while(t!=null){mob.delTattoo(t.getTattooName());t=mob.findTattooStartsWith(PREFIX+i+":");} }
        Tattoo pact=mob.findTattooStartsWith(PACT_PREFIX);
        while(pact!=null) { mob.delTattoo(pact.getTattooName()); pact=mob.findTattooStartsWith(PACT_PREFIX); }
    }
    private static void saveOne(final MOB mob,final int slotLevel,final int current)
    {
        final String key=PREFIX+slotLevel+":"; Tattoo t=mob.findTattooStartsWith(key);
        while(t!=null){mob.delTattoo(t.getTattooName());t=mob.findTattooStartsWith(key);}
        mob.addTattoo(key+current);
    }
    public static String summary(final String className,final int level,final List<Slot> slots)
    {
        if(className!=null&&className.equalsIgnoreCase("WARLOCK"))
            return "Pact Magic: " + warlockPactSlotCount(level) + " slot(s), all cast at level " + warlockPactSlotLevel(level) + "; short-rest recovery. Use 5E PACT to check remaining slots.";
        if(slots.isEmpty()) return "Your 5e class has no spell slots at this level.";
        final StringBuilder b=new StringBuilder("Spell slots: ");
        for(final Slot s:slots) if(s.maximum>0){if(b.length()>13)b.append(" | ");b.append("Level ").append(s.level).append(' ').append(s.current).append('/').append(s.maximum);}
        return b.toString();
    }
}
