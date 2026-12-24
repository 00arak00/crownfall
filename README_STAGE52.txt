CROWNFALL 5E — STAGE 52: MONK EMPTY BODY

New command: `5E EMPTYBODY`
Eligibility: Monk level 18 or higher.
Cost: 4 Ki.

The command checks the Monk's saved 5e class/level and available Ki, then invokes
CoffeeMud's native `Spell_Invisibility` ability on the Monk. Ki is deducted only
after the native ability successfully invokes. If the Ki deduction unexpectedly
fails, the newly applied invisibility effect is cancelled.

The combat damage hook also halves the next incoming weapon-damage event while
the Empty Body marker is active (rounding down), then consumes that marker. This
is intentionally a narrow adapter, not full 5e Empty Body: CoffeeMud's native
invisibility duration is retained, resistance currently covers only one weapon
damage event, and the adapter does not intercept spell, environmental, or other
non-weapon damage. The exact 5e one-minute duration and resistance to all non-force
damage remain unimplemented. A long rest clears the marker and removes the native
invisibility effect if it was still associated with the marker.

Validation: changed Java sources compiled against the CoffeeMud base class tree.
The new test contains eleven assertions. All 35 cumulative test programs passed.
Full clean Ant build and live server/invisibility/damage tests remain outstanding.
See CHANGELOG_STAGE52.txt.
