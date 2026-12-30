package com.planet_ink.coffee_mud.Abilities.Properties;

import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;

/** Savable identity marker for a weapon bonded to an Eldritch Knight. */
public final class Prop_CrownfallWarBond extends Property
{
    @Override public String ID() { return "Prop_CrownfallWarBond"; }
    @Override public String name() { return "War Bond"; }
    @Override protected int canAffectCode() { return Ability.CAN_ITEMS; }
}
