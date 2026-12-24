package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Commands.interfaces.Command;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import java.util.Vector;

/** Monk Ki actions for the 2014 5e rules adapter. Temporary combat effects use tattoos. */
public final class Crownfall5eMonkFeatures
{
    private static final String FLURRY="CROWNfall5E_MONK_FLURRY_PENDING";
    private static final String PATIENT="CROWNfall5E_MONK_PATIENT_DEFENSE";
    private static final String EMPTY_BODY="CROWNfall5E_MONK_EMPTY_BODY";
    private static final String PERFECT_SELF_ENCOUNTER="CROWNfall5E_MONK_PERFECT_SELF_ENCOUNTER";
    private Crownfall5eMonkFeatures() {}

    /** Diamond Soul: a 2014 Monk gains proficiency in every saving throw at level 14. */
    public static boolean hasDiamondSoul(final String classID, final int level)
    {
        if(classID==null) return false;
        final String id=classID.replace(" ","").replace("_","").replace("-","").toLowerCase(java.util.Locale.ROOT);
        return id.equals("monk") && level>=14;
    }

    public static String martialArtsDie(final int level)
    {
        return level>=17?"1d10":(level>=11?"1d8":(level>=5?"1d6":"1d4"));
    }

    public static int martialArtsDieSize(final int level)
    {
        return level>=17?10:(level>=11?8:(level>=5?6:4));
    }

    public static boolean isMonk(final MOB mob)
    {
        if(mob==null) return false;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        return r.characterClass==Crownfall5eCombat.CoreClass.MONK && r.level>=2;
    }

    private static boolean spendKi(final MOB mob)
    {
        return spendKi(mob,1);
    }

    private static boolean spendKi(final MOB mob, final int amount)
    {
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        return Crownfall5eFeatureData.spend(mob,"MONK",r.level,
            mob.charStats().getStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_CHARISMA),"Ki",amount);
    }

    /** Perfect Self is the 2014 Monk level-20 capstone. */
    public static boolean hasPerfectSelf(final String classID, final int level)
    {
        if(classID==null) return false;
        final String id=classID.replace(" ","").replace("_","").replace("-","").toLowerCase(java.util.Locale.ROOT);
        return id.equals("monk") && level>=20;
    }

    /**
     * CoffeeMud has no distinct initiative-roll callback. The first top-level weapon
     * attack of an encounter is used as the encounter-start boundary. Both combatants
     * are checked so a level-20 Monk receives the feature even when attacked first.
     * Returns the number of Ki points restored (0 when ineligible, already checked,
     * or not at zero Ki).
     */
    public static int perfectSelfRecoveryAmount(final int currentKi)
    {
        return currentKi==0?4:0;
    }

    public static int onCombatStarted(final MOB mob)
    {
        if((mob==null)||(mob.playerStats()==null)) return 0;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if(!hasPerfectSelf(r.characterClass==null?null:r.characterClass.name(),r.level)) return 0;
        if(mob.findTattoo(PERFECT_SELF_ENCOUNTER)!=null) return 0;
        mob.addTattoo(PERFECT_SELF_ENCOUNTER);
        final int cha=mob.charStats().getStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_CHARISMA);
        for(final Crownfall5eFeatureData.Entry e:Crownfall5eFeatureData.load(mob,"MONK",r.level,cha))
        {
            if(e.name.equalsIgnoreCase("Ki"))
            {
                final int recovery=perfectSelfRecoveryAmount(e.current);
                if(recovery==0) return 0;
                return Crownfall5eFeatureData.restore(mob,"MONK",r.level,cha,"Ki",recovery);
            }
        }
        return 0;
    }

    /** Clear the encounter marker after CoffeeMud reports that combat has ended. */
    public static void clearPerfectSelfEncounterIfOutOfCombat(final MOB mob)
    {
        if((mob==null)||mob.isInCombat()) return;
        final Tattoo marker=mob.findTattoo(PERFECT_SELF_ENCOUNTER);
        if(marker!=null) mob.delTattoo(marker.getTattooName());
    }

    /** Empty Body unlocks at Monk 18. */
    public static boolean hasEmptyBody(final String classID, final int level)
    {
        if(classID==null) return false;
        final String id=classID.replace(" ","").replace("_","").replace("-","").toLowerCase(java.util.Locale.ROOT);
        return id.equals("monk") && level>=18;
    }

    /**
     * Empty Body spends four Ki and invokes CoffeeMud's native invisibility ability.
     * CoffeeMud controls the native effect duration and targeting semantics; the
     * 5e ten-minute duration is therefore not guaranteed by this adapter.
     */
    public static String activateEmptyBody(final MOB mob)
    {
        if(mob==null) return "Empty Body requires a Monk of level 18 or higher.";
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if(!hasEmptyBody(r.characterClass==null?null:r.characterClass.name(),r.level))
            return "Empty Body requires a Monk of level 18 or higher.";
        if(mob.findTattoo(EMPTY_BODY)!=null) return "Empty Body is already active.";
        final int cha=mob.charStats().getStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_CHARISMA);
        boolean enough=false;
        for(final Crownfall5eFeatureData.Entry e:Crownfall5eFeatureData.load(mob,"MONK",r.level,cha))
            if(e.name.equalsIgnoreCase("Ki") && e.current>=4) enough=true;
        if(!enough) return "You need 4 Ki to use Empty Body.";
        final com.planet_ink.coffee_mud.Abilities.interfaces.Ability invis=CMClass.getAbility("Spell_Invisibility");
        if(invis==null) return "CoffeeMud Spell_Invisibility is unavailable; no Ki was spent.";
        final com.planet_ink.coffee_mud.Abilities.interfaces.Ability effect=(com.planet_ink.coffee_mud.Abilities.interfaces.Ability)invis.copyOf();
        final Vector<String> args=new Vector<String>();
        if(!effect.invoke(mob,args,mob,false,0)) return "Native invisibility failed; no Ki was spent.";
        if(!spendKi(mob,4))
        {
            final com.planet_ink.coffee_mud.Abilities.interfaces.Ability applied=mob.fetchEffect("Spell_Invisibility");
            if(applied!=null) applied.unInvoke();
            return "Ki could not be deducted; the native invisibility effect was cancelled.";
        }
        mob.addTattoo(EMPTY_BODY);
        return "You spend 4 Ki and enter Empty Body. Native CoffeeMud invisibility is active. The 5e ten-minute duration and resistance to all non-force damage are not yet fully integrated.";
    }

    /** Pure 5e resistance arithmetic, rounding down. */
    public static int halveDamage(final int damage)
    {
        return Math.max(0,damage)/2;
    }

    /** Halve the next weapon-damage event while Empty Body is marked active. */
    public static int applyEmptyBodyWeaponResistance(final MOB defender, final int damage)
    {
        if((defender==null)||(damage<=0)) return Math.max(0,damage);
        final Tattoo active=defender.findTattoo(EMPTY_BODY);
        if(active==null) return damage;
        defender.delTattoo(active.getTattooName());
        return halveDamage(damage);
    }


    /** Step of the Wind adapter: spend Ki and delegate movement to native RUN.
     * CoffeeMud has no D&D bonus-action/disengage scheduler, so this is a movement adapter,
     * not a guaranteed doubled-speed Dash or opportunity-attack-free Disengage.
     */
    public static boolean isStepOfWindEligible(final boolean monk, final int level)
    {
        return monk && (level>=2);
    }

    public static String stepOfTheWind(final MOB mob, final String direction, final int metaFlags)
    {
        if(mob==null) return "Step of the Wind requires a Monk of level 2 or higher.";
        final Crownfall5eCharacterData.Record monkRecord=Crownfall5eCharacterData.load(mob);
        if(!isStepOfWindEligible(monkRecord.characterClass==Crownfall5eCombat.CoreClass.MONK,monkRecord.level)) return "Step of the Wind requires a Monk of level 2 or higher.";
        if((direction==null)||(direction.trim().length()==0)) return "Usage: 5E KI STEP <direction>.";
        if((mob.findTattoo(FLURRY)!=null)||(mob.findTattoo(PATIENT)!=null))
            return "You already have a Monk bonus-action effect pending.";
        final Command run=CMClass.getCommand("Run");
        if(run==null) return "CoffeeMud's native RUN command is unavailable.";
        if(!spendKi(mob)) return "You have no Ki remaining.";
        final Vector<String> commands=new Vector<String>();
        commands.add("RUN");
        commands.add(direction.trim());
        try
        {
            run.execute(mob,commands,metaFlags);
            return "You spend 1 Ki on Step of the Wind and move using CoffeeMud RUN. This adapter does not double movement speed or suppress opportunity attacks.";
        }
        catch(final java.io.IOException e)
        {
            return "Step of the Wind movement could not complete: "+e.getMessage();
        }
    }

    public static String activateFlurry(final MOB mob)
    {
        if(!isMonk(mob)) return "Flurry of Blows requires a Monk of level 2 or higher.";
        if((mob.findTattoo(FLURRY)!=null)||(mob.findTattoo(PATIENT)!=null)) return "You already have a Monk bonus-action effect pending.";
        if(!spendKi(mob)) return "You have no Ki remaining.";
        mob.addTattoo(FLURRY);
        return "You spend 1 Ki. Your next successful melee hit gains one Martial Arts die as a bonus-strike approximation. This adapter does not yet create a separate unarmed attack.";
    }

    public static String activatePatientDefense(final MOB mob)
    {
        if(!isMonk(mob)) return "Patient Defense requires a Monk of level 2 or higher.";
        if((mob.findTattoo(PATIENT)!=null)||(mob.findTattoo(FLURRY)!=null)) return "You already have a Monk bonus-action effect pending.";
        if(!spendKi(mob)) return "You have no Ki remaining.";
        mob.addTattoo(PATIENT);
        return "You spend 1 Ki and take the Dodge action. The next incoming attack uses disadvantage; this is a one-attack approximation of the D&D turn duration.";
    }

    /** Adds one Martial Arts die to the next successful melee hit after Flurry is activated. */
    public static int consumeFlurryBonus(final MOB attacker, final Weapon weapon, final boolean critical)
    {
        if((attacker==null)||(weapon==null)||(weapon.weaponClassification()==Weapon.CLASS_RANGED)
        ||(weapon.weaponClassification()==Weapon.CLASS_THROWN)) return 0;
        final Tattoo pending=attacker.findTattoo(FLURRY);
        if(pending==null) return 0;
        attacker.delTattoo(pending.getTattooName());
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(attacker);
        if(r.characterClass!=Crownfall5eCombat.CoreClass.MONK) return 0;
        final int dice=critical?2:1;
        return CMLib.dice().roll(dice,martialArtsDieSize(r.level),0);
    }

    /** Consume the Dodge approximation on the next incoming attack. */
    public static boolean consumePatientDefense(final MOB defender)
    {
        if(defender==null) return false;
        final Tattoo t=defender.findTattoo(PATIENT);
        if(t==null) return false;
        defender.delTattoo(t.getTattooName());
        return true;
    }

    public static boolean hasPatientDefense(final MOB defender)
    {
        return (defender!=null)&&(defender.findTattoo(PATIENT)!=null);
    }

    public static boolean hasFlurryPending(final MOB attacker)
    {
        return (attacker!=null)&&(attacker.findTattoo(FLURRY)!=null);
    }

    /** Stillness of Mind unlocks at Monk 7 and can end charm/fear effects. */
    public static boolean hasStillnessOfMind(final String classID, final int level)
    {
        if(classID==null) return false;
        final String id=classID.replace(" ","").replace("_","").replace("-","").toLowerCase(java.util.Locale.ROOT);
        return id.equals("monk") && level>=7;
    }

    /**
     * Remove recognized CoffeeMud charm and fear effects. This is deliberately an
     * explicit allow-list: confusion and other mind-affecting effects are not removed.
     * Returns the number of effects ended.
     */
    public static int useStillnessOfMind(final MOB mob)
    {
        if(mob==null) return -1;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if(!hasStillnessOfMind(r.characterClass==null?null:r.characterClass.name(),r.level)) return -1;
        final String[] effectIDs={"Spell_Charm","Song_Charm","Chant_CharmAnimal","Chant_CharmArea",
            "Spell_Fear","Paladin_Fear","Chant_SummonFear","Prayer_AuraFear"};
        int removed=0;
        for(final String id : effectIDs)
        {
            final com.planet_ink.coffee_mud.Abilities.interfaces.Ability effect=mob.fetchEffect(id);
            if(effect!=null)
            {
                effect.unInvoke();
                removed++;
            }
        }
        return removed;
    }

    /** Clear pending one-action approximations on a long rest. */
    public static void clearTemporaryEffects(final MOB mob)
    {
        if(mob==null) return;
        Tattoo t=mob.findTattoo(FLURRY);
        if(t!=null) mob.delTattoo(t.getTattooName());
        t=mob.findTattoo(PATIENT);
        if(t!=null) mob.delTattoo(t.getTattooName());
        t=mob.findTattoo(EMPTY_BODY);
        if(t!=null)
        {
            mob.delTattoo(t.getTattooName());
            final com.planet_ink.coffee_mud.Abilities.interfaces.Ability invis=mob.fetchEffect("Spell_Invisibility");
            if(invis!=null) invis.unInvoke();
        }
    }
}
