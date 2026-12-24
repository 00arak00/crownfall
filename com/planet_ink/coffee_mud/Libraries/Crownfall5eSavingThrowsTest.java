package com.planet_ink.coffee_mud.Libraries;

/** Regression tests for the Stage 45 5e saving-throw foundation. */
public class Crownfall5eSavingThrowsTest
{
    private static int tests=0;
    private static void check(final boolean condition, final String message)
    {
        tests++;
        if(!condition) throw new RuntimeException("FAILED: "+message);
    }
    public static void main(final String[] args)
    {
        check(Crownfall5eCombat.classSavingThrowProficient("BARBARIAN",Crownfall5eCombat.SavingThrow.STRENGTH),"Barbarian STR proficiency");
        check(Crownfall5eCombat.classSavingThrowProficient("Fighter",Crownfall5eCombat.SavingThrow.CONSTITUTION),"Fighter CON proficiency");
        check(Crownfall5eCombat.classSavingThrowProficient("Monk",Crownfall5eCombat.SavingThrow.DEXTERITY),"Monk DEX proficiency");
        check(Crownfall5eCombat.classSavingThrowProficient("Paladin",Crownfall5eCombat.SavingThrow.CHARISMA),"Paladin CHA proficiency");
        check(!Crownfall5eCombat.classSavingThrowProficient("Wizard",Crownfall5eCombat.SavingThrow.STRENGTH),"Wizard STR not proficient");
        check(Crownfall5eCombat.classSavingThrowBonus("Wizard",Crownfall5eCombat.SavingThrow.INTELLIGENCE,16,5)==6,"Wizard INT save +6 at level 5");
        check(Crownfall5eCombat.classSavingThrowBonus("Barbarian",Crownfall5eCombat.SavingThrow.DEXTERITY,8,1)==-1,"Barbarian nonproficient DEX -1");
        check(Crownfall5eCombat.savingThrowTotalMeetsDC(10,16,5,true,16),"save total meets DC");
        check(!Crownfall5eCombat.savingThrowTotalMeetsDC(9,16,5,true,16),"save total below DC");
        check(Crownfall5eCombat.savingThrowTotalMeetsDC(20,10,1,false,20),"natural 20 succeeds only by total");
        check(!Crownfall5eCombat.savingThrowTotalMeetsDC(1,10,1,false,2),"natural 1 is not automatic failure if total meets DC");
        System.out.println("Crownfall5eSavingThrowsTest: "+tests+" assertions passed.");
    }
}
