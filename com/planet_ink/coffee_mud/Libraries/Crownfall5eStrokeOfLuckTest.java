package com.planet_ink.coffee_mud.Libraries;

/** Rule-level regression tests for Rogue Stroke of Luck. */
public class Crownfall5eStrokeOfLuckTest
{
    private static int tests=0;
    private static void check(final boolean ok, final String label)
    { tests++; if(!ok) throw new RuntimeException("FAILED: "+label); }
    public static void main(final String[] args)
    {
        check(!Crownfall5eStrokeOfLuck.eligible("ROGUE",19),"locked at Rogue 19");
        check(Crownfall5eStrokeOfLuck.eligible("ROGUE",20),"unlocks at Rogue 20");
        check(Crownfall5eStrokeOfLuck.eligible("rogue",20),"class matching ignores case");
        check(!Crownfall5eStrokeOfLuck.eligible("FIGHTER",20),"non-Rogue denied");
        check(!Crownfall5eStrokeOfLuck.canConvertMiss("ROGUE",20,false,false),"attack must be armed");
        check(!Crownfall5eStrokeOfLuck.canConvertMiss("ROGUE",20,true,true),"spent use cannot convert miss");
        check(Crownfall5eStrokeOfLuck.canConvertMiss("ROGUE",20,true,false),"armed unused miss converts");
        check(!Crownfall5eStrokeOfLuck.canConvertFailedCheck("ROGUE",20,false,true,false),"successful check does not spend use");
        check(!Crownfall5eStrokeOfLuck.canConvertFailedCheck("ROGUE",20,true,false,false),"check requires explicit request");
        check(Crownfall5eStrokeOfLuck.canConvertFailedCheck("ROGUE",20,true,true,false),"requested failed check converts");
        check(Crownfall5eStrokeOfLuck.checkDie(3,true)==20,"failed check die becomes natural 20");
        check(Crownfall5eStrokeOfLuck.checkDie(17,false)==17,"unconverted check keeps natural roll");
        System.out.println("Crownfall5eStrokeOfLuckTest: "+tests+" assertions passed.");
    }
}
