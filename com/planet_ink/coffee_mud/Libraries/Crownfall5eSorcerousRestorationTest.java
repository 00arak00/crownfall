package com.planet_ink.coffee_mud.Libraries;

/** Engine-neutral tests for the Sorcerer level-20 capstone. */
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
        check(Crownfall5eSorcerousRestoration.eligible("SORCERER",20),"Sorcerer level 20 eligible");
        check(Crownfall5eSorcerousRestoration.eligible("sorcerer",20),"class check case-insensitive");
        check(!Crownfall5eSorcerousRestoration.eligible("SORCERER",19),"level 19 not eligible");
        check(!Crownfall5eSorcerousRestoration.eligible("WIZARD",20),"Wizard not eligible");
        check(!Crownfall5eSorcerousRestoration.eligible(null,20),"null class not eligible");
        check(Crownfall5eSorcerousRestoration.recoveryAmount(0,20)==4,"restore four from empty pool");
        check(Crownfall5eSorcerousRestoration.recoveryAmount(17,20)==3,"restore only missing amount");
        check(Crownfall5eSorcerousRestoration.recoveryAmount(20,20)==0,"full pool restores nothing");
        check(Crownfall5eSorcerousRestoration.recoveryAmount(0,2)==2,"low maximum caps recovery");
        check(Crownfall5eSorcerousRestoration.recoveryAmount(19,20)==1,"one missing point restored");
        invalid(-1,20);
        invalid(0,-1);
        invalid(21,20);
        System.out.println("PASS: Sorcerous Restoration eligibility and recovery (13 assertions).");
    }
}
