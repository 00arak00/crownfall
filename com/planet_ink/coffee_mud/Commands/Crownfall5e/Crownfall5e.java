package com.planet_ink.coffee_mud.Commands.Crownfall5e;

import java.io.IOException;
import java.util.List;

import com.planet_ink.coffee_mud.Commands.StdCommand;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCharacterData;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCharacterData.Record;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.core.CMSecurity;

/** Player-facing command shell for the Crownfall 5e rules layer. */
public class Crownfall5e extends StdCommand
{
    private final String[] access = I(new String[] { "5E", "CROWN5E" });

    @Override
    public String[] getAccessWords()
    {
        return access;
    }

    @Override
    public boolean execute(final MOB mob, final List<String> commands, final int metaFlags)
        throws IOException
    {
        if(mob == null)
            return false;
        if(mob.isMonster())
        {
            mob.tell("This command is for player characters.");
            return false;
        }

        final String sub = (commands.size() > 1) ? commands.get(1).toUpperCase() : "SHEET";
        if(sub.equals("HELP") || sub.equals("?"))
        {
            mob.tell("Crownfall 5e commands:\n"
                + "  5E SHEET              Show your 5e character sheet\n"
                + "  5E CLASS <class>      Choose your core 5e class (once)\n"
                + "  5E XP                 Show your 5e XP and level\n"
                + "  5E AWARD <amount>     Award 5e XP to yourself (SysOp only)\n"
                + "Classes: Barbarian, Bard, Cleric, Druid, Fighter, Monk, Paladin, Ranger, Rogue, Sorcerer, Warlock, Wizard.");
            return false;
        }
        if(sub.equals("CLASS"))
        {
            if(commands.size() < 3)
            {
                mob.tell("Choose a class: BARBARIAN, BARD, CLERIC, DRUID, FIGHTER, MONK, PALADIN, RANGER, ROGUE, SORCERER, WARLOCK, or WIZARD.");
                return false;
            }
            final Record current = Crownfall5eCharacterData.load(mob);
            if(current.characterClass != null)
            {
                mob.tell("Your 5e class is already " + current.characterClass.name() + ". Class changes are not enabled.");
                return false;
            }
            final Crownfall5eCombat.CoreClass chosen = Crownfall5eCombat.coreClass(commands.get(2));
            if(chosen == null)
            {
                mob.tell("Unknown 5e class. Use 5E HELP to see the twelve core classes.");
                return false;
            }
            Crownfall5eCharacterData.save(mob, chosen, 0L);
            mob.tell("Your Crownfall 5e class is now " + chosen.name() + ". You are level 1 with 0 5e XP.");
            mob.tell("Your class choice is saved with your character. This does not change your native CoffeeMud class or level.");
            return false;
        }
        if(sub.equals("AWARD"))
        {
            if(!CMSecurity.isASysOp(mob))
            {
                mob.tell("Only a SysOp can award Crownfall 5e XP.");
                return false;
            }
            if(commands.size() < 3)
            {
                mob.tell("Usage: 5E AWARD <positive amount>");
                return false;
            }
            final long amount;
            try
            {
                amount = Long.parseLong(commands.get(2));
            }
            catch(final NumberFormatException e)
            {
                mob.tell("XP amount must be a whole number.");
                return false;
            }
            if(amount <= 0L)
            {
                mob.tell("XP award must be greater than zero.");
                return false;
            }
            try
            {
                final int gained = Crownfall5eCharacterData.awardExperience(mob, amount);
                final Record updated = Crownfall5eCharacterData.load(mob);
                mob.tell("Awarded " + amount + " Crownfall 5e XP. Total: " + updated.experience + ". Level: " + updated.level + ".");
                if(gained > 0)
                    mob.tell("You crossed " + gained + " level threshold(s). Level-up HP and class features are not yet automatically applied.");
            }
            catch(final IllegalStateException e)
            {
                mob.tell("Choose your 5e class first with: 5E CLASS <class>");
            }
            return false;
        }
        if(sub.equals("XP"))
        {
            final Record record = Crownfall5eCharacterData.load(mob);
            if(record.characterClass == null)
                mob.tell("You have not chosen a Crownfall 5e class. Use: 5E CLASS <class>");
            else if(record.level >= 20)
                mob.tell("Crownfall 5e: " + record.characterClass.name() + ", level 20 (maximum), "
                    + record.experience + " XP.");
            else
                mob.tell("Crownfall 5e: " + record.characterClass.name() + ", level " + record.level
                    + ", " + record.experience + " XP. Next level at "
                    + Crownfall5eCombat.xpForLevel(record.level + 1) + " XP.");
            return false;
        }
        if(sub.equals("SHEET") || sub.equals("STATUS"))
        {
            showSheet(mob);
            return false;
        }
        mob.tell("Unknown 5e subcommand. Use 5E HELP.");
        return false;
    }

    private void showSheet(final MOB mob)
    {
        final Record record = Crownfall5eCharacterData.load(mob);
        if(record.characterClass == null)
        {
            mob.tell("You have not created a Crownfall 5e character yet. Choose a class with: 5E CLASS <class>");
            return;
        }
        final int str = mob.charStats().getStat(CharStats.STAT_STRENGTH);
        final int dex = mob.charStats().getStat(CharStats.STAT_DEXTERITY);
        final int con = mob.charStats().getStat(CharStats.STAT_CONSTITUTION);
        final int intel = mob.charStats().getStat(CharStats.STAT_INTELLIGENCE);
        final int wis = mob.charStats().getStat(CharStats.STAT_WISDOM);
        final int cha = mob.charStats().getStat(CharStats.STAT_CHARISMA);
        final int hp = Crownfall5eCombat.maximumHitPoints(record.characterClass.name(), record.level, con);
        final StringBuilder out = new StringBuilder();
        out.append("^H--- CROWNFALL 5E CHARACTER SHEET ---^N\n");
        out.append("Class: ").append(record.characterClass.name()).append("\n");
        out.append("Level: ").append(record.level).append(" / 20\n");
        out.append("Experience: ").append(record.experience).append(" XP\n");
        out.append("Proficiency bonus: +").append(Crownfall5eCombat.proficiencyBonus(record.level)).append("\n");
        out.append("Hit die: d").append(record.characterClass.hitDie).append("\n");
        out.append("5e fixed-average HP estimate: ").append(hp).append("\n");
        out.append("Ability scores (CoffeeMud current stats):\n");
        appendAbility(out, "STR", str);
        appendAbility(out, "DEX", dex);
        appendAbility(out, "CON", con);
        appendAbility(out, "INT", intel);
        appendAbility(out, "WIS", wis);
        appendAbility(out, "CHA", cha);
        out.append("^H------------------------------------^N\n");
        out.append("Note: HP is an estimate only; native CoffeeMud HP/level are not changed yet.");
        mob.tell(out.toString());
    }

    private void appendAbility(final StringBuilder out, final String label, final int score)
    {
        final int mod = Crownfall5eCombat.abilityModifier(score);
        out.append("  ").append(label).append(" ").append(score).append(" (")
            .append(mod >= 0 ? "+" : "").append(mod).append(")\n");
    }

    @Override
    public boolean canBeOrdered()
    {
        return false;
    }
}
