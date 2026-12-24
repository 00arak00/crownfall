package com.planet_ink.coffee_mud.Libraries;
/** Pure 5e attack threshold resolution; does not consume character resources. */
public final class Crownfall5eAttackResolution {
    private Crownfall5eAttackResolution() {}
    /** True only when a hit still needs a resource such as inspiration or Precision Attack. */
    public static boolean needsMissRecovery(final int total, final int armorClass) {
        return total < armorClass;
    }
    /** Bonuses are nonnegative: a malformed resource must not penalize an attack. */
    public static boolean hitsAfterRecovery(final int total, final int inspiration,
                                             final int precision, final int armorClass) {
        return (long)total + Math.max(0,inspiration) + Math.max(0,precision) >= armorClass;
    }
}
