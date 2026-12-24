package com.planet_ink.coffee_mud.Libraries;

import java.util.Locale;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;

/**
 * Persistent per-player 5e identity and XP record for CoffeeMud 5.11.0.1.
 *
 * This deliberately uses CoffeeMud's existing MOB tattoo persistence rather
 * than adding columns to the player database. The two namespaced tattoos are
 * serialized by CoffeeMaker and restored with the MOB. It does not alter
 * CoffeeMud's native level or XP fields; bridging those safely is a later step.
 */
public final class Crownfall5eCharacterData
{
    private static final String CLASS_PREFIX = "CROWNFALL5E_CLASS:";
    private static final String XP_PREFIX = "CROWNFALL5E_XP:";
    private static final String HP_LEVEL_PREFIX = "CROWNFALL5E_HP_LEVEL:";
    private static final String PENDING_ASI_PREFIX = "CROWNFALL5E_PENDING_ASI:";

    public static final class Record
    {
        public final Crownfall5eCombat.CoreClass characterClass;
        public final long experience;
        public final int level;
        public final int hitPointLevelApplied;
        public final int pendingAbilityImprovements;

        private Record(final Crownfall5eCombat.CoreClass c, final long xp,
                       final int hpLevel, final int pendingASI)
        {
            characterClass = c;
            experience = Math.max(0L, xp);
            level = Crownfall5eCombat.levelForXP(experience);
            hitPointLevelApplied = Math.max(1, Math.min(20, hpLevel));
            pendingAbilityImprovements = Math.max(0, pendingASI);
        }
    }

    private Crownfall5eCharacterData() {}

    /** Load the 5e record. Missing tattoos mean a new/unconverted character. */
    public static Record load(final MOB mob)
    {
        if(mob == null)
            throw new IllegalArgumentException("MOB cannot be null");
        final String classValue = valueFor(findByName(mob, CLASS_PREFIX), CLASS_PREFIX);
        final String xpValue = valueFor(findByName(mob, XP_PREFIX), XP_PREFIX);
        final Crownfall5eCombat.CoreClass c = parseClass(classValue);
        final long xp = parseExperience(xpValue);
        final int level = Crownfall5eCombat.levelForXP(xp);
        final int hpLevel = parseInt(valueFor(findByName(mob, HP_LEVEL_PREFIX), HP_LEVEL_PREFIX), 1);
        final int pendingASI = parseInt(valueFor(findByName(mob, PENDING_ASI_PREFIX), PENDING_ASI_PREFIX), 0);
        return new Record(c, xp, hpLevel, pendingASI);
    }

    /** Create or replace the character's 5e class and XP metadata. */
    public static void save(final MOB mob, final Crownfall5eCombat.CoreClass characterClass,
                            final long experience)
    {
        if(mob == null)
            throw new IllegalArgumentException("MOB cannot be null");
        if(characterClass == null)
            throw new IllegalArgumentException("A core 5e class is required");
        final long safeXP = Math.max(0L, experience);
        replaceTattoo(mob, CLASS_PREFIX, CLASS_PREFIX + characterClass.name());
        replaceTattoo(mob, XP_PREFIX, XP_PREFIX + safeXP);
    }

    /** Add XP and persist it; returns the number of levels gained (0..19). */
    public static int awardExperience(final MOB mob, final long amount)
    {
        if(mob == null)
            throw new IllegalArgumentException("MOB cannot be null");
        if(amount < 0L)
            throw new IllegalArgumentException("Experience award cannot be negative");
        final Record before = load(mob);
        if(before.characterClass == null)
            throw new IllegalStateException("Choose a 5e class before awarding 5e experience");
        final long afterXP = (Long.MAX_VALUE - before.experience < amount)
            ? Long.MAX_VALUE : before.experience + amount;
        save(mob, before.characterClass, afterXP);
        return Math.max(0, Crownfall5eCombat.levelForXP(afterXP) - before.level);
    }

    /** Set total XP without changing the saved class. */
    public static void setExperience(final MOB mob, final long experience)
    {
        final Record current = load(mob);
        if(current.characterClass == null)
            throw new IllegalStateException("Choose a 5e class before setting 5e experience");
        save(mob, current.characterClass, experience);
    }

    static Crownfall5eCombat.CoreClass parseClass(final String value)
    {
        if((value == null) || (value.length() == 0))
            return null;
        return Crownfall5eCombat.coreClass(value);
    }

    static long parseExperience(final String value)
    {
        if((value == null) || (value.length() == 0))
            return 0L;
        try
        {
            return Math.max(0L, Long.parseLong(value));
        }
        catch(final NumberFormatException e)
        {
            return 0L;
        }
    }

    // CoffeeMud 5.11.0.1 prefix lookup can compare the tattoo ID instead of the name.
    // Inspect the stored names, accepting both old mixed-case and normalized tags.
    static Tattoo findByName(final MOB mob, final String prefix)
    {
        for(final java.util.Enumeration<Tattoo> tags = mob.tattoos(); tags.hasMoreElements();)
        {
            final Tattoo tag = tags.nextElement();
            final String name = tag.getTattooName();
            if((name != null) && name.regionMatches(true, 0, prefix, 0, prefix.length()))
                return tag;
        }
        return null;
    }

    private static String valueFor(final Tattoo tattoo, final String prefix)
    {
        if(tattoo == null)
            return null;
        final String name = tattoo.getTattooName();
        if((name == null) || (!name.regionMatches(true,0,prefix,0,prefix.length())))
            return null;
        return name.substring(prefix.length());
    }

    private static void replaceTattoo(final MOB mob, final String prefix, final String replacement)
    {
        Tattoo old = findByName(mob, prefix);
        while(old != null)
        {
            final String oldName = old.getTattooName();
            if(!mob.delTattoo(oldName))
                throw new IllegalStateException("Unable to replace existing 5e metadata");
            old = findByName(mob, prefix);
        }
        mob.addTattoo(replacement);
    }

    /** Persist the highest 5e level whose level-up HP has been applied. */
    public static void setHitPointLevelApplied(final MOB mob, final int level)
    {
        replaceTattoo(mob, HP_LEVEL_PREFIX, HP_LEVEL_PREFIX + Math.max(1, Math.min(20, level)));
    }

    /** Persist the number of unspent ASI/feat choices. */
    public static void setPendingAbilityImprovements(final MOB mob, final int count)
    {
        replaceTattoo(mob, PENDING_ASI_PREFIX, PENDING_ASI_PREFIX + Math.max(0, count));
    }

    /** Add class ASI opportunities crossed between two levels. */
    public static int addPendingAbilityImprovements(final MOB mob, final int fromLevel, final int toLevel)
    {
        final Record r=load(mob);
        if(r.characterClass==null) return 0;
        final int add=Math.max(0, Crownfall5eCombat.asiOpportunitiesAtLevel(r.characterClass.name(),toLevel)
                                  - Crownfall5eCombat.asiOpportunitiesAtLevel(r.characterClass.name(),fromLevel));
        if(add>0) setPendingAbilityImprovements(mob,r.pendingAbilityImprovements+add);
        return add;
    }

    /** Parse a bounded integer from a namespaced tattoo value. */
    private static int parseInt(final String value, final int defaultValue)
    {
        if((value==null)||(value.length()==0)) return defaultValue;
        try { return Integer.parseInt(value); }
        catch(final NumberFormatException e) { return defaultValue; }
    }

    /** Human-readable compact status for future character-sheet commands. */
    public static String summary(final Record record)
    {
        if(record == null)
            return "No Crownfall 5e character data.";
        final String className = (record.characterClass == null)
            ? "Unchosen" : record.characterClass.name().toLowerCase(Locale.ROOT);
        return "5e Class: " + className + "; Level: " + record.level
            + "; XP: " + record.experience;
    }
}
