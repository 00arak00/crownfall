package com.planet_ink.coffee_mud.Libraries;
public final class Crownfall5eAttackResolutionTest {
    private static int count=0;
    private static void check(boolean value) { if(!value) throw new AssertionError("case "+(count+1)); count++; }
    public static void main(String[] args) {
        check(!Crownfall5eAttackResolution.needsMissRecovery(15,15));
        check(!Crownfall5eAttackResolution.needsMissRecovery(16,15));
        check(Crownfall5eAttackResolution.needsMissRecovery(14,15));
        check(!Crownfall5eAttackResolution.hitsAfterRecovery(14,0,0,15));
        check(Crownfall5eAttackResolution.hitsAfterRecovery(14,1,0,15));
        check(Crownfall5eAttackResolution.hitsAfterRecovery(12,1,2,15));
        check(!Crownfall5eAttackResolution.hitsAfterRecovery(12,1,1,15));
        check(!Crownfall5eAttackResolution.hitsAfterRecovery(14,-3,-2,15));
        check(Crownfall5eAttackResolution.hitsAfterRecovery(Integer.MAX_VALUE,6,0,Integer.MAX_VALUE));
        check(!Crownfall5eAttackResolution.hitsAfterRecovery(Integer.MIN_VALUE,0,0,10));
        System.out.println("Crownfall5eAttackResolutionTest: "+count+" passed");
    }
}
