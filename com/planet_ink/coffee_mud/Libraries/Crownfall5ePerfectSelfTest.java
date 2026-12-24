package com.planet_ink.coffee_mud.Libraries;

/** Regression tests for the Monk level-20 Perfect Self capstone. */
public class Crownfall5ePerfectSelfTest
{
    private static int tests=0;
    private static void check(final boolean ok, final String label)
    { tests++; if(!ok) throw new RuntimeException("FAILED: "+label); }
    public static void main(final String[] args)
    {
        check(!Crownfall5eMonkFeatures.hasPerfectSelf("Monk",19),"locked at Monk 19");
        check(Crownfall5eMonkFeatures.hasPerfectSelf("Monk",20),"unlocks at Monk 20");
        check(Crownfall5eMonkFeatures.hasPerfectSelf("MONK",20),"class matching ignores case");
        check(!Crownfall5eMonkFeatures.hasPerfectSelf("Fighter",20),"non-Monk denied");
        check(!Crownfall5eMonkFeatures.hasPerfectSelf(null,20),"null class denied");
        check(Crownfall5eMonkFeatures.perfectSelfRecoveryAmount(0)==4,"zero Ki restores four");
        check(Crownfall5eMonkFeatures.perfectSelfRecoveryAmount(1)==0,"nonzero Ki does not recover");
        check(Crownfall5eMonkFeatures.perfectSelfRecoveryAmount(20)==0,"full Ki does not recover");
        check(Crownfall5eFeatures.resources("MONK",20,10).get(0).maximum==20,"level-20 Focus maximum is twenty");
        System.out.println("Crownfall5ePerfectSelfTest: "+tests+" assertions passed.");
    }
}
