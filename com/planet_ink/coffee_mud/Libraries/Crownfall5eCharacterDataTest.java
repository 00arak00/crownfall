package com.planet_ink.coffee_mud.Libraries;

public class Crownfall5eCharacterDataTest
{
    private static void check(final boolean ok, final String message)
    {
        if(!ok) throw new RuntimeException("FAIL: " + message);
    }

    public static void main(final String[] args)
    {
        check(Crownfall5eCharacterData.parseClass("fighter") == Crownfall5eCombat.CoreClass.FIGHTER,
              "case-insensitive class parsing");
        check(Crownfall5eCharacterData.parseClass("Rogue") == Crownfall5eCombat.CoreClass.ROGUE,
              "class parsing");
        check(Crownfall5eCharacterData.parseClass("not-a-class") == null,
              "unknown class rejected");
        check(Crownfall5eCharacterData.parseExperience("6500") == 6500L,
              "XP parsing");
        check(Crownfall5eCharacterData.parseExperience("-99") == 0L,
              "negative XP clamped");
        check(Crownfall5eCharacterData.parseExperience("bad-data") == 0L,
              "corrupt XP safely defaults");
        check(Crownfall5eCombat.levelForXP(0) == 1, "level 1 XP boundary");
        check(Crownfall5eCombat.levelForXP(355000) == 20, "level 20 XP boundary");
        System.out.println("PASS: 5e character metadata parsing and XP/level boundaries.");
    }
}
