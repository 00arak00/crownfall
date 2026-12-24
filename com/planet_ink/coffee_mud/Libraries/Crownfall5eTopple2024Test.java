package com.planet_ink.coffee_mud.Libraries;
public final class Crownfall5eTopple2024Test {
 private static int n;
 private static void check(boolean b){if(!b)throw new AssertionError("Check "+(n+1));n++;}
 public static void main(String[] args){
  check(Crownfall5eTopple2024.dc(3,2)==13);
  check(Crownfall5eTopple2024.dc(5,6)==19);
  check(Crownfall5eTopple2024.dc(-1,2)==9);
  check(Crownfall5eTopple2024.failsSave(10,2,13));
  check(!Crownfall5eTopple2024.failsSave(11,2,13));
  check(!Crownfall5eTopple2024.failsSave(1,12,13));
  check(Crownfall5eTopple2024.failsSave(20,-3,18));
  for(int invalid:new int[]{0,21}){try{Crownfall5eTopple2024.failsSave(invalid,0,10);throw new AssertionError();}catch(IllegalArgumentException ex){check(true);}}
  check(Crownfall5eTopple2024.attackAdvantage(true,0));
  check(!Crownfall5eTopple2024.attackAdvantage(true,1));
  check(!Crownfall5eTopple2024.attackAdvantage(true,-1));
  check(!Crownfall5eTopple2024.attackAdvantage(false,0));
  check(Crownfall5eTopple2024.attackDisadvantage(true,false,0));
  check(Crownfall5eTopple2024.attackDisadvantage(false,true,2));
  check(!Crownfall5eTopple2024.attackDisadvantage(false,true,0));
  check(!Crownfall5eTopple2024.attackDisadvantage(false,true,-1));
  check(Crownfall5eTopple2024.attackDisadvantage(true,true,0));
  Crownfall5eTopple2024.Budget b=new Crownfall5eTopple2024.Budget();
  check(!b.prone());b.fall(1);check(b.prone());check(!b.npcMayStand(1));check(b.npcMayStand(2));
  check(b.allowsStep(1,30));b.recordStep(1);check(b.stand(1,30));check(!b.prone());
  check(b.allowsStep(1,30));b.recordStep(1);check(!b.allowsStep(1,30));check(!b.expired(1));check(b.expired(2));check(b.allowsStep(2,30));b.recordStep(2);check(b.expired(2));
  b.fall(1);check(!b.allowsStep(1,30));check(!b.stand(1,30));
  check(b.stand(2,30));check(b.allowsStep(2,30));b.recordStep(2);b.recordStep(2);b.recordStep(2);check(!b.allowsStep(2,30));
  b.fall(3);b.recordStep(3);b.fall(3);check(b.allowsStep(3,20));b.recordStep(3);check(!b.allowsStep(3,20));check(!b.stand(3,20));
  check(b.prone());check(!b.stand(4,0));check(b.stand(4,20));check(b.allowsStep(4,20));b.recordStep(4);b.recordStep(4);check(!b.allowsStep(4,20));
  System.out.println("Stage 88 Topple checks passed: "+n);
 }
}
