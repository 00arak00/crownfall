# Stage 91 — Restricted Nick integration (2024)
The native weapon attack roll path now attempts an additional held Light weapon attack after a wielded Light weapon attack (hit or miss), if the held weapon has selected Nick mastery. Only opted-in player attack requests, distinct held/wielded melee items with known weapon profiles, adjacent living enemies, and unmounted characters are supported. The secondary attack uses the normal room permission path, a recursion guard and a synchronized per-character six-second gate. Positive ability modifier omitted, negative retained. The current damage adapter shares the Cleave modifier rule; Two-Weapon Fighting style is not implemented. No bonus action is consumed. This is not a full Light property implementation: no ordinary bonus-action Light attack, weapon switching, alternate Nick ordering, ranged/throwing, feat support, or target selection after a killing blow. Automatic activation; rejected attempt spends the window. Existing hit riders remain mixed-edition. Native held-weapon attack handling and scheduling must be tested on the complete server; this source overlay has no dependencies for full compilation.

Isolated test results:
Nick checks passed: 45
Stage 76 checks passed: 21
Stage 78: 16 checks passed

Live smoke test: equip a Shortsword and hold a separate mastered Dagger; attack an adjacent enemy. Verify one additional roll on hit and miss, no extra on repeated attacks in same window, no recursive Extra Attack, no positive ability damage modifier, no extra if mastery is absent or held item is a shield; verify negative modifiers and critical dice. Test room veto, death, and switching weapons. Do not deploy before compiling the whole overlay and verifying native equipment behavior.
