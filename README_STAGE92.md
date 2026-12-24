# Stage 92 — 2024 Fighter Tactical Mind and Tactical Shift
Based on Stage 91. Source-only cumulative patch; overlay into a backed-up complete CoffeeMud test installation and run build_and_test.bat (or TESTING_LINUX.sh) from the installed CoffeeMud root.

- `5E CHECK STR 15 TACTICAL` opts in to Tactical Mind (Fighter 2+). On a failed check, roll d10; spend a Second Wind use only if the result succeeds. No bonus action is charged. The shared 2024 ledger is used.
- `5E SECONDWIND SHIFT -2` requests a 10-foot approach; positive steps increase distance. Fighter 5+, shared bonus action and Second Wind pool. Second Wind now also works at full HP. Movement is optional and only supported within isolated reciprocal combat pairs. No native advance/retreat message is emitted, approximating opportunity-attack-free movement. Room visual-message vetoes are respected; if movement becomes unavailable after activation, healing/activation still occurs.
- Uses the inherited 5-foot range mapping, assumed 30-foot speed (20 when slowed), and six-second windows. No room traversal, prone movement, mounted movement, or multi-combatant repositioning is supported. Other speed modifiers and full turn/movement economy remain outstanding.
- Tactical Mind only hooks the explicit 5E CHECK command, not every native skill check. The player chooses the option before the roll; no interactive post-roll prompt.
- 133 pure-rule assertions compiled and passed. MOB-dependent code and live server tests are unverified; full CoffeeMud and dependencies are not included.
- Rules reference: https://www.dndbeyond.com/sources/dnd/br-2024/character-classes (Fighter).
