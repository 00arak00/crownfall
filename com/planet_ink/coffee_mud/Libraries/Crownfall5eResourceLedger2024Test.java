package com.planet_ink.coffee_mud.Libraries;

/** Pure boundary checks; MOB persistence requires the CoffeeMud integration test environment. */
public final class Crownfall5eResourceLedger2024Test {
    private static int checks=0;
    private static void eq(int expected,int actual) { checks++; if(expected!=actual) throw new AssertionError(expected+" != "+actual); }
    private static void invalid(Runnable r) { checks++; try { r.run(); throw new AssertionError("Expected exception"); } catch(IllegalArgumentException expected) {} }
    public static void main(String[] args) {
        eq(0,Crownfall5eResourceLedger2024.clamp(-5,4));
        eq(4,Crownfall5eResourceLedger2024.clamp(10,4));
        eq(2,Crownfall5eResourceLedger2024.clamp(2,4));
        eq(2,Crownfall5eResourceLedger2024.spendAmount(4,4,2));
        eq(-1,Crownfall5eResourceLedger2024.spendAmount(1,4,2));
        eq(0,Crownfall5eResourceLedger2024.spendAmount(1,4,1));
        invalid(()->Crownfall5eResourceLedger2024.clamp(1,-1));
        invalid(()->Crownfall5eResourceLedger2024.spendAmount(2,4,0));
        invalid(()->Crownfall5eResourceLedger2024.spendAmount(5,4,1));
        eq(1,Crownfall5eResources2024.recovered("Fighter","Second Wind",10,2,Crownfall5eResources2024.Rest.SHORT));
        eq(2,Crownfall5eResources2024.recovered("Fighter","Second Wind",10,2,Crownfall5eResources2024.Rest.LONG));
        System.out.println("Stage75: "+checks+" assertions passed");
    }
}
