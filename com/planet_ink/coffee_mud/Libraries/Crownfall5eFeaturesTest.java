package com.planet_ink.coffee_mud.Libraries;

import java.util.List;

public class Crownfall5eFeaturesTest
{
    private static void check(final boolean ok, final String message)
    { if(!ok) throw new RuntimeException("FAIL: "+message); }
    public static void main(final String[] args)
    {
        check(Crownfall5eFeatures.features("rogue",1).size()==3,"Rogue level 1 features");
        check(Crownfall5eFeatures.sneakAttackDice(1)==1,"Rogue level 1 sneak attack 1d6");
        check(Crownfall5eFeatures.sneakAttackDice(20)==10,"Rogue level 20 sneak attack 10d6");
        check(Crownfall5eFeatures.rageUses(1)==2,"Barbarian rage uses level 1");
        check(Crownfall5eFeatures.rageUses(17)==6,"Barbarian rage uses level 17");
        check(Crownfall5eFeatures.rageDamage(16)==4,"Barbarian rage damage level 16");
        check("1d12".equals(Crownfall5eFeatures.martialArtsDie(17)),"Monk martial arts die level 17");
        check("1d12".equals(Crownfall5eFeatures.bardicDie(15)),"Bard inspiration die level 15");
        check(Crownfall5eFeatures.bardicUses(16)==3,"Bardic Inspiration uses equal Charisma modifier");
        final List<Crownfall5eFeatures.ResourceProfile> p=Crownfall5eFeatures.resources("MONK",5,10);
        final Crownfall5eFeatures.ResourceLedger ledger=new Crownfall5eFeatures.ResourceLedger(p);
        check(ledger.spend("Focus Points",3)==3 && ledger.remaining(0)==2,"Focus Points spending");
        ledger.rest(Crownfall5eFeatures.RestType.SHORT);
        check(ledger.remaining(0)==5,"Focus Points restores on short rest");
        final List<Crownfall5eFeatures.ResourceProfile> b=Crownfall5eFeatures.resources("BARBARIAN",3,10);
        final Crownfall5eFeatures.ResourceLedger rage=new Crownfall5eFeatures.ResourceLedger(b);
        rage.spend("Rage",1); rage.rest(Crownfall5eFeatures.RestType.SHORT);
        check(rage.remaining(0)==2,"Rage does not restore on short rest");
        rage.rest(Crownfall5eFeatures.RestType.LONG);
        check(rage.remaining(0)==3,"Rage restores on long rest");
        check(Crownfall5eFeatures.features("WIZARD",20).size()>=4,"Wizard capstone progression");
        check(Crownfall5eFeatures.resources("FIGHTER",17,10).size()==3,"Fighter resources include Second Wind, Action Surge, Indomitable");
        System.out.println("PASS: class feature unlocks, scaling, and rest-based resource ledger.");
    }
}
