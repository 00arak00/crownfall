# Stage 119 — 2024 Diviner

Choose `5E SUBCLASS DIVINER` at Wizard level 3. Existing Divination choices unlock the same features. `5E DIVINER` lists available dice, Savant choices, and The Third Eye.

- **Divination Savant, level 3.** Use `5E DIVINER SAVANT <spell ID>` for two mapped Wizard Divination spells of level 1 or 2. Each newly unlocked slot tier from level 3 upward grants another choice of a spell at or below that slot level.
- **Portent, level 3.** A completed long rest records two d20 results. Use `5E DIVINER PORTENT <die number> <ATTACK|CHECK|SAVE|ANY> [creature]` before the test. The default target is yourself. Other targets must be visible in the same room. The next matching test uses the recorded number in place of rolling, including when the test has advantage or disadvantage. An ineligible test leaves the declaration ready. Use `5E DIVINER PORTENT CANCEL` to clear it. Portent uses no Reaction and can replace one test per initiative turn or per six-second window outside initiative. Results persist across reconnects. If several Diviners are ready for the same test, the roller's own declaration has priority, followed by room order.
- **Expert Divination, level 6.** A successful Divination cast using a level-2 or higher slot restores one expended slot lower than the paid slot and no higher than level 5. The highest eligible slot is selected by default. Append `RECOVER <slot level>` to choose one.
- **The Third Eye, level 10.** Use `5E DIVINER EYE DARKVISION|COMPREHENSION|SIGHT` as a Bonus Action. Darkvision works within 120 feet where combat range is known, or within the room otherwise. Comprehension lets you read any language handled by CoffeeMud's written-language system. Sight enables `5E CAST FREE Spell_DetectInvisible`, which casts See Invisibility on yourself without spending a slot or preparing the spell. Starting a short or long rest ends the mode. Completing a short or long rest refreshes the feature.
- **Greater Portent, level 14.** A completed long rest replaces the old dice with three new results.

Crownfall-managed attack rolls, checks, and saves use Portent. Native-only rolls outside that rules path use CoffeeMud's own dice. The initial Divination catalog covers Comprehend Languages, Detect Magic, Identify, and See Invisibility. Savant selections use that catalog, and Identify uses CoffeeMud's item identification. See Invisibility uses CoffeeMud's detection behavior for one hour.

[2024 Diviner rules](https://roll20.net/compendium/dnd5e/Subclasses%3ADiviner?expansion=32231)
