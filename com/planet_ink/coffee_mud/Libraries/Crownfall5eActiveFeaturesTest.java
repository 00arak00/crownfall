package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import java.util.List;

/** Deterministic regression tests for the first live class-feature adapters. */
public class Crownfall5eActiveFeaturesTest
{
    private static void check(final boolean ok, final String message)
    { if(!ok) throw new RuntimeException("FAIL: "+message); }

    public static void main(final String[] args)
    {
        check(Crownfall5eActiveFeatures.rageDamageBonusForAttack(true,1,true,true)==2,"level 1 Rage bonus");
        check(Crownfall5eActiveFeatures.rageDamageBonusForAttack(true,9,true,true)==3,"level 9 Rage bonus");
        check(Crownfall5eActiveFeatures.rageDamageBonusForAttack(true,16,true,true)==4,"level 16 Rage bonus");
        check(Crownfall5eActiveFeatures.rageDamageBonusForAttack(false,20,true,true)==0,"inactive Rage adds no damage");
        check(Crownfall5eActiveFeatures.rageDamageBonusForAttack(true,20,false,true)==0,"ranged attack gets no Rage bonus");
        check(Crownfall5eActiveFeatures.rageDamageBonusForAttack(true,20,true,false)==0,"non-Strength attack gets no Rage bonus");
        check(Crownfall5eActiveFeatures.rageResistanceDamage(true,Weapon.TYPE_SLASHING,7)==3,"resistance rounds down");
        check(Crownfall5eActiveFeatures.rageResistanceDamage(true,Weapon.TYPE_PIERCING,8)==4,"piercing resistance");
        check(Crownfall5eActiveFeatures.rageResistanceDamage(true,Weapon.TYPE_BASHING,1)==0,"one damage rounds down to zero");
        check(Crownfall5eActiveFeatures.rageResistanceDamage(true,Weapon.TYPE_BURNING,8)==8,"no fire resistance");
        check(Crownfall5eActiveFeatures.rageResistanceDamage(false,Weapon.TYPE_SLASHING,8)==8,"inactive Rage grants no resistance");
        check(Crownfall5eActiveFeatures.sneakAttackDice(1)==1,"Rogue level 1 Sneak Attack is 1d6");
        check(Crownfall5eActiveFeatures.sneakAttackDice(2)==1,"Rogue level 2 Sneak Attack is 1d6");
        check(Crownfall5eActiveFeatures.sneakAttackDice(3)==2,"Rogue level 3 Sneak Attack is 2d6");
        check(Crownfall5eActiveFeatures.sneakAttackDice(20)==10,"Rogue level 20 Sneak Attack is 10d6");
        check(Crownfall5eActiveFeatures.sneakAttackDice(0)==0,"unleveled character has no Sneak Attack dice");
        check(Crownfall5eActiveFeatures.sneakAttackEligible(true,true,true,false),"eligible Rogue attack qualifies");
        check(!Crownfall5eActiveFeatures.sneakAttackEligible(false,true,true,false),"non-Rogue cannot Sneak Attack");
        check(!Crownfall5eActiveFeatures.sneakAttackEligible(true,false,true,false),"non-finesse melee weapon does not qualify");
        check(!Crownfall5eActiveFeatures.sneakAttackEligible(true,true,false,false),"ally must be engaging target");
        check(!Crownfall5eActiveFeatures.sneakAttackEligible(true,true,true,true),"Sneak Attack limited to once per turn");
        final List<Crownfall5eFeatures.ResourceProfile> p=Crownfall5eFeatures.resources("PALADIN",5,14);
        boolean found=false;
        for(final Crownfall5eFeatures.ResourceProfile r:p)
            if(r.name.equals("Lay on Hands")) { found=true; check(r.maximum==25,"Paladin Lay on Hands pool is 5 x level"); }
        check(found,"Paladin has Lay on Hands pool");
        System.out.println("PASS: Rage, Paladin Lay on Hands, Rogue Sneak Attack scaling, and eligibility rules.");
    }
}
