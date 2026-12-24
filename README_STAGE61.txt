CROWNFALL 5E — STAGE 61: WIZARD CAPSTONES

Implemented 2014 Wizard capstone rules:
- Spell Mastery at Wizard level 18: select one 1st-level and one 2nd-level spell recorded in the Wizard spellbook. Both are treated as always prepared and may be cast at their lowest level without expending a 5e spell slot.
- Signature Spells at Wizard level 20: select two distinct 3rd-level spells recorded in the spellbook. Both are treated as always prepared; each may be cast once without a slot between rests.
- Signature Spell uses refresh on short and long rests. A use is marked only after the native CoffeeMud ability successfully invokes.
- Added 5E MASTERY, 5E SIGNATURE, and 5E WIZARD FEATURES. Selection is an explicit DM-awarded spellbook choice; the commands do not grant spells.
- Integrated free-cast handling into 5E CAST while retaining normal slot expenditure for other casts.

Limitations:
- Existing native CoffeeMud mana costs still apply; free means no Crownfall 5e spell-slot expenditure.
- The existing spell catalog is intentionally small. A Wizard can only choose spells currently mapped and recorded in their spellbook.
- The existing REST command remains SysOp-only/test-only; a live natural rest event is not implemented.
- Full clean Ant build and live multiplayer testing remain outstanding.

Testing:
- Added 13 engine-neutral assertions for unlock levels and legal/illegal spell-choice pairs.
- Cumulative script now includes 43 test programs.
- Run TESTING_LINUX.sh or the Windows equivalent in the CoffeeMud root to compile and execute the cumulative suite.

This is a cumulative CoffeeMud patch package, not a standalone server. Back up production files before applying.
