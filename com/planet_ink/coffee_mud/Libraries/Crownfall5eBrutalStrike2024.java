package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

/** 2024 Barbarian rules. No engine dependencies; all timing uses the caller's combat clock. */
public final class Crownfall5eBrutalStrike2024 {
    private Crownfall5eBrutalStrike2024() {}

    public enum Blow { FORCEFUL, HAMSTRING, STAGGERING, SUNDERING }

    /** Immutable selection passed directly from a single roll to its damage resolution. */
    public static final class Choice {
        public final Blow first, second;
        public final int followSteps;
        private final int level;

        public Choice(int level, Blow first, Blow second, int followSteps) {
            if(level<9 || level>20 || first==null || first==second
               || (second!=null && level<17) || (level<13 && (advanced(first)||advanced(second)))
               || followSteps<0 || followSteps>3 || (followSteps>0 && first!=Blow.FORCEFUL && second!=Blow.FORCEFUL))
                throw new IllegalArgumentException("Invalid Brutal Strike selection for this level.");
            this.level=level;
            this.first=first;
            this.second=second;
            this.followSteps=followSteps;
        }

        private static boolean advanced(Blow b) {
            return b==Blow.STAGGERING || b==Blow.SUNDERING;
        }
        public boolean has(Blow b) { return b!=null && (first==b || second==b); }
        public int dice(boolean critical) { return (level>=17?2:1)*(critical?2:1); }
        public boolean validAt(int currentLevel) { return currentLevel==level; }
    }

    public static final class Roll {
        public final boolean advantage;
        public final Choice strike;
        private Roll(boolean advantage, Choice strike) {
            this.advantage=advantage;
            this.strike=strike;
        }
    }

    public static final class Turn {
        private long window=-1;
        private boolean reckless, armed, spent;
        private Choice choice;

        public synchronized boolean arm(long now, Choice selected) {
            if(now<0 || now<window || (now==window && (!reckless || spent))) return false;
            armed=now!=window;
            choice=selected;
            return true;
        }
        public synchronized void cancel() {
            armed=false;
            choice=null;
        }
        public synchronized boolean exposed(long now) { return window==now && reckless; }
        public synchronized Roll attack(long now, int level, boolean strength, boolean eligible, boolean disadvantage) {
            if(now<0 || now<window || level<2 || level>20) return new Roll(false,null);
            if(window!=now) {
                if(!armed) choice=null;
                window=now;
                reckless=armed;
                armed=false;
                spent=false;
            }
            if(!reckless || !strength) return new Roll(false,null);
            if(eligible && !disadvantage && !spent && choice!=null && choice.validAt(level)) {
                final Choice selected=choice;
                choice=null;
                spent=true;
                return new Roll(false,selected);
            }
            return new Roll(true,null);
        }
    }

    /** A newer application replaces the old one. A source never consumes its own Sundering bonus. */
    public static final class Effects<T> {
        private final Map<T,Long> staggering=new WeakHashMap<>();
        private final Map<T,Long> blocked=new WeakHashMap<>();
        private final Map<T,Long> sundering=new WeakHashMap<>();
        private final Map<T,WeakReference<T>> origin=new WeakHashMap<>();
        private final Map<T,BooleanSupplier> untilNextTurn=new WeakHashMap<>();

        public synchronized void hit(T source, T target, Choice choice, long now) {
            hit(source,target,choice,now,null);
        }
        public synchronized void hit(T source, T target, Choice choice, long now, BooleanSupplier boundary) {
            if(source==null || target==null || source==target || choice==null || now<0) return;
            if(choice.has(Blow.STAGGERING)) {
                staggering.put(target,now);
                blocked.put(target,now);
            }
            if(choice.has(Blow.SUNDERING)) {
                sundering.put(target,now);
                origin.put(target,new WeakReference<>(source));
                if(boundary==null) untilNextTurn.remove(target);
                else untilNextTurn.put(target,boundary);
            }
        }
        public synchronized boolean nextSave(T target) {
            return target!=null && staggering.remove(target)!=null;
        }
        public synchronized boolean blocksOpportunity(T target, long now) {
            return target!=null && Long.valueOf(now).equals(blocked.get(target));
        }
        public synchronized int attackBonus(T source, T target, long now) {
            if(source==null || target==null || source==target || !sundering.containsKey(target)) return 0;
            final BooleanSupplier boundary=untilNextTurn.get(target);
            final boolean active=boundary==null?Long.valueOf(now).equals(sundering.get(target)):boundary.getAsBoolean();
            if(active && origin.get(target).get()==source) return 0;
            sundering.remove(target);
            origin.remove(target);
            untilNextTurn.remove(target);
            return active?5:0;
        }
    }

    public static int push(int range, int limit) {
        return range<0 || range>=limit ? range : range+Math.min(3,limit-range);
    }
    public static int follow(int pushed, int requested, int speedFeet) {
        return Math.max(0,pushed-Math.min(Math.max(0,requested),Math.max(0,speedFeet)/10));
    }
}
