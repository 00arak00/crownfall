package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.Skill;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Base-class Barbarian rules shared by combat, saves, checks, initiative and rests. */
public final class Crownfall5eBarbarian2024
{
    private static final String RELENTLESS="CROWNFALL5E_RELENTLESS_RAGE:";
    private static final String PERSISTENT_USED="CROWNFALL5E_PERSISTENT_RAGE_USED";
    private static final String PERSISTENT_OFF="CROWNFALL5E_PERSISTENT_RAGE_OFF";
    private static final String PRIMAL_SKILL="CROWNFALL5E_PRIMAL_SKILL:";

    private Crownfall5eBarbarian2024() {}

    static int level(final MOB mob)
    {
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        return record.characterClass==Crownfall5eCombat.CoreClass.BARBARIAN?record.level:0;
    }

    static boolean initiativeAdvantage(final MOB mob) { return level(mob)>=7; }

    public static int speedBonus(final MOB mob)
    {
        return level(mob)>=5 && !Crownfall5eActiveFeatures.isWearingHeavyArmor(mob)?10:0;
    }

    public static boolean advantageOnSave(final MOB mob, final SavingThrow save)
    {
        if(save==SavingThrow.DEXTERITY)
            return level(mob)>=2 && !Crownfall5eConditions.incapacitated(mob);
        return save==SavingThrow.STRENGTH && Crownfall5eActiveFeatures.isRaging(mob);
    }

    public static int strengthTotal(final MOB mob, final int total)
    {
        return strengthTotal(level(mob),mob.charStats().getStat(CharStats.STAT_STRENGTH),total);
    }

    static int strengthTotal(final int level, final int score, final int total)
    {
        return level>=18?Math.max(score,total):total;
    }

    public static boolean primalSkill(final MOB mob, final Skill skill)
    {
        return (skill==Skill.ACROBATICS || skill==Skill.INTIMIDATION || skill==Skill.PERCEPTION
            || skill==Skill.STEALTH || skill==Skill.SURVIVAL) && level(mob)>=3 && Crownfall5eActiveFeatures.isRaging(mob);
    }

    public static boolean knowsSkill(final MOB mob, final Skill skill)
    {
        return skill!=null && level(mob)>=3 && mob.findTattoo(PRIMAL_SKILL+skill.name())!=null;
    }

    public static String chooseSkill(final MOB mob, final String name)
    {
        if(level(mob)<3) return "Primal Knowledge requires Barbarian level 3.";
        synchronized(mob)
        {
            final Tattoo existing=Crownfall5eCharacterData.findByName(mob,PRIMAL_SKILL);
            if(existing!=null) return "Your Primal Knowledge proficiency is "+existing.getTattooName().substring(PRIMAL_SKILL.length())+".";
            final String list="Choose ANIMAL_HANDLING, ATHLETICS, INTIMIDATION, NATURE, PERCEPTION, or SURVIVAL.";
            final Skill skill;
            try { skill=Skill.valueOf(name.toUpperCase(java.util.Locale.ROOT).replace(' ','_')); }
            catch(final IllegalArgumentException invalid) { return list; }
            switch(skill)
            {
            case ANIMAL_HANDLING: case ATHLETICS: case INTIMIDATION: case NATURE: case PERCEPTION: case SURVIVAL:
                mob.addTattoo(PRIMAL_SKILL+skill.name());
                return "Primal Knowledge grants proficiency in "+skill.name()+".";
            default: return list;
            }
        }
    }

    static int relentlessDC(final int attempts)
    {
        return 10+5*Math.min(1000,Math.max(0,attempts));
    }

    /** Called under the target's health lock when a previously conscious Barbarian would drop. */
    static int relentlessHP(final MOB mob, final int level)
    {
        if(level<11) return 0;
        final Tattoo old=Crownfall5eCharacterData.findByName(mob,RELENTLESS);
        int attempts=0;
        if(old!=null)
        {
            try { attempts=Math.max(0,Math.min(1000,Integer.parseInt(old.getTattooName().substring(RELENTLESS.length())))); }
            catch(final NumberFormatException ignored) { }
            if(!mob.delTattoo(old.getTattooName())) return 0;
        }
        mob.addTattoo(RELENTLESS+(attempts+1));
        final int dc=relentlessDC(attempts);
        final int total=Crownfall5eSpellcasting.rollSpellSave(mob,SavingThrow.CONSTITUTION,dc);
        final int hp=total>=dc?Math.min(2*level,mob.maxState().getHitPoints()):0;
        mob.tell("Relentless Rage: Constitution "+total+" vs DC "+dc+(hp>0?". You remain standing at "+hp+" HP.":". You fall."));
        return hp;
    }

    static void onInitiative(final MOB mob)
    {
        synchronized(mob)
        {
            final int level=level(mob);
            if(level<15 || mob.findTattoo(PERSISTENT_USED)!=null || mob.findTattoo(PERSISTENT_OFF)!=null) return;
            final int restored=Crownfall5eResourceLedger2024.rest(mob,"Barbarian","Rage",level,Crownfall5eResources2024.Rest.LONG);
            if(restored>0)
            {
                mob.addTattoo(PERSISTENT_USED);
                mob.tell("Persistent Rage restores "+restored+" Rage use(s) when you roll initiative.");
            }
        }
    }

    public static String recovery(final MOB mob, final Boolean enabled)
    {
        synchronized(mob)
        {
            if(level(mob)<15) return "Persistent Rage recovery requires Barbarian level 15.";
            if(Boolean.TRUE.equals(enabled)) mob.delTattoo(PERSISTENT_OFF);
            else if(Boolean.FALSE.equals(enabled)) mob.addTattoo(PERSISTENT_OFF);
            return "Persistent Rage recovery on initiative: "+(mob.findTattoo(PERSISTENT_OFF)==null?"on":"off")
                +". "+(mob.findTattoo(PERSISTENT_USED)==null?"Available.":"Spent until your next long rest.");
        }
    }

    static void rest(final MOB mob, final boolean longRest)
    {
        synchronized(mob.curState())
        {
            final Tattoo old=Crownfall5eCharacterData.findByName(mob,RELENTLESS);
            if(old!=null) mob.delTattoo(old.getTattooName());
        }
        if(longRest) mob.delTattoo(PERSISTENT_USED);
    }
}
