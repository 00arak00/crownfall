package com.planet_ink.coffee_mud.Libraries;

import java.util.function.BooleanSupplier;
/** Bonus-action, slotted casting, and Rage timing for approximate six-second MUD rounds.
 * Pure state: callers supply monotonically increasing, nonnegative round numbers.
 * All mutations of a character's state must be serialized by its caller.
 */
public final class Crownfall5eActionTiming2024 {
    private Crownfall5eActionTiming2024() {}
    public static final long ROUND_NANOS=6000000000L;
    public static final int MAX_RAGE_ROUNDS=100;
    public static final class State {
        private long bonusRound=-1, slotCastRound=-1, start=-1, expiry=-1;
        private boolean slotCastPending;
        private long slotCastTurn=-1;
        private boolean persistent;
        private BooleanSupplier rageBoundary;
        private long rageTurn;
        public boolean bonusAvailable(long round) { return round>=0 && round>bonusRound; }
        public boolean spendBonus(long round) {
            if(!bonusAvailable(round)) return false;
            bonusRound=round; return true;
        }
        boolean beginSlotCast(long round, long turn) {
            if(turn<0 || slotCastPending || (turn>0 ? turn<=slotCastTurn : round<0 || round<=slotCastRound))
                return false;
            slotCastPending=true;
            return true;
        }
        boolean slotCastPending() { return slotCastPending; }
        void carryManagedSlotCast(long turn,long round) {
            if(turn>0 && turn==slotCastTurn) slotCastRound=Math.max(slotCastRound,round);
        }
        void finishSlotCast(long round, long turn, boolean invoked) {
            if(invoked)
            {
                if(turn>0) slotCastTurn=turn;
                else slotCastRound=round;
            }
            slotCastPending=false;
        }
        public boolean raging(long round) {
            return start>=0 && round>=start && round<expiry && (rageBoundary==null || rageBoundary.getAsBoolean());
        }
        public boolean startRage(long round, int level) {
            return startRage(round,level,false);
        }
        boolean startRage(long round, int level, boolean managed) {
            if(level<1 || level>20 || raging(round) || (!managed && !spendBonus(round))) return false;
            start=round; persistent=level>=15;
            expiry=round+(persistent?MAX_RAGE_ROUNDS:2);
            return true;
        }
        void bindRage(long turn, BooleanSupplier boundary) {
            if(persistent || turn<=0 || boundary==null) return;
            rageTurn=turn;
            rageBoundary=boundary;
            expiry=start+MAX_RAGE_ROUNDS;
        }
        boolean canExtendOnTurn(long round,long turn) {
            return rageBoundary!=null && raging(round) && turn>rageTurn;
        }
        boolean usesInitiativeRage() { return rageBoundary!=null; }
        void leaveManagedRage(long round,long lastOwnedTurn) {
            if(rageBoundary==null || !raging(round)) return;
            expiry=Math.min(expiry,round+(lastOwnedTurn==rageTurn?2:1));
            rageBoundary=null;
        }
        public boolean canExtend(long round) {
            return raging(round) && !persistent && round>start && Math.min(start+MAX_RAGE_ROUNDS,round+2)>expiry;
        }
        public boolean extendByAttackOrSave(long round) {
            if(!canExtend(round)) return false;
            expiry=Math.min(start+MAX_RAGE_ROUNDS,round+2); return true;
        }
        public boolean extendByBonus(long round) {
            if(!canExtend(round) || !spendBonus(round)) return false;
            return extendByAttackOrSave(round);
        }
        public void endRage() { start=-1; expiry=-1; persistent=false; rageBoundary=null; rageTurn=0; }
        public boolean persistent() { return persistent; }
        public boolean checkRage(long round, boolean heavyArmor, boolean incapacitated, boolean unconscious) {
            if(!raging(round) || heavyArmor || unconscious || (!persistent && incapacitated)) {
                endRage(); return false;
            }
            return true;
        }
    }
}
