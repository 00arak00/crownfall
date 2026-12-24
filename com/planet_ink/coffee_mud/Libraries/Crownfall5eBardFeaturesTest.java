package com.planet_ink.coffee_mud.Libraries;

/** Regression tests for the Bard level-20 Superior Inspiration capstone. */
public class Crownfall5eBardFeaturesTest
{
    private static int tests=0;
    private static void check(final boolean ok, final String label)
    { tests++; if(!ok) throw new RuntimeException("FAILED: "+label); }

    public static void main(final String[] args)
    {
        check(!Crownfall5eBardFeatures.hasSuperiorInspiration("BARD",19),"locked at Bard 19");
        check(Crownfall5eBardFeatures.hasSuperiorInspiration("BARD",20),"unlocks at Bard 20");
        check(Crownfall5eBardFeatures.hasSuperiorInspiration("bard",20),"class match ignores case");
        check(!Crownfall5eBardFeatures.hasSuperiorInspiration("Cleric",20),"non-Bard denied");
        check(!Crownfall5eBardFeatures.hasSuperiorInspiration(null,20),"null class denied");
        check(Crownfall5eBardFeatures.superiorInspirationRecoveryAmount(0,3)==1,"zero uses restores one");
        check(Crownfall5eBardFeatures.superiorInspirationRecoveryAmount(1,3)==0,"remaining use prevents recovery");
        check(Crownfall5eBardFeatures.superiorInspirationRecoveryAmount(3,3)==0,"full pool prevents recovery");
        check(Crownfall5eBardFeatures.superiorInspirationRecoveryAmount(0,0)==0,"empty maximum cannot restore");
        check(Crownfall5eFeatures.resources("BARD",20,10).get(0).maximum==1,
              "Bardic Inspiration has minimum one use");
        boolean threw=false;
        try { Crownfall5eBardFeatures.superiorInspirationRecoveryAmount(-1,3); }
        catch(final IllegalArgumentException e) { threw=true; }
        check(threw,"negative resource state rejected");
        System.out.println("Crownfall5eBardFeaturesTest: "+tests+" assertions passed.");
    }
}
