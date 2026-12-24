package com.planet_ink.coffee_mud.Libraries;
public final class Crownfall5eProgression2024Stage72Test {
 private static int checks=0;
 private static void ok(boolean b,String msg){checks++;if(!b)throw new AssertionError(msg);}
 public static void main(String[] args){
  ok(Crownfall5eProgression2024.supportedClasses().size()==12,"twelve classes");
  ok(Crownfall5eProgression2024.has("Fighter",1,"Weapon Mastery"),"fighter weapon mastery");
  ok(Crownfall5eProgression2024.has("Fighter",9,"Tactical Master"),"fighter tactical master");
  ok(!Crownfall5eProgression2024.has("Fighter",8,"Tactical Master"),"tactical master gated");
  ok(Crownfall5eProgression2024.has("Monk",2,"Monk's Focus"),"focus points terminology");
  ok(Crownfall5eProgression2024.has("Monk",3,"Deflect Attacks"),"deflect attacks");
  ok(Crownfall5eProgression2024.has("Monk",20,"Body and Mind"),"monk capstone");
  ok(Crownfall5eProgression2024.has("Paladin",1,"Spellcasting"),"paladin spellcasting level 1");
  ok(Crownfall5eProgression2024.has("Paladin",3,"Paladin Subclass"),"paladin subclass level 3");
  ok(Crownfall5eProgression2024.has("Paladin",6,"Aura of Protection"),"aura level 6");
  ok(Crownfall5eProgression2024.has("Ranger",1,"Favored Enemy"),"ranger favored enemy");
  ok(Crownfall5eProgression2024.has("Ranger",13,"Relentless Hunter"),"relentless hunter");
  ok(Crownfall5eProgression2024.has("Ranger",20,"Foe Slayer"),"foe slayer");
  ok(!Crownfall5eProgression2024.has("Ranger",20,"Primeval Awareness"),"no legacy feature");
  System.out.println("Stage 72 checks passed: "+checks);
 }
}
