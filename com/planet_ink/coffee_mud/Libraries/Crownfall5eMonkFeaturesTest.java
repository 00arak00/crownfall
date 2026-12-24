package com.planet_ink.coffee_mud.Libraries;

public class Crownfall5eMonkFeaturesTest
{
    private static void check(final boolean ok, final String message)
    { if(!ok) throw new RuntimeException("FAIL: "+message); }

    public static void main(final String[] args)
    {
        check(Crownfall5eMonkFeatures.martialArtsDieSize(1)==6,"Monk levels 1-4 use d6");
        check(Crownfall5eMonkFeatures.martialArtsDieSize(5)==8,"Monk levels 5-10 use d8");
        check(Crownfall5eMonkFeatures.martialArtsDieSize(11)==10,"Monk levels 11-16 use d10");
        check(Crownfall5eMonkFeatures.martialArtsDieSize(17)==12,"Monk levels 17-20 use d12");
        check(Crownfall5eMonkFeatures.martialArtsDie(4).equals("1d6"),"displayed Martial Arts die at level 4");
        check(Crownfall5eMonkFeatures.martialArtsDie(20).equals("1d12"),"displayed Martial Arts die at level 20");
        check(Crownfall5eFeatures.resources("Monk",2,10).get(0).maximum==2,"level 2 Monk has 2 Focus Points");
        check(Crownfall5eFeatures.resources("Monk",20,10).get(0).maximum==20,"level 20 Monk has 20 Focus Points");
        check(Crownfall5eMonkFeatures.isStepOfWindEligible(true,2),"Step of the Wind unlocks at Monk 2");
        check(!Crownfall5eMonkFeatures.isStepOfWindEligible(true,1),"Step of the Wind is unavailable at Monk 1");
        check(!Crownfall5eMonkFeatures.isStepOfWindEligible(false,10),"non-Monks cannot use Step of the Wind");
        System.out.println("PASS: Monk Martial Arts die progression and Focus Points pool progression.");
    }
}
