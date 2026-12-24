CROWNFALL 5E — STAGE 54: ROGUE STROKE OF LUCK

2014 5e feature: Stroke of Luck, Rogue level 20.

This stage implements both uses of the Rogue capstone:

1. Attack conversion. `5E STROKE ATTACK` arms the feature. The next attack
   roll that would miss is converted into a hit. A successful attack does not
   consume the feature and leaves the attack conversion armed. A natural 1 can
   also be converted, as the feature changes a miss into a hit rather than
   changing the die to a critical result. `5E STROKE OFF` cancels the armed
   attack conversion without spending the use.
2. Ability-check conversion. Add `STROKE` to a `5E CHECK` command. If the
   ability check fails and the Rogue is level 20 with the feature available,
   the d20 is treated as a natural 20 and the use is spent. Successful checks
   do not spend it.

The feature has one use and recovers on a short or long rest. The used state
and attack-ready state are stored as MOB tattoos. The rest command currently
remains the SysOp-only test rest adapter; it now resets Stroke of Luck for both
rest types.

Combat integration: the shared 5e hit resolver checks an armed Stroke of Luck
when a roll misses, including a natural 1. The feature is only available to a
level-20 Rogue. It does not create a critical hit; it only changes the miss to
an ordinary hit. Attack conversion uses the current CoffeeMud target/weapon
attack event as the relevant attack. No action is taken if the attack hits.

Validation: the changed combat/command/library sources compile against the
CoffeeMud base class tree. The new rule test contains twelve assertions. The
cumulative Linux test script now includes 37 test programs. A clean Ant build
and live multiplayer tests remain outstanding.
See CHANGELOG_STAGE54.txt.
