package com.planet_ink.coffee_mud.Libraries;
public final class Crownfall5eActionTiming2024Test {
    private static int checks;
    private static void check(boolean value,String name) { checks++; if(!value) throw new AssertionError(name); }
    public static void main(String[] args) {
        Crownfall5eActionTiming2024.State s=new Crownfall5eActionTiming2024.State();
        check(!s.raging(0),"initially inactive");
        check(s.startRage(0,1),"start");
        check(!s.bonusAvailable(0),"activation spends bonus");
        check(!s.startRage(0,1),"duplicate activation");
        check(!s.extendByAttackOrSave(0),"no extension on starting round");
        check(s.raging(1),"next round active");
        check(!s.raging(2),"expires without extension");
        check(s.extendByAttackOrSave(1),"attack extends even without a hit");
        check(s.bonusAvailable(1),"attack does not spend bonus");
        check(!s.extendByAttackOrSave(1),"no stacked same-round extension");
        check(s.raging(2),"extended");
        check(s.extendByBonus(2),"manual extension");
        check(!s.spendBonus(2),"no second bonus action");
        check(!s.checkRage(3,true,false,false),"heavy armor ends rage");
        check(s.startRage(4,14),"restart");
        check(!s.checkRage(4,false,true,false),"incapacitation ends ordinary rage");
        check(!s.startRage(4,14),"ending does not refund bonus");
        check(s.startRage(5,15),"persistent rage");
        check(s.checkRage(50,false,true,false),"persistent survives incapacitation");
        check(!s.extendByBonus(50),"persistent does not require extension");
        check(s.bonusAvailable(50),"unused extension does not spend bonus");
        check(!s.checkRage(51,false,false,true),"unconscious ends persistent");
        check(s.startRage(52,15),"restart persistent");
        check(s.raging(151) && !s.raging(152),"persistent maximum 100 rounds");
        s.endRage();
        check(s.startRage(200,1),"ordinary restart");
        for(long r=201;r<299;r++) s.extendByAttackOrSave(r);
        check(s.raging(299) && !s.raging(300),"ordinary capped at 100 rounds");
        check(!s.extendByAttackOrSave(299),"cannot exceed cap");
        check(s.spendBonus(300),"Second Wind style bonus spend");
        check(!s.spendBonus(300),"duplicate blocked");
        check(s.spendBonus(301),"next round bonus resets");
        check(s.beginSlotCast(301,0),"bonus action does not consume slotted casting");
        check(s.slotCastPending() && !s.beginSlotCast(302,0),"only one slotted cast can be in flight");
        s.finishSlotCast(301,0,false);
        check(s.beginSlotCast(301,0),"failed invocation leaves the turn available");
        s.finishSlotCast(301,0,true);
        check(!s.slotCastPending() && !s.beginSlotCast(301,0),"a successful cast blocks the same turn");
        check(s.beginSlotCast(302,0),"the next turn allows another slotted cast");
        s.finishSlotCast(302,0,true);
        check(s.bonusAvailable(302),"slotted casting does not consume the bonus action");
        final boolean[] boundary={true};
        check(s.startRage(303,14,true),"managed Rage starts");
        s.bindRage(500,()->boundary[0]);
        check(s.raging(308) && !s.canExtendOnTurn(308,500),"elapsed windows do not end the current initiative Rage");
        check(s.canExtendOnTurn(308,501),"a new owned turn permits one extension");
        s.bindRage(501,()->boundary[0]);
        check(!s.canExtendOnTurn(308,501),"extension is once per owned turn");
        boundary[0]=false;
        check(!s.raging(308),"Rage expires at its explicit end-turn boundary");
        check(Crownfall5eBarbarian2024.relentlessDC(0)==10 && Crownfall5eBarbarian2024.relentlessDC(2)==20,
            "Relentless Rage starts at DC 10 and escalates by five");
        check(Crownfall5eBarbarian2024.strengthTotal(18,23,12)==23
            && Crownfall5eBarbarian2024.strengthTotal(17,23,12)==12,"Indomitable Might applies at Barbarian 18");
        System.out.println("Stage 84 timing: "+checks+" checks passed");
    }
}
