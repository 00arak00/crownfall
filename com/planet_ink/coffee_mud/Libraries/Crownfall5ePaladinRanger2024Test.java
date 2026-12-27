package com.planet_ink.coffee_mud.Libraries;

import static com.planet_ink.coffee_mud.Libraries.Crownfall5eResources2024.Rest.*;

public final class Crownfall5ePaladinRanger2024Test
{
    private static void check(final boolean value, final String message)
    {
        if(!value) throw new AssertionError(message);
    }

    public static void main(final String[] args)
    {
        check(Crownfall5eResources2024.maximum("Paladin","Channel Divinity",2)==0,"Channel Divinity starts at level 3");
        check(Crownfall5eResources2024.maximum("Paladin","Channel Divinity",3)==2,"Two Channel Divinity uses");
        check(Crownfall5eResources2024.maximum("Paladin","Channel Divinity",11)==3,"Level 11 gets three uses");
        check(Crownfall5eResources2024.recovered("Paladin","Channel Divinity",11,0,SHORT)==1,"Short rest returns one");
        check(Crownfall5eResources2024.recovered("Paladin","Channel Divinity",11,0,LONG)==3,"Long rest returns all");
        check(Crownfall5eResources2024.recovered("Paladin","Paladins Smite",2,0,SHORT)==0,"Free Smite needs a long rest");
        check(Crownfall5eResources2024.recovered("Paladin","Faithful Steed",5,0,LONG)==1,"Faithful Steed long rest use");
        check(Crownfall5ePaladinAuras.savingThrowBonus("Paladin",17,18,true,15)==0,"10-foot aura excludes 15 feet");
        check(Crownfall5ePaladinAuras.savingThrowBonus("Paladin",18,18,true,30)==4,"Expansion reaches 30 feet");
        check(!Crownfall5ePaladinAuras.immuneToFrightened("Paladin",18,false,0),"Inactive aura cannot prevent fear");
        check(Crownfall5eResources2024.maximum("Ranger","Favored Enemy",1)==2,"Level-1 free marks");
        check(Crownfall5eResources2024.maximum("Ranger","Favored Enemy",17)==6,"Level-17 free marks");
        check(Crownfall5eResources2024.maximum("Ranger","Tireless",10,18)==4,"Tireless uses Wisdom");
        check(Crownfall5eResources2024.maximum("Ranger","Natures Veil",14,8)==1,"Nature's Veil has a minimum of one");
        check(Crownfall5eRanger2024.markSeconds(2)==3600 && Crownfall5eRanger2024.markSeconds(3)==28800
            && Crownfall5eRanger2024.markSeconds(5)==86400,"Upcast mark extends concentration");
        check(Crownfall5eRanger2024.markDie(19)==6 && Crownfall5eRanger2024.markDie(20)==10,"Foe Slayer upgrades the die");
        check(!Crownfall5ePreparedSpells.canPrepare("Paladin",5,Crownfall5ePaladin2024.STEED_SPELL),"Steed does not occupy a preparation");
        check(!Crownfall5eSpellPreparation2024.canSelectLeveledSpell("Ranger",1,Crownfall5eSpellCatalog.find(Crownfall5eRanger2024.MARK)),
            "Favored Enemy does not occupy a spell selection");
    }
}
