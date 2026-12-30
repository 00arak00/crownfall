package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Persistent accounting for 2024 single-class spell slots and Pact Magic. */
public final class Crownfall5eSpellSlots
{
    private static final String PREFIX="CROWNfall5E_SLOT:";
    private static final String PACT_PREFIX="CROWNfall5E_PACT_SLOT:";
    public enum CastResult { CAST, NOT_YOUR_TURN, TURN_LIMIT, NO_SLOT, INVOKE_FAILED, SPEND_FAILED }
    public static final class Slot
    {
        public final int level,maximum,current;
        Slot(int l,int m,int c){level=l;maximum=m;current=c;}
    }
    private Crownfall5eSpellSlots(){}

    public static int[] maximumSlots(final String className, final int level)
    {
        return Crownfall5eSpellSlots2024.maximumSlots(className,level);
    }

    public static int warlockPactSlotCount(final int level)
    { return Crownfall5eSpellSlots2024.pactSlotCount(level); }

    public static int warlockPactSlotLevel(final int level)
    { return Crownfall5eSpellSlots2024.pactSlotLevel(level); }

    /** Current persistent Warlock Pact Magic slot count. */
    public static int currentPactSlots(final MOB mob, final String className, final int level)
    {
        if(mob==null || className==null || !className.equalsIgnoreCase("WARLOCK")) return 0;
        final int max=warlockPactSlotCount(level);
        final Tattoo t=Crownfall5eCharacterData.findByName(mob,PACT_PREFIX);
        if(t==null) return max;
        try { return Math.max(0,Math.min(max,Integer.parseInt(t.getTattooName().substring(PACT_PREFIX.length())))); }
        catch(final Exception e) { return max; }
    }

    public static boolean spendPactSlot(final MOB mob, final String className, final int level)
    {
        if(mob==null) return false;
        synchronized(mob)
        {
            if(Crownfall5eActiveFeatures.timing(mob).slotCastPending()) return false;
            final int current=currentPactSlots(mob,className,level);
            if(current<1) return false;
            return saveBalance(mob,PACT_PREFIX,current-1);
        }
    }

    static int recoverPactSlots(final MOB mob, final int level, final int amount)
    {
        synchronized(mob)
        {
            final int current=currentPactSlots(mob,"WARLOCK",level);
            final int recovered=Math.max(0,Math.min(amount,warlockPactSlotCount(level)-current));
            return recovered>0 && saveBalance(mob,PACT_PREFIX,current+recovered) ? recovered : 0;
        }
    }

    /** Warlock Pact Magic slots recover on a short or long rest. */
    public static void restoreShortRest(final MOB mob, final String className, final int level)
    {
        if(mob!=null && "WARLOCK".equalsIgnoreCase(className))
        {
            synchronized(mob)
            {
                clearBalance(mob,PACT_PREFIX);
            }
        }
    }

    private static final String FONT_SLOTS="CROWNFALL2024_FONT_SLOTS:";

    private static int fontSlots(final MOB mob, final int slot)
    {
        final String prefix=FONT_SLOTS+slot+":";
        final Tattoo saved=Crownfall5eCharacterData.findByName(mob,prefix);
        if(saved==null) return 0;
        try { return Math.max(0,Integer.parseInt(saved.getTattooName().substring(prefix.length()))); }
        catch(final NumberFormatException invalid) { return 0; }
    }

    static boolean createFontSlot(final MOB mob, final int level, final int slot)
    {
        synchronized(mob)
        {
            if(Crownfall5eSorcerer2024.slotCost(level,slot)==0 || Crownfall5eActiveFeatures.timing(mob).slotCastPending()) return false;
            final Slot balance=load(mob,"SORCERER",level).get(slot-1);
            final int count=fontSlots(mob,slot);
            if(!saveBalance(mob,PREFIX+slot+":",balance.current+1)) return false;
            return saveBalance(mob,FONT_SLOTS+slot+":",count+1);
        }
    }

    private static final String NATURE_SLOT="CROWNFALL2024_NATURE_SLOT:";
    private static final String RESURGENCE_SLOT="CROWNFALL2024_RESURGENCE_SLOT";

    static boolean createNatureSlot(final MOB mob, final int level, final int slot)
    {
        synchronized(mob)
        {
            if(slot<2 || slot>8 || (slot%2)!=0 || Crownfall5eActiveFeatures.timing(mob).slotCastPending()
            || Crownfall5eCharacterData.findByName(mob,NATURE_SLOT)!=null) return false;
            final Slot balance=load(mob,"DRUID",level).get(slot-1);
            if(balance.maximum==0 || !saveBalance(mob,PREFIX+slot+":",balance.current+1)) return false;
            mob.addTattoo(NATURE_SLOT+slot);
            return true;
        }
    }

    static boolean createResurgenceSlot(final MOB mob, final int level)
    {
        synchronized(mob)
        {
            if(Crownfall5eActiveFeatures.timing(mob).slotCastPending() || mob.findTattoo(RESURGENCE_SLOT)!=null) return false;
            final Slot balance=load(mob,"DRUID",level).get(0);
            if(!saveBalance(mob,PREFIX+1+":",balance.current+1)) return false;
            mob.addTattoo(RESURGENCE_SLOT);
            return true;
        }
    }

    public static List<Slot> load(final MOB mob, final String className, final int level)
    {
        final int[] max=maximumSlots(className,level); final List<Slot> out=new ArrayList<Slot>();
        for(int i=0;i<max.length;i++)
        {
            final int n=i+1; final Tattoo t=Crownfall5eCharacterData.findByName(mob,PREFIX+n+":");
            final int bonus="DRUID".equalsIgnoreCase(className) && max[i]>0
                && (mob.findTattoo(NATURE_SLOT+n)!=null || (n==1 && mob.findTattoo(RESURGENCE_SLOT)!=null))?1:0;
            final int limit=max[i]+bonus+("SORCERER".equalsIgnoreCase(className) && max[i]>0 && n<=5?fontSlots(mob,n):0);
            int cur=max[i];
            if(t!=null) try { cur=Math.max(0,Math.min(limit,Integer.parseInt(t.getTattooName().substring((PREFIX+n+":").length())))); } catch(final Exception e) { cur=max[i]; }
            out.add(new Slot(n,limit,cur));
        }
        return out;
    }
    public static boolean spend(final MOB mob, final String className, final int level, final int slotLevel)
    {
        if(mob==null) return false;
        synchronized(mob)
        {
            if(Crownfall5eActiveFeatures.timing(mob).slotCastPending()) return false;
            final List<Slot> slots=load(mob,className,level);
            if(slotLevel<1 || slotLevel>slots.size()) return false;
            final Slot slot=slots.get(slotLevel-1);
            if(slot.current<1)
                return false;
            return saveBalance(mob,PREFIX+slotLevel+":",slot.current-1);
        }
    }

    /** Reserves this turn's slotted cast before native invocation, which can call into other MOBs. */
    public static CastResult castWithSlot(final MOB mob, final String className, final int level,
                                          final int slotLevel, final BooleanSupplier invoke)
    {
        return castWithSlot(mob,className,level,slotLevel,invoke,false);
    }

    static CastResult castReactionWithSlot(final MOB mob, final String className, final int level,
                                           final int slotLevel, final BooleanSupplier invoke)
    {
        return castWithSlot(mob,className,level,slotLevel,invoke,true);
    }

    private static CastResult castWithSlot(final MOB mob, final String className, final int level,
                                           final int slotLevel, final BooleanSupplier invoke, final boolean reaction)
    {
        final boolean pact="WARLOCK".equalsIgnoreCase(className);
        final Crownfall5eActionTiming2024.State timing;
        final long round;
        final long turn;
        synchronized(mob)
        {
            turn=reaction?Crownfall5eInitiative.encounterTurn(mob):Crownfall5eInitiative.ownedTurn(mob);
            if(turn<0) return CastResult.NOT_YOUR_TURN;
            if(pact)
            {
                if(slotLevel!=warlockPactSlotLevel(level) || currentPactSlots(mob,className,level)<1)
                    return CastResult.NO_SLOT;
            }
            else
            {
                final List<Slot> slots=load(mob,className,level);
                if(slotLevel<1 || slotLevel>slots.size() || slots.get(slotLevel-1).current<1)
                    return CastResult.NO_SLOT;
            }
            timing=Crownfall5eActiveFeatures.timing(mob);
            round=Crownfall5eActiveFeatures.round();
            if(!timing.beginSlotCast(round,turn)) return CastResult.TURN_LIMIT;
        }

        boolean invoked=false;
        boolean spent=false;
        try
        {
            invoked=invoke.getAsBoolean();
        }
        finally
        {
            synchronized(mob)
            {
                timing.finishSlotCast(round,turn,invoked);
                if(invoked)
                    spent=pact ? spendPactSlot(mob,className,level) : spend(mob,className,level,slotLevel);
            }
        }
        if(!invoked) return CastResult.INVOKE_FAILED;
        return spent ? CastResult.CAST : CastResult.SPEND_FAILED;
    }

    static void carrySlotCastToNativeWindow(final MOB mob, final long turn)
    {
        if(turn>0) synchronized(mob)
        {
            Crownfall5eActiveFeatures.timing(mob).carryManagedSlotCast(turn,Crownfall5eActiveFeatures.round());
        }
    }

    static void restoreLowest(final MOB mob)
    {
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        if(record.characterClass==null) return;
        synchronized(mob)
        {
            final String cls=Crownfall5eEldritchKnight2024.spellClass(mob,record);
            if("WARLOCK".equals(cls))
            {
                if(recoverPactSlots(mob,record.level,1)>0) mob.tell("Wild magic restores one Pact Magic slot.");
                return;
            }
            for(final Slot slot:load(mob,cls,record.level))
            {
                if(slot.current>=slot.maximum) continue;
                if(saveBalance(mob,PREFIX+slot.level+":",slot.current+1))
                    mob.tell("Wild magic restores one level-"+slot.level+" spell slot.");
                return;
            }
        }
    }

    static boolean recoverWizardSlots(final MOB mob, final int level, final int[] requested)
    {
        synchronized(mob)
        {
            if(Crownfall5eActiveFeatures.timing(mob).slotCastPending()) return false;
            final List<Slot> balances=load(mob,"WIZARD",level);
            for(int i=0;i<requested.length;i++)
                if(requested[i]<0 || (requested[i]>0
                    && (i>=balances.size() || requested[i]>balances.get(i).maximum-balances.get(i).current)))
                    return false;
            for(int i=0;i<requested.length;i++)
                if(requested[i]>0 && !saveBalance(mob,PREFIX+(i+1)+":",balances.get(i).current+requested[i]))
                {
                    for(int j=0;j<i;j++)
                        if(requested[j]>0) saveBalance(mob,PREFIX+(j+1)+":",balances.get(j).current);
                    return false;
                }
            return true;
        }
    }

    public static void restoreLongRest(final MOB mob)
    {
        synchronized(mob)
        {
            for(int i=1;i<=9;i++)
                clearBalance(mob,PREFIX+i+":");
            clearBalance(mob,PACT_PREFIX);
            clearBalance(mob,NATURE_SLOT);
            clearBalance(mob,FONT_SLOTS);
            if(mob.findTattoo(RESURGENCE_SLOT)!=null) mob.delTattoo(RESURGENCE_SLOT);
        }
    }

    private static boolean clearBalance(final MOB mob,final String prefix)
    {
        Tattoo tattoo=Crownfall5eCharacterData.findByName(mob,prefix);
        while(tattoo!=null)
        {
            if(!mob.delTattoo(tattoo.getTattooName())) return false;
            tattoo=Crownfall5eCharacterData.findByName(mob,prefix);
        }
        return true;
    }

    private static boolean saveBalance(final MOB mob,final String prefix,final int current)
    {
        if(!clearBalance(mob,prefix)) return false;
        mob.addTattoo(prefix+current);
        return true;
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
