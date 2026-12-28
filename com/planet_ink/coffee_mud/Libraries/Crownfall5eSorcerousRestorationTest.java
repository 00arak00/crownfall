package com.planet_ink.coffee_mud.Libraries;

/** Engine-neutral tests for the Sorcerer 2024 Sorcerous Restoration and Font of Magic. */
public class Crownfall5eSorcerousRestorationTest
{
    private static void check(final boolean value, final String message)
    {
        if(!value) throw new RuntimeException("FAIL: "+message);
    }

    private static void invalid(final int current, final int maximum)
    {
        try { Crownfall5eSorcerousRestoration.recoveryAmount(current,maximum); }
        catch(final IllegalArgumentException e) { return; }
        throw new RuntimeException("FAIL: invalid resource values rejected");
    }

    public static void main(final String[] args)
    {
        check(Crownfall5eSorcerousRestoration.eligible("SORCERER",5),"Sorcerer level 5 eligible");
        check(Crownfall5eSorcerousRestoration.eligible("sorcerer",20),"class check case-insensitive");
        check(!Crownfall5eSorcerousRestoration.eligible("SORCERER",4),"level 4 not eligible");
        check(!Crownfall5eSorcerousRestoration.eligible("WIZARD",20),"Wizard not eligible");
        check(!Crownfall5eSorcerousRestoration.eligible(null,20),"null class not eligible");
        check(Crownfall5eSorcerousRestoration.recoveryAmount(0,20)==10,"restore half the maximum from empty pool");
        check(Crownfall5eSorcerousRestoration.recoveryAmount(17,20)==3,"restore only missing amount");
        check(Crownfall5eSorcerousRestoration.recoveryAmount(20,20)==0,"full pool restores nothing");
        check(Crownfall5eSorcerousRestoration.recoveryAmount(0,5)==2,"level five rounds down");
        check(Crownfall5eSorcerousRestoration.recoveryAmount(19,20)==1,"one missing point restored");
        invalid(-1,20);
        invalid(0,-1);
        invalid(21,20);
        check(Crownfall5eSorcerer2024.slotCost(2,1)==2 && Crownfall5eSorcerer2024.slotCost(2,2)==0,"level 2 Font limits");
        check(Crownfall5eSorcerer2024.slotCost(9,5)==7 && Crownfall5eSorcerer2024.slotCost(20,6)==0,"Font upper limit");
        check(Crownfall5eMetamagic.capacity(2)==2 && Crownfall5eMetamagic.capacity(10)==4 &&
            Crownfall5eMetamagic.capacity(17)==6,"Metamagic choice progression");
        System.out.println("PASS: Sorcerous Restoration eligibility and recovery and Font.");
    }
}
