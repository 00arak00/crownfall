CROWNFALL 5E — STAGE 57: CLERIC DIVINE INTERVENTION

2014 5e feature: Cleric level 10 Divine Intervention.

Command:
  5E DIVINE

Eligibility and resolution:
- Available to Clerics at level 10 and higher.
- At Cleric levels 10–19, roll percentile dice; the intervention succeeds when
  the result is equal to or lower than the Cleric's level.
- At Cleric level 20, the intervention succeeds automatically.
- A failed attempt can be tried again after a long rest.
- After a successful intervention, the feature is unavailable for 7 in-game
  days, even if the character completes a long rest during that period.
- The cooldown uses CoffeeMud's local calendar for the character and is stored
  persistently as a MOB tattoo.

Important adjudication boundary:
A successful Divine Intervention is not a predetermined spell. The 2014 feature
leaves the exact intervention to the DM. This adapter records the successful
request and explicitly tells the player that a DM/SysOp must adjudicate it. It
does not invent a spell, healing effect, resurrection, or other miracle. A
server-side DM workflow/notification and automated miracle effects are not yet
implemented.

Testing:
- 21 focused deterministic Divine Intervention assertions passed.
- All 40 cumulative test programs passed.
- The full cumulative Linux script compiled changed Java sources and ran all
  tests against a separate full CoffeeMud source/class tree.
- Linux shell syntax check passed.
- Full clean Ant build and live server/multiplayer testing remain outstanding.

This is a cumulative CoffeeMud patch package, not a standalone server. Back up
your server before applying patches. See CHANGELOG_STAGE57.txt.
