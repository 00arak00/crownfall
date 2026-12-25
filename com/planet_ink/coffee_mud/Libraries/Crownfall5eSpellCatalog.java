package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Small, explicit 2014-5e spell registry. Only mapped CoffeeMud abilities are accepted. */
public final class Crownfall5eSpellCatalog
{
    public static final class Spell
    {
        public final String id;
        public final String name;
        public final int level;
        public final String classes;
        public final int concentrationSeconds;
        public final boolean ritual;
        private Spell(final String i, final String n, final int l, final String c)
        { this(i,n,l,c,0); }
        private Spell(final String i, final String n, final int l, final String c, final int concentrationSeconds)
        { this(i,n,l,c,concentrationSeconds,false); }
        private Spell(final String i, final String n, final int l, final String c, final int concentrationSeconds, final boolean ritual)
        { id=i; name=n; level=l; classes=c; this.concentrationSeconds=concentrationSeconds; this.ritual=ritual; }
        public boolean availableTo(final String className)
        {
            if(className==null) return false;
            final String c="|"+className.toUpperCase()+"|";
            return ("|"+classes.toUpperCase()+"|").contains(c);
        }
    }

    private static final Spell[] SPELLS = new Spell[] {
        new Spell("Spell_Light", "Light", 0, "BARD|CLERIC|DRUID|SORCERER|WIZARD"),
        new Spell("Spell_Prestidigitation", "Prestidigitation", 0, "BARD|SORCERER|WARLOCK|WIZARD"),
        new Spell("Spell_ShockingGrasp", "Shocking Grasp", 0, "SORCERER|WIZARD"),
        new Spell("Spell_ProduceFlame", "Produce Flame", 0, "DRUID"),
        new Spell("Spell_DetectMagic", "Detect Magic", 1, "BARD|CLERIC|DRUID|PALADIN|RANGER|SORCERER|WARLOCK|WIZARD", 600, true),
        new Spell("Spell_MagicMissile", "Magic Missile", 1, "SORCERER|WIZARD"),
        new Spell("Spell_Shield", "Shield", 1, "SORCERER|WIZARD"),
        new Spell("Spell_BurningHands", "Burning Hands", 1, "SORCERER|WIZARD"),
        new Spell("Spell_FeatherFall", "Feather Fall", 1, "BARD|SORCERER|WIZARD"),
        new Spell("Spell_MageArmor", "Mage Armor", 1, "SORCERER|WARLOCK|WIZARD"),
        new Spell("Spell_Sleep", "Sleep", 1, "BARD|SORCERER|WARLOCK|WIZARD", 60),
        new Spell("Spell_Invisibility", "Invisibility", 2, "BARD|SORCERER|WARLOCK|WIZARD", 3600),
        new Spell("Spell_MirrorImage", "Mirror Image", 2, "SORCERER|WARLOCK|WIZARD"),
        new Spell("Spell_Fireball", "Fireball", 3, "SORCERER|WIZARD"),
        new Spell("Spell_Fly", "Fly", 3, "SORCERER|WIZARD", 600),
        new Spell("Spell_Haste", "Haste", 3, "SORCERER|WIZARD", 60),
        new Spell("Prayer_CureLight", "Cure Wounds", 1, "BARD|CLERIC|DRUID|PALADIN|RANGER"),
        new Spell("Prayer_Bless", "Bless", 1, "CLERIC|PALADIN", 60),
        new Spell("Chant_Goodberry", "Goodberry", 1, "DRUID|RANGER"),
        new Spell("Chant_Barkskin", "Barkskin", 2, "DRUID|RANGER"),
        new Spell("Spell_DispelMagic", "Dispel Magic", 3, "BARD|CLERIC|DRUID|PALADIN|SORCERER|WARLOCK|WIZARD")
    };

    private Crownfall5eSpellCatalog() {}

    public static Spell find(final String abilityID)
    {
        if(abilityID==null) return null;
        for(final Spell s : SPELLS)
            if(s.id.equalsIgnoreCase(abilityID)) return s;
        return null;
    }

    public static List<Spell> all()
    {
        final List<Spell> result=new ArrayList<Spell>();
        for(final Spell s : SPELLS) result.add(s);
        return Collections.unmodifiableList(result);
    }

    public static boolean canCast(final String abilityID, final String className, final int slotLevel)
    {
        final Spell s=find(abilityID);
        return s!=null && s.availableTo(className) && slotLevel<=9 && (s.level==0 ? slotLevel==0 : slotLevel>=s.level && slotLevel>=1);
    }

    public static String listFor(final String className)
    {
        final StringBuilder b=new StringBuilder("Crownfall 5e mapped spells for ").append(className).append(":\n");
        boolean any=false;
        for(final Spell s : SPELLS)
            if(s.availableTo(className))
            {
                any=true;
                b.append("  ").append(s.name).append(" (level ").append(s.level==0?"Cantrip":Integer.toString(s.level))
                 .append(") - ").append(s.id).append(s.ritual?" [Ritual]":"").append('\n');
            }
        if(!any) b.append("  No mapped spells for this class yet.\n");
        return b.toString();
    }
}
