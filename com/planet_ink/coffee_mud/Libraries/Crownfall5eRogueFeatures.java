package com.planet_ink.coffee_mud.Libraries;

import java.util.Vector;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Commands.interfaces.Command;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;

/** Rogue features for the 2024 5e adapter. Tick-based reaction timing is an explicit CoffeeMud approximation. */
public final class Crownfall5eRogueFeatures
{
    private static final String UNCANNY_USED="CROWNfall5E_UNCANNY_DODGE_USED:";

    private Crownfall5eRogueFeatures() {}

    public static boolean isRogueAtLeast(final MOB mob, final int minimumLevel)
    {
        if(mob==null) return false;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        return (r.characterClass==Crownfall5eCombat.CoreClass.ROGUE)&&(r.level>=minimumLevel);
    }

    /** Slippery Mind grants Wisdom and Charisma saving-throw proficiency at Rogue 15. */
    public static boolean hasSlipperyMind(final String classID, final int level,
                                          final Crownfall5eCombat.SavingThrow save)
    {
        return (classID!=null) && classID.equalsIgnoreCase("ROGUE") && (level>=15)
            && (save==Crownfall5eCombat.SavingThrow.WISDOM || save==Crownfall5eCombat.SavingThrow.CHARISMA);
    }

    public static boolean hasReliableTalent(final String classID, final int level)
    {
        return isRogueAtLeastLevel(classID,level,7);
    }

    /** Elusive: attacks cannot gain advantage against a non-incapacitated Rogue 18+. */
    public static boolean hasElusive(final String classID, final int level)
    {
        return isRogueAtLeastLevel(classID,level,18);
    }

    /** Pure rules predicate; callers determine incapacitation from the native status system. */
    public static boolean suppressesAttackAdvantage(final String classID, final int level,
                                                    final boolean incapacitated)
    {
        return hasElusive(classID,level) && !incapacitated;
    }

    /** Apply Elusive to an already-established source of attack advantage. */
    public static boolean attackAdvantageAllowed(final boolean sourceAdvantage,
                                                 final String classID, final int level,
                                                 final boolean incapacitated)
    {
        return sourceAdvantage && !suppressesAttackAdvantage(classID,level,incapacitated);
    }

    /** Resolve the defender's Elusive state using CoffeeMud's alive/awake/mobile status. */
    public static boolean suppressesAttackAdvantage(final MOB defender)
    {
        if(!isRogueAtLeast(defender,18)) return false;
        if((defender.amDead()) || defender.amDestroyed()) return false;
        return !Crownfall5eConditions.incapacitated(defender) && CMLib.flags().isAliveAwakeMobile(defender,true);
    }

    /** Reliable Talent applies only to a check in which the Rogue is proficient. */
    public static int reliableTalentDie(final int natural, final boolean proficient,
                                        final String classID, final int level)
    {
        if((natural<1)||(natural>20)) throw new IllegalArgumentException("d20 must be 1..20");
        return (proficient && hasReliableTalent(classID,level)) ? Math.max(10,natural) : natural;
    }

    /** Apply Reliable Talent to each die before advantage/disadvantage selects one. */
    public static int resolveReliableTalentRoll(final int first, final int second,
                                                 final boolean advantage, final boolean disadvantage,
                                                 final boolean proficient, final String classID,
                                                 final int level)
    {
        final int a=reliableTalentDie(first,proficient,classID,level);
        if((advantage==disadvantage)||(second<1)) return a;
        final int b=reliableTalentDie(second,proficient,classID,level);
        return advantage?Math.max(a,b):Math.min(a,b);
    }

    private static boolean isRogueAtLeastLevel(final String classID, final int level, final int minimum)
    {
        return (classID!=null) && classID.equalsIgnoreCase("ROGUE") && (level>=minimum);
    }

    /** 5e Uncanny Dodge halves one visible attack's damage per CoffeeMud MOB tick. */
    public static boolean uncannyDodgeEligible(final boolean rogueLevelFive,
                                                final boolean attackerVisible,
                                                final boolean alreadyUsedThisTick,
                                                final int damage)
    {
        return rogueLevelFive && attackerVisible && (!alreadyUsedThisTick) && (damage>0);
    }

    public static int halveDamage(final int damage)
    {
        return Math.max(0,damage)/2;
    }

    /** Returns damage after Uncanny Dodge, or the original damage if not eligible. */
    public static int applyUncannyDodge(final MOB defender, final MOB attacker, final int damage)
    {
        if((defender==null)||(attacker==null)||(damage<=0)||(defender==attacker)) return damage;
        if(!isRogueAtLeast(defender,5) || Crownfall5eConditions.incapacitated(defender)) return damage;
        if(!CMLib.flags().canBeSeenBy(attacker,defender)) return damage;
        if(Crownfall5eInitiative.enrolled(defender))
        {
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(defender,Crownfall5eInitiative.Cost.REACTION,false))
            {
                if(use==null || !use.managed()) return damage;
                use.spend();
                defender.tell("You use Uncanny Dodge to halve the attack's damage.");
                return halveDamage(damage);
            }
        }
        synchronized(defender)
        {
        final String tick=String.valueOf(defender.lastTickedDateTime());
        final Tattoo used=Crownfall5eCharacterData.findByName(defender,UNCANNY_USED);
        if((used!=null)&&(used.getTattooName().substring(UNCANNY_USED.length()).equals(tick)))
            return damage;
        Tattoo old=Crownfall5eCharacterData.findByName(defender,UNCANNY_USED);
        while(old!=null)
        {
            defender.delTattoo(old.getTattooName());
            old=Crownfall5eCharacterData.findByName(defender,UNCANNY_USED);
        }
        defender.addTattoo(UNCANNY_USED+tick);
        return halveDamage(damage);
        }
    }

    public static String cunningHide(final MOB mob)
    {
        if(!isRogueAtLeast(mob,2)) return "Cunning Action requires Rogue level 2.";
        final com.planet_ink.coffee_mud.Abilities.interfaces.Ability hide=
            mob.fetchAbility("Thief_Hide")!=null?mob.fetchAbility("Thief_Hide"):CMClass.getAbility("Thief_Hide");
        if(!(hide instanceof com.planet_ink.coffee_mud.Abilities.Thief.Thief_Hide))
            return "CoffeeMud Hide is unavailable.";
        if(mob.location()==null || mob.fetchEffect("Thief_Hide")!=null) return "You cannot hide here or are already hiding.";
        if(mob.isInCombat() && (!Crownfall5eInitiative.enrolled(mob) || !CMLib.flags().isInDark(mob.location())))
            return "In combat, Cunning Action Hide requires Crownfall initiative and a dark room.";
        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.BONUS,true))
        {
            if(use==null) return null;
            final long window=Crownfall5eActiveFeatures.round();
            final Crownfall5eActionTiming2024.State timing=Crownfall5eActiveFeatures.timing(mob);
            if(!use.managed() && !timing.spendBonus(window)) return "You already used your bonus action this window.";
            use.spend();
            ((com.planet_ink.coffee_mud.Abilities.Thief.Thief_Hide)hide).invokeCunning(mob);
            return null;
        }
    }

    /**
     * Cunning Action: execute CoffeeMud's native RUN command as the Dash adapter.
     * The initiative encounter charges the bonus action when the character moves.
     */
    public static String cunningDash(final MOB mob, final String direction, final int metaFlags)
    {
        if(!isRogueAtLeast(mob,2))
            return "Cunning Action requires a Rogue of level 2 or higher.";
        if((direction==null)||(direction.trim().length()==0))
            return "Usage: 5E CUNNING DASH <direction>.";
        final Command run=CMClass.getCommand("Run");
        if(run==null)
            return "CoffeeMud's native RUN command is unavailable.";
        final Vector<String> commands=new Vector<String>();
        commands.add("RUN");
        commands.add(direction.trim());
        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.BONUS,true))
        {
            if(use==null) return "Cunning Action was not used.";
            if(use.managed())
                return "Use 5E CUNNING DASH to add movement, then choose how to move.";
            run.execute(mob,commands,metaFlags);
            use.spend();
            return "You use Cunning Action to move quickly with CoffeeMud RUN.";
        }
        catch(final java.io.IOException e)
        {
            return "Cunning Dash could not complete: "+e.getMessage();
        }
    }
}
