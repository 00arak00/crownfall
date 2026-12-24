CROWNFALL 5E — STAGE 58: PALADIN CLEANSING TOUCH

2014 5e feature: Paladin level 14 Cleansing Touch.

Commands:
  5E CLEANSE STATUS
  5E CLEANSE <ability ID>
  5E CLEANSE <same-room grouped ally> <ability ID>

Rules implemented:
- Available to Paladins at 5e level 14 and higher.
- Uses per long rest equal the Paladin's Charisma modifier, minimum one.
- Can end one active spell-like CoffeeMud effect on the Paladin or a grouped
  ally in the same room.
- Native spell, prayer, and druid chant effects are accepted as spell adapters.
- Skills, properties, and unrelated non-spell effects are rejected.
- The requested effect must exist and successfully unInvoke before the use is
  retained; if the native effect refuses to end, the use is refunded.
- Uses are stored in the existing persistent feature-resource tattoo ledger
  and recover on long rest.

Usage examples:
  5E CLEANSE Spell_Charm
  5E CLEANSE Mara Venn Spell_Poison

Limitations:
- Same-room grouped membership is used as the willing/adjacent ally proxy; the
  CoffeeMud room model does not establish 5e touch distance or consent state.
- The user must supply the native CoffeeMud ability ID. The adapter does not
  guess which effects are harmful, because 5e Cleansing Touch may end any spell.
- This ends a selected native spell/prayer/chant effect; it does not remove
  properties, skills, diseases, poisons, or other non-spell effects.
- This is a live command adapter. Full live server and multiplayer testing are
  still required.

Testing:
- 18 focused deterministic assertions passed, including class/level gating,
  Charisma-based use counts, allowed effect categories, and resource unlock and
  recovery profile.
- All 41 cumulative test programs passed using the full cumulative Linux test
  script against a separate CoffeeMud source/class tree.
- Changed Java sources compiled successfully against the CoffeeMud base classes.
- Linux shell syntax and ZIP integrity checks passed.
- Full clean Ant build and live server/multiplayer testing remain outstanding.

This is a cumulative CoffeeMud patch package, not a standalone server. Back up
production files before applying. See CHANGELOG_STAGE58.txt.
