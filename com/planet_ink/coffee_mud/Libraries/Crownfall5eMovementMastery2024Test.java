package com.planet_ink.coffee_mud.Libraries;
public final class Crownfall5eMovementMastery2024Test {
 private static int checks;
 private static void check(boolean ok){if(!ok)throw new AssertionError("Check "+(checks+1));checks++;}
 public static void main(String[] args){
  for(String size:new String[]{"Tiny","Small","Medium","Large"})check(Crownfall5eMovementMastery2024.eligibleSize(size));
  for(String size:new String[]{null,"Huge","Gargantuan","unknown",""})check(!Crownfall5eMovementMastery2024.eligibleSize(size));
  check(Crownfall5eMovementMastery2024.eligibleTarget(null,"Human",false));
  check(!Crownfall5eMovementMastery2024.eligibleTarget(null,"Human",true));
  check(!Crownfall5eMovementMastery2024.eligibleTarget(null,"Dragon",false));
  check(Crownfall5eMovementMastery2024.eligibleTarget("Large","Dragon",true));
  check(!Crownfall5eMovementMastery2024.eligibleTarget("Huge","Human",false));
  check(Crownfall5eMovementMastery2024.pushedRange(0,6,true,true)==2);
  check(Crownfall5eMovementMastery2024.pushedRange(2,3,true,true)==3);
  check(Crownfall5eMovementMastery2024.pushedRange(3,3,true,true)==3);
  check(Crownfall5eMovementMastery2024.pushedRange(-1,4,true,true)==-1);
  check(Crownfall5eMovementMastery2024.pushedRange(0,6,false,true)==0);
  check(Crownfall5eMovementMastery2024.pushedRange(0,6,true,false)==0);
  check(Crownfall5eMovementMastery2024.pushedRange(Integer.MAX_VALUE-1,Integer.MAX_VALUE,true,true)==Integer.MAX_VALUE);
  check(Crownfall5eMovementMastery2024.slowApplies(true,true));
  check(!Crownfall5eMovementMastery2024.slowApplies(true,false));
  check(!Crownfall5eMovementMastery2024.slowApplies(false,true));
  check(Crownfall5eMovementMastery2024.movementSteps(30,false)==6);
  check(Crownfall5eMovementMastery2024.movementSteps(30,true)==4);
  check(Crownfall5eMovementMastery2024.movementSteps(5,true)==0);
  check(Crownfall5eMovementMastery2024.movementSteps(-5,true)==0);
  Crownfall5eMovementMastery2024.SlowBudget b=new Crownfall5eMovementMastery2024.SlowBudget();
  check(!b.active(10)&&b.allows(10,30));
  b.refresh(10);check(b.active(10));
  for(int i=0;i<4;i++){check(b.allows(10,30));b.record(10);}
  check(!b.allows(10,30));b.refresh(10);check(!b.allows(10,30));
  check(!b.active(11)&&b.allows(11,30));
  b.refresh(11);check(b.allows(11,30));b.record(11);check(b.allows(11,30));
  check(!b.active(12));
  System.out.println("Stage 87 movement mastery checks passed: "+checks);
 }
}
