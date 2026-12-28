package com.planet_ink.coffee_mud.Libraries;

public class Crownfall5eSpellCatalogTest
{
    public static void main(final String[] args)
    {
        check(Crownfall5eSpellCatalog.canCast("Spell_Light","WIZARD",0),"Light cantrip is at will");
        check(Crownfall5eSpellCatalog.canCast("Spell_Prestidigitation","BARD",0),"Prestidigitation Bard cantrip");
        check(Crownfall5eSpellCatalog.canCast("Spell_Prestidigitation","WARLOCK",0),"Prestidigitation Warlock cantrip");
        check(!Crownfall5eSpellCatalog.canCast("Spell_Prestidigitation","CLERIC",0),"Prestidigitation excludes Cleric");
        check(Crownfall5eSpellCatalog.canCast("Spell_ShockingGrasp","SORCERER",0),"Shocking Grasp Sorcerer cantrip");
        check(!Crownfall5eSpellCatalog.canCast("Spell_ShockingGrasp","DRUID",0),"Shocking Grasp excludes Druid");
        check(Crownfall5eSpellCatalog.canCast("Spell_ProduceFlame","DRUID",0),"Produce Flame Druid cantrip");
        check(!Crownfall5eSpellCatalog.canCast("Spell_ProduceFlame","RANGER",0),"Produce Flame excludes Ranger in current mapping");
        check(!Crownfall5eSpellCatalog.canCast("Spell_Light","WIZARD",1),"cantrip does not require a slot");
        check(Crownfall5eSpellCatalog.canCast("Spell_MagicMissile","WIZARD",1),"Wizard can cast Magic Missile");
        check(Crownfall5eSpellCatalog.canCast("Spell_MagicMissile","WIZARD",3),"higher slot upcasts first-level spell");
        check(!Crownfall5eSpellCatalog.canCast("Spell_MagicMissile","CLERIC",1),"class list enforced");
        check(!Crownfall5eSpellCatalog.canCast("Spell_Shield","BARD",1),"Shield class restriction");
        check(!Crownfall5eSpellCatalog.canCast("Spell_DetectMagic","DRUID",0),"leveled spell cannot use cantrip cast");
        check(!Crownfall5eSpellCatalog.canCast("Spell_NotMapped","WIZARD",1),"unknown ability rejected");
        check(Crownfall5eSpellCatalog.canCast("Spell_BurningHands","SORCERER",1),"Burning Hands Sorcerer list");
        check(Crownfall5eSpellCatalog.canCast("Spell_FeatherFall","BARD",1),"Feather Fall Bard list");
        check(!Crownfall5eSpellCatalog.canCast("Spell_FeatherFall","CLERIC",1),"Feather Fall excludes Cleric");
        check(Crownfall5eSpellCatalog.canCast("Spell_MageArmor","WIZARD",1),"Mage Armor Wizard list");
        check(Crownfall5eSpellCatalog.canCast("Spell_Sleep","BARD",1),"Sleep Bard list");
        check(Crownfall5eSpellCatalog.canCast("Spell_Invisibility","BARD",2),"Invisibility Bard list");
        check(!Crownfall5eSpellCatalog.canCast("Spell_Invisibility","DRUID",2),"Invisibility excludes Druid");
        check(!Crownfall5eSpellCatalog.canCast("Spell_MirrorImage","WIZARD",1),"Mirror Image requires second-level slot");
        check(Crownfall5eSpellCatalog.canCast("Spell_MirrorImage","WIZARD",2),"Mirror Image second-level slot");
        check(Crownfall5eSpellCatalog.canCast("Spell_Fireball","SORCERER",3),"Fireball Sorcerer list");
        check(Crownfall5eSpellCatalog.canCast("Spell_Fly","WIZARD",3),"Fly Wizard list");
        check(Crownfall5eSpellCatalog.canCast("Spell_Haste","SORCERER",3),"Haste Sorcerer list");
        check(Crownfall5eSpellCatalog.canCast("Prayer_CureLight","CLERIC",1),"Cure Wounds Cleric mapping");
        check(Crownfall5eSpellCatalog.canCast("Prayer_CureLight","PALADIN",1),"Cure Wounds Paladin mapping");
        check(Crownfall5eSpellCatalog.canCast("Prayer_CureLight","RANGER",1),"Cure Wounds Ranger mapping");
        check(Crownfall5eSpellCatalog.canCast("Prayer_Bless","PALADIN",1),"Bless Paladin mapping");
        check(!Crownfall5eSpellCatalog.canCast("Prayer_Bless","DRUID",1),"Bless excludes Druid in this mapping");
        check(Crownfall5eSpellCatalog.canCast("Chant_Goodberry","RANGER",1),"Goodberry Ranger mapping");
        check(Crownfall5eSpellCatalog.canCast("Chant_Barkskin","DRUID",2),"Barkskin Druid mapping");
        check(!Crownfall5eSpellCatalog.canCast("Chant_Barkskin","DRUID",1),"Barkskin requires second-level slot");
        check(Crownfall5eSpellCatalog.canCast("Spell_DispelMagic","WARLOCK",3),"Dispel Magic Warlock mapping");
        check(Crownfall5eSpellCatalog.canCast("Spell_DetectMagic","WARLOCK",1),"Detect Magic Warlock mapping");
        check(!Crownfall5eSpellCatalog.canCast("Spell_Light","DRUID",0),"Light is outside the Druid base list");
        check(!Crownfall5eSpellCatalog.canCast("Spell_MageArmor","WARLOCK",1),"Mage Armor is outside the Warlock base list");
        check(!Crownfall5eSpellCatalog.canCast("Spell_Sleep","WARLOCK",1),"Sleep is outside the Warlock base list");
        check(Crownfall5eSpellCatalog.canCast("Spell_MirrorImage","BARD",2),"Bard Mirror Image access");
        check(Crownfall5eSpellCatalog.canCast("Spell_Fly","WARLOCK",3),"Warlock Fly access");
        check(Crownfall5eSpellCatalog.canCast("Spell_DispelMagic","RANGER",3),"Ranger Dispel Magic access");
        check(Crownfall5eSpellCatalog.canCast("Spell_Invisibility","WARLOCK",2),"Invisibility Warlock mapping");
        check(Crownfall5eSpellCatalog.canCast("Spell_MirrorImage","WARLOCK",2),"Mirror Image Warlock mapping");
        check(Crownfall5eSpellCatalog.canCast(Crownfall5eRanger2024.MARK,"RANGER",1),"Hunter's Mark is mapped for Ranger");
        check(Crownfall5eSpellCatalog.canCast(Crownfall5ePaladin2024.STEED_SPELL,"PALADIN",2),"Find Steed is mapped for Paladin");
        check(Crownfall5eSpellCatalog.canCast(Crownfall5eInvocations.BLAST,"WARLOCK",0),"Eldritch Blast is a Warlock cantrip");
        check(Crownfall5eSpellCatalog.canCast(Crownfall5eWarlockSpells.HEX,"WARLOCK",5),"Hex accepts an upcast Pact Magic slot");
        check(Crownfall5eSpellCatalog.canCast(Crownfall5eWarlockSpells.AGATHYS,"WARLOCK",1),"Armor of Agathys is a Warlock spell");
        check(Crownfall5eSpellCatalog.find("Spell_ComprehendLangs").ritual,"Comprehend Languages can be ritual cast");
        check(Crownfall5eSpellCatalog.find("Spell_BurningHands").evocation
            && Crownfall5eSpellCatalog.find("Spell_MagicMissile").evocation,"Crownfall 2024 school is independent of the native classification");
        check(Crownfall5eSpellCatalog.find("Spell_CrownfallAcidSplash").sculptable
            && !Crownfall5eSpellCatalog.find("Spell_CrownfallScorchingRay").sculptable,"Sculpt Spells is for mapped save-based damage");
        check(!Crownfall5eSpellCatalog.find("Spell_Light").resolvedDamage,"utility Evocations cannot be overchanneled");
        for(final Crownfall5eSpellCatalog.Spell spell:Crownfall5eSpellCatalog.all())
            check(!spell.castingTime.isEmpty() && !spell.range.isEmpty() && !spell.duration.isEmpty()
                && !spell.implementation.isEmpty(),"reference and runtime details exist for "+spell.id);
        final String detect=Crownfall5eSpellCatalog.info(Crownfall5eSpellCatalog.find("Spell_DetectMagic"));
        check(detect.contains("Up to 10 minutes (concentration)") && detect.contains("60 real-time seconds"),
            "Detect Magic shows its spell duration and Crownfall's ritual duration separately");
        final String shield=Crownfall5eSpellCatalog.info(Crownfall5eSpellCatalog.find("Spell_Shield"));
        check(shield.contains("Reaction") && shield.contains("Manually cast native shield"),"Shield separates reference and runtime");
        final Crownfall5eSpellCatalog.Spell barkskin=Crownfall5eSpellCatalog.find("Chant_Barkskin");
        check(barkskin.concentrationSeconds==0 && barkskin.castingTime.equals("Bonus action"),"2024 Barkskin reference");
        check(Crownfall5eSpellCatalog.listFor("CLERIC").contains("Spell_DetectMagic [Ritual] [Concentration]"),"spell list shows both tags");
        System.out.println("PASS: mapped spell rules, 2024 base-class access, and reference display.");
    }
    private static void check(final boolean ok, final String label)
    { if(!ok) throw new RuntimeException("FAIL: "+label); }
}
