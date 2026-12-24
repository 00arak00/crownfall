package com.planet_ink.coffee_mud.Libraries;

public class Crownfall5eRecklessAttackTest
{
    private static void check(final boolean v, final String s)
    { if(!v) throw new RuntimeException("FAIL: "+s); System.out.println("PASS: "+s); }
    public static void main(final String[] args)
    {
        check(Crownfall5eRecklessAttack.advantage(3,17)==17,"advantage keeps the higher d20");
        check(Crownfall5eRecklessAttack.advantage(19,4)==19,"advantage keeps a high first roll");
        check(Crownfall5eRecklessAttack.advantage(0,22)==20,"d20 values are bounded");
        System.out.println("All Reckless Attack tests passed.");
    }
}
