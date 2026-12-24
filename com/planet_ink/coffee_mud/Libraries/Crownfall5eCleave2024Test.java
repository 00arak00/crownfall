package com.planet_ink.coffee_mud.Libraries;
public final class Crownfall5eCleave2024Test {
 private static int checks;
 private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("check "+checks);}
 public static void main(String[] args){
  for(int i=0;i<32;i++)check(Crownfall5eCleave2024.eligible((i&1)!=0,(i&2)!=0,(i&4)!=0,(i&8)!=0,(i&16)!=0)==(i==15));
  for(int m=-5;m<=10;m++)check(Crownfall5eCleave2024.damageModifier(m)==Math.min(0,m));
  Crownfall5eCleave2024.Gate g=new Crownfall5eCleave2024.Gate();
  check(g.claim(10));check(!g.claim(10));check(!g.claim(9));check(g.claim(11));check(!g.claim(11));check(new Crownfall5eCleave2024.Gate().claim(11));
  System.out.println("Cleave checks passed: "+checks);
 }
}
