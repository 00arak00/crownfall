package com.planet_ink.coffee_mud.Libraries;
public final class Crownfall5eNick2024Test {
 private static int checks;
 private static void check(boolean b){checks++;if(!b)throw new AssertionError("Nick check "+checks);}
 public static void main(String[] args) throws Exception {
  for(String w:new String[]{"Club","Dagger","Handaxe","LightHammer","Sickle","Scimitar","ShortSword"})check(Crownfall5eNick2024.light(w));
  for(String w:new String[]{null,"Rapier","Greatsword","Hand Crossbow","StdWeapon"})check(!Crownfall5eNick2024.light(w));
  check(Crownfall5eNick2024.eligible("ShortSword","Dagger",true,true,false));
  check(Crownfall5eNick2024.eligible("Dagger","Dagger",true,true,false));
  check(!Crownfall5eNick2024.eligible("Dagger","Dagger",false,true,false));
  check(!Crownfall5eNick2024.eligible("Dagger","ShortSword",true,false,false));
  check(!Crownfall5eNick2024.eligible("Dagger","Dagger",true,true,true));
  check(!Crownfall5eNick2024.eligible("Rapier","Dagger",true,true,false));
  for(int i=-5;i<=5;i++){check(Crownfall5eNick2024.damageModifier(i,false)==Math.min(0,i));check(Crownfall5eNick2024.damageModifier(i,true)==i);}
  Crownfall5eNick2024.Gate g=new Crownfall5eNick2024.Gate();
  check(g.claim(1));check(!g.claim(1));check(!g.claim(0));check(g.claim(2));
  java.util.concurrent.atomic.AtomicInteger count=new java.util.concurrent.atomic.AtomicInteger();
  Thread[] workers=new Thread[16];for(int i=0;i<workers.length;i++){workers[i]=new Thread(()->{if(g.claim(3))count.incrementAndGet();});workers[i].start();}for(Thread t:workers)t.join();check(count.get()==1);
  System.out.println("Nick checks passed: "+checks);
 }
}
