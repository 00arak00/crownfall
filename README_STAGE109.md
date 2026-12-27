# Stage 109 — Barbarian and Fighter

- Rage lasts through the end of the Barbarian's next initiative turn.
  During that next turn, attacking, forcing a mapped Topple save, or
  spending the bonus action on `5E RAGE EXTEND` extends it. Outside
  initiative, Rage uses the existing six-second windows. Rage blocks
  spellcasting, ends concentration, and supports Strength attacks, checks,
  and saves. `5E RAGE STATUS` shows whether it is active.
- Barbarian Fast Movement adds 10 feet without heavy armor, Feral
  Instinct grants initiative advantage, and `5E RAGE POUNCE ADVANCE|RETREAT
  <steps>` moves within the current room as part of entering Rage.
  Reckless Attack, Hamstring Blow, and Sundering Blow use initiative
  boundaries. Danger Sense applies to mapped Dexterity saves.
- Relentless Rage automatically attempts a Constitution save against a
  fall to 0 HP that would allow survival. Failure is handled normally.
  On success, HP become twice Barbarian level, capped by maximum HP.
  The DC starts at 10, increases by five per attempt, and resets on a rest.
- Persistent Rage can restore expended uses on initiative once per long
  rest. It is automatic by default and can be managed with
  `5E RAGE RECOVERY [ON|OFF]`. `5E PRIMALSKILL <skill>` records the
  Primal Knowledge proficiency. Add `PRIMAL` to a qualifying `5E CHECK`
  to use Strength while raging. Indomitable Might applies its Strength
  score floor, and Primal Champion uses a cap of 25. Existing applied
  capstone increases are retained.
- Fighter Indomitable adds Fighter level to the reroll. `5E INDOMITABLE ON`
  opts into using it on failed mapped live saves, and manual
  `5E SAVE ... INDOMITABLE` also works. Studied Attacks tracks a missed
  attack by target and grants advantage on the next attack before the
  end of the Fighter's next turn.
- Saved Fighting Style choices load by name. Supported feats are Archery,
  Defense, Dueling, and Great Weapon Fighting. `5E STYLE REPLACE <style>`
  replaces the primary Fighter choice after a level gain. An existing
  choice without a recorded selection level can be replaced once at
  level 2 or above.

Subclass features and the wider feat catalog remain separate roadmap stages.
