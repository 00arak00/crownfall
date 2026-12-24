package com.planet_ink.coffee_mud.Libraries;

/** Regression tests for the player-facing save-plus-Evasion resolution path. */
public class Crownfall5eEvasionResolutionTest
{
    private static int checks=0;
    private static void check(final boolean ok, final String message)
    {
        checks++;
        if(!ok) throw new IllegalStateException("FAILED: "+message);
    }
    public static void main(final String[] args)
    {
        check(Crownfall5eMonkDefense.evasionDamage(31,true,true)==0,
            "Evasion negates damage after a successful Dexterity save");
        check(Crownfall5eMonkDefense.evasionDamage(31,false,true)==15,
            "Evasion halves damage after a failed Dexterity save, rounding down");
        check(Crownfall5eMonkDefense.evasionDamage(31,true,false)==31,
            "ordinary character still takes full damage on success absent Evasion");
        check(Crownfall5eMonkDefense.evasionDamage(31,false,false)==31,
            "ordinary character takes full listed damage on failure absent Evasion");
        check(Crownfall5eMonkDefense.evasionDamage(0,false,true)==0,
            "zero incoming damage remains zero");
        System.out.println("PASS: Evasion save/damage resolution ("+checks+" assertions).");
    }
}
