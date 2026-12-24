package com.planet_ink.coffee_mud.Libraries;
public final class Crownfall5eAbilityResources2024Test {
 static int checks=0;
 static void ok(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
 static final class Fake implements Crownfall5eAbilityResources2024.Ledger {
  int value,spends;
  Fake(int v){value=v;}
  public int current(String c,String r,int l){return value;}
  public boolean spend(String c,String r,int l,int n){if(value<n)return false;value-=n;spends++;return true;}
  public int rest(String c,String r,int l,Crownfall5eResources2024.Rest t){int gain=Crownfall5eResources2024.recovered(c,r,l,value,t);value+=gain;return gain;}
 }
 public static void main(String[] a){
  Fake f=new Fake(2);
  ok(Crownfall5eAbilityResources2024.canSpend(f,"Barbarian",1,Crownfall5eAbilityResources2024.RAGE,1));
  ok(Crownfall5eAbilityResources2024.spend(f,"Barbarian",1,Crownfall5eAbilityResources2024.RAGE,1));
  ok(f.value==1 && f.spends==1);
  ok(!Crownfall5eAbilityResources2024.spend(f,"Fighter",1,Crownfall5eAbilityResources2024.RAGE,1));
  ok(f.spends==1);
  ok(!Crownfall5eAbilityResources2024.spend(f,"Monk",1,Crownfall5eAbilityResources2024.FLURRY_OF_BLOWS,1));
  ok(!Crownfall5eAbilityResources2024.spend(f,"Barbarian",1,Crownfall5eAbilityResources2024.RAGE,0));
  ok(Crownfall5eAbilityResources2024.recover(f,"Barbarian",1,Crownfall5eAbilityResources2024.RAGE,Crownfall5eResources2024.Rest.SHORT)==1);
  ok(f.value==2);
  ok(Crownfall5eAbilityResources2024.spend(f,"Barbarian",1,Crownfall5eAbilityResources2024.RAGE,1));
  ok(Crownfall5eAbilityResources2024.spend(f,"Barbarian",1,Crownfall5eAbilityResources2024.RAGE,1));
  ok(!Crownfall5eAbilityResources2024.spend(f,"Barbarian",1,Crownfall5eAbilityResources2024.RAGE,1));
  ok(f.spends==3);
  ok(Crownfall5eAbilityResources2024.recover(f,"Barbarian",1,Crownfall5eAbilityResources2024.RAGE,Crownfall5eResources2024.Rest.LONG)==2);
  Fake m=new Fake(2);
  ok(Crownfall5eAbilityResources2024.spend(m,"Monk",2,Crownfall5eAbilityResources2024.FLURRY_OF_BLOWS,1));
  ok(Crownfall5eAbilityResources2024.spend(m,"Monk",2,Crownfall5eAbilityResources2024.STEP_OF_THE_WIND,1));
  ok(!Crownfall5eAbilityResources2024.canSpend(m,"Monk",2,Crownfall5eAbilityResources2024.PATIENT_DEFENSE,1));
  ok(Crownfall5eAbilityResources2024.recover(m,"Monk",2,Crownfall5eAbilityResources2024.FLURRY_OF_BLOWS,Crownfall5eResources2024.Rest.SHORT)==2);
  ok(!Crownfall5eAbilityResources2024.canSpend(null,"Monk",2,Crownfall5eAbilityResources2024.FLURRY_OF_BLOWS,1));
  ok(!Crownfall5eAbilityResources2024.canSpend(m,"Monk",21,Crownfall5eAbilityResources2024.FLURRY_OF_BLOWS,1));
  System.out.println("Stage 79 assertions passed: "+checks);
 }
}
