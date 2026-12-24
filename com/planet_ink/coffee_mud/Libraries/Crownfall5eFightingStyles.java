package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Items.interfaces.Armor;
import com.planet_ink.coffee_mud.Items.interfaces.Wearable;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import java.util.Enumeration;

/** Persistent 2014-style Fighter/Paladin/Ranger fighting-style choices and combat adapters. */
public final class Crownfall5eFightingStyles
{
    private static final String PREFIX="CROWNfall5E_STYLE:";
    private Crownfall5eFightingStyles() {}

    public static String normalize(final String style)
    {
        if(style==null) return "";
        final String s=style.trim().toUpperCase();
        if(s.equals("ARCHERY")||s.equals("DEFENSE")||s.equals("DUELING")) return s;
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
        final Tattoo t=mob.findTattooStartsWith(prefix);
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
        if(!canChoose(mob,className,level,subclass,slot,style)) return false;
        mob.addTattoo(PREFIX+slot+":"+normalize(style));
        return true;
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
        return duelingDamageBonus(true,melee,oneHanded,otherWeapon);
    }

    public static String summary(final MOB mob, final String className, final int level, final String subclass)
    {
        final int slots=availableSlots(className,level,subclass);
        if(slots==0) return "No fighting-style choice is available at your current class level.";
        final StringBuilder b=new StringBuilder("Fighting styles:");
        for(int i=1;i<=slots;i++)
            b.append("\n  ").append(i).append(": ").append(selected(mob,i).length()==0?"(unselected)":selected(mob,i));
        b.append("\nAvailable: ARCHERY, DEFENSE, DUELING.");
        return b.toString();
    }
}
