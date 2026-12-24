package com.planet_ink.coffee_mud.Libraries;
public final class Crownfall5eProgression2024Stage73Test {
 private static int count=0;
 private static void ok(boolean v,String message){count++;if(!v)throw new AssertionError(message);}
 public static void main(String[] args){
  ok(Crownfall5eProgression2024.supportedClasses().size()==12,"all 12 class metadata entries");
  ok(Crownfall5eProgression2024.has("Rogue",1,"Weapon Mastery"),"rogue weapon mastery");
  ok(!Crownfall5eProgression2024.has("Rogue",4,"Cunning Strike"),"rogue level gate");
  ok(Crownfall5eProgression2024.has("Rogue",5,"Cunning Strike"),"rogue cunning strike");
  ok(Crownfall5eProgression2024.has("Rogue",7,"Reliable Talent"),"rogue reliable talent");
  ok(Crownfall5eProgression2024.has("Sorcerer",1,"Innate Sorcery"),"innate sorcery");
  ok(Crownfall5eProgression2024.has("Sorcerer",5,"Sorcerous Restoration"),"restoration at 5");
  ok(!Crownfall5eProgression2024.has("Sorcerer",19,"Arcane Apotheosis"),"sorcerer capstone gated");
  ok(Crownfall5eProgression2024.has("Sorcerer",20,"Arcane Apotheosis"),"sorcerer capstone");
  ok(Crownfall5eProgression2024.has("Warlock",1,"Eldritch Invocations"),"warlock invocations");
  ok(Crownfall5eProgression2024.has("Warlock",2,"Magical Cunning"),"warlock cunning");
  ok(Crownfall5eProgression2024.has("Warlock",3,"Warlock Subclass"),"warlock subclass");
  ok(!Crownfall5eProgression2024.has("Wizard",2,"Wizard Subclass"),"wizard subclass gated");
  ok(Crownfall5eProgression2024.has("Wizard",3,"Wizard Subclass"),"wizard subclass");
  ok(Crownfall5eProgression2024.has("Wizard",18,"Spell Mastery"),"wizard mastery");
  ok(Crownfall5eProgression2024.has("Wizard",20,"Signature Spells"),"wizard signature");
  ok(!Crownfall5eEditionGate.isClassProgression2024Ready("Wizard"),"metadata not live certification");
  System.out.println("Stage 73 checks passed: "+count);
 }
}
