package com.planet_ink.coffee_mud.Libraries;
public final class Crownfall5eAbilityActivation2024Test {
 private static int assertions=0;
 private static void check(boolean b){assertions++;if(!b)throw new AssertionError("check "+assertions);}
 private static final class Ledger implements Crownfall5eAbilityResources2024.Ledger {
  int amount=2; boolean payment=true;
  public int current(String c,String r,int l){return amount;}
  public boolean spend(String c,String r,int l,int n){if(!payment||amount<n)return false;amount-=n;return true;}
  public int rest(String c,String r,int l,Crownfall5eResources2024.Rest t){return 0;}
 }
 private static final class Effect implements Crownfall5eAbilityActivation2024.Effect {
  boolean ready=true;int prepared=0,committed=0;
  public boolean prepare(){prepared++;return ready;}
  public void commit(){committed++;}
 }
 public static void main(String[] args){
  Ledger l=new Ledger();Effect e=new Effect();
  check(Crownfall5eAbilityActivation2024.activate(l,"Fighter",1,Crownfall5eAbilityResources2024.SECOND_WIND,1,e)==Crownfall5eAbilityActivation2024.Result.APPLIED);
  check(l.amount==1);check(e.prepared==1);check(e.committed==1);
  e.ready=false;
  check(Crownfall5eAbilityActivation2024.activate(l,"Fighter",1,Crownfall5eAbilityResources2024.SECOND_WIND,1,e)==Crownfall5eAbilityActivation2024.Result.PREPARATION_FAILED);
  check(l.amount==1);check(e.committed==1);
  e.ready=true;l.payment=false;
  check(Crownfall5eAbilityActivation2024.activate(l,"Fighter",1,Crownfall5eAbilityResources2024.SECOND_WIND,1,e)==Crownfall5eAbilityActivation2024.Result.PAYMENT_FAILED);
  check(e.committed==1);check(l.amount==1);
  l.payment=true;l.amount=0;
  check(Crownfall5eAbilityActivation2024.activate(l,"Fighter",1,Crownfall5eAbilityResources2024.SECOND_WIND,1,e)==Crownfall5eAbilityActivation2024.Result.UNAVAILABLE);
  check(e.committed==1);
  check(Crownfall5eAbilityActivation2024.activate(l,"Rogue",1,Crownfall5eAbilityResources2024.SECOND_WIND,1,e)==Crownfall5eAbilityActivation2024.Result.UNAVAILABLE);
  check(Crownfall5eAbilityActivation2024.activate(l,"Fighter",1,Crownfall5eAbilityResources2024.SECOND_WIND,1,null)==Crownfall5eAbilityActivation2024.Result.INVALID);
  System.out.println("Stage 80 activation assertions passed: "+assertions);
 }
}
