# Stage 107 — Conditions and damage

- A Crownfall player reduced to 0 HP by damage in initiative falls
  unconscious. Massive damage still causes immediate death. Death saves
  run automatically at the start of the player's turns, and initiative
  advances while they remain unconscious. Damage at 0 HP adds a failure,
  or two on a critical hit. A natural 20 restores 1 HP.
- `5E CONDITIONS` displays temporary HP and death-save state.
  `5E STABILIZE <target>` spends an action on a DC 10 Wisdom (Medicine)
  check, using the Wisdom modifier. Same-room range approximates touch
  when CoffeeMud has no measured distance. Stability leaves the target
  unconscious. Healing or recovery after 1d4 in-game hours wakes them.
- Monk temporary HP use the shared buffer. A larger grant replaces a
  smaller one. Damage consumes the buffer first, and long-rest recovery
  clears it. Actual healing restores HP and resets death saves.
- Rage resists qualifying physical damage from the native weapon and
  general damage paths. Concentration checks use damage after resistance,
  including damage absorbed by temporary HP. Incapacitation ends
  concentration and prevents spending initiative actions or reactions.

Death saves apply to initiative player characters. Monsters and other
native deaths use CoffeeMud's normal death handling. Conditions and
temporary HP are runtime state. Reconnect and restart persistence are
part of the next stage.
