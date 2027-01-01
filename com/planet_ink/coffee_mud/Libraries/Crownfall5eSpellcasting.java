package com.planet_ink.coffee_mud.Libraries;

import java.util.function.BooleanSupplier;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Libraries.interfaces.DiceLibrary;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

/** 5e spellcasting ability and proficiency calculations for the single-class rules layer. */
public final class Crownfall5eSpellcasting
{
    private static final ThreadLocal<Ability> RESOLVED_CAST=new ThreadLocal<Ability>();
    private Crownfall5eSpellcasting() {}

    /** Suppress native rolls for the resolved spell's messages during this invocation only. */
    public static boolean withResolvedCombat(final Ability spell, final BooleanSupplier invoke)
    {
        final Ability outer=RESOLVED_CAST.get();
        RESOLVED_CAST.set(spell);
        try
        {
            return invoke.getAsBoolean();
        }
        finally
        {
            if(outer==null) RESOLVED_CAST.remove();
            else RESOLVED_CAST.set(outer);
        }
    }

    public static boolean resolvesCombat(final Object tool)
    {
        return tool!=null && tool==RESOLVED_CAST.get();
    }

    public static int abilityStat(final String className)
    {
        if(className==null) return -1;
        final String c=className.toUpperCase();
        if(c.equals("BARD")||c.equals("PALADIN")||c.equals("SORCERER")||c.equals("WARLOCK"))
            return CharStats.STAT_CHARISMA;
        if(c.equals("CLERIC")||c.equals("DRUID")||c.equals("RANGER"))
            return CharStats.STAT_WISDOM;
        if(c.equals("WIZARD") || Crownfall5eThirdCaster.isThirdCaster(c)) return CharStats.STAT_INTELLIGENCE;
        return -1;
    }

    public static int abilityModifier(final int score)
    {
        return (int)Math.floor((score-10)/2.0);
    }

    public static int cureWoundsHealing(final int slotLevel, final int abilityScore, final DiceLibrary dice)
    {
        return Math.max(0,dice.roll(2*slotLevel,8,abilityModifier(abilityScore)));
    }

    public static int spellSaveDC(final String className, final int level, final int abilityScore)
    {
        if(abilityStat(className)<0) return 0;
        return 8+Crownfall5eCombat.proficiencyBonus(level)+abilityModifier(abilityScore);
    }

    public static int spellAttackBonus(final String className, final int level, final int abilityScore)
    {
        if(abilityStat(className)<0) return 0;
        return Crownfall5eCombat.proficiencyBonus(level)+abilityModifier(abilityScore);
    }

    public static boolean spellAttackHits(final int natural, final int attackBonus, final int armorClass)
    {
        return natural==20 || (natural!=1 && natural+attackBonus>=armorClass);
    }

    public static boolean attackLands(final MOB caster, final MOB target, final int natural,
                                      final int attackBonus, final int armorClass)
    {
        final int precision=Crownfall5eBattleMaster.spellPrecision(caster,target,natural,natural+attackBonus,armorClass);
        if(!spellAttackHits(natural,attackBonus+precision,armorClass))
        {
            Crownfall5eBattleMaster.missedSpellAttack(caster,target);
            return false;
        }
        if(natural!=20 && Crownfall5eEldritchKnight2024.blocksHit(target,natural+attackBonus+precision,armorClass))
        {
            Crownfall5eBattleMaster.takeSpellAttack(caster,target);
            return false;
        }
        if(!Crownfall5eIllusionist2024.deflect(caster,target)) return true;
        Crownfall5eBattleMaster.takeSpellAttack(caster,target);
        return false;
    }

    public static int rollMeleeSpellAttack(final MOB caster, final MOB target)
    {
        return rollSpellAttack(caster,target,false,null).natural;
    }

    public static int rollRangedSpellAttack(final MOB caster, final MOB target)
    {
        return rollSpellAttack(caster,target,true,null).natural;
    }

    private static boolean threatened(final MOB caster)
    {
        if(caster.location()==null) return false;
        for(final java.util.Enumeration<MOB> all=caster.location().inhabitants();all.hasMoreElements();)
        {
            final MOB foe=all.nextElement();
            if(foe!=caster && !Crownfall5eConditions.incapacitated(foe) && CMLib.flags().canBeSeenBy(caster,foe)
                && Crownfall5eMobTopple2024.range(caster,foe)==0)
                return true;
        }
        return false;
    }

    public static Crownfall5eWildMagic2024.Roll attackRoll(final MOB caster, final MOB target, final boolean ranged,
                                                        final int bonus, final int ac)
    {
        return rollSpellAttack(caster,target,ranged,die->Crownfall5eMetamagic.seek(caster,die,bonus,ac));
    }

    private static Crownfall5eWildMagic2024.Roll rollSpellAttack(final MOB caster, final MOB target, final boolean ranged,
            final java.util.function.IntUnaryOperator reroll)
    {
        final boolean prone=Crownfall5eMobTopple2024.prone(target);
        final boolean nearby=Crownfall5eMobTopple2024.range(caster,target)==0;
        final boolean aim=Crownfall5eInitiative.consumeAim(caster);
        final boolean conditionAdvantage=Crownfall5eMartialConditions.grantsAttackAdvantage(target);
        final boolean guiding=Crownfall5eCelestial2024.takeGuidance(target);
        final boolean innate=Crownfall5eSorcerer2024.active(caster);
        final boolean feint=Crownfall5eBattleMaster.startSpellAttack(caster,target,!ranged);
        final boolean distracted=Crownfall5eBattleMaster.attackAdvantage(caster,target);
        final boolean advantage=!Crownfall5eClockwork2024.inTrance(target) && !Crownfall5eRogueFeatures.suppressesAttackAdvantage(target)
            && (feint || distracted || aim || conditionAdvantage || guiding || innate || Crownfall5eZealot2024.inspired(caster) || Crownfall5eWildHeart2024.wolf(caster,target) || Crownfall5eGreatOldOne2024.readsAttacks(caster,target) || Crownfall5eArchfey2024.unseen(caster,target) || Crownfall5eRanger2024.precise(caster,target) || Crownfall5eWildSurges.unseen(caster,target) || Crownfall5eRanger2024.unseenInCombat(caster,target) || Crownfall5eFeyStep2024.obscures(target,caster) || (prone && (nearby || (!ranged && Crownfall5eMobTopple2024.range(caster,target)<0))) || Crownfall5eConditions.downed(target) || Crownfall5eRecklessAttack.exposed(target,Crownfall5eActiveFeatures.round()));
        final boolean disadvantage=Crownfall5eBattleMaster.goaded(caster,target) || Crownfall5eWildHeart2024.lion(caster,target) || Crownfall5eGreatOldOne2024.readsAttacks(target,caster) || Crownfall5eArchfey2024.taunted(caster,target) || Crownfall5eArchfey2024.unseen(target,caster) || Crownfall5eFeyStep2024.obscures(caster,target) || (ranged && ((prone && !nearby) || threatened(caster))) || Crownfall5eWildSurges.unseen(target,caster) || Crownfall5eRanger2024.unseenInCombat(target,caster) || Crownfall5eBerserker2024.seesFearSource(caster) || Crownfall5ePaladin2024.seesFearSource(caster) || Crownfall5eWildSurges.afraid(caster) || Crownfall5eMartialConditions.attacksHaveDisadvantage(caster) || Crownfall5eMobTopple2024.prone(caster)
            || (Crownfall5eMonkFocus2024.dodgeActive(target) && CMLib.flags().canBeSeenBy(caster,target));
        if(innate && advantage && !disadvantage) caster.tell("Innate Sorcery grants advantage on the spell attack.");
        final Crownfall5eWildMagic2024.Roll roll=Crownfall5eWildMagic2024.roll(caster,Crownfall5eDiviner2024.Test.ATTACK,advantage,disadvantage,reroll);
        Crownfall5eArchfey2024.breakInvisibility(caster);
        return roll;
    }

    public static int rollSpellSave(final MOB target, final SavingThrow save, final int dc)
    {
        return rollSpellSave(target,save,dc,false);
    }

    static int rollSpellSave(final MOB target, final SavingThrow save, final int dc, final boolean fearOrCharm)
    {
        return rollSpellSave(target,save,dc,fearOrCharm,false,false);
    }

    public static int rollSpellSaveWithModifiers(final MOB target, final SavingThrow save, final int dc,
                                                final boolean advantage, final boolean disadvantage)
    {
        return rollSpellSave(target,save,dc,false,advantage,disadvantage);
    }

    public static int rollSaveAgainstSpell(final MOB target, final SavingThrow save, final int dc,
                                          final boolean advantage, final boolean disadvantage)
    {
        return rollSpellSave(target,save,dc,false,advantage || Crownfall5eAbjurer2024.level(target)>=14,
            Crownfall5eEldritchKnight2024.disadvantage(target) || Crownfall5eArcaneTrickster2024.ambush(null,target) || disadvantage);
    }

    private static int rollSpellSave(final MOB target, final SavingThrow save, final int dc, final boolean fearOrCharm,
                                    final boolean grantedAdvantage, final boolean imposedDisadvantage)
    {
        if((Crownfall5eConditions.downed(target) || Crownfall5eMartialConditions.incapacitated(target)) && (save==SavingThrow.STRENGTH || save==SavingThrow.DEXTERITY))
            return Integer.MIN_VALUE;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(target);
        final String className=record.characterClass==null ? null : record.characterClass.name();
        final boolean proficient=Crownfall5eCombat.classSavingThrowProficient(className,save)
            || (className!=null && Crownfall5eRogueFeatures.hasSlipperyMind(className,record.level,save))
            || (className!=null && Crownfall5eMonkFeatures.hasDiamondSoul(className,record.level));
        final boolean advantage=grantedAdvantage || Crownfall5eZealot2024.inspired(target) || (fearOrCharm && Crownfall5eAberrant2024.psychicDefense(target)) || (save==SavingThrow.DEXTERITY && Crownfall5eMonkFocus2024.dodgeActive(target))
            || Crownfall5eBarbarian2024.advantageOnSave(target,save);
        final boolean disadvantage=imposedDisadvantage || (save==SavingThrow.DEXTERITY && Crownfall5eMartialConditions.restrained(target))
            || Crownfall5eRecklessAttack.staggeredSave(target)
            || Crownfall5eWarlockSpells.eldritchHexDisadvantage(target,save.abilityCode);
        final int modifier=Crownfall5eCombat.savingThrowBonus(target.charStats().getStat(save.abilityCode),record.level,proficient)
            +Crownfall5eAuraOfProtection.bonusFor(target)+(save==SavingThrow.DEXTERITY?Crownfall5ePsiWarrior2024.cover(target):0);
        final int penalty=Crownfall5eAberrant2024.savePenalty(target);
        final int rolled=Crownfall5eDiviner2024.roll(target,Crownfall5eDiviner2024.Test.SAVE,advantage,disadvantage)+modifier-penalty;
        final int result=save==SavingThrow.STRENGTH?Crownfall5eBarbarian2024.strengthTotal(target,rolled):rolled;
        final int countered=fearOrCharm?Crownfall5eBardFeatures.countercharm(target,result,dc,modifier,disadvantage):result;
        final int lucky=countered+Crownfall5eFiend2024.luck(target,Crownfall5eDiviner2024.Test.SAVE,countered,dc);
        final int inspired=lucky<dc ? lucky+Crownfall5eBardFeatures.consume(target):lucky;
        final int indomitable=Crownfall5eIndomitable.automatic(target,inspired,dc,modifier,advantage,disadvantage);
        final int survivor=Crownfall5eMonk2024.rerollSave(target,indomitable,dc,modifier);
        final int stroke=Crownfall5eStrokeOfLuck.save(target,survivor,dc,modifier);
        return Crownfall5eZealot2024.focus(target,save,stroke,dc,modifier-penalty,advantage,disadvantage);
    }

    public static int burningHandsDamage(final int slotLevel, final DiceLibrary dice)
    {
        return dice.roll(slotLevel+2,6,0);
    }

    public static int dexterityHalfDamage(final int damage, final boolean saved, final boolean evasion)
    {
        if(evasion) return Crownfall5eMonkDefense.evasionDamage(damage,saved,true);
        return saved ? damage/2 : damage;
    }

    public static int shockingGraspDamage(final int level, final boolean critical, final DiceLibrary dice)
    {
        final int count=level>=17?4:level>=11?3:level>=5?2:1;
        return dice.roll(critical?2*count:count,8,0);
    }

    /** A room has no facing. Enforce a distance cap wherever CoffeeMud knows the pair's combat range. */
    public static boolean inSpellRange(final MOB caster, final MOB target, final int range)
    {
        return target!=null && caster!=target && !target.amDead() && !target.amDestroyed()
            && caster.location()!=null && caster.location()==target.location()
            && (caster.getVictim()!=target || caster.rangeToTarget()<=range)
            && (target.getVictim()!=caster || target.rangeToTarget()<=range);
    }

    public static boolean isSpellcastingClass(final String className)
    {
        return abilityStat(className)>=0 || (className!=null && className.equalsIgnoreCase("WARLOCK"));
    }

    public static boolean isSpellAbility(final Ability ability)
    {
        if(ability==null) return false;
        final int code=ability.classificationCode() & Ability.ALL_ACODES;
        return code==Ability.ACODE_SPELL || code==Ability.ACODE_PRAYER || code==Ability.ACODE_CHANT;
    }
}
