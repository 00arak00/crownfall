package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

/** Defensive reactions for 2024 Monk combat. */
public final class Crownfall5eMonkDefense
{
    private static final String DEFLECT_READY="CROWNfall5E_MONK_DEFLECT_READY";
    private static final String REDIRECT="CROWNFALL5E_DEFLECT_REDIRECT:";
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

    public static String armDeflectMissiles(final MOB mob)
    {
        return armDeflect(mob,null);
    }

    public static String armDeflect(final MOB mob, final String redirect)
    {
        if(!hasDeflectMissiles(mob)) return "Deflect Attacks requires Monk level 3.";
        synchronized(mob)
        {
            if(mob.findTattoo(DEFLECT_READY)!=null) return "Deflect Attacks is already readied.";
            if(redirect!=null) mob.addTattoo(REDIRECT+redirect);
            mob.addTattoo(DEFLECT_READY);
        }
        return "You ready Deflect. Your next eligible attack hit is reduced by 1d10 + Dexterity modifier + Monk level.";
    }

    public static void cancelDeflectMissiles(final MOB mob)
    {
        if(mob==null) return;
        synchronized(mob)
        {
            mob.delTattoo(DEFLECT_READY);
            final Tattoo redirect=Crownfall5eCharacterData.findByName(mob,REDIRECT);
            if(redirect!=null) mob.delTattoo(redirect.getTattooName());
        }
    }

    public static boolean isRangedWeaponAttack(final Weapon weapon)
    {
        return weapon!=null && (weapon.weaponClassification()==Weapon.CLASS_RANGED
            || weapon.weaponClassification()==Weapon.CLASS_THROWN);
    }

    static boolean eligibleType(final int level, final int type, final boolean force)
    {
        return level>=13 || (level>=3 && !force && (type==Weapon.TYPE_NATURAL || type==Weapon.TYPE_BASHING
            || type==Weapon.TYPE_PIERCING || type==Weapon.TYPE_SLASHING || type==Weapon.TYPE_SHOOT));
    }

    public static int deflectDamage(final int incomingDamage, final int d10,
                                    final int dexterityModifier, final int monkLevel)
    {
        if(incomingDamage<=0) return Math.max(0,incomingDamage);
        final int roll=Math.max(1,Math.min(10,d10));
        return Math.max(0,incomingDamage-Math.max(0,roll+dexterityModifier+Math.max(0,monkLevel)));
    }

    public static int applyDeflectMissiles(final MOB defender, final MOB attacker, final Weapon weapon, final int damage)
    {
        return weapon==null ? damage : apply(defender,attacker,weapon.weaponDamageType(),false,isRangedWeaponAttack(weapon),damage);
    }

    static int apply(final MOB defender, final MOB attacker, final int type, final boolean force,
                     final boolean ranged, final int damage)
    {
        if(defender==null || attacker==null || defender==attacker || damage<=0) return damage;
        final int level=Crownfall5eMonk2024.level(defender);
        if(!eligibleType(level,type,force) || defender.findTattoo(DEFLECT_READY)==null) return damage;
        final Tattoo redirect;
        synchronized(defender)
        {
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(defender,Crownfall5eInitiative.Cost.REACTION,false))
            {
                if(use==null || defender.findTattoo(DEFLECT_READY)==null) return damage;
                if(!use.managed())
                {
                    final String tick=String.valueOf(defender.lastTickedDateTime());
                    final Tattoo used=Crownfall5eCharacterData.findByName(defender,DEFLECT_USED);
                    if(used!=null && used.getTattooName().substring(DEFLECT_USED.length()).equals(tick)) return damage;
                    if(used!=null) defender.delTattoo(used.getTattooName());
                    defender.addTattoo(DEFLECT_USED+tick);
                }
                redirect=Crownfall5eCharacterData.findByName(defender,REDIRECT);
                cancelDeflectMissiles(defender);
                use.spend();
            }
        }
        final int dex=Crownfall5eMonk2024.modifier(defender,CharStats.STAT_DEXTERITY);
        final int after=deflectDamage(damage,CMLib.dice().roll(1,10,0),dex,level);
        if(after==0)
        {
            defender.tell("You deflect the attack before it can harm you.");
            if(redirect!=null)
                redirect(defender,attacker,redirect.getTattooName().substring(REDIRECT.length()),type,force,ranged,dex,level);
        }
        else defender.tell("You deflect the attack, reducing its damage by "+(damage-after)+".");
        return after;
    }

    private static void redirect(final MOB monk, final MOB attacker, final String name, final int type,
                                 final boolean force, final boolean ranged, final int dex, final int level)
    {
        if(monk.location()==null || monk.location()!=attacker.location()) return;
        final MOB target=name.equalsIgnoreCase("ATTACKER") ? attacker : monk.location().fetchInhabitant(name);
        if(target==null || target==monk || target.amDead() || target.amDestroyed() || !monk.mayIFight(target)
        || !CMLib.flags().canBeSeenBy(target,monk)) return;
        final int range=Crownfall5eMobTopple2024.range(monk,target);
        if((ranged && (range<0 || range>12)) || (!ranged && range!=0)) return;
        if(!(CMLib.combat() instanceof MUDFight) || !Crownfall5eMonk2024.spend(monk,level,1)) return;
        final int dc=Crownfall5eMonk2024.focusDC(monk,level);
        monk.tell("You spend 1 Focus Point to redirect the attack.");
        if(Crownfall5eSpellcasting.rollSpellSave(target,Crownfall5eCombat.SavingThrow.DEXTERITY,dc)<dc)
        {
            final int damage=Math.max(0,CMLib.dice().roll(2,Crownfall5eMonkRules2024.die(level),dex));
            ((MUDFight)CMLib.combat()).postRedirectDamage(monk,target,damage,type,force);
        }
    }

    static int slowFall(final MOB mob, final int damage)
    {
        final int level=Crownfall5eMonk2024.level(mob);
        if(level<4 || damage<=0) return damage;
        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.REACTION,false))
        {
            if(use==null) return damage;
            use.spend();
            mob.tell("You slow your fall.");
            return Math.max(0,damage-5*level);
        }
    }

    /** Evasion applies to Dexterity saves that normally halve damage. */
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
