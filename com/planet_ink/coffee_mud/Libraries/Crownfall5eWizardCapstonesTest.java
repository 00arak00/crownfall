package com.planet_ink.coffee_mud.Libraries;

/** Engine-neutral validation tests for Wizard capstone selection rules. */
public class Crownfall5eWizardCapstonesTest
{
    private static void check(final boolean value, final String message)
    { if(!value) throw new RuntimeException("FAIL: "+message); }
    public static void main(final String[] args)
    {
        final Crownfall5eSpellCatalog.Spell shield=Crownfall5eSpellCatalog.find("Spell_Shield");
        final Crownfall5eSpellCatalog.Spell feather=Crownfall5eSpellCatalog.find("Spell_FeatherFall");
        final Crownfall5eSpellCatalog.Spell missile=Crownfall5eSpellCatalog.find("Spell_MagicMissile");
        final Crownfall5eSpellCatalog.Spell detect=Crownfall5eSpellCatalog.find("Spell_DetectMagic");
        final Crownfall5eSpellCatalog.Spell invis=Crownfall5eSpellCatalog.find("Spell_Invisibility");
        final Crownfall5eSpellCatalog.Spell mirror=Crownfall5eSpellCatalog.find("Spell_MirrorImage");
        final Crownfall5eSpellCatalog.Spell fire=Crownfall5eSpellCatalog.find("Spell_Fireball");
        final Crownfall5eSpellCatalog.Spell fly=Crownfall5eSpellCatalog.find("Spell_Fly");
        check(Crownfall5eWizardCapstones.eligible("WIZARD",18,18),"Spell Mastery unlocks at 18");
        check(!Crownfall5eWizardCapstones.eligible("WIZARD",17,18),"Spell Mastery locked at 17");
        check(Crownfall5eWizardCapstones.eligible("WIZARD",20,20),"Signature Spells unlocks at 20");
        check(!Crownfall5eWizardCapstones.eligible("SORCERER",20,18),"other classes cannot unlock Wizard capstones");
        check(Crownfall5eWizardCapstones.validMasteryPair(missile,invis),"one level-1 and one level-2 action spell accepted");
        check(!Crownfall5eWizardCapstones.validMasteryPair(shield,invis),"reaction spells cannot be mastered");
        check(!Crownfall5eWizardCapstones.validMasteryPair(shield,feather),"two 1st-level mastery spells rejected");
        check(!Crownfall5eWizardCapstones.validMasteryPair(fire,invis),"wrong mastery spell levels rejected");
        check(!Crownfall5eWizardCapstones.validMasteryPair(shield,shield),"duplicate mastery choice rejected");
        check(Crownfall5eWizardCapstones.validSignaturePair(fire,fly),"two 3rd-level signature spells accepted");
        check(!Crownfall5eWizardCapstones.validSignaturePair(fire,shield),"non-3rd-level signature spell rejected");
        check(!Crownfall5eWizardCapstones.validSignaturePair(fire,fire),"duplicate signature choice rejected");
        check(Crownfall5eWizardCapstones.validMasteryPair(detect,mirror),"an action spell that is also a ritual qualifies");
        System.out.println("PASS: 2024 Wizard capstone levels, spell levels, and casting times.");
    }
}
