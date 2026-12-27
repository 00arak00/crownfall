package com.planet_ink.coffee_mud.Libraries;

/** Regression tests for Fighter Indomitable progression and reroll resolution. */
public class Crownfall5eIndomitableTest
{
    private static int tests=0;
    private static void check(final boolean ok, final String label)
    { tests++; if(!ok) throw new RuntimeException("FAILED: "+label); }
    public static void main(final String[] args)
    {
        check(Crownfall5eIndomitable.usesPerLongRest(8)==0,"no Indomitable before level 9");
        check(Crownfall5eIndomitable.usesPerLongRest(9)==1,"one use at level 9");
        check(Crownfall5eIndomitable.usesPerLongRest(13)==2,"two uses at level 13");
        check(Crownfall5eIndomitable.usesPerLongRest(17)==3,"three uses at level 17");
        check(Crownfall5eIndomitable.eligible("FIGHTER",9),"Fighter eligible");
        check(!Crownfall5eIndomitable.eligible("ROGUE",20),"non-Fighter not eligible");
        check(!Crownfall5eIndomitable.shouldReroll(true,true),"successful initial save does not reroll or spend");
        check(Crownfall5eIndomitable.shouldReroll(false,true),"failed save rerolls when requested");
        check(!Crownfall5eIndomitable.shouldReroll(false,false),"failed save does not reroll without request");
        check(Crownfall5eIndomitable.rerollSucceeds(15,3,18),"reroll total meets DC");
        check(!Crownfall5eIndomitable.rerollSucceeds(14,3,18),"reroll total below DC");
        check(Crownfall5eIndomitable.rerollTotal(6,3,13)==22,"2024 reroll adds the Fighter level");
        System.out.println("Crownfall5eIndomitableTest: "+tests+" assertions passed.");
    }
}
