package com.planet_ink.coffee_mud.Libraries;

/** Deterministic rules tests for Paladin Cleansing Touch. */
public final class Crownfall5eCleansingTouchTest
{
    private static int checks=0;
    private static void eq(final int expected, final int actual, final String label)
    { checks++; if(expected!=actual) throw new RuntimeException(label+": expected "+expected+", got "+actual); }
    private static void yes(final boolean value, final String label)
    { checks++; if(!value) throw new RuntimeException(label+": expected true"); }
    private static void no(final boolean value, final String label)
    { checks++; if(value) throw new RuntimeException(label+": expected false"); }
    public static void main(final String[] args)
    {
        eq(1,Crownfall5eCleansingTouch.usesForCharisma(8),"negative CHA still minimum one");
        eq(1,Crownfall5eCleansingTouch.usesForCharisma(12),"CHA 12");
        eq(2,Crownfall5eCleansingTouch.usesForCharisma(14),"CHA 14");
        eq(3,Crownfall5eCleansingTouch.usesForCharisma(16),"CHA 16");
        eq(5,Crownfall5eCleansingTouch.usesForCharisma(20),"CHA 20");
        yes(Crownfall5eCleansingTouch.eligible("PALADIN",14),"Paladin 14 eligible");
        yes(Crownfall5eCleansingTouch.eligible("paladin",20),"class matching case insensitive");
        no(Crownfall5eCleansingTouch.eligible("PALADIN",13),"Paladin 13 ineligible");
        no(Crownfall5eCleansingTouch.eligible("CLERIC",20),"Cleric ineligible");
        yes(Crownfall5eCleansingTouch.isSpellLike(com.planet_ink.coffee_mud.Abilities.interfaces.Ability.ACODE_SPELL),"spell removable");
        yes(Crownfall5eCleansingTouch.isSpellLike(com.planet_ink.coffee_mud.Abilities.interfaces.Ability.ACODE_PRAYER),"prayer adapter removable");
        yes(Crownfall5eCleansingTouch.isSpellLike(com.planet_ink.coffee_mud.Abilities.interfaces.Ability.ACODE_CHANT),"chant adapter removable");
        no(Crownfall5eCleansingTouch.isSpellLike(com.planet_ink.coffee_mud.Abilities.interfaces.Ability.ACODE_PROPERTY),"property is not a spell");
        no(Crownfall5eCleansingTouch.isSpellLike(com.planet_ink.coffee_mud.Abilities.interfaces.Ability.ACODE_SKILL),"skill is not a spell");
        java.util.List<Crownfall5eFeatures.ResourceProfile> pools=Crownfall5eFeatures.resources("PALADIN",13,16);
        boolean found=false;
        for(Crownfall5eFeatures.ResourceProfile p:pools) if(p.name.equals("Cleansing Touch")) found=true;
        no(found,"Cleansing Touch resource locked before level 14");
        pools=Crownfall5eFeatures.resources("PALADIN",14,16);
        found=false;
        for(Crownfall5eFeatures.ResourceProfile p:pools)
            if(p.name.equals("Cleansing Touch"))
            { found=true; eq(3,p.maximum,"resource uses equal CHA modifier"); yes(p.refresh==Crownfall5eFeatures.RestType.LONG,"long rest recovery"); }
        yes(found,"Cleansing Touch resource unlocks at level 14");
        System.out.println("Crownfall5eCleansingTouchTest: "+checks+" assertions passed.");
    }
}
