package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Items.interfaces.Weapon;

public final class Crownfall5eMartial2024Test
{
    private static void check(final boolean value, final String message)
    {
        if(!value) throw new AssertionError(message);
    }

    public static void main(final String[] args)
    {
        check(Crownfall5eRogue2024.eligible(true,true,false,false),"Advantage alone qualifies for Sneak Attack");
        check(Crownfall5eRogue2024.eligible(true,false,false,true),"An adjacent ally can qualify");
        check(!Crownfall5eRogue2024.eligible(true,false,true,true),"Disadvantage blocks the adjacent ally route");
        check(!Crownfall5eRogue2024.eligible(false,true,false,true),"A qualifying weapon is required");
        check(Crownfall5eRogue2024.damageDice(7,2, true)==10,"Pay Cunning Strike dice before doubling the remainder");
        check(Crownfall5eRogue2024.damageDice(7,7,false)==0,"A Rogue can trade away every Sneak Attack die");
        check(Crownfall5eRogue2024.Rider.KNOCKOUT.cost==6 && Crownfall5eRogue2024.Rider.OBSCURE.level==14,
            "Devious Strikes unlock and pay the listed costs");

        check(Crownfall5eMonkDefense.eligibleType(3,Weapon.TYPE_BASHING,false),"Deflect Attacks includes melee damage");
        check(!Crownfall5eMonkDefense.eligibleType(12,Weapon.TYPE_STRIKING,false),"Electric damage requires Deflect Energy");
        check(Crownfall5eMonkDefense.eligibleType(13,Weapon.TYPE_STRIKING,false),"Deflect Energy covers electric damage");
        check(!Crownfall5eMonkDefense.eligibleType(12,Weapon.TYPE_BASHING,true),"Force is not physical damage");

        final Crownfall5eInitiative.Budget aim=new Crownfall5eInitiative.Budget();
        check(aim.movement.lockSpeed() && aim.movement.remaining(30)==0,"Steady Aim sets Speed to zero");
        aim.movement.dash();
        check(aim.movement.remaining(30)==0,"Dash cannot bypass Steady Aim");
        final Crownfall5eInitiative.Budget moved=new Crownfall5eInitiative.Budget();
        moved.movement.markMoved();
        check(!moved.movement.lockSpeed(),"Movement blocks Steady Aim");
        final Crownfall5eInitiative.Cost action=moved.reserve(Crownfall5eInitiative.Cost.ACTION);
        moved.finish(action,true);
        check(!moved.allowsDazedMovement() && !moved.allowsDazedCost(Crownfall5eInitiative.Cost.BONUS)
            && !moved.allowsDazedCost(Crownfall5eInitiative.Cost.ACTION),"Daze limits a turn to one activity");
        check(moved.allowsDazedCost(Crownfall5eInitiative.Cost.REACTION),"Daze does not prohibit reactions");
    }
}
