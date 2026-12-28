package com.planet_ink.coffee_mud.Libraries;

public final class Crownfall5eDivineInterventionTest
{
    private static void check(final boolean ok, final String label)
    {
        if(!ok) throw new AssertionError(label);
    }

    public static void main(final String[] args)
    {
        final Crownfall5eSpellCatalog.Spell cure=Crownfall5eSpellCatalog.find("Prayer_CureLight");
        final Crownfall5eSpellCatalog.Spell hands=Crownfall5eSpellCatalog.find("Spell_BurningHands");
        final Crownfall5eSpellCatalog.Spell shield=Crownfall5eSpellCatalog.find("Spell_Shield");
        check(!Crownfall5eDivineIntervention.eligible(9,cure,false),"Cleric 10 threshold");
        check(Crownfall5eDivineIntervention.eligible(10,cure,false),"Eligible mapped Cleric spell");
        check(!Crownfall5eDivineIntervention.eligible(20,hands,false),"Normal intervention requires Cleric spell");
        check(!Crownfall5eDivineIntervention.eligible(19,hands,true),"Wish requires level 20");
        check(Crownfall5eDivineIntervention.eligible(20,hands,true),"Wish can duplicate mapped non-Cleric spell");
        check(!Crownfall5eDivineIntervention.eligible(20,shield,true),"Unmapped reaction trigger is unavailable");
        check(Crownfall5eCleric2024.sparkDice(6)==1 && Crownfall5eCleric2024.sparkDice(7)==2
            && Crownfall5eCleric2024.sparkDice(13)==3 && Crownfall5eCleric2024.sparkDice(18)==4,"Divine Spark scaling");
        check(!Crownfall5eBardFeatures.spellList("BARD",9,hands) && Crownfall5eBardFeatures.spellList("BARD",10,hands),
            "Magical Secrets begins at Bard level 10");
        check(!Crownfall5eBardFeatures.spellList("BARD",10,Crownfall5eSpellCatalog.find(Crownfall5eCleric2024.FLAME)),
            "Magical Secrets does not add cantrips");
    }
}
