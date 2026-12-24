package com.planet_ink.coffee_mud.Libraries;
public final class Crownfall5eProgression2024Test {
 private static int checks=0;
 private static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
 public static void main(String[] args){
  check(Crownfall5eProgression2024.supportedClasses().size()==12,"twelve migrated metadata classes");
  check(Crownfall5eProgression2024.has("Barbarian",9,"Brutal Strike"),"brutal strike level 9");
  check(!Crownfall5eProgression2024.has("Barbarian",8,"Brutal Strike"),"no early brutal strike");
  check(!Crownfall5eProgression2024.has("Barbarian",20,"Brutal Critical"),"no legacy brutal critical");
  check(Crownfall5eProgression2024.has("Bard",18,"Superior Inspiration"),"bard level 18 capstone");
  check(!Crownfall5eProgression2024.has("Bard",20,"Song of Rest"),"legacy song of rest absent");
  check(Crownfall5eProgression2024.has("Cleric",1,"Divine Order"),"divine order level 1");
  check(!Crownfall5eProgression2024.has("Cleric",2,"Cleric Subclass"),"cleric subclass not level 2");
  check(Crownfall5eProgression2024.has("Cleric",3,"Cleric Subclass"),"cleric subclass level 3");
  check(Crownfall5eProgression2024.has("Druid",1,"Primal Order"),"primal order");
  check(Crownfall5eProgression2024.has("Druid",3,"Druid Subclass"),"druid subclass level 3");
  check(Crownfall5eProgression2024.has("Druid",20,"Archdruid"),"archdruid");
  check(Crownfall5eProgression2024.throughLevel("Druid",1).size()==3,"level filtered");
  boolean failed=false;try{Crownfall5eProgression2024.all("Artificer");}catch(IllegalArgumentException ex){failed=true;}
  check(failed,"unsupported class fails closed");
  failed=false;try{Crownfall5eProgression2024.throughLevel("Bard",21);}catch(IllegalArgumentException ex){failed=true;}
  check(failed,"invalid level fails closed");
  check(!Crownfall5eEditionGate.isClassProgression2024Ready("Bard"),"metadata not certified as runtime");
  System.out.println("Stage 71 checks passed: "+checks);
 }
}
