package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

/** Stage 40: Paladin Improved Divine Smite (2014 5e), automatic at level 11. */
public final class Crownfall5eImprovedDivineSmite
{
    private Crownfall5eImprovedDivineSmite() {}

    public static boolean eligible(final String classID, final int level)
    {
        return (classID != null) && classID.equalsIgnoreCase("PALADIN") && (level >= 11);
    }

    public static int diceCount(final boolean critical)
    {
        return critical ? 2 : 1;
    }

    /** Returns radiant bonus damage for a successful melee weapon hit. */
    public static int damage(final MOB attacker, final boolean meleeWeapon, final boolean critical)
    {
        if((attacker == null) || (!meleeWeapon))
            return 0;
        final Crownfall5eCharacterData.Record record = Crownfall5eCharacterData.load(attacker);
        if((record.characterClass != Crownfall5eCombat.CoreClass.PALADIN) || (record.level < 11))
            return 0;
        final int dice = diceCount(critical);
        final int amount = CMLib.dice().roll(dice, 8, 0);
        attacker.tell("Improved Divine Smite deals " + amount + " additional radiant damage (" + dice + "d8).");
        return amount;
    }
}
