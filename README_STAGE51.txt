CROWNFALL 5E — STAGE 51: MONK STILLNESS OF MIND

New command: `5E STILLNESS`
Eligibility: Monk level 7 or higher.

The command ends recognized charm and fear effects currently affecting the Monk.
The implementation deliberately uses an allow-list of effect IDs verified against
the CoffeeMud source: Spell_Charm, Song_Charm, Chant_CharmAnimal, Chant_CharmArea,
Spell_Fear, Paladin_Fear, Chant_SummonFear, and Prayer_AuraFear. Effects not on this
list—including Confusion—are not removed.

The command reports how many recognized effects were ended. It does not consume Ki.
The action economy remains command-based because CoffeeMud does not expose a native
2014 5e action/turn object.

Validation: changed sources compiled against the CoffeeMud base class tree; the new
eligibility test contains eight assertions; all 34 cumulative test programs pass.
A live server effect-removal test and full clean Ant build remain outstanding.
