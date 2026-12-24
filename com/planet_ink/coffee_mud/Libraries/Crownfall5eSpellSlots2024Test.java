package com.planet_ink.coffee_mud.Libraries;

import java.util.Arrays;

public final class Crownfall5eSpellSlots2024Test
{
    private static int checks=0;
    private static void check(final boolean ok,final String msg)
    { checks++; if(!ok) throw new AssertionError(msg); }
    public static void main(final String[] args)
    {
        check(Arrays.equals(Crownfall5eSpellSlots2024.maximumSlots("Paladin",1),new int[]{2}),"paladin level 1");
        check(Arrays.equals(Crownfall5eSpellSlots2024.maximumSlots("Ranger",1),new int[]{2}),"ranger level 1");
        check(Arrays.equals(Crownfall5eSpellSlots2024.maximumSlots("paladin",5),new int[]{4,2}),"paladin level 5");
        for(final String name:new String[]{"paladin","ranger"})
        {
            check(Arrays.equals(Crownfall5eSpellSlots2024.maximumSlots(name,16),new int[]{4,3,3,2}),name+" level 16");
            for(int level=17;level<=20;level++)
            {
                final int fifthSlots=level<19?1:2;
                check(Arrays.equals(Crownfall5eSpellSlots2024.maximumSlots(name,level),new int[]{4,3,3,3,fifthSlots}),name+" level "+level);
            }
        }
        check(Arrays.equals(Crownfall5eSpellSlots2024.maximumSlots("wizard",1),new int[]{2}),"wizard level 1");
        check(Arrays.equals(Crownfall5eSpellSlots2024.maximumSlots("cleric",20),new int[]{4,3,3,3,3,2,2,1,1}),"cleric level 20");
        check(Crownfall5eSpellSlots2024.maximumSlots("warlock",10).length==0,"pact separate");
        check(Crownfall5eSpellSlots2024.maximumSlots("fighter",10).length==0,"no subclass assumptions");
        check(Crownfall5eSpellSlots2024.maximumSlots("wizard",0).length==0,"invalid low level");
        check(Crownfall5eSpellSlots2024.maximumSlots("wizard",21).length==0,"invalid high level");
        check(Crownfall5eSpellSlots2024.pactSlotCount(1)==1,"pact level 1 count");
        check(Crownfall5eSpellSlots2024.pactSlotCount(2)==2,"pact level 2 count");
        check(Crownfall5eSpellSlots2024.pactSlotCount(11)==3,"pact level 11 count");
        check(Crownfall5eSpellSlots2024.pactSlotCount(17)==4,"pact level 17 count");
        check(Crownfall5eSpellSlots2024.pactSlotLevel(9)==5,"pact level 9 slot level");
        check(Crownfall5eSpellSlots2024.pactSlotLevel(0)==0,"invalid pact level");
        check(Crownfall5eSpellSlots2024.canSpendSlot("paladin",1,1,2),"spend legal");
        check(!Crownfall5eSpellSlots2024.canSpendSlot("paladin",1,2,1),"no second level");
        check(!Crownfall5eSpellSlots2024.canSpendSlot("paladin",1,1,3),"reject over maximum");
        check(!Crownfall5eSpellSlots2024.canSpendSlot("paladin",1,1,0),"reject exhausted");
        final int[] mutated=Crownfall5eSpellSlots2024.maximumSlots("wizard",1); mutated[0]=99;
        check(Crownfall5eSpellSlots2024.maximumSlots("wizard",1)[0]==2,"defensive copy");
        System.out.println("Stage 77: "+checks+" assertions passed");
    }
}
