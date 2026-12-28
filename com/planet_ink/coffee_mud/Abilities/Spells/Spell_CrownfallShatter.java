package com.planet_ink.coffee_mud.Abilities.Spells;

import java.util.List;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.interfaces.Physical;

public class Spell_CrownfallShatter extends Crownfall5eCombatSpell
{
    @Override public String ID() { return "Spell_CrownfallShatter"; }
    @Override public String name() { return "Shatter"; }
    @Override public int classificationCode() { return ACODE_SPELL|DOMAIN_EVOCATION; }
    @Override public int abstractQuality() { return QUALITY_MALICIOUS; }
    @Override public int maxRange() { return 14; }
    @Override protected int canTargetCode() { return CAN_MOBS; }

    @Override
    public boolean invoke(final MOB caster, final List<String> args, final Physical target, final boolean auto, final int level)
    {
        caster.tell("Use 5E CAST to cast "+name()+".");
        return false;
    }

    public boolean invokeCrownfall(final MOB caster, final List<String> args, final int slot, final int dc)
    {
        return castArea(caster,args,12,2,slot+1,8,SavingThrow.CONSTITUTION,dc,true,CMMsg.TYP_SONIC,Weapon.TYPE_SONICING,
            target->"Construct".equalsIgnoreCase(target.charStats().getMyRace().racialCategory()),null);
    }
}
