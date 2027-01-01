package com.planet_ink.coffee_mud.Abilities.Spells;

import java.util.List;

import com.planet_ink.coffee_mud.Libraries.Crownfall5eArcaneTrickster2024;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.interfaces.Physical;

public class Spell_CrownfallMageHand extends Spell
{
    @Override public String ID() { return Crownfall5eArcaneTrickster2024.HAND; }
    @Override public String name() { return "Mage Hand"; }
    @Override public int classificationCode() { return ACODE_SPELL|DOMAIN_CONJURATION; }
    @Override public int abstractQuality() { return QUALITY_INDIFFERENT; }

    @Override
    public boolean invoke(final MOB caster, final List<String> args, final Physical target, final boolean auto, final int level)
    {
        caster.tell("Use 5E CAST to cast Mage Hand.");
        return false;
    }
}
