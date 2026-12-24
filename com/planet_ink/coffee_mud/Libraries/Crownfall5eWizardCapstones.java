package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** 2014 Wizard level-18 Spell Mastery and level-20 Signature Spells. */
public final class Crownfall5eWizardCapstones
{
    private static final String MASTERY_PREFIX="CROWNfall5E_MASTERY:";
    private static final String SIGNATURE_PREFIX="CROWNfall5E_SIGNATURE:";
    private static final String SPENT_PREFIX="CROWNfall5E_SIGNATURE_SPENT:";
    private Crownfall5eWizardCapstones() {}

    public static boolean eligible(final String className, final int level, final int featureLevel)
    { return className!=null && className.equalsIgnoreCase("WIZARD") && level>=featureLevel; }

    public static boolean validMasteryPair(final Crownfall5eSpellCatalog.Spell first,
                                           final Crownfall5eSpellCatalog.Spell second)
    {
        return first!=null && second!=null && first.level==1 && second.level==2
            && first.availableTo("WIZARD") && second.availableTo("WIZARD")
            && !first.id.equalsIgnoreCase(second.id);
    }

    public static boolean validSignaturePair(final Crownfall5eSpellCatalog.Spell first,
                                             final Crownfall5eSpellCatalog.Spell second)
    {
        return first!=null && second!=null && first.level==3 && second.level==3
            && first.availableTo("WIZARD") && second.availableTo("WIZARD")
            && !first.id.equalsIgnoreCase(second.id);
    }

    public static boolean isMasterySpell(final MOB mob, final String abilityID)
    { return hasSelection(mob,MASTERY_PREFIX,abilityID); }

    public static boolean isSignatureSpell(final MOB mob, final String abilityID)
    { return hasSelection(mob,SIGNATURE_PREFIX,abilityID); }

    public static boolean isFreeCast(final MOB mob, final String abilityID, final int spellLevel,
                                     final String className, final int characterLevel)
    {
        if(!eligible(className,characterLevel,18) || spellLevel<1) return false;
        if(spellLevel<=2 && isMasterySpell(mob,abilityID)) return true;
        return spellLevel==3 && eligible(className,characterLevel,20)
            && isSignatureSpell(mob,abilityID) && !isSignatureSpent(mob,abilityID);
    }

    public static boolean setMastery(final MOB mob, final int level, final String firstID, final String secondID)
    {
        if(mob==null || level<18) return false;
        final Crownfall5eSpellCatalog.Spell first=Crownfall5eSpellCatalog.find(firstID);
        final Crownfall5eSpellCatalog.Spell second=Crownfall5eSpellCatalog.find(secondID);
        if(!validMasteryPair(first,second) || !Crownfall5eWizardSpellbook.knows(mob,firstID)
            || !Crownfall5eWizardSpellbook.knows(mob,secondID)) return false;
        replace(mob,MASTERY_PREFIX,MASTERY_PREFIX+first.id);
        mob.addTattoo(MASTERY_PREFIX+second.id);
        return true;
    }

    public static boolean setSignatures(final MOB mob, final int level, final String firstID, final String secondID)
    {
        if(mob==null || level<20) return false;
        final Crownfall5eSpellCatalog.Spell first=Crownfall5eSpellCatalog.find(firstID);
        final Crownfall5eSpellCatalog.Spell second=Crownfall5eSpellCatalog.find(secondID);
        if(!validSignaturePair(first,second) || !Crownfall5eWizardSpellbook.knows(mob,firstID)
            || !Crownfall5eWizardSpellbook.knows(mob,secondID)) return false;
        replace(mob,SIGNATURE_PREFIX,SIGNATURE_PREFIX+first.id);
        mob.addTattoo(SIGNATURE_PREFIX+second.id);
        clearSignatureUses(mob);
        return true;
    }

    /** Mark a free Signature Spell cast only after native invocation succeeds. */
    public static boolean consumeSignature(final MOB mob, final String abilityID)
    {
        if(mob==null || !isSignatureSpell(mob,abilityID) || isSignatureSpent(mob,abilityID)) return false;
        mob.addTattoo(SPENT_PREFIX+abilityID.toUpperCase());
        return true;
    }

    /** Signature Spells recover on either a short or long rest. */
    public static void restoreOnRest(final MOB mob)
    { if(mob!=null) clearSignatureUses(mob); }

    public static String status(final MOB mob, final int level)
    {
        if(mob==null || level<18) return "Wizard Spell Mastery unlocks at Wizard level 18.";
        final StringBuilder b=new StringBuilder("Spell Mastery (level 18): ");
        appendSelections(b,mob,MASTERY_PREFIX);
        b.append(". These two book spells are always prepared and cast at their lowest level without spell slots.");
        if(level>=20)
        {
            b.append("\nSignature Spells (level 20): "); appendSelections(b,mob,SIGNATURE_PREFIX);
            b.append(". Each selected spell is always prepared and can be cast once without a slot between rests.");
        }
        return b.toString();
    }

    private static boolean hasSelection(final MOB mob, final String prefix, final String id)
    {
        if(mob==null || id==null) return false;
        for(com.planet_ink.coffee_mud.Common.interfaces.Tattoo t=mob.findTattooStartsWith(prefix);t!=null;)
        {
            final String value=t.getTattooName();
            if(value!=null && value.substring(prefix.length()).equalsIgnoreCase(id)) return true;
            // CoffeeMud exposes only the first prefix match; iterate the finite spell catalog instead.
            break;
        }
        final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(id);
        return spell!=null && mob.findTattoo(prefix+spell.id)!=null;
    }

    private static boolean isSignatureSpent(final MOB mob, final String id)
    { return mob!=null && id!=null && mob.findTattoo(SPENT_PREFIX+id.toUpperCase())!=null; }

    private static void clearSignatureUses(final MOB mob)
    {
        for(final Crownfall5eSpellCatalog.Spell spell:Crownfall5eSpellCatalog.all())
            mob.delTattoo(SPENT_PREFIX+spell.id.toUpperCase());
    }

    private static void replace(final MOB mob, final String prefix, final String value)
    {
        for(final Crownfall5eSpellCatalog.Spell spell:Crownfall5eSpellCatalog.all())
            mob.delTattoo(prefix+spell.id);
        mob.addTattoo(value);
    }

    private static void appendSelections(final StringBuilder b, final MOB mob, final String prefix)
    {
        boolean found=false;
        for(final Crownfall5eSpellCatalog.Spell spell:Crownfall5eSpellCatalog.all())
            if(mob.findTattoo(prefix+spell.id)!=null)
            { if(found) b.append(" and "); b.append(spell.name); found=true; }
        if(!found) b.append("not selected (DM must record two awarded spellbook choices)");
    }
}
