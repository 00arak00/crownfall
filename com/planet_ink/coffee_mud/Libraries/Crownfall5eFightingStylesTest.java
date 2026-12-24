package com.planet_ink.coffee_mud.Libraries;

public class Crownfall5eFightingStylesTest
{
    private static void check(final boolean ok, final String message)
    { if(!ok) throw new RuntimeException("FAIL: "+message); }
    public static void main(final String[] args)
    {
        check(Crownfall5eFightingStyles.availableSlots("FIGHTER",1,"")==1,"Fighter style at level 1");
        check(Crownfall5eFightingStyles.availableSlots("PALADIN",1,"")==0,"Paladin waits until level 2");
        check(Crownfall5eFightingStyles.availableSlots("RANGER",2,"")==1,"Ranger style at level 2");
        check(Crownfall5eFightingStyles.availableSlots("FIGHTER",9,"CHAMPION")==1,"Champion extra style not before 10");
        check(Crownfall5eFightingStyles.availableSlots("FIGHTER",10,"CHAMPION")==2,"Champion extra style at 10");
        check(Crownfall5eFightingStyles.archeryAttackBonus(true,true)==2,"Archery adds +2 to ranged attacks");
        check(Crownfall5eFightingStyles.archeryAttackBonus(true,false)==0,"Archery does not improve melee attacks");
        check(Crownfall5eFightingStyles.defenseACBonus(true,true)==1,"Defense adds +1 AC while armored");
        check(Crownfall5eFightingStyles.defenseACBonus(true,false)==0,"Defense requires armor");
        check(Crownfall5eFightingStyles.duelingDamageBonus(true,true,true,false)==2,"Dueling adds +2 with eligible one-handed melee");
        check(Crownfall5eFightingStyles.duelingDamageBonus(true,true,true,true)==0,"Dueling stops with another weapon in hand");
        check(Crownfall5eFightingStyles.duelingDamageBonus(true,false,true,false)==0,"Dueling does not apply to ranged attacks");
        check(Crownfall5eFightingStyles.normalize("dueling").equals("DUELING"),"style normalization");
        check(Crownfall5eFightingStyles.normalize("Great Weapon").length()==0,"unsupported style rejected");
        System.out.println("PASS: Fighting style progression and Archery/Defense/Dueling mechanics.");
    }
}
