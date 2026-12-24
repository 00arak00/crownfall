package com.planet_ink.coffee_mud.Libraries;

import java.util.List;

/** Coverage gate for the twelve core 2014 classes at every level 1-20. */
public class Crownfall5eAllClassesTest
{
    public static void main(final String[] args)
    {
        final String[] classes={"BARBARIAN","BARD","CLERIC","DRUID","FIGHTER","MONK","PALADIN","RANGER","ROGUE","SORCERER","WARLOCK","WIZARD"};
        for(final String c:classes)
        {
            int previous=0;
            for(int level=1;level<=20;level++)
            {
                final List<Crownfall5eFeatures.Feature> features=Crownfall5eFeatures.features(c,level);
                check(!features.isEmpty(),c+" has features at level "+level);
                check(features.size()>=previous,c+" feature list is monotonic at level "+level);
                previous=features.size();
            }
            check(Crownfall5eSubclasses.options(c).size()>0,c+" has subclass catalog");
        }
        check(Crownfall5eFeatures.rageUses(20)==6,"Barbarian resource scaling");
        check(Crownfall5eFeatures.bardicDie(20).equals("1d12"),"Bard inspiration scaling");
        check(Crownfall5eFeatures.martialArtsDie(20).equals("1d10"),"Monk martial arts scaling");
        check(Crownfall5eFeatures.sneakAttackDice(20)==10,"Rogue sneak attack scaling");
        check(Crownfall5eFeatures.resources("WARLOCK",20,10).get(0).maximum==3,"Warlock pact slots");
        System.out.println("PASS: all twelve core classes expose level 1-20 feature progression and subclass catalogs.");
    }
    private static void check(final boolean ok,final String label){if(!ok)throw new RuntimeException("FAIL: "+label);}
}
