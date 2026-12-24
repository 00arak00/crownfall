package com.planet_ink.coffee_mud.Libraries;

public class Crownfall5eCombatTest
{
    private static void check(final boolean ok, final String message)
    {
        if(!ok) throw new RuntimeException(message);
    }

    public static void main(final String[] args)
    {
        check(Crownfall5eCombat.abilityModifier(8) == -1, "DEX 8 modifier");
        check(Crownfall5eCombat.abilityModifier(10) == 0, "DEX 10 modifier");
        check(Crownfall5eCombat.abilityModifier(18) == 4, "DEX 18 modifier");
        check(Crownfall5eCombat.proficiencyBonus(1) == 2, "level 1 proficiency");
        check(Crownfall5eCombat.proficiencyBonus(5) == 3, "level 5 proficiency");
        check(Crownfall5eCombat.proficiencyBonus(9) == 4, "level 9 proficiency");
        check(Crownfall5eCombat.proficiencyBonus(13) == 5, "level 13 proficiency");
        check(Crownfall5eCombat.proficiencyBonus(17) == 6, "level 17 proficiency");

        check(Crownfall5eCombat.armorProfileForID("PaddedArmor").baseAC == 11, "padded armor mapping");
        check(Crownfall5eCombat.armorProfileForID("StuddedLeatherArmor").baseAC == 12, "studded leather mapping");
        check(Crownfall5eCombat.armorProfileForID("ScaleMail").baseAC == 14, "scale mail mapping");
        check(Crownfall5eCombat.armorProfileForID("ChainMailArmor").baseAC == 16, "chain mail mapping");
        check(Crownfall5eCombat.armorProfileForID("SplintMail").baseAC == 17, "splint mapping");
        check(Crownfall5eCombat.armorProfileForID("FullPlate").baseAC == 18, "plate mapping");
        check(Crownfall5eCombat.armorProfileForID("GenArmor") == null, "unknown generic armor is not guessed");

        check(Crownfall5eCombat.armorClass(18, 10, Crownfall5eCombat.ArmorDexterityRule.UNARMORED, 0, 0) == 14, "unarmored AC");
        check(Crownfall5eCombat.armorClass(18, 11, Crownfall5eCombat.ArmorDexterityRule.LIGHT, 0, 0) == 15, "light armor AC");
        check(Crownfall5eCombat.armorClass(18, 14, Crownfall5eCombat.ArmorDexterityRule.MEDIUM, 0, 2) == 18, "medium armor plus shield AC");
        check(Crownfall5eCombat.armorClass(18, 18, Crownfall5eCombat.ArmorDexterityRule.HEAVY, 0, 2) == 20, "heavy armor plus shield AC");
        check(Crownfall5eCombat.armorClass(8, 14, Crownfall5eCombat.ArmorDexterityRule.MEDIUM, 0, 0) == 13, "negative DEX applies in medium armor");
        check(Crownfall5eCombat.weaponProfileForID("Dagger").diceCount == 1, "dagger dice count");
        check(Crownfall5eCombat.weaponProfileForID("Dagger").dieSize == 4, "dagger die size");
        check(Crownfall5eCombat.weaponProfileForID("Rapier").finesse, "rapier finesse");
        check(Crownfall5eCombat.weaponProfileForID("Shortsword").finesse, "shortsword finesse");
        check(!Crownfall5eCombat.weaponProfileForID("Longsword").finesse, "longsword not finesse");
        check(Crownfall5eCombat.weaponProfileForID("TwoHandedSword").diceCount == 2, "greatsword 2d6");
        check(Crownfall5eCombat.weaponProfileForID("BattleAxe").dieSize == 8, "battleaxe d8");
        check(Crownfall5eCombat.weaponProfileForID("WarHammer").dieSize == 8, "warhammer d8");
        check(Crownfall5eCombat.weaponProfileForID("GenWeapon") == null, "unknown generic weapon not guessed");
        check(Crownfall5eCombat.damageFromRolls(new int[] {4}, 3) == 7, "dagger roll plus ability");
        check(Crownfall5eCombat.damageFromRolls(new int[] {4,3}, 3) == 10, "critical doubles dice only");
        check(Crownfall5eCombat.damageFromRolls(new int[] {1}, -2) == 1, "minimum weapon damage");
        check(Crownfall5eCombat.savingThrowBonus(16,5,true) == 6, "proficient save bonus");
        check(Crownfall5eCombat.savingThrowBonus(8,1,false) == -1, "unproficient save bonus");
        check(Crownfall5eCombat.skillCheckBonus(18,5,true,false) == 7, "proficient skill bonus");
        check(Crownfall5eCombat.skillCheckBonus(18,5,true,true) == 10, "expertise skill bonus");
        check(Crownfall5eCombat.Skill.STEALTH.abilityCode == com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_DEXTERITY, "stealth ability mapping");
        check(Crownfall5eCombat.Skill.ATHLETICS.abilityCode == com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_STRENGTH, "athletics ability mapping");
        check(Crownfall5eCombat.classSavingThrowProficient("Paladin", Crownfall5eCombat.SavingThrow.WISDOM), "paladin wisdom save");
        check(Crownfall5eCombat.classSavingThrowProficient("paladin", Crownfall5eCombat.SavingThrow.CHARISMA), "paladin charisma save");
        check(!Crownfall5eCombat.classSavingThrowProficient("paladin", Crownfall5eCombat.SavingThrow.STRENGTH), "paladin strength save not proficient");
        check(Crownfall5eCombat.classSavingThrowProficient("Rogue", Crownfall5eCombat.SavingThrow.DEXTERITY), "rogue dex save");
        check(!Crownfall5eCombat.classSavingThrowProficient("UnknownClass", Crownfall5eCombat.SavingThrow.DEXTERITY), "unknown class not guessed");
        check(Crownfall5eCombat.checkBonus(18,5,false,true) == 4, "expertise without proficiency grants no proficiency");
        check(!Crownfall5eCombat.checkTotalMeetsDC(1,10,1,false,false,2), "natural 1 does not auto fail a check");
        check(Crownfall5eCombat.checkTotalMeetsDC(20,10,1,false,false,20), "natural 20 succeeds only when total meets DC");
        check(!Crownfall5eCombat.checkTotalMeetsDC(20,10,1,false,false,21), "natural 20 is not auto success on a check");
        check(Crownfall5eCombat.coreClass("Barbarian").hitDie == 12, "barbarian d12 hit die");
        check(Crownfall5eCombat.coreClass("Fighter").hitDie == 10, "fighter d10 hit die");
        check(Crownfall5eCombat.coreClass("wizard").hitDie == 6, "wizard d6 hit die");
        check(Crownfall5eCombat.coreClass("Unknown") == null, "unknown class is not guessed");
        check(Crownfall5eCombat.xpForLevel(2) == 300, "level 2 XP threshold");
        check(Crownfall5eCombat.xpForLevel(20) == 355000, "level 20 XP threshold");
        check(Crownfall5eCombat.levelForXP(299) == 1, "XP below level 2 threshold");
        check(Crownfall5eCombat.levelForXP(300) == 2, "XP reaches level 2");
        check(Crownfall5eCombat.levelForXP(355000) == 20, "XP reaches level 20");
        check(Crownfall5eCombat.levelForXP(999999) == 20, "level capped at 20");
        check(Crownfall5eCombat.maximumHitPoints("Fighter",1,14) == 12, "fighter level 1 HP");
        check(Crownfall5eCombat.maximumHitPoints("Fighter",2,14) == 20, "fighter level 2 HP fixed average");
        check(Crownfall5eCombat.maximumHitPoints("Wizard",1,8) == 5, "wizard level 1 HP");
        check(Crownfall5eCombat.maximumHitPoints("Wizard",2,8) == 8, "wizard level 2 HP minimum gain");
        check(Crownfall5eCombat.maximumHitPoints("Barbarian",20,16) == 205, "barbarian level 20 HP");
        check(Crownfall5eCombat.hitPointGainPerLevel(Crownfall5eCombat.CoreClass.FIGHTER,14)==8, "fighter level-up HP gain with CON +2");
        check(Crownfall5eCombat.hitPointGainPerLevel(Crownfall5eCombat.CoreClass.WIZARD,4)==1, "wizard level-up minimum HP gain");
        check(Crownfall5eCombat.asiOpportunitiesAtLevel("Fighter",5)==1, "fighter ASI at level 4");
        check(Crownfall5eCombat.asiOpportunitiesAtLevel("Fighter",6)==2, "fighter bonus ASI at level 6");
        check(Crownfall5eCombat.asiOpportunitiesAtLevel("Fighter",14)==5, "fighter bonus ASI at level 14");
        check(Crownfall5eCombat.asiOpportunitiesAtLevel("Rogue",10)==3, "rogue ASI at level 10");
        check(Crownfall5eCombat.asiOpportunitiesAtLevel("Wizard",20)==5, "standard class ASI schedule");
        System.out.println("PASS: combat, skills, saves, class progression, HP gains, and 2014 core-class ASI schedules.");
    }
}
