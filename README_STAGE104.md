# Stage 104 — Initiative and combat turns

- `5E INITIATIVE <opponent>` starts initiative against a nearby opponent
  or joins their existing encounter at the start of the next round.
  `5E INITIATIVE` shows the round, current turn, and initiative order.
- Each combatant rolls a d20 and adds their Dexterity modifier. Higher
  totals go first. Ties follow enrollment order. The order carries across
  rounds, with one active encounter per room.
- On your turn, use `ATTACK <opponent>` to make a native attack and
  `5E END TURN` to hand off. Automatic swings are suspended in initiative.
  NPCs take an attack attempt on their combat tick and advance the turn.
- Attacks and spellcasts check turn ownership. Pact Magic and Divine Smite
  share the one-slot-per-turn limit with other slotted spells. Outside
  initiative, native combat and the six-second slot window still apply.
- Leaving the room, disconnecting, or dying removes a combatant.
  `5E INITIATIVE LEAVE` also leaves initiative once out of native combat.
  The encounter ends when fewer than two combatants remain.

Full action, bonus action, reaction, and movement budgets are later stages.
