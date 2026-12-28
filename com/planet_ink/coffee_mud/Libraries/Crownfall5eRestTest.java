package com.planet_ink.coffee_mud.Libraries;

import java.util.Arrays;
import java.util.Locale;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eFeatures.RestType;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eRest.Plan;

public final class Crownfall5eRestTest
{
    private static void check(final boolean pass, final String message)
    {
        if(!pass) throw new AssertionError(message);
    }

    public static void main(final String[] args)
    {
        final long hour=60_000L, now=1_000_000L;
        final Plan rest=new Plan(RestType.LONG,false,now+8*hour,now+hour,0,0,
            Arrays.asList("Prayer_Bless","Prayer_CureLight"),"Room#1");
        final Plan resumedFromDisk=Plan.decode(rest.encode().toUpperCase(Locale.ROOT));
        check(resumedFromDisk!=null && resumedFromDisk.due==rest.due
            && resumedFromDisk.room.equalsIgnoreCase(rest.room) && resumedFromDisk.swaps.size()==2,
            "native tattoo case conversion preserves deadlines, location and queued swaps");
        final Plan early=rest.interrupt(now+hour/2,hour);
        check(early.paused && early.due==8*hour+hour/2 && early.credit==0 && early.shortAt==hour/2,
            "an early interruption adds an hour and preserves remaining time");
        final Plan late=rest.interrupt(now+2*hour,hour);
        check(late.paused && late.credit==1 && late.due==7*hour,"resting an hour earns partial short rest credit");
        final Plan pausedFromDisk=Plan.decode(late.encode());
        final Plan resumed=pausedFromDisk.credited().resume(now+10*hour,"Room#2");
        check(!resumed.paused && resumed.due==now+17*hour && resumed.credit==2
            && resumed.interrupt(now+11*hour,hour).credit==2,"short-rest credit cannot be earned twice on one long rest");
        final Crownfall5eRest.Choices wizard=new Crownfall5eRest.Choices(
            Arrays.asList("Spell_MageArmor","Spell_MagicMissile"),Arrays.asList("1","2"),
            java.util.Collections.<String>emptyList(),java.util.Collections.<String>emptyList());
        final Plan savedWizard=Plan.decode(new Plan(RestType.SHORT,false,now+hour,now+hour,0,0,wizard,"AREA:#1").encode());
        check(savedWizard!=null && savedWizard.choices.recovery.equals(Arrays.asList("1","2"))
            && savedWizard.swaps.equals(wizard.swaps) && savedWizard.room.equals("AREA:#1"),"Wizard rest choices round-trip without altering an extended room ID");
        check(Plan.decode("garbage")==null,"unknown saved values cannot grant rest recovery");
        System.out.println("Crownfall5eRestTest passed");
    }
}
