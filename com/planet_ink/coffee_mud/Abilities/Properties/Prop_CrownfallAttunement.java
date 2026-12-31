package com.planet_ink.coffee_mud.Abilities.Properties;

/** A persistent owner binding for a Crownfall-attuned magic item. */
public class Prop_CrownfallAttunement extends Property
{
    @Override public String ID() { return "Prop_CrownfallAttunement"; }
    @Override public String name() { return "Crownfall Attunement"; }
    @Override protected int canAffectCode() { return CAN_ITEMS; }
}
