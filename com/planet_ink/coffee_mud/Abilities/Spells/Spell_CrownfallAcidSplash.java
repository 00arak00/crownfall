package com.planet_ink.coffee_mud.Abilities.Spells;

import java.util.List;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.interfaces.Physical;

public class Spell_CrownfallAcidSplash extends Crownfall5eCombatSpell
{
    @Override public String ID() { return "Spell_CrownfallAcidSplash"; }
    @Override public String name() { return "Acid Splash"; }
    @Override public int classificationCode() { return ACODE_SPELL|DOMAIN_EVOCATION; }
    @Override public int abstractQuality() { return QUALITY_MALICIOUS; }
    @Override public int maxRange() { return 13; }
    @Override protected int canTargetCode() { return CAN_MOBS; }

    @Override
    public boolean invoke(final MOB caster, final List<String> args, final Physical target, final boolean auto, final int level)
    {
        caster.tell("Use 5E CAST to cast "+name()+".");
        return false;
    }

    public boolean invokeCrownfall(final MOB caster, final List<String> args, final int level, final int dc)
    {
        return castArea(caster,args,12,1,level>=17?4:level>=11?3:level>=5?2:1,6,SavingThrow.DEXTERITY,dc,false,CMMsg.TYP_ACID,Weapon.TYPE_MELTING,null,null);
    }
}
