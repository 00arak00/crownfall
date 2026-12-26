package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

/** Monk defensive features for the 2014 5e adapter. */
public final class Crownfall5eMonkDefense
{
    private static final String DEFLECT_READY="CROWNfall5E_MONK_DEFLECT_READY";
    private static final String DEFLECT_USED="CROWNfall5E_MONK_DEFLECT_USED:";

    private Crownfall5eMonkDefense() {}

    private static Crownfall5eCharacterData.Record record(final MOB mob)
    {
        return Crownfall5eCharacterData.load(mob);
    }

    public static boolean hasDeflectMissiles(final MOB mob)
    {
        if(mob==null) return false;
        final Crownfall5eCharacterData.Record r=record(mob);
        return (r.characterClass==Crownfall5eCombat.CoreClass.MONK)&&(r.level>=3);
    }

    /** Arm the next visible ranged weapon attack as the Monk's reaction. */
    public static String armDeflectMissiles(final MOB mob)
    {
        if(!hasDeflectMissiles(mob))
            return "Deflect Missiles requires a Monk of level 3 or higher.";
        if(mob.findTattoo(DEFLECT_READY)!=null)
            return "Deflect Missiles is already readied.";
        mob.addTattoo(DEFLECT_READY);
        final String trigger=Crownfall5eInitiative.enrolled(mob) ? "physical weapon hit" : "visible ranged weapon hit";
        return "You ready Deflect. Your next "+trigger+" will be reduced by 1d10 + your Dexterity modifier + Monk level. Ready it again after it is used.";
    }

    public static void cancelDeflectMissiles(final MOB mob)
    {
        if(mob==null) return;
        final Tattoo ready=mob.findTattoo(DEFLECT_READY);
        if(ready!=null) mob.delTattoo(ready.getTattooName());
    }

    public static boolean isRangedWeaponAttack(final Weapon weapon)
    {
        return (weapon!=null)
            &&((weapon.weaponClassification()==Weapon.CLASS_RANGED)
               ||(weapon.weaponClassification()==Weapon.CLASS_THROWN));
    }

    private static boolean physicalWeaponHit(final Weapon weapon)
    {
        if(weapon==null) return false;
        final int type=weapon.weaponDamageType();
        return type==Weapon.TYPE_BASHING || type==Weapon.TYPE_PIERCING || type==Weapon.TYPE_SLASHING || type==Weapon.TYPE_SHOOT;
    }

    /** Pure 5e damage reduction calculation. A zero result means the missile is caught. */
    public static int deflectDamage(final int incomingDamage, final int d10,
                                    final int dexterityModifier, final int monkLevel)
    {
        if(incomingDamage<=0) return Math.max(0,incomingDamage);
        final int roll=Math.max(1,Math.min(10,d10));
        final int reduction=roll+dexterityModifier+Math.max(0,monkLevel);
        return Math.max(0,incomingDamage-Math.max(0,reduction));
    }

    /**
     * Applies a readied Deflect Missiles reaction to a visible ranged weapon attack.
     * CoffeeMud MOB tick time is used as the reaction-use boundary until a shared
     * D&D round/turn scheduler exists. The reduction itself is the 5e formula.
     */
    public static int applyDeflectMissiles(final MOB defender, final MOB attacker,
                                           final Weapon weapon, final int damage)
    {
        if((defender==null)||(attacker==null)||(defender==attacker)||(damage<=0)) return damage;
        final boolean managed=Crownfall5eInitiative.enrolled(defender);
        if(!hasDeflectMissiles(defender) || !(managed ? physicalWeaponHit(weapon) : isRangedWeaponAttack(weapon))) return damage;
        final Tattoo ready=defender.findTattoo(DEFLECT_READY);
        if(ready==null) return damage;
        if(!managed && !CMLib.flags().canBeSeenBy(attacker,defender)) return damage;

        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(defender,Crownfall5eInitiative.Cost.REACTION,false))
        {
            if(use==null) return damage;
            if(!use.managed())
            {
                final String tick=String.valueOf(defender.lastTickedDateTime());
                final Tattoo used=defender.findTattooStartsWith(DEFLECT_USED);
                if(used!=null && used.getTattooName().substring(DEFLECT_USED.length()).equals(tick)) return damage;
                Tattoo old=defender.findTattooStartsWith(DEFLECT_USED);
                while(old!=null)
                {
                    defender.delTattoo(old.getTattooName());
                    old=defender.findTattooStartsWith(DEFLECT_USED);
                }
                defender.addTattoo(DEFLECT_USED+tick);
            }
            defender.delTattoo(ready.getTattooName());
            use.spend();
        }

        final int die=CMLib.dice().roll(1,10,0);
        final int dex=Crownfall5eCombat.abilityModifier(defender.charStats().getStat(CharStats.STAT_DEXTERITY));
        final Crownfall5eCharacterData.Record r=record(defender);
        final int after=deflectDamage(damage,die,dex,r.level);
        if(after==0)
            defender.tell(managed ? "You deflect the attack before it can harm you." : "You deflect and catch the missile before it can harm you.");
        else
            defender.tell("You deflect the "+(managed?"attack":"missile")+", reducing its damage by "+(damage-after)+".");
        return after;
    }

    /** 2014 5e Evasion: helper for a future saving-throw-aware damage hook. */
    public static boolean hasEvasion(final MOB mob)
    {
        if(mob==null) return false;
        final Crownfall5eCharacterData.Record r=record(mob);
        return ((r.characterClass==Crownfall5eCombat.CoreClass.MONK)||(r.characterClass==Crownfall5eCombat.CoreClass.ROGUE))
            &&(r.level>=7);
    }

    public static int evasionDamage(final int damage, final boolean dexteritySaveSucceeded,
                                   final boolean hasEvasion)
    {
        if(damage<=0) return Math.max(0,damage);
        if(!hasEvasion) return damage;
        return dexteritySaveSucceeded?0:(damage/2);
    }
}
