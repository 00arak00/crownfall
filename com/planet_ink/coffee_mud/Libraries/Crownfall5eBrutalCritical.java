package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.core.CMLib;

/** Stage 41: Barbarian Brutal Critical (2014 5e). */
public final class Crownfall5eBrutalCritical
{
    private Crownfall5eBrutalCritical() {}

    /** Extra weapon damage dice on a critical hit: +1 at 9, +2 at 13, +3 at 17. */
    public static int extraDice(final int barbarianLevel)
    {
        if(barbarianLevel>=17) return 3;
        if(barbarianLevel>=13) return 2;
        if(barbarianLevel>=9) return 1;
        return 0;
    }

    /** Pure helper for progression and weapon-die calculations. */
    public static int damageFromRolls(final int[] rolls, final int dieSize)
    {
        if((dieSize<2)||(dieSize>100)) return 0;
        int total=0;
        if(rolls!=null)
            for(final int roll:rolls)
                if((roll>=1)&&(roll<=dieSize)) total+=roll;
        return total;
    }

    /**
     * Additional weapon dice for a Barbarian critical hit. The weapon must be
     * one of the explicitly mapped 5e weapons; unknown CoffeeMud weapon IDs
     * are not guessed. The extra dice are separate from doubled base weapon
     * dice and do not double again with other critical-hit riders.
     */
    public static int damage(final MOB attacker, final Weapon weapon, final boolean critical)
    {
        if((attacker==null)||(weapon==null)||(!critical)) return 0;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(attacker);
        if(record.characterClass!=Crownfall5eCombat.CoreClass.BARBARIAN) return 0;
        final int count=extraDice(record.level);
        if(count<=0) return 0;
        final Crownfall5eCombat.WeaponProfile profile=Crownfall5eCombat.weaponProfileForID(weapon.ID());
        if(profile==null) return 0;
        return CMLib.dice().roll(count,profile.dieSize,0);
    }
}
