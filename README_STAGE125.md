# Stage 125 — Clockwork Sorcery

Choose `5E SUBCLASS CLOCKWORK SORCERY` at Sorcerer level 3. `5E CLOCKWORK` lists your subclass spells and remaining Restore Balance uses. Use `MANIFEST 1` through `6` to choose a casting manifestation or `MANIFEST 0` to randomize it.

- **Restore Balance.** `5E CLOCKWORK BALANCE [creature]` readies a Reaction for the next advantaged or disadvantaged Crownfall d20 test by that creature. The default is yourself. The target must be visible within a known 60-foot range. Uses equal your Charisma modifier, with a minimum of one, and return on a long rest.
- **Bastion of Law.** `5E CLOCKWORK BASTION <1–5> [creature]` uses a Magic action and one Sorcery Point per ward die. A visible recipient within 30 feet can set their spending with `5E CLOCKWORK ABSORB <0–5>`. The default spends one d8 per damaging hit. A caster can maintain one ward until their next long rest.
- **Trance of Order.** `5E CLOCKWORK TRANCE` uses a Bonus Action for a one-minute trance. Crownfall rolls of 9 or lower are treated as 10, and attacking creatures lose advantage against you. A long rest restores the use, or `TRANCE RESTORE` spends five Sorcery Points.
- **Clockwork Cavalcade.** `5E CLOCKWORK CAVALCADE [creature=HP + creature=HP + room object]` spends a Magic action and distributes up to 100 HP. It repairs wearable or usable room objects and ends mapped spells up to level 6 on the selected subjects. A long rest restores the use, or `CAVALCADE RESTORE` spends seven Sorcery Points.

The spell list uses a Crownfall Aid implementation and native spell adapters, including poison removal for Lesser Restoration, Sanctuary for Protection from Evil and Good, fire resistance for Protection from Energy, and the native golem for Summon Construct. Cavalcade uses room placement and known distances for its area and dispels spells whose levels are recorded or mapped.

[2024 Clockwork Sorcery rules](https://roll20.net/compendium/dnd5e/Subclasses%3AClockwork%20Sorcery?expansion=32231&iframe=true)
