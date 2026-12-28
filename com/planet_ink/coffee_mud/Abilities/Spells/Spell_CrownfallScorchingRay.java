package com.planet_ink.coffee_mud.Abilities.Spells;

import java.util.List;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.interfaces.Physical;

public class Spell_CrownfallScorchingRay extends Crownfall5eCombatSpell
{
    @Override public String ID() { return "Spell_CrownfallScorchingRay"; }
    @Override public String name() { return "Scorching Ray"; }
    @Override public int classificationCode() { return ACODE_SPELL|DOMAIN_EVOCATION; }
    @Override public int abstractQuality() { return QUALITY_MALICIOUS; }
    @Override public int maxRange() { return 24; }
    @Override protected int canTargetCode() { return CAN_MOBS; }

    @Override
    public boolean invoke(final MOB caster, final List<String> args, final Physical target, final boolean auto, final int level)
    {
        caster.tell("Use 5E CAST to cast "+name()+".");
        return false;
    }

    public boolean invokeCrownfall(final MOB caster, final List<String> args, final int slot, final int attackBonus)
    {
        return castProjectiles(caster,args,slot+1,24,2,6,0,attackBonus,false,CMMsg.TYP_FIRE,Weapon.TYPE_BURNING);
    }
}
