# Stage 106 — Movement and weapon mastery

- `5E MOVE` shows your remaining movement. `5E MOVE ADVANCE [steps]`
  and `5E MOVE RETREAT [steps]` change range against your current opponent
  in five-foot steps. The baseline is 30 feet per turn. Attacks that
  turn into an approach use movement. Crawling costs ten feet per step,
  and `5E STAND` spends half your current Speed.
- `5E DASH` adds movement equal to your Speed. `5E DISENGAGE` protects
  your movement from opportunity attacks until your turn ends. Both
  spend an action. Rogues can use `5E CUNNING DASH` and
  `5E CUNNING DISENGAGE` with their bonus action. Monk movement options
  use `5E FOCUS PATIENT` and `5E FOCUS STEP`.
- In initiative, stepping out of a visible enemy's melee reach can
  trigger one melee attack before you move. It spends that enemy's
  reaction, even on a miss. You can reserve your reaction for something
  else with `5E OPPORTUNITY OFF`. Standard room exits can provoke, as
  can retreating within a room. Weapon Push, teleportation, and falling
  bypass this trigger.
- Cleave and Nick use the explicit Attack turn. Sap and Slow end at the
  start of the user's next turn, while Vex can last through the end of
  that turn. Graze, Push, and Topple continue to resolve through the
  weapon hit and damage pipeline. Shocking Grasp blocks opportunity
  attacks until the target's next turn.

Crownfall uses known CoffeeMud combat distances. It requires an active
opponent for in-room movement and a known distance before checking reach.
An exit uses one movement step and ends your participation in that room's
initiative. Push still requires an unambiguous combat pair and a known
eligible size. Full grid positioning, terrain costs, and mounted movement
are outside this adapter.
