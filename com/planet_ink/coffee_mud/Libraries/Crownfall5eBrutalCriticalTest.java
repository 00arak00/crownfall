package com.planet_ink.coffee_mud.Libraries;

public class Crownfall5eBrutalCriticalTest
{
    private static int checks=0;
    private static void check(final boolean ok, final String message)
    {
        checks++;
        if(!ok) throw new RuntimeException("FAILED: "+message);
    }
    public static void main(final String[] args)
    {
        check(Crownfall5eBrutalCritical.extraDice(8)==0,"level 8 has no Brutal Critical");
        check(Crownfall5eBrutalCritical.extraDice(9)==1,"level 9 gains one die");
        check(Crownfall5eBrutalCritical.extraDice(12)==1,"levels 9-12 gain one die");
        check(Crownfall5eBrutalCritical.extraDice(13)==2,"level 13 gains two dice");
        check(Crownfall5eBrutalCritical.extraDice(16)==2,"levels 13-16 gain two dice");
        check(Crownfall5eBrutalCritical.extraDice(17)==3,"level 17 gains three dice");
        check(Crownfall5eBrutalCritical.extraDice(20)==3,"level 20 retains three dice");
        check(Crownfall5eBrutalCritical.damageFromRolls(new int[]{4,6,2},8)==12,"valid weapon dice are summed");
        check(Crownfall5eBrutalCritical.damageFromRolls(new int[]{0,9,3},8)==3,"invalid die results are ignored");
        check(Crownfall5eBrutalCritical.damageFromRolls(new int[]{8},1)==0,"invalid die size yields zero");
        check(Crownfall5eBrutalCritical.damageFromRolls(null,8)==0,"null roll list yields zero");
        System.out.println("Crownfall5eBrutalCriticalTest: "+checks+" assertions passed.");
    }
}
