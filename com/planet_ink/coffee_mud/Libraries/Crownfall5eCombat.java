package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Items.interfaces.Armor;
import com.planet_ink.coffee_mud.Items.interfaces.Shield;
import com.planet_ink.coffee_mud.Items.interfaces.Wearable;
import java.util.Enumeration;
import java.util.Locale;
import com.planet_ink.coffee_mud.core.CMLib;

/**
 * Crownfall's incremental CoffeeMud combat adapter.
 *
 * The live hit-resolution hook uses this adapter to calculate AC from known
 * CoffeeMud armor item IDs. Unknown armor is deliberately not guessed: it is
 * treated as no recognized 5e armor until Crownfall-specific equipment is tagged.
 */
public final class Crownfall5eCombat
{
    /** D&D 5e Dexterity handling for armor categories. */
    public enum ArmorDexterityRule
    {
        UNARMORED(-1), LIGHT(-1), MEDIUM(2), HEAVY(0);

        private final int dexterityCap;
        ArmorDexterityRule(final int dexterityCap)
        {
            this.dexterityCap = dexterityCap;
        }
    }

    public static final class ArmorProfile
    {
        public final int baseAC;
        public final ArmorDexterityRule dexterityRule;
        private ArmorProfile(final int baseAC, final ArmorDexterityRule rule)
        {
            this.baseAC = baseAC;
            this.dexterityRule = rule;
        }
    }

    private static final ThreadLocal<Boolean> LAST_ATTACK_CRITICAL = new ThreadLocal<Boolean>()
    {
        @Override protected Boolean initialValue() { return Boolean.FALSE; }
    };

    public static final class WeaponProfile
    {
        public final int diceCount;
        public final int dieSize;
        public final boolean finesse;
        private WeaponProfile(final int count, final int size, final boolean isFinesse)
        {
            diceCount=count; dieSize=size; finesse=isFinesse;
        }
    }

    /** Six standard 5e saving throw abilities. */
    public enum SavingThrow
    {
        STRENGTH(CharStats.STAT_STRENGTH),
        DEXTERITY(CharStats.STAT_DEXTERITY),
        CONSTITUTION(CharStats.STAT_CONSTITUTION),
        INTELLIGENCE(CharStats.STAT_INTELLIGENCE),
        WISDOM(CharStats.STAT_WISDOM),
        CHARISMA(CharStats.STAT_CHARISMA);

        public final int abilityCode;
        SavingThrow(final int code) { abilityCode=code; }
    }

    /** Standard 5e skills and their governing ability scores. */
    public enum Skill
    {
        ACROBATICS(CharStats.STAT_DEXTERITY),
        ANIMAL_HANDLING(CharStats.STAT_WISDOM),
        ARCANA(CharStats.STAT_INTELLIGENCE),
        ATHLETICS(CharStats.STAT_STRENGTH),
        DECEPTION(CharStats.STAT_CHARISMA),
        HISTORY(CharStats.STAT_INTELLIGENCE),
        INSIGHT(CharStats.STAT_WISDOM),
        INTIMIDATION(CharStats.STAT_CHARISMA),
        INVESTIGATION(CharStats.STAT_INTELLIGENCE),
        MEDICINE(CharStats.STAT_WISDOM),
        NATURE(CharStats.STAT_INTELLIGENCE),
        PERCEPTION(CharStats.STAT_WISDOM),
        PERFORMANCE(CharStats.STAT_CHARISMA),
        PERSUASION(CharStats.STAT_CHARISMA),
        RELIGION(CharStats.STAT_INTELLIGENCE),
        SLEIGHT_OF_HAND(CharStats.STAT_DEXTERITY),
        STEALTH(CharStats.STAT_DEXTERITY),
        SURVIVAL(CharStats.STAT_WISDOM);

        public final int abilityCode;
        Skill(final int code) { abilityCode=code; }
    }

    /** Core 5e class chassis used by the level 1-20 progression layer. */
    public enum CoreClass
    {
        BARBARIAN(12), BARD(8), CLERIC(8), DRUID(8), FIGHTER(10), MONK(8),
        PALADIN(10), RANGER(10), ROGUE(8), SORCERER(6), WARLOCK(8), WIZARD(6);
        public final int hitDie;
        CoreClass(final int die) { hitDie=die; }
    }

    /** Minimum total XP for each character level, indexed by level - 1. */
    private static final int[] XP_THRESHOLDS = {
        0, 300, 900, 2700, 6500, 14000, 23000, 34000, 48000, 64000,
        85000, 100000, 120000, 140000, 165000, 195000, 225000, 265000,
        305000, 355000
    };

    public static CoreClass coreClass(final String className)
    {
        if(className == null) return null;
        final String id=className.replace(" ","").replace("_","").replace("-","").toUpperCase(Locale.ROOT);
        try { return CoreClass.valueOf(id); }
        catch(final IllegalArgumentException e) { return null; }
    }

    public static int xpForLevel(final int level)
    {
        final int safe=Math.max(1,Math.min(20,level));
        return XP_THRESHOLDS[safe-1];
    }

    /** Returns the highest level earned at the supplied nonnegative XP total. */
    public static int levelForXP(final long xp)
    {
        final long safe=Math.max(0L,xp);
        int level=1;
        for(int i=1;i<XP_THRESHOLDS.length;i++)
            if(safe >= XP_THRESHOLDS[i]) level=i+1;
            else break;
        return level;
    }

    /** 5e fixed average HP gained after first level (rounded up). */
    public static int averageHitDieGain(final int hitDie)
    {
        if((hitDie!=6)&&(hitDie!=8)&&(hitDie!=10)&&(hitDie!=12))
            throw new IllegalArgumentException("Hit die must be d6, d8, d10, or d12");
        return (hitDie/2)+1;
    }

    /**
     * Maximum HP using the fixed-average option. First level receives the
     * maximum hit die; later levels receive the rounded-up average. Each
     * level's Constitution contribution is at least 1 HP.
     */
    public static int maximumHitPoints(final int level, final int hitDie, final int constitutionScore)
    {
        if((hitDie!=6)&&(hitDie!=8)&&(hitDie!=10)&&(hitDie!=12))
            throw new IllegalArgumentException("Hit die must be d6, d8, d10, or d12");
        final int safeLevel=Math.max(1,Math.min(20,level));
        final int con=abilityModifier(constitutionScore);
        final int first=Math.max(1,hitDie+con);
        final int later=Math.max(1,averageHitDieGain(hitDie)+con);
        return first+((safeLevel-1)*later);
    }

    public static int maximumHitPoints(final String className, final int level, final int constitutionScore)
    {
        final CoreClass c=coreClass(className);
        if(c==null) throw new IllegalArgumentException("Unknown 5e class: "+className);
        return maximumHitPoints(level,c.hitDie,constitutionScore);
    }

    /** Number of class ASI/feat opportunities reached at or before a level. */
    public static int asiOpportunitiesAtLevel(final String className, final int level)
    {
        final CoreClass c=coreClass(className);
        if(c==null) return 0;
        final int safe=Math.max(1,Math.min(20,level));
        int count=0;
        for(int l=2;l<=safe;l++)
            if(isAsiLevel(c,l)) count++;
        return count;
    }

    /** 2014 5e core-class ASI levels, before subclass-specific bonuses. */
    public static boolean isAsiLevel(final CoreClass c, final int level)
    {
        if(c==null) return false;
        final int l=level;
        if((l==4)||(l==8)||(l==12)||(l==16)||(l==19)) return true;
        if((c==CoreClass.FIGHTER)&&((l==6)||(l==14))) return true;
        return (c==CoreClass.ROGUE)&&(l==10);
    }

    /** Fixed-average HP increase for one gained level, including CON. */
    public static int hitPointGainPerLevel(final CoreClass c, final int constitutionScore)
    {
        if(c==null) throw new IllegalArgumentException("A 5e class is required");
        return Math.max(1,averageHitDieGain(c.hitDie)+abilityModifier(constitutionScore));
    }

    private Crownfall5eCombat() {}

    /** Ability modifier plus proficiency, or double proficiency for expertise. */
    public static int checkBonus(final int abilityScore, final int level,
                                 final boolean proficient, final boolean expertise)
    {
        final int proficiency = proficient ? proficiencyBonus(level) : 0;
        return abilityModifier(abilityScore) + (expertise ? proficiency * 2 : proficiency);
    }

    public static int savingThrowBonus(final int abilityScore, final int level,
                                       final boolean proficient)
    {
        return checkBonus(abilityScore, level, proficient, false);
    }

    public static int skillCheckBonus(final int abilityScore, final int level,
                                      final boolean proficient, final boolean expertise)
    {
        return checkBonus(abilityScore, level, proficient, expertise);
    }

    /**
     * 5e class saving-throw proficiency lookup. Class IDs are compared
     * case-insensitively after removing spaces, underscores, and hyphens.
     * Unknown class IDs deliberately return false.
     */
    public static boolean classSavingThrowProficient(final String classID, final SavingThrow save)
    {
        if((classID == null) || (save == null)) return false;
        final String id=classID.replace(" ", "").replace("_", "").replace("-", "").toLowerCase(Locale.ROOT);
        if(id.equals("barbarian")) return (save==SavingThrow.STRENGTH)||(save==SavingThrow.CONSTITUTION);
        if(id.equals("bard")) return (save==SavingThrow.DEXTERITY)||(save==SavingThrow.CHARISMA);
        if(id.equals("cleric")) return (save==SavingThrow.WISDOM)||(save==SavingThrow.CHARISMA);
        if(id.equals("druid")) return (save==SavingThrow.INTELLIGENCE)||(save==SavingThrow.WISDOM);
        if(id.equals("fighter")) return (save==SavingThrow.STRENGTH)||(save==SavingThrow.CONSTITUTION);
        if(id.equals("monk")) return (save==SavingThrow.STRENGTH)||(save==SavingThrow.DEXTERITY);
        if(id.equals("paladin")) return (save==SavingThrow.WISDOM)||(save==SavingThrow.CHARISMA);
        if(id.equals("ranger")) return (save==SavingThrow.STRENGTH)||(save==SavingThrow.DEXTERITY);
        if(id.equals("rogue")) return (save==SavingThrow.DEXTERITY)||(save==SavingThrow.INTELLIGENCE);
        if(id.equals("sorcerer")) return (save==SavingThrow.CONSTITUTION)||(save==SavingThrow.CHARISMA);
        if(id.equals("warlock")) return (save==SavingThrow.WISDOM)||(save==SavingThrow.CHARISMA);
        if(id.equals("wizard")) return (save==SavingThrow.INTELLIGENCE)||(save==SavingThrow.WISDOM);
        return false;
    }

    /**
     * Calculate a class-based 5e saving throw bonus. The ability score is
     * supplied by the caller; proficiency comes only from the selected 5e
     * class's 2014 saving-throw proficiencies.
     */
    public static int classSavingThrowBonus(final String classID, final SavingThrow save,
                                            final int abilityScore, final int level)
    {
        return savingThrowBonus(abilityScore, level, classSavingThrowProficient(classID, save));
    }

    /** Resolve a known d20 result against a DC; natural 1/20 are not automatic. */
    public static boolean savingThrowTotalMeetsDC(final int naturalD20, final int abilityScore,
                                                   final int level, final boolean proficient,
                                                   final int dc)
    {
        if((naturalD20 < 1) || (naturalD20 > 20))
            throw new IllegalArgumentException("A d20 result must be between 1 and 20");
        return (naturalD20 + savingThrowBonus(abilityScore, level, proficient)) >= dc;
    }

    /** Resolve advantage/disadvantage; when both are true they cancel. */
    public static int rollD20(final boolean advantage, final boolean disadvantage)
    {
        final int first=CMLib.dice().roll(1,20,0);
        if(advantage == disadvantage) return first;
        final int second=CMLib.dice().roll(1,20,0);
        return advantage ? Math.max(first,second) : Math.min(first,second);
    }

    /** Pure check resolver; unlike attack rolls, natural 1/20 are not automatic. */
    public static boolean checkTotalMeetsDC(final int naturalD20, final int abilityScore,
                                            final int level, final boolean proficient,
                                            final boolean expertise, final int dc)
    {
        if((naturalD20 < 1) || (naturalD20 > 20))
            throw new IllegalArgumentException("A d20 result must be between 1 and 20");
        return (naturalD20 + checkBonus(abilityScore,level,proficient,expertise)) >= dc;
    }

    /** Roll a 5e ability/skill/save check against a DC. */
    public static boolean rollCheck(final int abilityScore, final int level,
                                    final boolean proficient, final boolean expertise,
                                    final int dc, final boolean advantage,
                                    final boolean disadvantage)
    {
        final int natural=rollD20(advantage,disadvantage);
        // Unlike attack rolls, natural 1 and 20 are not automatic failure/success
        // on ordinary ability checks or saving throws in 5e.
        return checkTotalMeetsDC(natural, abilityScore, level, proficient, expertise, dc);
    }

    /**
     * Explicit 5e weapon mappings. Generic or unfamiliar CoffeeMud weapons
     * deliberately return null and retain CoffeeMud damage until tagged.
     */
    public static WeaponProfile weaponProfileForID(final String weaponID)
    {
        if(weaponID == null) return null;
        final String id=weaponID.toLowerCase(Locale.ROOT);
        if(id.equals("dagger") || id.equals("dirk") || id.equals("stiletto") || id.equals("smalldagger")) return new WeaponProfile(1,4,true);
        if(id.equals("shortsword") || id.equals("scimitar")) return new WeaponProfile(1,6,true);
        if(id.equals("rapier")) return new WeaponProfile(1,8,true);
        if(id.equals("longsword") || id.equals("sabre") || id.equals("sword") || id.equals("katana")) return new WeaponProfile(1,8,false);
        if(id.equals("battleaxe") || id.equals("warhammer")) return new WeaponProfile(1,8,false);
        if(id.equals("spear") || id.equals("javelin") || id.equals("trident") || id.equals("handaxe")) return new WeaponProfile(1,6,false);
        if(id.equals("mace") || id.equals("quarterstaff") || id.equals("staff") || id.equals("smallmace")) return new WeaponProfile(1,6,false);
        if(id.equals("sickle") || id.equals("smallhammer") || id.equals("lighthammer") || id.equals("club")) return new WeaponProfile(1,4,false);
        if(id.equals("greatsword") || id.equals("twohandedsword") || id.equals("claymore")) return new WeaponProfile(2,6,false);
        if(id.equals("greataxe")) return new WeaponProfile(1,12,false);
        if(id.equals("glaive") || id.equals("halberd")) return new WeaponProfile(1,10,false);
        if(id.equals("stdbow")) return new WeaponProfile(1,8,false);
        if(id.equals("stdsling")) return new WeaponProfile(1,4,false);
        return null;
    }

    /** Pure helper used by tests: each supplied roll must be in [1, dieSize]. */
    public static int damageFromRolls(final int[] rolls, final int abilityModifier)
    {
        int total=abilityModifier;
        if(rolls != null)
            for(final int roll : rolls) total += roll;
        return Math.max(1,total);
    }

    /** Shared ability choice for an attack roll, its weapon damage and Graze. */
    static int attackAbilityCode(final MOB actor, final Item tool)
    {
        if(Crownfall5ePactBlade.usesCharisma(actor,tool)) return CharStats.STAT_CHARISMA;
        if(tool instanceof Weapon)
        {
            final Weapon weapon=(Weapon)tool;
            final WeaponProfile profile=weaponProfileForID(weapon.ID());
            if(weapon.weaponClassification()==Weapon.CLASS_RANGED)
                return CharStats.STAT_DEXTERITY;
            if(profile!=null && profile.finesse)
            {
                if(Crownfall5eBarbarian2024.level(actor)>0
                && actor.charStats().getStat(CharStats.STAT_STRENGTH)>=actor.charStats().getStat(CharStats.STAT_DEXTERITY))
                    return CharStats.STAT_STRENGTH;
                return CharStats.STAT_DEXTERITY;
            }
        }
        return CharStats.STAT_STRENGTH;
    }

    public static int weaponAttackModifier(final MOB attacker, final Item tool)
    {
        final int code=tool instanceof Weapon && Crownfall5eMonkFocus2024.martialLevel(attacker,(Weapon)tool)>0
            ?Crownfall5eMonkFocus2024.strikeAbility(attacker):attackAbilityCode(attacker,tool);
        return abilityModifier(attacker.charStats().getStat(code));
    }

    public static int weaponDamage(final MOB attacker, final Weapon weapon, final boolean critical)
    {
        return weaponDamage(attacker,weapon,critical,false);
    }

    public static int weaponDamage(final MOB attacker, final Weapon weapon, final boolean critical, final boolean cleave)
    {
        if((attacker == null) || (weapon == null)) return 0;
        final int shaped=Crownfall5eWildShape.damage(attacker,critical);
        if(shaped>=0) return shaped;
        final int martial=Crownfall5eMonkFocus2024.martialLevel(attacker,weapon);
        if(martial>0 && weapon.weaponClassification()==Weapon.CLASS_NATURAL)
            return Crownfall5eMonkFocus2024.strikeDamage(attacker,critical);
        final WeaponProfile profile=weaponProfileForID(weapon.ID());
        if(profile == null)
            return (weapon.weaponClassification()==Weapon.CLASS_NATURAL
                && (Crownfall5eBarbarian2024.level(attacker)>0 || Crownfall5eChampion2024.athlete(attacker)))
                ? Math.max(0,1+abilityModifier(attacker.charStats().getStat(CharStats.STAT_STRENGTH))) : -1;
        final int modifier=martial>0?abilityModifier(attacker.charStats().getStat(Crownfall5eMonkFocus2024.strikeAbility(attacker)))
            :abilityModifier(attacker.charStats().getStat(attackAbilityCode(attacker,weapon)));
        final int dieSize=martial>0?Math.max(profile.dieSize,Crownfall5eMonkRules2024.die(martial)):profile.dieSize;
        final int count=profile.diceCount*(critical?2:1);
        int total=cleave?Crownfall5eCleave2024.damageModifier(modifier):modifier;
        final boolean greatWeapon=Crownfall5eFightingStyles.greatWeaponFighting(attacker,weapon);
        for(int i=0;i<count;i++)
        {
            final int die=Crownfall5eChampion2024.rollDie(attacker,Crownfall5eChampion2024.Roll.DAMAGE,dieSize);
            total += greatWeapon?Crownfall5eFightingStyles.greatWeaponDie(die):die;
        }
        return Math.max(cleave?0:1,total);
    }

    /** Consume the critical marker set by the immediately preceding hit roll. */
    public static boolean consumeCriticalHit()
    {
        final boolean result=LAST_ATTACK_CRITICAL.get().booleanValue();
        LAST_ATTACK_CRITICAL.set(Boolean.FALSE);
        return result;
    }

    /**
     * Exact CoffeeMud item-ID mappings for the stock armor classes whose
     * descriptions identify a complete D&D-style body armor suit. We do not
     * infer 5e armor from CoffeeMud's unrelated armor-rating number.
     */
    public static ArmorProfile armorProfileForID(final String itemID)
    {
        if(itemID == null)
            return null;
        if(itemID.equalsIgnoreCase("PaddedArmor")
        || itemID.equalsIgnoreCase("LeatherArmor"))
            return new ArmorProfile(11, ArmorDexterityRule.LIGHT);
        if(itemID.equalsIgnoreCase("StuddedLeatherArmor"))
            return new ArmorProfile(12, ArmorDexterityRule.LIGHT);
        if(itemID.equalsIgnoreCase("HideArmor"))
            return new ArmorProfile(12, ArmorDexterityRule.MEDIUM);
        if(itemID.equalsIgnoreCase("ScaleMail"))
            return new ArmorProfile(14, ArmorDexterityRule.MEDIUM);
        if(itemID.equalsIgnoreCase("RingMail"))
            return new ArmorProfile(14, ArmorDexterityRule.HEAVY);
        if(itemID.equalsIgnoreCase("ChainMailArmor"))
            return new ArmorProfile(16, ArmorDexterityRule.HEAVY);
        if(itemID.equalsIgnoreCase("SplintMail"))
            return new ArmorProfile(17, ArmorDexterityRule.HEAVY);
        if(itemID.equalsIgnoreCase("FullPlate"))
            return new ArmorProfile(18, ArmorDexterityRule.HEAVY);
        return null;
    }

    public static int abilityModifier(final int score)
    {
        return (int)Math.floor((score - 10) / 2.0);
    }

    public static int proficiencyBonus(final int level)
    {
        final int safeLevel = Math.max(1, Math.min(20, level));
        return 2 + ((safeLevel - 1) / 4);
    }

    /**
     * Calculates the 5e AC for a known armor profile. armorBase is the
     * armor's printed AC (for example, leather 11, chain mail 16, plate 18).
     * shieldBonus is normally 2. Magic bonuses are added after the base AC.
     */
    public static int armorClass(final int dexterityScore,
                                 final int armorBase,
                                 final ArmorDexterityRule dexterityRule,
                                 final int magicArmorBonus,
                                 final int shieldBonus)
    {
        if(dexterityRule == null)
            throw new IllegalArgumentException("An armor Dexterity rule is required");
        int dexterityModifier = abilityModifier(dexterityScore);
        if(dexterityRule.dexterityCap >= 0)
            dexterityModifier = Math.min(dexterityModifier, dexterityRule.dexterityCap);
        return armorBase + dexterityModifier + magicArmorBonus + shieldBonus;
    }

    public static int armorClass(final MOB defender)
    {
        if(defender == null)
            return 10;
        final int extraArmor=Crownfall5eBattleMaster.armor(defender)+Crownfall5eEldritchKnight2024.shieldArmor(defender)
            +Crownfall5ePsiWarrior2024.cover(defender);
        final int aberrationArmor=Crownfall5eGreatOldOne2024.spiritArmor(defender);
        if(aberrationArmor>=0) return aberrationArmor+extraArmor;
        final int spiritArmor=Crownfall5eIllusionist2024.spiritArmor(defender);
        if(spiritArmor>=0) return spiritArmor+extraArmor;
        final int shapeArmor=Crownfall5eWildShape.armor(defender);
        if(shapeArmor>=0) return shapeArmor+extraArmor;
        final int dex = defender.charStats().getStat(CharStats.STAT_DEXTERITY);
        ArmorProfile bestProfile = null;
        boolean bodyArmor=false;
        int shieldBonus = 0;
        for(final Enumeration<Item> items = defender.items(); items.hasMoreElements();)
        {
            final Item item = items.nextElement();
            if(item == null)
                continue;
            if((item instanceof Shield) && item.amWearingAt(Wearable.WORN_HELD))
                shieldBonus = 2;
            if((item instanceof Armor) && item.amWearingAt(Wearable.WORN_TORSO))
            {
                bodyArmor=true;
                final ArmorProfile profile = armorProfileForID(item.ID());
                if((profile != null)
                && ((bestProfile == null) || (profile.baseAC > bestProfile.baseAC)))
                    bestProfile = profile;
            }
        }
        final int baseAC=(bestProfile == null)
            ? armorClass(dex, 10, ArmorDexterityRule.UNARMORED, 0, shieldBonus)
            : armorClass(dex, bestProfile.baseAC, bestProfile.dexterityRule, 0, shieldBonus);
        final int monkDefense=bestProfile==null && shieldBonus==0 && Crownfall5eMonk2024.level(defender)>0
            && Crownfall5eMonk2024.unarmored(defender)
            ? abilityModifier(defender.charStats().getStat(CharStats.STAT_WISDOM)) : 0;
        return baseAC+monkDefense+(Crownfall5eWildSurges.shield(defender)?2:0)+(!bodyArmor?Crownfall5eDraconic2024.armorBonus(defender):0)+Crownfall5eFightingStyles.defenseACBonus(defender)+extraArmor;
    }

    /** Kept as a named compatibility helper for tests and callers. */
    public static int unarmoredArmorClass(final MOB defender)
    {
        final int dex = defender.charStats().getStat(CharStats.STAT_DEXTERITY);
        return armorClass(dex, 10, ArmorDexterityRule.UNARMORED, 0, 0);
    }

    public static boolean rollToHit(final MOB attacker, final MOB defender)
    {
        return rollToHit(attacker,defender,attacker==null?null:attacker.fetchWieldedItem());
    }

    /** Use the actual attack tool rather than assuming it is the wielded item. */
    public static boolean rollToHit(final MOB attacker, final MOB defender, final Item attackTool)
    {
        final AttackResult result=resolveAttack(attacker,defender,attackTool,false);
        LAST_ATTACK_CRITICAL.set(Boolean.valueOf(result.critical));
        return result.hit;
    }

    /** No thread-local strike state: nested combat messages get independent results. */
    static final class AttackResult {
        boolean hit, critical, monkStrike, flurry, advantage, disadvantage, frenzy, precision;
        int natural, total;
        Crownfall5eBattleMaster.Hit maneuver;
        Crownfall5eBrutalStrike2024.Choice strike;
        long window;

        int brutalDamage() {
            return hit && strike!=null ? CMLib.dice().roll(strike.dice(critical),10,0) : 0;
        }
    }

    static AttackResult resolveAttack(final MOB attacker, final MOB defender, final Item attackTool,
                                      final boolean primaryWeaponRoll)
    {
        return resolveAttack(attacker,defender,attackTool,primaryWeaponRoll,false);
    }

    static AttackResult resolveAttack(final MOB attacker, final MOB defender, final Item attackTool,
                                      final boolean primaryWeaponRoll, final boolean monkStrike)
    {
        final AttackResult result=new AttackResult();
        result.monkStrike=monkStrike;
        if(attacker!=null && defender!=null)
        {
            result.hit=hitTest(attacker,defender,attackTool,primaryWeaponRoll,result);
            if(result.hit && Crownfall5eIllusionist2024.deflect(attacker,defender)) { result.hit=false; result.critical=false; }
            if(!result.hit) Crownfall5eFighterFeatures.missed(attacker,defender);
        }
        return result;
    }

    private static boolean hitTest(final MOB attacker, final MOB defender, final Item attackTool,
                                   final boolean primaryWeaponRoll, final AttackResult result)
    {

        final Crownfall5eCharacterData.Record character=Crownfall5eCharacterData.load(attacker);
        final String className=(character.characterClass==null)?"":character.characterClass.name();
        final int level = (character.characterClass==null)
            ? Math.max(1, Math.min(20, attacker.phyStats().level()))
            : Math.max(1, Math.min(20, character.level));
        final Item wielded = attackTool;
        boolean proficient=true;
        if(wielded instanceof Weapon)
        {
            if(character.characterClass==CoreClass.CLERIC) proficient=Crownfall5eCleric2024.weaponProficiency(attacker,(Weapon)wielded);
            if(character.characterClass==CoreClass.DRUID) proficient=Crownfall5eDruid2024.weaponProficiency(attacker,(Weapon)wielded);
            if(character.characterClass==CoreClass.WIZARD) proficient=!Crownfall5eCleric2024.martialWeapon((Weapon)wielded);
        }
        final int proficiency=proficient?proficiencyBonus(level):0;
        final boolean monkWeapon=character.characterClass==CoreClass.MONK && wielded instanceof Weapon
            && Crownfall5eMonkFocus2024.monkWeapon((Weapon)wielded) && Crownfall5eMonkFocus2024.martialArts(attacker);
        final int abilityCode = result.monkStrike || monkWeapon
            ?Crownfall5eMonkFocus2024.strikeAbility(attacker):attackAbilityCode(attacker,wielded);

        final int abilityScore = attacker.charStats().getStat(abilityCode);
        final int shaped=Crownfall5eWildShape.attack(attacker);
        final int attackBonus=shaped!=Integer.MIN_VALUE?shaped:proficiency+abilityModifier(abilityScore)
            + Crownfall5eFightingStyles.archeryAttackBonus(attacker,(wielded instanceof Weapon)?(Weapon)wielded:null);
        final int targetAC = armorClass(defender);
        final boolean melee=Crownfall5eMovement.melee(wielded)
            && Crownfall5eMobTopple2024.range(attacker,defender)<=Crownfall5eMovement.reach(attacker,(wielded instanceof Weapon)?(Weapon)wielded:null);
        result.maneuver=Crownfall5eBattleMaster.beforeAttack(attacker,defender,melee,primaryWeaponRoll && MUDFight.attackActionActive(attacker));
        result.window=Crownfall5eActiveFeatures.round();
        final boolean patientDefense=Crownfall5eMonkFocus2024.dodging(defender,result.window)
            && CMLib.flags().canBeSeenBy(attacker,defender);
        final boolean recklessExposure=Crownfall5eRecklessAttack.exposed(defender,result.window);
        final boolean elusive=Crownfall5eRogueFeatures.suppressesAttackAdvantage(defender) || Crownfall5eClockwork2024.inTrance(defender);
        final Crownfall5eMasteryEffects2024.Roll mastery=Crownfall5eMobMastery2024.consume(attacker,defender);
        final int proneRange=Crownfall5eMobTopple2024.range(attacker,defender);
        final boolean proneTarget=Crownfall5eMobTopple2024.prone(defender);
        final boolean downed=Crownfall5eConditions.downed(defender) || Crownfall5eMartialConditions.unconscious(defender);
        final boolean studied=Crownfall5eFighterFeatures.studied(attacker,defender);
        final boolean disadvantage=Crownfall5eShadowMonk2024.obscured(attacker,defender)||Crownfall5eShadowMonk2024.unseen(defender,attacker)||patientDefense||mastery.disadvantage||Crownfall5eBattleMaster.goaded(attacker,defender)||Crownfall5eWildHeart2024.lion(attacker,defender)||Crownfall5eGreatOldOne2024.readsAttacks(defender,attacker)||Crownfall5eArchfey2024.taunted(attacker,defender)||Crownfall5eArchfey2024.unseen(defender,attacker)||Crownfall5eFeyStep2024.obscures(attacker,defender)||Crownfall5eMartialConditions.attacksHaveDisadvantage(attacker)
            || Crownfall5ePaladin2024.seesFearSource(attacker) || Crownfall5eWildSurges.afraid(attacker) || Crownfall5eBerserker2024.seesFearSource(attacker)
            || Crownfall5eWildSurges.unseen(defender,attacker) || Crownfall5eRanger2024.unseenInCombat(defender,attacker)
            ||Crownfall5eTopple2024.attackDisadvantage(
            Crownfall5eMobTopple2024.prone(attacker),proneTarget,proneRange);
        final boolean strength=abilityCode==CharStats.STAT_STRENGTH;
        final Crownfall5eBrutalStrike2024.Roll reckless=character.characterClass==CoreClass.BARBARIAN
            ? Crownfall5eRecklessAttack.attack(attacker,level,strength,primaryWeaponRoll && wielded instanceof Weapon,
                                               disadvantage,result.window) : null;
        result.strike=reckless==null?null:reckless.strike;
        result.frenzy=reckless!=null && strength && Crownfall5eBerserker2024.frenzyEligible(attacker,result.window);
        final boolean aim=Crownfall5eInitiative.consumeAim(attacker);
        final boolean conditionAdvantage=Crownfall5eMartialConditions.grantsAttackAdvantage(defender);
        final boolean guiding=Crownfall5eCelestial2024.takeGuidance(defender);
        final boolean distracted=Crownfall5eBattleMaster.attackAdvantage(attacker,defender);
        final boolean feint=result.maneuver!=null && result.maneuver.type==Crownfall5eBattleMaster.Maneuver.FEINTING_ATTACK;
        final boolean shadowStep=Crownfall5eShadowMonk2024.takeAdvantage(attacker,melee);
        final boolean advantage=result.strike==null && !elusive && (shadowStep || Crownfall5eAssassin2024.attackAdvantage(attacker,defender) || Crownfall5eShadowMonk2024.unseen(attacker,defender) || distracted || feint || aim || conditionAdvantage || guiding || Crownfall5eZealot2024.inspired(attacker) || Crownfall5eWildHeart2024.wolf(attacker,defender) || Crownfall5eGreatOldOne2024.readsAttacks(attacker,defender) || Crownfall5eArchfey2024.unseen(attacker,defender) || Crownfall5eMartialConditions.unseen(attacker,defender) || recklessExposure || (reckless!=null && reckless.advantage)
            || (character.characterClass==CoreClass.RANGER && Crownfall5eRanger2024.precise(attacker,defender))
            || Crownfall5eWildSurges.unseen(attacker,defender) || Crownfall5eRanger2024.unseenInCombat(attacker,defender)
            || Crownfall5eWildShape.packTactics(attacker,defender) || mastery.advantage || studied || downed || Crownfall5eTopple2024.attackAdvantage(proneTarget,proneRange));
        final int sundering=Crownfall5eRecklessAttack.sundering(attacker,defender,result.window);
        result.advantage=advantage && !disadvantage;
        result.disadvantage=disadvantage && !advantage;
        final Crownfall5eWildMagic2024.Roll rolled=Crownfall5eWildMagic2024.roll(attacker,Crownfall5eDiviner2024.Test.ATTACK,advantage,disadvantage,null);
        final int naturalRoll=rolled.natural;
        result.natural=naturalRoll;
        result.total=rolled.total()+attackBonus+sundering;
        Crownfall5eWildSurges.action(attacker);
        Crownfall5eArchfey2024.breakInvisibility(attacker);

        if(naturalRoll == 1)
        {
            final boolean hit=Crownfall5eStrokeOfLuck.consumeAttackMiss(attacker);
            result.critical=hit;
            return hit;
        }
        final int criticalThreshold=Crownfall5eSubclasses.criticalThreshold(
            className,level,Crownfall5eSubclasses.selected(attacker));
        if(naturalRoll >= criticalThreshold)
        {
            result.critical=true;
            return true;
        }
        final int baseTotal=result.total;
        // A successful attack must not consume miss-only resources. Previously,
        // an unassisted miss returned true and incorrectly hit the defender.
        if(!Crownfall5eAttackResolution.needsMissRecovery(baseTotal,targetAC))
        {
            if(Crownfall5eEldritchKnight2024.blocksHit(defender,baseTotal,targetAC)) return false;
            result.critical=downed && proneRange==0;
            return true;
        }
        final int inspiration=Crownfall5eActiveFeatures.consumeBardicInspirationBonus(attacker);
        final int inspiredTotal=baseTotal+inspiration;
        final int precision=result.maneuver==null?Crownfall5eBattleMaster.consumePrecisionBonus(attacker,inspiredTotal,targetAC):0;
        result.precision=precision!=0;
        result.total=inspiredTotal+precision;
        final boolean hit=Crownfall5eAttackResolution.hitsAfterRecovery(baseTotal,inspiration,precision,targetAC);
        if(hit && Crownfall5eEldritchKnight2024.blocksHit(defender,result.total,targetAC)) return false;
        final boolean stroked=!hit && Crownfall5eStrokeOfLuck.consumeAttackMiss(attacker);
        result.critical=stroked || (hit && downed && proneRange==0);
        return hit || stroked;
    }
}
