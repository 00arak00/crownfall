package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Items.interfaces.Wearable;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInvocations.Option;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;

/** The current weapon bond, plus hit-triggered invocations that require it. */
public final class Crownfall5ePactBlade
{
    private static final Map<MOB,Bond> BONDS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final long GRACE=TimeUnit.SECONDS.toNanos(60);

    private static final class Bond
    {
        final WeakReference<Weapon> weapon;
        final boolean conjured;
        volatile long separated;
        int damageType=-1;
        boolean charisma=true;
        boolean smite;
        boolean prone;
        int drinkType=-1;
        boolean heal;
        long smiteTurn=Long.MIN_VALUE;
        long drinkTurn=Long.MIN_VALUE;

        Bond(final Weapon weapon, final boolean conjured)
        {
            this.weapon=new WeakReference<>(weapon);
            this.conjured=conjured;
        }
    }

    private Crownfall5ePactBlade() {}

    public static String bind(final MOB mob, final String weaponName, final boolean conjure)
    {
        if(!Crownfall5eInvocations.has(mob,Option.PACT_OF_THE_BLADE)) return "Learn PACT_OF_THE_BLADE first.";
        final Item item=conjure?CMClass.getWeapon(weaponName):mob.fetchItem(null,Wearable.FILTER_ANY,weaponName);
        if(!(item instanceof Weapon) || !Crownfall5eMovement.melee((Weapon)item)
            || (conjure && Crownfall5eCombat.weaponProfileForID(item.ID())==null)
            || (!conjure && !CMLib.flags().isABonusItems(item)))
        {
            if(conjure && item!=null) item.destroy();
            return "Choose a mapped melee weapon ID to conjure or a magic melee weapon in your inventory to bind.";
        }
        final Weapon weapon=(Weapon)item;
        try(final Use action=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(mob,action))
            {
                if(conjure) weapon.destroy();
                return null;
            }
            synchronized(BONDS)
            {
                for(final Map.Entry<MOB,Bond> entry : BONDS.entrySet())
                    if(entry.getKey()!=mob && entry.getValue().weapon.get()==weapon) return "Another Warlock already has a bond with that weapon.";
                final Bond existing=BONDS.get(mob);
                if(existing!=null && existing.weapon.get()==weapon) return "You are already bonded to that weapon.";
                end(mob);
                final Bond bond=new Bond(weapon,conjure);
                if(conjure)
                {
                    weapon.setName("a pact "+weapon.name().replaceFirst("(?i)^(a|an) ",""));
                    weapon.setDisplayText(weapon.name()+" lies here.");
                    weapon.setSavable(false);
                    mob.addItem(weapon);
                    if(mob.fetchWieldedItem()==null && weapon.canWear(mob,Wearable.WORN_WIELD)) weapon.wearAt(Wearable.WORN_WIELD);
                }
                BONDS.put(mob,bond);
            }
            Crownfall5eClassSpell.spendBonus(mob,action);
            return "You bond with "+weapon.name()+".";
        }
    }

    private static Bond bond(final MOB mob, final Item weapon)
    {
        final Bond bond=BONDS.get(mob);
        return bond!=null && bond.weapon.get()==weapon && weapon instanceof Weapon && weapon.owner()==mob
            && Crownfall5eInvocations.has(mob,Option.PACT_OF_THE_BLADE) ? bond : null;
    }

    static boolean usesCharisma(final MOB mob, final Item weapon)
    {
        final Bond bond=bond(mob,weapon);
        return bond!=null && bond.charisma;
    }

    static int damageType(final MOB mob, final Weapon weapon, final int normal)
    {
        final Bond bond=bond(mob,weapon);
        return bond==null || bond.damageType<0 ? normal : bond.damageType;
    }

    static int extraAttacks(final MOB mob, final Item weapon)
    {
        if(bond(mob,weapon)==null || !Crownfall5eInvocations.has(mob,Option.THIRSTING_BLADE)) return 0;
        return Crownfall5eInvocations.has(mob,Option.DEVOURING_BLADE)?2:1;
    }

    public static void end(final MOB mob)
    {
        final Bond removed=BONDS.remove(mob);
        final Weapon weapon=removed==null?null:removed.weapon.get();
        if(weapon!=null && removed.conjured && !weapon.amDestroyed()) weapon.destroy();
    }

    public static void tick(final MOB mob)
    {
        final Bond bond=BONDS.get(mob);
        if(bond==null) return;
        final Weapon weapon=bond.weapon.get();
        if(weapon==null || weapon.amDestroyed() || mob.amDead() || !Crownfall5eInvocations.has(mob,Option.PACT_OF_THE_BLADE))
        {
            end(mob);
            return;
        }
        final boolean nearby=weapon.owner()==mob || weapon.owner()==mob.location();
        final long now=System.nanoTime();
        if(nearby) bond.separated=0;
        else if(bond.separated==0) bond.separated=now;
        else if(now-bond.separated>=GRACE) end(mob);
    }

    private static int element(final String type)
    {
        switch(type.toUpperCase(Locale.ROOT))
        {
        case "NECROTIC": return Weapon.TYPE_CORRUPTING;
        case "RADIANT": return Weapon.TYPE_LASERING;
        case "PSYCHIC": return Weapon.TYPE_SONICING;
        default: return -1;
        }
    }

    public static String preference(final MOB mob, final String subject, final String value, final boolean extra)
    {
        synchronized(mob)
        {
            final Bond bond=BONDS.get(mob);
            if(bond==null) return "Bind a pact weapon first.";
            final int damage=element(value);
            switch(subject)
            {
            case "TYPE":
                if(damage<0 && !value.equals("NORMAL")) return "Choose NORMAL, NECROTIC, PSYCHIC, or RADIANT.";
                bond.damageType=damage;
                return "Pact weapon damage: "+value+".";
            case "STAT":
                if(!value.equals("CHA") && !value.equals("NORMAL")) return "Choose CHA or NORMAL.";
                bond.charisma=value.equals("CHA");
                return "Pact weapon attack ability: "+value+".";
            case "SMITE":
                if(!Crownfall5eInvocations.has(mob,Option.ELDRITCH_SMITE)) return "Learn ELDRITCH_SMITE first.";
                if(!value.equals("ON") && !value.equals("OFF")) return "Choose ON or OFF.";
                bond.smite=value.equals("ON");
                bond.prone=extra;
                return bond.smite?"Eldritch Smite is readied for the next hit.":"Eldritch Smite cancelled.";
            case "LIFEDRINKER":
                if(!Crownfall5eInvocations.has(mob,Option.LIFEDRINKER)) return "Learn LIFEDRINKER first.";
                if(damage<0 && !value.equals("OFF")) return "Choose OFF, NECROTIC, PSYCHIC, or RADIANT.";
                bond.drinkType=damage;
                bond.heal=extra;
                return "Lifedrinker: "+value+".";
            default: return "Choose TYPE, STAT, SMITE, or LIFEDRINKER.";
            }
        }
    }

    static void onHit(final MOB source, final MOB target, final Weapon weapon, final boolean critical)
    {
        if(target.amDead() || target.amDestroyed() || source.location()!=target.location()) return;
        synchronized(source)
        {
            final Bond bond=bond(source,weapon);
            if(bond==null) return;
            final long turn=Crownfall5eInitiative.ownedTurn(source);
            if(turn<0) return;
            final long window=turn==0?-1-Crownfall5eActiveFeatures.round():turn;
            final int level=Crownfall5eWarlock2024.level(source);
            if(bond.smite && bond.smiteTurn!=window && Crownfall5eInvocations.has(source,Option.ELDRITCH_SMITE)
                && Crownfall5eSpellSlots.spendPactSlot(source,"WARLOCK",level))
            {
                bond.smiteTurn=window;
                bond.smite=false;
                final int dice=1+Crownfall5eSpellSlots.warlockPactSlotLevel(level);
                final int damage=CMLib.dice().roll(dice*(critical?2:1),8,0);
                if(CMLib.combat() instanceof MUDFight)
                    ((MUDFight)CMLib.combat()).postEldritchDamage(source,target,null,damage,false,critical,"Eldritch Smite");
                if(bond.prone && canSmiteTopple(target))
                    Crownfall5eMobTopple2024.fall(source,target,weapon,"<S-NAME> knock(s) <T-NAMESELF> prone with Eldritch Smite!");
                source.tell("Eldritch Smite expends one Pact Magic slot.");
            }
            if(bond.drinkType>=0 && bond.drinkTurn!=window && !target.amDead() && !target.amDestroyed()
                && Crownfall5eInvocations.has(source,Option.LIFEDRINKER))
            {
                bond.drinkTurn=window;
                final int damage=CMLib.dice().roll(critical?2:1,6,0);
                CMLib.combat().postDamage(source,target,null,damage,CMMsg.MASK_ALWAYS|CMMsg.TYP_JUSTICE,bond.drinkType,
                    "Lifedrinker <DAMAGES> <T-NAME>.");
                if(bond.heal) Crownfall5eRest.spendHealingDie(source);
            }
        }
    }

    private static boolean canSmiteTopple(final MOB target)
    {
        final Tattoo size=Crownfall5eCharacterData.findByName(target,"CROWNFALL5E_SIZE:");
        return size==null ? Crownfall5eMobMovementMastery2024.sizeEligible(target)
            : !size.getTattooName().equalsIgnoreCase("CROWNFALL5E_SIZE:GARGANTUAN");
    }
}
