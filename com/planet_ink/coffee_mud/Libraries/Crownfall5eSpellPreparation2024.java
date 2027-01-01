package com.planet_ink.coffee_mud.Libraries;

import java.util.Locale;

/** Base prepared-spell limits for single-class characters using the 2024 class tables. */
final class Crownfall5eSpellPreparation2024
{
    private static final int[] BARD_CLERIC_DRUID =
        {4,5,6,7,9,10,11,12,14,15,16,16,17,17,18,18,19,20,21,22};
    private static final int[] PALADIN_RANGER =
        {2,3,4,5,6,6,7,7,9,9,10,10,11,11,12,12,14,14,15,15};
    private static final int[] SORCERER =
        {2,4,6,7,9,10,11,12,14,15,16,16,17,17,18,18,19,20,21,22};
    private static final int[] WARLOCK =
        {2,3,4,5,6,7,8,9,10,10,11,11,12,12,13,13,14,14,15,15};
    private static final int[] WIZARD =
        {4,5,6,7,9,10,11,12,14,15,16,16,17,18,19,21,22,23,24,25};

    private Crownfall5eSpellPreparation2024() {}

    static boolean canSelectLeveledSpell(final String className, final int level,
                                        final Crownfall5eSpellCatalog.Spell spell)
    {
        if(spell==null || spell.level<1 || !(Crownfall5eThirdCaster.isThirdCaster(className)?Crownfall5eEldritchKnight2024.wizardSpell(spell)
            :Crownfall5eBardFeatures.spellList(className,level,spell))
        || spell.id.equals(Crownfall5eRanger2024.MARK) || spell.id.equals(Crownfall5ePaladin2024.SMITE_SPELL)
        || spell.id.equals(Crownfall5ePaladin2024.STEED_SPELL)) return false;
        if("WARLOCK".equalsIgnoreCase(className))
            return spell.level<=Crownfall5eSpellSlots.warlockPactSlotLevel(level);
        final int[] slots=Crownfall5eSpellSlots.maximumSlots(className,level);
        return spell.level<=slots.length && slots[spell.level-1]>0;
    }

    static int leveledCapacity(final String className, final int level)
    {
        if(className==null || level<1 || level>20) return 0;
        switch(className.toUpperCase(Locale.ROOT))
        {
        case "BARD":
        case "CLERIC":
        case "DRUID":
            return BARD_CLERIC_DRUID[level-1];
        case "PALADIN":
        case "RANGER":
            return PALADIN_RANGER[level-1];
        case "SORCERER":
            return SORCERER[level-1];
        case "WARLOCK":
            return WARLOCK[level-1];
        case "WIZARD":
            return WIZARD[level-1];
        case Crownfall5eArcaneTrickster2024.CLASS:
        case Crownfall5eEldritchKnight2024.CLASS:
            return Crownfall5eEldritchKnight2024.preparationLimit(level);
        default:
            return 0;
        }
    }
}
