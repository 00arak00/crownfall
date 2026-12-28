# Stage 117 — 2024 Evoker

Choose `5E SUBCLASS EVOKER` at Wizard level 3. Characters with the existing Evocation subclass selection use the same features. `5E EVOKER` shows eligible Savant spells, feature unlocks, and Overchannel uses.

- **Evocation Savant, level 3.** Use `5E EVOKER SAVANT <spell ID>` for two mapped level-1 or level-2 Evocation spells. Each newly unlocked slot tier from level 3 slots onward adds one more choice within that tier's limit. Savant spells go into your spellbook outside your research and transcription allowances.
- **Potent Cantrip, level 3.** A missed damaging Wizard cantrip attack or a successful save against a mapped cantrip still deals half damage. Effects that require a hit, such as Ray of Frost's movement penalty and Shocking Grasp's opportunity-attack restriction, require the attack to hit.
- **Sculpt Spells, level 6.** Add `SCULPT:<name>/<name>` before the spell targets. The protected creatures must be visible and part of the target list. Choose up to one creature plus the effective spell level. Protected creatures automatically save and take no damage from the mapped area spells. For example, `5E CAST 3 Spell_Fireball SCULPT:Ally Enemy + Ally`.
- **Empowered Evocation, level 10.** One damage roll per cast adds a positive Intelligence modifier. A shared area roll applies the bonus to all unprotected targets. Separate missiles and rays apply the bonus to one roll. Add `NOEMPOWER` before the spell targets to decline it.
- **Overchannel, level 14.** Add `OVERCHANNEL` before the targets of a mapped damaging Wizard spell. The cast spends a level-1 through level-5 slot and maximizes its damage dice. The first use since a long rest has no backlash. The second deals 2d12 necrotic damage per slot level to the caster, with one additional d12 per slot level for each later use. Backlash ignores resistance and immunity. A long rest resets the count.

The Crownfall cast path now resolves Ray of Frost, Magic Missile, and Fireball, and adds Acid Splash, Thunderwave, Scorching Ray, Shatter, and Cone of Cold. Use `+` to separate area targets. For spells centered at range, the first named creature is the center; native combat distances constrain the rest where known. Magic Missile and Scorching Ray accept one target for every projectile or a separate target assignment per projectile. Area targeting uses named creatures in the room and known combat distances. Object and terrain effects are outside this mapping.

This stage implements the Evoker subclass. Abjurer, Diviner, and Illusionist still need their feature adapters.

[2024 Wizard and Evoker rules](https://www.dndbeyond.com/sources/dnd/br-2024/character-classes#Evoker)
