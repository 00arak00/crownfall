# Stage 108 — Timed rests and saved character state

- `5E REST SHORT` takes one in-game hour. Add `DICE <count>` to spend
  available Hit Point Dice on completion, up to the amount needed to heal.
  `5E REST LONG` takes eight in-game hours, restores HP and Hit Point
  Dice, and starts a 16-in-game-hour cooldown before the next long rest.
  The server's `MILLISPERMUDHOUR` setting sets the real-time duration.
- `5E REST STATUS` shows the timer and available Hit Point Dice.
  `5E REST CANCEL` abandons the rest. Damage, combat, leveled spells,
  rituals, or leaving the room interrupt a rest. An interrupted short
  rest gives no recovery. An interrupted long rest can be continued
  with `5E REST RESUME` and takes one extra game hour per interruption.
  A long rest that reaches one hour before its first qualifying interruption
  grants short-rest resource recovery once.
- Queue eligible spell swaps after `SWAP <old ID> <new ID>`. They apply
  when the requested rest completes. Put `DICE <count>` before `SWAP`
  when using both on a short rest.
- Pending rests, queued swaps, Hit Point Dice, cooldowns, HP, temporary
  HP, and death-save or stability state use CoffeeMud's player saves.
  An active rest in the saved room counts offline time and resolves on
  a player tick after login. A paused rest waits for `RESUME`.

Remaining in a permanent room represents downtime. CoffeeMud room changes
interrupt immediately, and the rest timer does not track sleep separately.
Timed rest recovery uses the supported class and spell rules. Native
initiative and active concentration end at logout.
