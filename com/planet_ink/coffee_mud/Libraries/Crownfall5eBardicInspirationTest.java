package com.planet_ink.coffee_mud.Libraries;

/** Rule tests for Bardic Inspiration attack-roll integration. */
public class Crownfall5eBardicInspirationTest
{
    private static void check(final boolean value, final String label)
    {
        if(!value) throw new RuntimeException("FAIL: "+label);
        System.out.println("PASS: "+label);
    }
    public static void main(final String[] args)
    {
        check(Crownfall5eFeatures.bardicDie(1).equals("1d6"),"Bard starts with d6 Inspiration");
        check(Crownfall5eFeatures.bardicDie(5).equals("1d8"),"Bard Inspiration becomes d8 at level 5");
        check(Crownfall5eFeatures.bardicDie(10).equals("1d10"),"Bard Inspiration becomes d10 at level 10");
        check(Crownfall5eFeatures.bardicDie(15).equals("1d12"),"Bard Inspiration becomes d12 at level 15");
        check(Crownfall5eFeatures.bardicUses(8)==1,"minimum one use at low Charisma");
        check(Crownfall5eFeatures.bardicUses(18)==4,"uses equal Charisma modifier");
        check(Crownfall5eActiveFeatures.bardicInspirationBonus(12,4)==4,"inspiration adds its die to a normal attack roll");
        check(Crownfall5eActiveFeatures.bardicInspirationBonus(1,6)==0,"natural 1 remains an automatic miss");
        check(Crownfall5eActiveFeatures.bardicInspirationBonus(20,6)==0,"natural 20 remains a critical without consuming inspiration");
        check(Crownfall5eActiveFeatures.shouldSpendBardicInspiration(12,16),"inspiration is spent when the unmodified attack misses");
        check(!Crownfall5eActiveFeatures.shouldSpendBardicInspiration(17,16),"inspiration is preserved when the unmodified attack already hits");
        check(Crownfall5eActiveFeatures.validBardicInspirationTarget(true,false,true,false),"valid ally can receive inspiration");
        check(!Crownfall5eActiveFeatures.validBardicInspirationTarget(false,false,true,false),"out-of-room target rejected");
        check(!Crownfall5eActiveFeatures.validBardicInspirationTarget(true,true,true,false),"self-target rejected");
        check(!Crownfall5eActiveFeatures.validBardicInspirationTarget(true,false,false,false),"defeated target rejected");
        check(!Crownfall5eActiveFeatures.validBardicInspirationTarget(true,false,true,true),"existing inspiration cannot be stacked");
        System.out.println("All Bardic Inspiration tests passed.");
    }
}
