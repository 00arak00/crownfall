package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Items.interfaces.Armor;
import com.planet_ink.coffee_mud.Items.interfaces.Wearable;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import java.util.Enumeration;

/** Persistent choices for the supported Fighting Style feats. */
public final class Crownfall5eFightingStyles
{
    private static final String PREFIX="CROWNfall5E_STYLE:";
    private static final String AT_LEVEL="CROWNFALL5E_STYLE_CHANGE_LEVEL:";
    private Crownfall5eFightingStyles() {}

    public static String normalize(final String style)
    {
        if(style==null) return "";
        final String s=style.trim().toUpperCase(java.util.Locale.ROOT).replace(' ','_');
        if(s.equals("ARCHERY")||s.equals("DEFENSE")||s.equals("DUELING")||s.equals("GREAT_WEAPON_FIGHTING")) return s;
        return "";
    }

    public static int availableSlots(final String className, final int level, final String subclass)
    {
        if(className==null) return 0;
        final String c=className.toUpperCase();
        if(c.equals("FIGHTER"))
        {
            if(level<1) return 0;
            return 1+((level>=10)&&("CHAMPION".equalsIgnoreCase(subclass))?1:0);
        }
        if((c.equals("PALADIN")||c.equals("RANGER")) && (level>=2)) return 1;
        return 0;
    }

    public static String selected(final MOB mob, final int slot)
    {
        if(mob==null||slot<1) return "";
        final String prefix=PREFIX+slot+":";
        final Tattoo t=Crownfall5eCharacterData.findByName(mob,prefix);
        return (t==null)?"":t.getTattooName().substring(prefix.length());
    }

    public static boolean canChoose(final MOB mob, final String className, final int level,
                                    final String subclass, final int slot, final String style)
    {
        final String normalized=normalize(style);
        if((mob==null)||(normalized.length()==0)||(slot<1)
        ||(slot>availableSlots(className,level,subclass))) return false;
        if(selected(mob,slot).length()>0) return false;
        if((slot>1)&&(selected(mob,slot-1).length()==0)) return false;
        for(int i=1;i<=availableSlots(className,level,subclass);i++)
            if((i!=slot)&&selected(mob,i).equals(normalized)) return false;
        return true;
    }

    public static boolean choose(final MOB mob, final String className, final int level,
                                 final String subclass, final int slot, final String style)
    {
        synchronized(mob)
        {
            if(!canChoose(mob,className,level,subclass,slot,style)) return false;
            mob.addTattoo(PREFIX+slot+":"+normalize(style));
            if("FIGHTER".equalsIgnoreCase(className)) markLevel(mob,level);
            return true;
        }
    }

    private static void markLevel(final MOB mob, final int level)
    {
        final Tattoo marker=Crownfall5eCharacterData.findByName(mob,AT_LEVEL);
        if(marker!=null) mob.delTattoo(marker.getTattooName());
        mob.addTattoo(AT_LEVEL+level);
    }

    public static boolean replaceFighterStyle(final MOB mob, final int level, final String style)
    {
        synchronized(mob)
        {
            if(level<2 || mob.isInCombat() || Crownfall5eInitiative.enrolled(mob)) return false;
            final String selected=normalize(style);
            final Tattoo old=Crownfall5eCharacterData.findByName(mob,PREFIX+"1:");
            if(old==null || selected.isEmpty() || selected.equals(selected(mob,1)) || selected.equals(selected(mob,2))) return false;
            final Tattoo marker=Crownfall5eCharacterData.findByName(mob,AT_LEVEL);
            if(marker!=null && com.planet_ink.coffee_mud.core.CMath.s_int(marker.getTattooName().substring(AT_LEVEL.length()))>=level)
                return false;
            if(!mob.delTattoo(old.getTattooName())) return false;
            mob.addTattoo(PREFIX+"1:"+selected);
            markLevel(mob,level);
            return true;
        }
    }

    static int greatWeaponDie(final int roll) { return Math.max(3,roll); }

    static boolean greatWeaponFighting(final MOB mob, final Weapon weapon)
    {
        if(!has(mob,"GREAT_WEAPON_FIGHTING") || !weapon.amWearingAt(Wearable.WORN_WIELD)
        || !weapon.amWearingAt(Wearable.WORN_HELD)) return false;
        final String id=weapon.ID().toUpperCase(java.util.Locale.ROOT);
        switch(id)
        {
        case "GREATSWORD": case "TWOHANDEDSWORD": case "CLAYMORE": case "GREATAXE": case "GLAIVE": case "HALBERD":
        case "PIKE": case "MAUL": case "LONGSWORD": case "BATTLEAXE": case "WARHAMMER": case "QUARTERSTAFF":
        case "SPEAR": case "TRIDENT": return true;
        default: return false;
        }
    }

    public static boolean has(final MOB mob, final String style)
    {
        final String wanted=normalize(style);
        if((mob==null)||(wanted.length()==0)) return false;
        for(int i=1;i<=2;i++) if(selected(mob,i).equals(wanted)) return true;
        return false;
    }

    public static int archeryAttackBonus(final boolean hasArchery, final boolean rangedWeapon)
    { return (hasArchery&&rangedWeapon)?2:0; }

    public static int defenseACBonus(final boolean hasDefense, final boolean wearingArmor)
    { return (hasDefense&&wearingArmor)?1:0; }

    public static int duelingDamageBonus(final boolean hasDueling, final boolean meleeWeapon,
                                         final boolean oneHanded, final boolean otherWeaponInHand)
    { return (hasDueling&&meleeWeapon&&oneHanded&&!otherWeaponInHand)?2:0; }

    public static int archeryAttackBonus(final MOB mob, final Weapon weapon)
    {
        return archeryAttackBonus(has(mob,"ARCHERY"),(weapon!=null)
            &&(weapon.weaponClassification()==Weapon.CLASS_RANGED));
    }

    public static int defenseACBonus(final MOB mob)
    {
        if((mob==null)||(!has(mob,"DEFENSE"))) return 0;
        for(final Enumeration<Item> e=mob.items();e.hasMoreElements();)
        {
            final Item item=e.nextElement();
            if((item instanceof Armor)&&item.amWearingAt(Wearable.WORN_TORSO)) return 1;
        }
        return 0;
    }

    public static int duelingDamageBonus(final MOB mob, final Weapon weapon)
    {
        if((mob==null)||(weapon==null)||(!has(mob,"DUELING"))) return 0;
        final boolean melee=(weapon.weaponClassification()!=Weapon.CLASS_RANGED)
            &&(weapon.weaponClassification()!=Weapon.CLASS_THROWN);
        final String id=weapon.ID().toLowerCase().replace("_","").replace(" ","");
        // Conservative allow-list: unknown weapons do not receive Dueling's bonus.
        final boolean oneHanded=id.equals("dagger")||id.equals("dirk")||id.equals("stiletto")
            ||id.equals("smalldagger")||id.equals("shortsword")||id.equals("scimitar")
            ||id.equals("rapier")||id.equals("longsword")||id.equals("sabre")||id.equals("sword")
            ||id.equals("katana")||id.equals("battleaxe")||id.equals("warhammer")
            ||id.equals("spear")||id.equals("trident")||id.equals("mace")||id.equals("smallmace")
            ||id.equals("quarterstaff")||id.equals("staff")||id.equals("sickle")||id.equals("smallhammer");
        final Item held=mob.fetchHeldItem();
        final boolean otherWeapon=(held instanceof Weapon)&&(held!=weapon);
        return duelingDamageBonus(true,melee,oneHanded && !weapon.amWearingAt(Wearable.WORN_HELD),otherWeapon);
    }

    public static String summary(final MOB mob, final String className, final int level, final String subclass)
    {
        final int slots=availableSlots(className,level,subclass);
        if(slots==0) return "No fighting-style choice is available at your current class level.";
        final StringBuilder b=new StringBuilder("Fighting styles:");
        for(int i=1;i<=slots;i++)
            b.append("\n  ").append(i).append(": ").append(selected(mob,i).length()==0?"(unselected)":selected(mob,i));
        b.append("\nAvailable: ARCHERY, DEFENSE, DUELING, GREAT_WEAPON_FIGHTING.");
        return b.toString();
    }
}
