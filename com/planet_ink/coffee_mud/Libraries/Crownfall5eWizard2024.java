package com.planet_ink.coffee_mud.Libraries;

import java.util.EnumSet;
import java.util.Enumeration;
import com.planet_ink.coffee_mud.Items.interfaces.Armor;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Shield;
import com.planet_ink.coffee_mud.Items.interfaces.Wearable;
import java.util.Locale;
import java.util.List;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.CoreClass;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.Skill;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Wizard skill choices and the Arcane Recovery rest rule. */
public final class Crownfall5eWizard2024
{
    static final String RECOVERY="Arcane Recovery";
    static final String WIZARD="WIZARD";
    private static final String PROFICIENCY="CROWNFALL2024_WIZARD_SKILL:";
    private static final String SCHOLAR="CROWNFALL2024_WIZARD_SCHOLAR:";
    private static final EnumSet<Skill> SCHOLAR_SKILLS=EnumSet.of(
        Skill.ARCANA,Skill.HISTORY,Skill.INVESTIGATION,Skill.MEDICINE,Skill.NATURE,Skill.RELIGION);
    private static final EnumSet<Skill> CLASS_SKILLS=EnumSet.copyOf(SCHOLAR_SKILLS);

    static { CLASS_SKILLS.add(Skill.INSIGHT); }

    private Crownfall5eWizard2024() {}

    static int level(final MOB mob)
    {
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        return record.characterClass==CoreClass.WIZARD?record.level:0;
    }

    public static boolean armorBlocksSpells(final MOB mob)
    {
        if(level(mob)==0) return false;
        for(final Enumeration<Item> items=mob.items();items.hasMoreElements();)
        {
            final Item item=items.nextElement();
            if(item instanceof Shield && item.amWearingAt(Wearable.WORN_HELD)) return true;
            if(item instanceof Armor && item.amWearingAt(Wearable.WORN_TORSO)
                && Crownfall5eCombat.armorProfileForID(item.ID())!=null) return true;
        }
        return false;
    }

    public static String chooseSkill(final MOB mob, final String input, final boolean scholar)
    {
        final Skill skill;
        try { skill=Skill.valueOf(input.toUpperCase(Locale.ROOT)); }
        catch(final IllegalArgumentException badSkill) { return "Choose a Wizard skill from "+CLASS_SKILLS+"."; }
        synchronized(mob)
        {
            final int level=level(mob);
            if(level<1) return "Choose the Wizard class first.";
            if(mob.isInCombat() || Crownfall5eInitiative.enrolled(mob)) return "Choose your Wizard skills outside combat.";
            if(scholar)
            {
                if(level<2) return "Scholar unlocks at Wizard level 2.";
                if(!SCHOLAR_SKILLS.contains(skill) || !proficient(mob,skill))
                    return "Scholar requires proficiency in one of "+SCHOLAR_SKILLS+".";
                if(Crownfall5eCharacterData.findByName(mob,SCHOLAR)!=null) return "You already chose your Scholar expertise.";
                mob.addTattoo(SCHOLAR+skill.name());
                return "Scholar grants Expertise in "+skill.name()+".";
            }
            if(!CLASS_SKILLS.contains(skill)) return "Choose a Wizard class skill from "+CLASS_SKILLS+".";
            if(proficient(mob,skill)) return "You are already proficient in "+skill.name()+".";
            if(training(mob).size()>=2) return "You already chose your two Wizard class skills.";
            mob.addTattoo(PROFICIENCY+skill.name());
            return "You gain proficiency in "+skill.name()+".";
        }
    }

    private static EnumSet<Skill> training(final MOB mob)
    {
        final EnumSet<Skill> choices=EnumSet.noneOf(Skill.class);
        for(final Skill skill:CLASS_SKILLS)
            if(mob.findTattoo(PROFICIENCY+skill.name())!=null) choices.add(skill);
        return choices;
    }

    public static boolean proficient(final MOB mob, final Skill skill)
    {
        return skill!=null && CLASS_SKILLS.contains(skill) && mob.findTattoo(PROFICIENCY+skill.name())!=null && level(mob)>0;
    }

    public static boolean expertise(final MOB mob, final Skill skill)
    {
        return skill!=null && mob.findTattoo(SCHOLAR+skill.name())!=null && proficient(mob,skill) && level(mob)>=2;
    }

    public static String status(final MOB mob, final int level)
    {
        final StringBuilder result=new StringBuilder("Wizard class skills: ").append(training(mob)).append(". Scholar: ");
        Skill chosen=null;
        for(final Skill skill:SCHOLAR_SKILLS)
            if(expertise(mob,skill)) { chosen=skill; break; }
        result.append(level<2?"unlocks at level 2":chosen==null?"choose a proficient skill":chosen.name());
        result.append(".\nArcane Recovery: ").append(recoveryUses(mob,level))
            .append("/1 use. Slot-level budget ").append(recoveryBudget(level)).append(".");
        return result.toString();
    }

    static int recoveryBudget(final int level) { return (level+1)/2; }

    private static int recoveryUses(final MOB mob, final int level)
    {
        return Crownfall5eResourceLedger2024.current(mob,WIZARD,RECOVERY,level);
    }

    static int[] validateRecovery(final MOB mob, final CoreClass cls, final int level, final List<String> picks)
    {
        if(cls!=CoreClass.WIZARD) throw new IllegalArgumentException("Arcane Recovery requires a Wizard.");
        if(recoveryUses(mob,level)==0) throw new IllegalArgumentException("Arcane Recovery is spent until you finish a long rest.");
        final int[] requested=new int[5];
        int cost=0;
        for(final String pick:picks)
        {
            if(!pick.matches("[1-5]")) throw new IllegalArgumentException("Recover expended spell slots of levels 1 through 5.");
            final int slot=Integer.parseInt(pick);
            requested[slot-1]++;
            cost+=slot;
            if(cost>recoveryBudget(level))
                throw new IllegalArgumentException("Your Arcane Recovery slot-level budget is "+recoveryBudget(level)+".");
        }
        if(cost==0) throw new IllegalArgumentException("Choose one or more spell slot levels for Arcane Recovery.");
        final List<Crownfall5eSpellSlots.Slot> balances=Crownfall5eSpellSlots.load(mob,WIZARD,level);
        for(int i=0;i<requested.length;i++)
            if(requested[i]>0 && (i>=balances.size() || requested[i]>balances.get(i).maximum-balances.get(i).current))
                throw new IllegalArgumentException("You do not have enough expended level "+(i+1)+" spell slots.");
        return requested;
    }

    static void recover(final MOB mob, final CoreClass cls, final int level, final List<String> picks)
    {
        synchronized(mob)
        {
            final int[] requested=validateRecovery(mob,cls,level,picks);
            if(!Crownfall5eSpellSlots.recoverWizardSlots(mob,level,requested))
                throw new IllegalStateException("Arcane Recovery could not update your spell slots.");
            if(!Crownfall5eResourceLedger2024.spend(mob,WIZARD,RECOVERY,level,1))
                throw new IllegalStateException("Arcane Recovery could not record its use.");
        }
    }

    static void onLongRest(final MOB mob, final int level)
    {
        Crownfall5eResourceLedger2024.rest(mob,WIZARD,RECOVERY,level,Crownfall5eResources2024.Rest.LONG);
    }
}
