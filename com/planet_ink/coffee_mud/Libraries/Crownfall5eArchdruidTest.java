package com.planet_ink.coffee_mud.Libraries;

public final class Crownfall5eArchdruidTest
{
    private static void check(final boolean ok, final String message)
    {
        if(!ok) throw new AssertionError(message);
    }

    public static void main(final String[] args)
    {
        check(Crownfall5eArchdruid.evergreenRecovery(19,0)==0,"Evergreen starts at 20");
        check(Crownfall5eArchdruid.evergreenRecovery(20,0)==1,"Empty pool recovers one");
        check(Crownfall5eArchdruid.evergreenRecovery(20,1)==0,"Nonempty pool does not recover");
        check(Crownfall5eDruid2024.maximum(1)==0 && Crownfall5eDruid2024.maximum(2)==2,"Level-2 Wild Shape unlock");
        check(Crownfall5eDruid2024.maximum(6)==3 && Crownfall5eDruid2024.maximum(17)==4
            && Crownfall5eDruid2024.maximum(20)==4,"Use progression including finite level-20 pool");
        check(Crownfall5eWildShape.capacity(2)==4 && Crownfall5eWildShape.capacity(4)==6
            && Crownfall5eWildShape.capacity(8)==8,"Repertoire progression");
        check(Crownfall5eWildShape.eligible(2,Crownfall5eWildShape.Form.WOLF),"Wolf available at level 2");
        check(!Crownfall5eWildShape.eligible(2,Crownfall5eWildShape.Form.BLACK_BEAR)
            && Crownfall5eWildShape.eligible(4,Crownfall5eWildShape.Form.BLACK_BEAR),"CR 1/2 available at level 4");
        check(!Crownfall5eWildShape.eligible(7,Crownfall5eWildShape.Form.GIANT_EAGLE)
            && Crownfall5eWildShape.eligible(8,Crownfall5eWildShape.Form.GIANT_EAGLE),"Flight available at level 8");
        check(Crownfall5eWildShape.hours(5)==2,"Odd levels round down");
    }
}
