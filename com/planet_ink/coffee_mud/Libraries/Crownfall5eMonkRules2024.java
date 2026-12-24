package com.planet_ink.coffee_mud.Libraries;

/** Engine-independent Monk rules. The adapter serializes activation on the actor. */
public final class Crownfall5eMonkRules2024 {
    private Crownfall5eMonkRules2024() {}

    public static int die(int level) {
        if(level<1 || level>20) throw new IllegalArgumentException("Monk level must be 1-20.");
        return level>=17?12:level>=11?10:level>=5?8:6;
    }
    public static int strikes(int level,boolean flurry) {
        if(level<1 || level>20 || (flurry && level<2)) return 0;
        return flurry?(level>=10?3:2):1;
    }
    public static int perfectRecovery(int level,int points) {
        return level>=15 && level<=20 && points>=0 && points<4?4-points:0;
    }
    public static int damage(int roll,int modifier) {
        return Math.max(0,roll+modifier);
    }
    public static int ability(int strength,int dexterity) {
        return Math.max(strength,dexterity);
    }
    public static final class Defense {
        private long dodge=-1;
        private int temporary;
        public synchronized void activate(long window,int gained) {
            if(window<0 || gained<0) throw new IllegalArgumentException("Invalid defense.");
            dodge=window;
            temporary=Math.max(temporary,gained);
        }
        public synchronized boolean dodging(long now) { return now>=0 && now==dodge; }
        public synchronized int remaining() { return temporary; }
        public synchronized int absorb(int damage) {
            if(damage<=0) return damage;
            int blocked=Math.min(temporary,damage);
            temporary-=blocked;
            return damage-blocked;
        }
        public synchronized void clear(boolean longRest) {
            dodge=-1;
            if(longRest) temporary=0;
        }
    }
}
