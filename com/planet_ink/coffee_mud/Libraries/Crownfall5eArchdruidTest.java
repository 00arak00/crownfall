package com.planet_ink.coffee_mud.Libraries;

/** Engine-neutral checks for Archdruid Wild Shape resource bypass. */
public final class Crownfall5eArchdruidTest
{
    private static int assertions=0;
    private static void check(final boolean ok) { assertions++; if(!ok) throw new AssertionError("Archdruid check "+assertions); }
    public static void main(final String[] args)
    {
        check(!Crownfall5eArchdruid.hasUnlimitedWildShape("Druid",19));
        check(Crownfall5eArchdruid.hasUnlimitedWildShape("Druid",20));
        check(Crownfall5eArchdruid.hasUnlimitedWildShape("dRuId",21));
        check(!Crownfall5eArchdruid.hasUnlimitedWildShape("Wizard",20));
        check(!Crownfall5eArchdruid.hasUnlimitedWildShape(null,20));
        check(Crownfall5eArchdruid.bypassesResourceSpend("Druid",20,"Wild Shape",1));
        check(Crownfall5eArchdruid.bypassesResourceSpend("Druid",20,"wild shape",2));
        check(!Crownfall5eArchdruid.bypassesResourceSpend("Druid",19,"Wild Shape",1));
        check(!Crownfall5eArchdruid.bypassesResourceSpend("Druid",20,"Ki",1));
        check(!Crownfall5eArchdruid.bypassesResourceSpend("Druid",20,"Wild Shape",0));
        check(!Crownfall5eArchdruid.bypassesResourceSpend("Druid",20,"Wild Shape",-1));
        check(!Crownfall5eArchdruid.bypassesResourceSpend("Druid",20,null,1));
        check(Crownfall5eArchdruid.status("Druid",20).contains("unlimited"));
        System.out.println("Crownfall5eArchdruidTest: "+assertions+" assertions passed.");
    }
}
