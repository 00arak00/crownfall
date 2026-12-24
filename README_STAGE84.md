# Stage 84 — 2024 Rage and Second Wind timing

Source-level gameplay changes relative to Stage 83:
- Rage activation and Second Wind share a one-bonus-action-per-round gate, under the MOB monitor. Failed validation does not spend a resource or bonus action.
- Rage no longer treats an old persistent tattoo as an indefinite active effect. A transient state expires after the next round unless maintained by an attack roll or `5E RAGE EXTEND`. The live weapon attack hook runs before the hit roll, including misses. Repeated attacks do not stack extensions in a round. Both completed test rests clear Rage.
- A maximum of 100 six-second rounds applies, and the level-15 Persistent Rage duration does not require periodic extensions. The native sleeping/dead flags approximate unconsciousness; `isAliveAwakeMobile` approximates incapacitation for lower levels. Heavy armor ends Rage when checked. The old resource ledger is preserved.
- Rebuilt cumulative test manifests (115 Java source files, 62 test programs). Removed all 116 inherited compiled `.class` files, each of which has a matching source, to avoid installing stale bytecode.

Rules reference: 2024 D&D Free Rules, Barbarian class (Rage/Persistent Rage) and Fighter class (Second Wind), https://www.dndbeyond.com/sources/dnd/br-2024/character-classes .

## Deliberate approximations and limits
The adapter uses server-wide monotonic six-second windows, not a real per-character 5e initiative/turn scheduler. A window boundary can shorten a nominal round. The shared bonus-action gate currently covers only Rage activation, explicit maintenance and Second Wind. State is in memory (weakly keyed by MOB), not persistent across server restarts, and the condition checks are polling/lazy rather than immediate condition events. Save-forcing extensions, spell concentration/casting restrictions, full Strength-based attack coverage, Strength checks/saves, Persistent Rage initiative recovery, Tactical Mind/Tactical Shift and other bonus actions remain incomplete. Existing `5E RAGE OFF` is retained as a MUD convenience. Legacy Brutal Critical and other 2014 runtime rules remain. This is not a complete 2024 conversion.

## Smoke checks on a full server
- Low-level Barbarian: inspect resources, activate, confirm exactly one use spent. Wait two approximate rounds without attacking and confirm Rage damage/resistance stop. Repeat with attacks in successive rounds; misses should maintain Rage too. Use EXTEND during the following window without a new Rage charge. Equip heavy armor and confirm Rage ends when checked. Verify level 15 duration and sleep termination.
- Injured Fighter: use SECONDWIND, confirm healing and exactly one resource charge; repeat within the same six-second window (blocked), then after the next window (allowed if injured and uses remain). At full health no use is spent. Test short/long rest via the existing SysOp adapter.
- Check that old active Rage tattoos do not confer resistance after restart.

Verification: new pure action-timing tests compiled with Java 8 target and passed 30 assertions. Complete CoffeeMud server dependencies are not in the input ZIP; the modified live adapters and full test suite have not been compiled or run against a complete server. Build/test scripts are provided but require a full installation.
