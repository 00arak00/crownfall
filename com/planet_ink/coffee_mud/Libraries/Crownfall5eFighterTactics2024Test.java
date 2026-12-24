package com.planet_ink.coffee_mud.Libraries;
public class Crownfall5eFighterTactics2024Test {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
 public static void main(String[] args){
  check(!Crownfall5eFighterTactics2024.mindEligible(1,9,10,1));
  check(Crownfall5eFighterTactics2024.mindEligible(2,9,10,1));
  check(!Crownfall5eFighterTactics2024.mindEligible(20,10,10,1));
  check(!Crownfall5eFighterTactics2024.mindEligible(20,9,10,0));
  for(int gap=1;gap<=12;gap++)for(int roll=1;roll<=10;roll++)check(Crownfall5eFighterTactics2024.mindSucceeds(10-gap,10,roll)==(roll>=gap));
  check(!Crownfall5eFighterTactics2024.mindSucceeds(9,10,11));
  check(Crownfall5eFighterTactics2024.shiftRange(5,3,8,-3,30,true)==0);
  check(Crownfall5eFighterTactics2024.shiftRange(5,3,8,3,30,true)==6);
  check(Crownfall5eFighterTactics2024.shiftRange(4,3,8,3,30,true)==3);
  check(Crownfall5eFighterTactics2024.shiftRange(5,3,8,3,20,true)==3);
  check(Crownfall5eFighterTactics2024.shiftRange(5,3,8,2,20,true)==5);
  check(Crownfall5eFighterTactics2024.shiftRange(5,3,8,3,30,false)==3);
  check(Crownfall5eFighterTactics2024.shiftRange(5,1,8,-3,30,true)==1);
  check(Crownfall5eFighterTactics2024.shiftRange(5,7,8,3,30,true)==7);
  System.out.println(n+" Fighter tactics checks passed");
 }
}
