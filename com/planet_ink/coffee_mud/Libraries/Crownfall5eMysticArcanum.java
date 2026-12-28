package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Warlock Mystic Arcanum: one chosen spell at each of levels 6-9, once per long rest. */
public final class Crownfall5eMysticArcanum
{
    private static final String SPELL_PREFIX="CROWNfall5E_ARCANUM:";
    private static final String REPLACED="CROWNFALL2024_ARCANUM_REPLACED:";
    private static final String USED_PREFIX="CROWNfall5E_ARCANUM_USED:";
    private Crownfall5eMysticArcanum() {}

    public static int requiredCharacterLevel(final int arcanumLevel)
    {
        switch(arcanumLevel)
        {
        case 6: return 11;
        case 7: return 13;
        case 8: return 15;
        case 9: return 17;
        default: return Integer.MAX_VALUE;
        }
    }

    public static boolean unlocked(final int characterLevel, final int arcanumLevel)
    { return characterLevel>=requiredCharacterLevel(arcanumLevel); }

    private static String spellKey(final int level) { return SPELL_PREFIX+level+":"; }
    private static String usedKey(final int level) { return USED_PREFIX+level; }

    public static String selectedSpell(final MOB mob, final int arcanumLevel)
    {
        if(mob==null || arcanumLevel<6 || arcanumLevel>9) return null;
        final Tattoo t=mob.findTattooStartsWith(spellKey(arcanumLevel));
        if(t==null) return null;
        final String name=t.getTattooName();
        return name.substring(spellKey(arcanumLevel).length());
    }

    /** Record a DM-awarded spell choice. Existing choices are not silently overwritten. */
    public static boolean learn(final MOB mob, final int characterLevel, final int arcanumLevel, final String abilityID)
    {
        if(mob==null || abilityID==null || abilityID.trim().length()==0 || !unlocked(characterLevel,arcanumLevel)
            || selectedSpell(mob,arcanumLevel)!=null || abilityID.indexOf(':')>=0 || abilityID.indexOf('\n')>=0)
            return false;
        mob.addTattoo(spellKey(arcanumLevel)+abilityID.trim());
        return true;
    }

    public static boolean replace(final MOB mob, final int classLevel, final int slot, final String newSpell)
    {
        if(mob==null || classLevel<12 || !unlocked(classLevel,slot) || newSpell==null
            || !newSpell.matches("[A-Za-z0-9_]+")) return false;
        synchronized(mob)
        {
            final String old=selectedSpell(mob,slot);
            if(old==null || old.equalsIgnoreCase(newSpell) || mob.findTattoo(REPLACED+classLevel)!=null) return false;
            for(int level=6;level<=9;level++)
                if(newSpell.equalsIgnoreCase(selectedSpell(mob,level))) return false;
            mob.delTattoo(spellKey(slot)+old);
            mob.addTattoo(spellKey(slot)+newSpell);
            mob.addTattoo(REPLACED+classLevel);
            return true;
        }
    }

    public static boolean isUsed(final MOB mob, final int arcanumLevel)
    { return mob!=null && mob.findTattoo(usedKey(arcanumLevel))!=null; }

    public static boolean canCast(final MOB mob, final int characterLevel, final int arcanumLevel, final String abilityID)
    {
        final String selected=selectedSpell(mob,arcanumLevel);
        return mob!=null && unlocked(characterLevel,arcanumLevel) && selected!=null
            && selected.equalsIgnoreCase(abilityID) && !isUsed(mob,arcanumLevel);
    }

    public static boolean markUsed(final MOB mob, final int characterLevel, final int arcanumLevel, final String abilityID)
    {
        if(!canCast(mob,characterLevel,arcanumLevel,abilityID)) return false;
        mob.addTattoo(usedKey(arcanumLevel));
        return true;
    }

    /** Mystic Arcanum uses recover on a long rest, not a short rest. */
    public static void restoreLongRest(final MOB mob)
    {
        if(mob==null) return;
        for(int level=6;level<=9;level++)
        {
            Tattoo t=mob.findTattoo(usedKey(level));
            while(t!=null) { mob.delTattoo(t.getTattooName()); t=mob.findTattoo(usedKey(level)); }
        }
    }

    public static String summary(final MOB mob, final int characterLevel)
    {
        final StringBuilder b=new StringBuilder("Warlock Mystic Arcanum (once per long rest):\n");
        for(int level=6;level<=9;level++)
        {
            final int required=requiredCharacterLevel(level);
            if(characterLevel<required) b.append("  Level ").append(level).append(": unlocks at Warlock level ").append(required).append('\n');
            else
            {
                final String spell=selectedSpell(mob,level);
                b.append("  Level ").append(level).append(": ");
                if(spell==null) b.append("no spell selected (DM-awarded choice required)");
                else b.append(spell).append(isUsed(mob,level)?" [used]":" [available]");
                b.append('\n');
            }
        }
        b.append("Use 5E ARCANUM LEARN <6-9> <ability ID> to record a DM-awarded native spell, then 5E ARCANUM CAST <6-9> [target arguments].");
        return b.toString();
    }
}
