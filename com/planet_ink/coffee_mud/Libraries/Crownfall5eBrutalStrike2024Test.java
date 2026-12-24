package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Libraries.Crownfall5eBrutalStrike2024.*;
import static com.planet_ink.coffee_mud.Libraries.Crownfall5eBrutalStrike2024.Blow.*;

public final class Crownfall5eBrutalStrike2024Test {
    private static int checks;
    private static void check(boolean ok,String detail) {
        if(!ok) throw new AssertionError(detail);
        checks++;
    }
    private static void reject(int level,Blow a,Blow b,int steps) {
        try { new Choice(level,a,b,steps); }
        catch(IllegalArgumentException expected) { checks++; return; }
        throw new AssertionError("Invalid selection accepted: "+level+" "+a+" "+b+" "+steps);
    }
    public static void main(String[] args) {
        reject(8,FORCEFUL,null,0);
        reject(21,FORCEFUL,null,0);
        reject(12,STAGGERING,null,0);
        reject(12,SUNDERING,null,0);
        reject(16,HAMSTRING,FORCEFUL,0);
        reject(17,SUNDERING,SUNDERING,0);
        reject(17,null,FORCEFUL,0);
        reject(17,HAMSTRING,null,1);
        reject(17,FORCEFUL,null,-1);
        reject(17,FORCEFUL,null,4);
        Choice basic=new Choice(9,FORCEFUL,null,2);
        Choice improved=new Choice(13,STAGGERING,null,0);
        Choice dual=new Choice(17,STAGGERING,SUNDERING,0);
        check(basic.dice(false)==1&&basic.dice(true)==2,"basic dice");
        check(improved.dice(false)==1&&improved.dice(true)==2,"level 13 dice");
        check(dual.dice(false)==2&&dual.dice(true)==4,"level 17 dice");
        check(new Choice(20,HAMSTRING,FORCEFUL,3).has(FORCEFUL),"second blow follows");
        check(dual.has(STAGGERING)&&dual.has(SUNDERING)&&!dual.has(HAMSTRING),"distinct choices");
        check(Crownfall5eFeatures.features("Barbarian",20).stream().noneMatch(f->f.name.equals("Brutal Critical")),"no legacy display");
        check(Crownfall5eFeatures.features("Barbarian",9).stream().anyMatch(f->f.name.equals("Brutal Strike")),"level 9 display");

        Turn turn=new Turn();
        check(turn.arm(0,basic)&&!turn.exposed(0),"no early exposure");
        check(!turn.attack(0,9,false,true,false).advantage&&turn.exposed(0),"Dex first attack starts exposure");
        check(turn.attack(0,9,true,false,false).strike==null,"secondary attack does not spend");
        Roll blocked=turn.attack(0,9,true,true,true);
        check(blocked.advantage&&blocked.strike==null,"disadvantage prevents strike");
        Roll chosen=turn.attack(0,9,true,true,false);
        check(!chosen.advantage&&chosen.strike==basic,"eligible roll forgoes advantage");
        check(!turn.arm(0,basic),"even a miss spends the attempt");
        check(turn.attack(0,9,true,true,false).advantage,"later attacks retain advantage");
        turn.cancel();
        check(turn.exposed(0)&&!turn.exposed(1),"cannot cancel exposure");
        check(!turn.attack(1,9,true,true,false).advantage,"no auto-repeat");
        check(!turn.arm(1,basic),"cannot turn reckless after first attack");
        check(turn.arm(2,null)&&turn.attack(2,9,true,true,false).advantage,"ordinary reckless");
        check(turn.arm(2,basic)&&turn.attack(2,9,true,true,false).strike==basic,"choose later swing");
        check(turn.arm(3,basic)&&turn.attack(3,8,true,true,false).strike==null,"level recheck");
        check(turn.attack(4,9,true,true,false).strike==null,"unspent strike expires");
        check(turn.arm(5,basic),"next window");
        turn.cancel();
        check(!turn.attack(5,9,true,true,false).advantage,"cancel before attack");

        Turn later=new Turn();
        later.arm(8,null);
        later.attack(8,9,true,true,false);
        later.arm(8,basic);
        check(later.attack(9,9,true,true,false).strike==null&&!later.exposed(9),"late selection does not rearm next window");
        Effects<Object> effects=new Effects<>();
        Object a=new Object(),b=new Object(),c=new Object(),d=new Object();
        effects.hit(a,b,dual,4);
        check(effects.blocksOpportunity(b,4)&&!effects.blocksOpportunity(b,5),"reaction window");
        check(effects.attackBonus(a,b,4)==0,"self excluded");
        check(effects.attackBonus(c,d,4)==0,"wrong target");
        check(effects.attackBonus(c,b,4)==5&&effects.attackBonus(d,b,4)==0,"single bonus");
        check(effects.nextSave(b)&&!effects.nextSave(b),"one save");
        check(effects.blocksOpportunity(b,4),"save does not clear reaction block");
        effects.hit(a,b,dual,5);
        effects.hit(c,b,dual,5);
        check(effects.attackBonus(c,b,5)==0&&effects.attackBonus(d,b,5)==5,"replacement does not stack");
        check(effects.nextSave(b)&&!effects.nextSave(b),"stagger does not stack");
        effects.hit(a,b,dual,6);
        check(effects.attackBonus(c,b,7)==0,"expired Sundering");
        check(effects.nextSave(b),"next save remains pending after window");
        check(Crownfall5eBrutalStrike2024.push(0,5)==3,"push 15 feet");
        check(Crownfall5eBrutalStrike2024.push(2,3)==3,"room boundary");
        check(Crownfall5eBrutalStrike2024.push(-1,5)==-1,"unknown range");
        check(Crownfall5eBrutalStrike2024.follow(3,3,30)==0,"half speed");
        check(Crownfall5eBrutalStrike2024.follow(3,3,15)==2,"hamstrung pursuit");
        check(Crownfall5eBrutalStrike2024.follow(3,1,30)==2,"optional pursuit");
        Crownfall5eMovementMastery2024.SlowBudget budget=new Crownfall5eMovementMastery2024.SlowBudget();
        budget.hamstring(9);
        check(budget.penalty(9)==15&&budget.penalty(10)==0,"hamstring duration");
        budget.record(9);
        budget.hamstring(9);
        check(budget.penalty(9)==15,"no hamstring stacking");
        budget.refresh(9);
        check(budget.penalty(9)==25&&!budget.allows(9,30),"Slow combines without resetting budget");
        check(budget.allows(10,30)&&!budget.active(10),"restored movement");
        System.out.println("Stage 93 Brutal Strike: "+checks+" checks passed.");
    }
}
